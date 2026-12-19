package org.telegram.messenger;

import android.content.SharedPreferences;
import android.os.SystemClock;

import org.telegram.saragram.SaragramConfig;
import org.telegram.saragram.SaragramProxyManager;
import org.telegram.tgnet.ConnectionsManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ProxyRotationController implements NotificationCenter.NotificationCenterDelegate {
    private final static ProxyRotationController INSTANCE = new ProxyRotationController();

    public final static int DEFAULT_TIMEOUT_INDEX = 1;
    public final static List<Integer> ROTATION_TIMEOUTS = Arrays.asList(
            5, 10, 15, 30, 60
    );

    private boolean isCurrentlyChecking;
    private Runnable checkProxyAndSwitchRunnable = () -> {
        if (SaragramProxyManager.isScanning()) {
            return;
        }
        isCurrentlyChecking = true;

        int currentAccount = UserConfig.selectedAccount;
        List<SharedConfig.ProxyInfo> snapshot = new ArrayList<>(SharedConfig.proxyList);
        List<SharedConfig.ProxyInfo> toCheck = new ArrayList<>();
        for (int i = 0; i < snapshot.size(); i++) {
            SharedConfig.ProxyInfo proxyInfo = snapshot.get(i);
            if (proxyInfo == null || proxyInfo.checking || SystemClock.elapsedRealtime() - proxyInfo.availableCheckTime < 2 * 60 * 1000) {
                continue;
            }
            toCheck.add(proxyInfo);
            if (toCheck.size() >= 3) {
                break;
            }
        }
        if (toCheck.isEmpty()) {
            isCurrentlyChecking = false;
            switchToAvailable();
            return;
        }
        checkProxiesSequentially(currentAccount, toCheck, 0);
    };

    private void checkProxiesSequentially(int account, List<SharedConfig.ProxyInfo> list, int index) {
        if (!isCurrentlyChecking || SaragramProxyManager.isScanning() || index >= list.size()) {
            isCurrentlyChecking = false;
            switchToAvailable();
            return;
        }
        SharedConfig.ProxyInfo proxyInfo = list.get(index);
        if (proxyInfo == null) {
            checkProxiesSequentially(account, list, index + 1);
            return;
        }
        proxyInfo.checking = true;
        ConnectionsManager.getInstance(account).checkProxy(proxyInfo.settings, time -> AndroidUtilities.runOnUIThread(() -> {
            proxyInfo.availableCheckTime = SystemClock.elapsedRealtime();
            proxyInfo.checking = false;
            if (time == -1) {
                proxyInfo.available = false;
                proxyInfo.ping = 0;
                if (SaragramConfig.getProxyMode() != SaragramConfig.PROXY_MODE_OFF
                        && proxyInfo != SharedConfig.currentProxy
                        && SharedConfig.proxyList.remove(proxyInfo)) {
                    SharedConfig.saveProxyList();
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
                }
                checkProxiesSequentially(account, list, index + 1);
            } else {
                proxyInfo.ping = time;
                proxyInfo.available = true;
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxyCheckDone, proxyInfo);
                // Stop on the first reachable proxy to avoid spraying auth_key across multiple IPs
                isCurrentlyChecking = false;
                switchToAvailable();
            }
        }));
    }

    public static void init() {
        INSTANCE.initInternal();
    }

    @SuppressWarnings("ComparatorCombinators")
    private void switchToAvailable() {
        if (SaragramProxyManager.isScanning()) {
            isCurrentlyChecking = false;
            return;
        }
        isCurrentlyChecking = false;

        if (!SharedConfig.proxyRotationEnabled) {
            return;
        }

        SharedConfig.ProxyInfo previousProxy = SharedConfig.currentProxy;
        List<SharedConfig.ProxyInfo> sortedList = new ArrayList<>(SharedConfig.proxyList);
        Collections.sort(sortedList, (o1, o2) -> Long.compare(o1.ping, o2.ping));
        boolean switched = false;
        boolean anyStillChecking = false;
        for (SharedConfig.ProxyInfo info : sortedList) {
            if (info == null) {
                continue;
            }
            if (info.checking) {
                anyStillChecking = true;
                continue;
            }
            if (info == previousProxy || !info.available || info.ping <= 0) {
                continue;
            }

            SharedPreferences.Editor editor = MessagesController.getGlobalMainSettings().edit();
            editor.putBoolean("proxy_enabled", true);
            info.settings.toSharedPreferences(editor);
            editor.apply();

            SharedConfig.currentProxy = info;
            if (SaragramConfig.getProxyMode() != SaragramConfig.PROXY_MODE_OFF
                    && previousProxy != null
                    && previousProxy != info) {
                previousProxy.available = false;
                previousProxy.ping = 0;
                if (SharedConfig.proxyList.remove(previousProxy)) {
                    SharedConfig.saveProxyList();
                }
            }
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxyChangedByRotation);
            ConnectionsManager.setProxySettings(true, SharedConfig.currentProxy.settings);
            switched = true;
            break;
        }

        if (!switched && !anyStillChecking
                && SharedConfig.isProxyEnabled()
                && SaragramConfig.getProxyMode() != SaragramConfig.PROXY_MODE_OFF) {
            SaragramProxyManager.pruneUnavailableProxies(true);
            SaragramProxyManager.onProxyPoolExhausted(UserConfig.selectedAccount);
        }
    }

    private void initInternal() {
        for (int i = 0; i < UserConfig.MAX_ACCOUNT_COUNT; i++) {
            NotificationCenter.getInstance(i).addObserver(this, NotificationCenter.didUpdateConnectionState);
        }
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.proxyCheckDone);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.proxySettingsChanged);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.proxyCheckDone) {
            if (!SharedConfig.isProxyEnabled() || !SharedConfig.proxyRotationEnabled || !isCurrentlyChecking) {
                return;
            }

            switchToAvailable();
        } else if (id == NotificationCenter.proxySettingsChanged) {
            AndroidUtilities.cancelRunOnUIThread(checkProxyAndSwitchRunnable);
        } else if (id == NotificationCenter.didUpdateConnectionState && account == UserConfig.selectedAccount) {
            if (!SharedConfig.isProxyEnabled() && !SharedConfig.proxyRotationEnabled || SharedConfig.proxyList.size() <= 1) {
                return;
            }
            if (SaragramProxyManager.isScanning()) {
                AndroidUtilities.cancelRunOnUIThread(checkProxyAndSwitchRunnable);
                return;
            }

            int state = ConnectionsManager.getInstance(account).getConnectionState();

            if (state == ConnectionsManager.ConnectionStateConnectingToProxy) {
                if (!isCurrentlyChecking) {
                    AndroidUtilities.runOnUIThread(checkProxyAndSwitchRunnable, ROTATION_TIMEOUTS.get(SharedConfig.proxyRotationTimeout) * 1000L);
                }
            } else {
                AndroidUtilities.cancelRunOnUIThread(checkProxyAndSwitchRunnable);
            }
        }
    }
}
