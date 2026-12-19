package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.SystemClock;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_keyboard;
import org.telegram.utils.proxy.ProxySettings;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SaragramProxyManager {

    public interface StatusListener {
        void onStatusChanged(String statusMessage, boolean finished, boolean connected);
    }

    // Direct non-GitHub-raw / GitHub Pages endpoints that often remain reachable in restricted networks without VPN.
    private static final String[] DIRECT_UNFILTERED_FEEDS = {
            "https://iwizard7.github.io/MTProxy_list/stable.txt",
            "https://iwizard7.github.io/MTProxy_list/working.txt",
            "https://iwizard7.github.io/MTProxy_list/endpoints.json",
            "https://mtpro.xyz/api/?type=mtproto",
            "https://mtpro.xyz/api/?type=mtproto&country=DE",
            "https://mtpro.xyz/api/?type=mtproto&country=NL",
            "https://mtpro.xyz/api/?type=mtproto&country=FI"
    };

    // High-frequency verified MTProto repositories fetched in parallel across multiple Iran-friendly and global mirrors.
    private static final String[][] GITHUB_PROXY_FEEDS = {
            {"iwizard7/MTProxy_list", "main", "stable.txt"},
            {"SoliSpirit/mtproto", "master", "verified.txt"},
            {"0xRadikal/Free-Telegram-Proxy", "main", "top50.txt"},
            {"ALIILAPRO/MTProtoProxy", "main", "mtproto.txt"},
            {"Grim1313/mtproto-for-telegram", "main", "proxies.txt"},
            {"Chumbayoumba/free-mtproto-proxy", "main", "tg.json"},
            {"Argh94/Proxy-List", "main", "MTProto.txt"},
            {"kort0881/telegram-proxy-collector", "main", "proxy_all_mtproto.txt"},
            {"tgmtproxy/telegram-mtproto-proxy-list", "main", "proxies.txt"},
            {"0xRadikal/Free-Telegram-Proxy", "main", "top100.txt"}
    };

    // Mix of Iran-accessible reverse-proxy mirrors and standard CDNs raced in parallel.
    private static final String[] CDN_MIRRORS = {
            "https://ghfast.top/https://raw.githubusercontent.com/%s/%s/%s",
            "https://gh-proxy.com/https://raw.githubusercontent.com/%s/%s/%s",
            "https://raw.gitmirror.com/%s/%s/%s",
            "https://cdn.statically.io/gh/%s/%s/%s",
            "https://cdn.jsdelivr.net/gh/%s@%s/%s",
            "https://fastly.jsdelivr.net/gh/%s@%s/%s",
            "https://gcore.jsdelivr.net/gh/%s@%s/%s",
            "https://raw.githubusercontent.com/%s/%s/%s"
    };

    private static final Pattern PROXY_LINK_PATTERN = Pattern.compile(
            "(?:tg://proxy|tg:proxy|https?://t\\.me/proxy|https?://telegram\\.me/proxy)\\?[^\\s\"'<>\\)\\]]+",
            Pattern.CASE_INSENSITIVE
    );

    private static final String CACHE_PREFS = "saragram_proxy_cache";
    private static final String KEY_CACHED_PROXIES = "cached_mtproto_v2";
    private static final int MAX_CACHED_PROXIES = 120;

    private static final int MAX_CANDIDATES_TO_PING = 40;
    private static final int MAX_MTPROTO_VERIFY = 3;
    private static final int MAX_SAVED_HEALTHY = 5;
    private static final int MAX_POOL_SIZE = 6;
    private static final int MAX_FAILOVER_ATTEMPTS = 3;
    private static final long FAST_PING_PREFERRED_MS = 1200L;
    private static final long MAX_ACCEPTABLE_PING_MS = 2800L;
    private static final long PING_TIMEOUT_MS = 4500L;
    private static final long FETCH_DEADLINE_MS = 6500L;
    private static final long TG_CHANNEL_FETCH_DEADLINE_MS = 5500L;
    private static final long VERIFY_CONNECT_TIMEOUT_MS = 10000L;
    private static final long SMART_WATCHDOG_DELAY_MS = 12000L;
    private static final long ALWAYS_WATCHDOG_DELAY_MS = 8000L;
    private static final long AUTO_RETRY_COOLDOWN_MS = 120_000L;
    private static final long POOL_EXHAUSTED_COOLDOWN_MS = 90_000L;
    private static final long BG_CHANNEL_HARVEST_INTERVAL_MS = 45L * 60_000L;

    private static final AtomicBoolean scanInProgress = new AtomicBoolean(false);
    private static final AtomicBoolean bgHarvestInProgress = new AtomicBoolean(false);
    private static volatile long lastAutoScanTime = 0L;
    private static volatile long lastPoolRefillTime = 0L;
    private static volatile long lastBgChannelHarvestTime = 0L;
    private static volatile String lastStatusText = "";
    private static volatile long lastConnectedPingMs = -1L;

    private static final List<SharedConfig.ProxyInfo> failoverQueue = new ArrayList<>();
    private static int failoverIndex = -1;
    private static int failoverAccount = 0;
    private static boolean failoverManual = false;
    private static StatusListener failoverListener = null;

    private static final Runnable failoverStepTimeout = () -> {
        if (failoverIndex < 0) {
            return;
        }
        int state = ConnectionsManager.getInstance(failoverAccount).getConnectionState();
        if (state == ConnectionsManager.ConnectionStateConnected || state == ConnectionsManager.ConnectionStateUpdating) {
            finishFailoverSuccess();
            return;
        }
        SharedConfig.ProxyInfo failed = null;
        if (failoverIndex < failoverQueue.size()) {
            failed = failoverQueue.get(failoverIndex);
            failed.available = false;
            failed.ping = 0;
        }
        failoverIndex++;
        attemptCurrentFailoverCandidate();
        if (failed != null && failed != SharedConfig.currentProxy) {
            if (SharedConfig.proxyList.remove(failed)) {
                SharedConfig.saveProxyList();
            }
        }
    };

    private static final Runnable watchdogRunnable = () -> {
        int mode = SaragramConfig.getProxyMode();
        if (mode == SaragramConfig.PROXY_MODE_OFF) {
            return;
        }
        int account = UserConfig.selectedAccount;
        int state = ConnectionsManager.getInstance(account).getConnectionState();
        if (state == ConnectionsManager.ConnectionStateConnected
                || state == ConnectionsManager.ConnectionStateUpdating
                || state == ConnectionsManager.ConnectionStateWaitingForNetwork) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastAutoScanTime < AUTO_RETRY_COOLDOWN_MS) {
            return;
        }
        findAndConnectBestProxy(account, false, null);
    };

    private SaragramProxyManager() {
    }

    public static boolean isScanning() {
        return scanInProgress.get();
    }

    public static void pruneUnavailableProxies(boolean keepCurrent) {
        try {
            SharedConfig.loadProxyList();
            boolean changed = false;
            for (SharedConfig.ProxyInfo info : new ArrayList<>(SharedConfig.proxyList)) {
                if (info == null || info.checking) {
                    continue;
                }
                if (keepCurrent && info == SharedConfig.currentProxy) {
                    continue;
                }
                if (!info.available || info.ping <= 0) {
                    if (SharedConfig.proxyList.remove(info)) {
                        changed = true;
                    }
                }
            }
            if (SharedConfig.proxyList.size() > MAX_POOL_SIZE) {
                List<SharedConfig.ProxyInfo> extras = new ArrayList<>();
                for (SharedConfig.ProxyInfo info : SharedConfig.proxyList) {
                    if (info != null && info != SharedConfig.currentProxy) {
                        extras.add(info);
                    }
                }
                extras.sort((a, b) -> {
                    if (a.available != b.available) {
                        return a.available ? -1 : 1;
                    }
                    long pa = a.ping > 0 ? a.ping : Long.MAX_VALUE;
                    long pb = b.ping > 0 ? b.ping : Long.MAX_VALUE;
                    return Long.compare(pa, pb);
                });
                int keepExtras = Math.max(0, MAX_POOL_SIZE - (SharedConfig.currentProxy != null ? 1 : 0));
                for (int i = keepExtras; i < extras.size(); i++) {
                    if (SharedConfig.proxyList.remove(extras.get(i))) {
                        changed = true;
                    }
                }
            }
            if (changed) {
                SharedConfig.saveProxyList();
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
            }
        } catch (Exception e) {
            FileLog.e("SaragramProxyManager prune failed", e);
        }
    }

    public static void onProxyPoolExhausted(int account) {
        if (SaragramConfig.getProxyMode() == SaragramConfig.PROXY_MODE_OFF) {
            return;
        }
        if (scanInProgress.get()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (lastPoolRefillTime > 0 && now - lastPoolRefillTime < POOL_EXHAUSTED_COOLDOWN_MS) {
            return;
        }
        lastPoolRefillTime = now;
        findAndConnectBestProxy(account, false, null);
    }

    public static String getCurrentSummary() {
        if (scanInProgress.get()) {
            return !TextUtils.isEmpty(lastStatusText) ? lastStatusText : SaragramStrings.get("proxy_status_searching");
        }
        int mode = SaragramConfig.getProxyMode();
        if (mode == SaragramConfig.PROXY_MODE_OFF) {
            return SaragramStrings.get("proxy_mode_off");
        }
        SharedPreferences prefs = MessagesController.getGlobalMainSettings();
        boolean enabled = prefs.getBoolean("proxy_enabled", false);
        SharedConfig.loadProxyList();
        if (enabled && SharedConfig.currentProxy != null) {
            int state = ConnectionsManager.getInstance(UserConfig.selectedAccount).getConnectionState();
            if (state == ConnectionsManager.ConnectionStateConnected || state == ConnectionsManager.ConnectionStateUpdating) {
                long ping = SharedConfig.currentProxy.ping > 0 ? SharedConfig.currentProxy.ping : lastConnectedPingMs;
                if (ping > 0) {
                    return SaragramStrings.format("proxy_status_connected_ping_fmt", (int) ping);
                }
                return SaragramStrings.get("proxy_status_connected");
            }
            return SaragramStrings.get("proxy_status_connecting");
        }
        return mode == SaragramConfig.PROXY_MODE_SMART
                ? SaragramStrings.get("proxy_mode_smart")
                : SaragramStrings.get("proxy_mode_always");
    }

    public static void onConnectionStateChanged(int state, int account) {
        if (account != UserConfig.selectedAccount) {
            return;
        }
        if (failoverIndex >= 0 && account == failoverAccount
                && (state == ConnectionsManager.ConnectionStateConnected || state == ConnectionsManager.ConnectionStateUpdating)) {
            finishFailoverSuccess();
            return;
        }

        int mode = SaragramConfig.getProxyMode();
        if (mode == SaragramConfig.PROXY_MODE_OFF) {
            AndroidUtilities.cancelRunOnUIThread(watchdogRunnable);
            return;
        }
        if (state == ConnectionsManager.ConnectionStateConnected || state == ConnectionsManager.ConnectionStateUpdating) {
            AndroidUtilities.cancelRunOnUIThread(watchdogRunnable);
            maybeHarvestTelegramChannelsInBackground(account);
            return;
        }
        if (state == ConnectionsManager.ConnectionStateWaitingForNetwork) {
            AndroidUtilities.cancelRunOnUIThread(watchdogRunnable);
            return;
        }
        if (state == ConnectionsManager.ConnectionStateConnecting || state == ConnectionsManager.ConnectionStateConnectingToProxy) {
            if (failoverIndex >= 0) {
                return;
            }
            AndroidUtilities.cancelRunOnUIThread(watchdogRunnable);
            long delay = mode == SaragramConfig.PROXY_MODE_ALWAYS ? ALWAYS_WATCHDOG_DELAY_MS : SMART_WATCHDOG_DELAY_MS;
            AndroidUtilities.runOnUIThread(watchdogRunnable, delay);
        }
    }

    private static volatile boolean safeMigrationChecked = false;

    public static void runSafeProxyMigrationOnce() {
        if (safeMigrationChecked) {
            return;
        }
        safeMigrationChecked = true;
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return;
            SharedPreferences sp = ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE);
            if (sp.getBoolean("safe_proxy_migrated_v211", false)) {
                return;
            }
            sp.edit().putBoolean("safe_proxy_migrated_v211", true).apply();
            SharedConfig.loadProxyList();
            if (SharedConfig.proxyRotationEnabled) {
                SharedConfig.proxyRotationEnabled = false;
                SharedConfig.saveConfig();
            }
            if (SharedConfig.proxyList.size() > MAX_POOL_SIZE) {
                pruneUnavailableProxies(true);
            }
            // Reset implicit v2.0/v2.1 default smart-proxy mode to OFF so VPN users never hit parallel public proxies
            if (!SaragramConfig.hasExplicitProxyModeChoice()) {
                SaragramConfig.setProxyModeInternalDefaultOff();
            }
        } catch (Throwable ignore) {
        }
    }

    public static void onAppResume(int account) {
        runSafeProxyMigrationOnce();
        int mode = SaragramConfig.getProxyMode();
        if (mode == SaragramConfig.PROXY_MODE_OFF) {
            return;
        }
        int state = ConnectionsManager.getInstance(account).getConnectionState();
        if (mode == SaragramConfig.PROXY_MODE_ALWAYS) {
            SharedPreferences prefs = MessagesController.getGlobalMainSettings();
            boolean enabled = prefs.getBoolean("proxy_enabled", false);
            SharedConfig.loadProxyList();
            if (!enabled || SharedConfig.currentProxy == null) {
                if (System.currentTimeMillis() - lastAutoScanTime >= AUTO_RETRY_COOLDOWN_MS) {
                    findAndConnectBestProxy(account, false, null);
                }
                return;
            }
        }
        onConnectionStateChanged(state, account);
    }

    public static void disableProxy() {
        cancelFailover();
        AndroidUtilities.cancelRunOnUIThread(watchdogRunnable);
        scanInProgress.set(false);
        SharedPreferences prefs = MessagesController.getGlobalMainSettings();
        prefs.edit().putBoolean("proxy_enabled", false).apply();
        ConnectionsManager.setProxySettings(false, ProxySettings.EMPTY);
        lastConnectedPingMs = -1L;
        lastStatusText = SaragramStrings.get("proxy_mode_off");
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
    }

    private static void cancelFailover() {
        AndroidUtilities.cancelRunOnUIThread(failoverStepTimeout);
        failoverQueue.clear();
        failoverIndex = -1;
        failoverListener = null;
    }

    public static void fetchFromTelegramChannelsNow(int account, StatusListener listener) {
        if (!scanInProgress.compareAndSet(false, true)) {
            if (listener != null) {
                failoverListener = listener;
                notifyListener(listener, lastStatusText, false, false);
            }
            return;
        }
        cancelFailover();
        lastStatusText = SaragramStrings.get("proxy_status_fetching_channels");
        notifyListener(listener, lastStatusText, false, false);

        Utilities.globalQueue.postRunnable(() -> {
            Map<String, ProxySettings> found = new LinkedHashMap<>();
            Set<String> channelKeys = new HashSet<>();
            fetchFromTelegramChannelsBlocking(account, found, channelKeys);
            if (!found.isEmpty()) {
                persistCachedProxies(new ArrayList<>(found.values()));
            }
            if (found.isEmpty()) {
                // Fall back to unfiltered HTTP sources + local cache if Telegram wasn't connected yet.
                List<ProxySettings> httpList = fetchHttpCandidatesParallel();
                for (ProxySettings s : httpList) {
                    found.put(proxyKey(s), s);
                }
                for (ProxySettings s : loadCachedProxies()) {
                    found.putIfAbsent(proxyKey(s), s);
                }
            }
            List<ProxySettings> candidates = new ArrayList<>(found.values());
            if (candidates.isEmpty()) {
                scanInProgress.set(false);
                lastStatusText = SaragramStrings.get("proxy_status_fetch_failed");
                notifyListener(listener, lastStatusText, true, false);
                return;
            }
            List<ProxySettings> toTest = selectCandidatesForPing(candidates, channelKeys, MAX_CANDIDATES_TO_PING);
            lastStatusText = SaragramStrings.format("proxy_status_testing_fmt", toTest.size());
            notifyListener(listener, lastStatusText, false, false);
            AndroidUtilities.runOnUIThread(() -> pingAndVerifyBest(account, toTest, channelKeys, true, listener));
        });
    }

    public static void findAndConnectBestProxy(int account, boolean manual, StatusListener listener) {
        if (!scanInProgress.compareAndSet(false, true)) {
            if (listener != null) {
                failoverListener = listener;
                notifyListener(listener, lastStatusText, false, false);
            }
            return;
        }
        cancelFailover();
        if (!manual) {
            lastAutoScanTime = System.currentTimeMillis();
        }

        lastStatusText = SaragramStrings.get("proxy_status_fetching");
        notifyListener(listener, lastStatusText, false, false);

        final List<ProxySettings> savedFallback = new ArrayList<>();
        try {
            SharedConfig.loadProxyList();
            for (SharedConfig.ProxyInfo existing : new ArrayList<>(SharedConfig.proxyList)) {
                if (existing != null && existing.settings.getType() == ProxySettings.Type.MTPROTO && existing.settings.isValid()) {
                    savedFallback.add(existing.settings);
                }
            }
        } catch (Exception ignore) {
        }

        Utilities.globalQueue.postRunnable(() -> {
            Map<String, ProxySettings> combined = new LinkedHashMap<>();
            Set<String> channelKeys = new HashSet<>();

            // 1. If Telegram is currently connected and channel harvesting is enabled, grab ultra-fresh channel proxies directly over MTProto.
            int connState = ConnectionsManager.getInstance(account).getConnectionState();
            if (SaragramConfig.isProxyUseTelegramChannels()
                    && (connState == ConnectionsManager.ConnectionStateConnected || connState == ConnectionsManager.ConnectionStateUpdating)) {
                fetchFromTelegramChannelsBlocking(account, combined, channelKeys);
            }

            // 2. Race unfiltered direct feeds + Iran-accessible reverse mirrors + CDN mirrors in parallel with a strict 6.5s cap.
            List<ProxySettings> httpFetched = fetchHttpCandidatesParallel();
            for (ProxySettings s : httpFetched) {
                combined.putIfAbsent(proxyKey(s), s);
            }

            if (!combined.isEmpty()) {
                persistCachedProxies(new ArrayList<>(combined.values()));
            }

            // 3. Always merge local cached proxies (including previously harvested Telegram channel proxies) so cold-start without VPN works immediately!
            for (ProxySettings s : loadCachedProxies()) {
                combined.putIfAbsent(proxyKey(s), s);
            }
            for (ProxySettings s : savedFallback) {
                combined.putIfAbsent(proxyKey(s), s);
            }

            List<ProxySettings> candidates = new ArrayList<>(combined.values());
            if (candidates.isEmpty()) {
                scanInProgress.set(false);
                lastStatusText = SaragramStrings.get("proxy_status_fetch_failed");
                notifyListener(listener, lastStatusText, true, false);
                return;
            }

            List<ProxySettings> toTest = selectCandidatesForPing(candidates, channelKeys, MAX_CANDIDATES_TO_PING);
            lastStatusText = SaragramStrings.format("proxy_status_testing_fmt", toTest.size());
            notifyListener(listener, lastStatusText, false, false);

            AndroidUtilities.runOnUIThread(() -> pingAndVerifyBest(account, toTest, channelKeys, manual, listener));
        });
    }

    private static void maybeHarvestTelegramChannelsInBackground(int account) {
        if (!SaragramConfig.isProxyUseTelegramChannels()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (lastBgChannelHarvestTime > 0 && now - lastBgChannelHarvestTime < BG_CHANNEL_HARVEST_INTERVAL_MS) {
            return;
        }
        if (!bgHarvestInProgress.compareAndSet(false, true)) {
            return;
        }
        lastBgChannelHarvestTime = now;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                Map<String, ProxySettings> harvested = new LinkedHashMap<>();
                Set<String> keys = new HashSet<>();
                fetchFromTelegramChannelsBlocking(account, harvested, keys);
                if (!harvested.isEmpty()) {
                    persistCachedProxies(new ArrayList<>(harvested.values()));
                }
            } catch (Throwable ignore) {
            } finally {
                bgHarvestInProgress.set(false);
            }
        });
    }

    private static List<String> getConfiguredChannelUsernames() {
        String raw = SaragramConfig.getProxyTelegramChannels();
        if (TextUtils.isEmpty(raw)) {
            raw = SaragramConfig.DEFAULT_PROXY_TG_CHANNELS;
        }
        List<String> out = new ArrayList<>();
        String[] parts = raw.split("[,\\s;\\n]+");
        for (String p : parts) {
            if (TextUtils.isEmpty(p)) continue;
            String clean = p.trim();
            if (clean.startsWith("https://t.me/")) {
                clean = clean.substring("https://t.me/".length());
            } else if (clean.startsWith("http://t.me/")) {
                clean = clean.substring("http://t.me/".length());
            } else if (clean.startsWith("t.me/")) {
                clean = clean.substring("t.me/".length());
            }
            while (clean.startsWith("@")) {
                clean = clean.substring(1);
            }
            int slash = clean.indexOf('/');
            if (slash > 0) {
                clean = clean.substring(0, slash);
            }
            if (clean.length() >= 4 && clean.matches("[A-Za-z0-9_]+") && !out.contains(clean)) {
                out.add(clean);
            }
            if (out.size() >= 8) {
                break;
            }
        }
        return out;
    }

    private static void fetchFromTelegramChannelsBlocking(int account, Map<String, ProxySettings> out, Set<String> channelKeys) {
        if (!UserConfig.isValidAccount(account)) {
            return;
        }
        int connState = ConnectionsManager.getInstance(account).getConnectionState();
        if (connState != ConnectionsManager.ConnectionStateConnected && connState != ConnectionsManager.ConnectionStateUpdating) {
            return;
        }
        List<String> channels = getConfiguredChannelUsernames();
        if (channels.isEmpty()) {
            return;
        }

        final Map<String, ProxySettings> syncMap = Collections.synchronizedMap(new LinkedHashMap<>());
        final CountDownLatch latch = new CountDownLatch(channels.size());
        final ConnectionsManager cm = ConnectionsManager.getInstance(account);

        for (String username : channels) {
            TLRPC.TL_contacts_resolveUsername resolveReq = new TLRPC.TL_contacts_resolveUsername();
            resolveReq.username = username;
            cm.sendRequest(resolveReq, (res, err) -> {
                if (!(res instanceof TLRPC.TL_contacts_resolvedPeer)) {
                    latch.countDown();
                    return;
                }
                TLRPC.TL_contacts_resolvedPeer resolved = (TLRPC.TL_contacts_resolvedPeer) res;
                if (resolved.chats == null || resolved.chats.isEmpty()) {
                    latch.countDown();
                    return;
                }
                TLRPC.Chat chat = resolved.chats.get(0);
                TLRPC.TL_inputPeerChannel peer = new TLRPC.TL_inputPeerChannel();
                peer.channel_id = chat.id;
                peer.access_hash = chat.access_hash;

                TLRPC.TL_messages_getHistory histReq = new TLRPC.TL_messages_getHistory();
                histReq.peer = peer;
                histReq.limit = 20;
                cm.sendRequest(histReq, (hRes, hErr) -> {
                    try {
                        if (hRes instanceof TLRPC.messages_Messages) {
                            TLRPC.messages_Messages msgs = (TLRPC.messages_Messages) hRes;
                            if (msgs.messages != null) {
                                for (TLRPC.Message msg : msgs.messages) {
                                    extractProxiesFromTelegramMessage(msg, syncMap);
                                }
                            }
                        }
                    } catch (Throwable ignore) {
                    } finally {
                        latch.countDown();
                    }
                });
            });
        }

        try {
            latch.await(TG_CHANNEL_FETCH_DEADLINE_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignore) {
        }

        synchronized (syncMap) {
            for (Map.Entry<String, ProxySettings> e : syncMap.entrySet()) {
                out.putIfAbsent(e.getKey(), e.getValue());
                if (channelKeys != null) {
                    channelKeys.add(e.getKey());
                }
            }
        }
    }

    private static void extractProxiesFromTelegramMessage(TLRPC.Message msg, Map<String, ProxySettings> out) {
        if (msg == null) {
            return;
        }
        if (!TextUtils.isEmpty(msg.message)) {
            parseProxiesInto(msg.message, out);
        }
        if (msg.entities != null) {
            for (TLRPC.MessageEntity entity : msg.entities) {
                if (entity instanceof TLRPC.TL_messageEntityTextUrl) {
                    parseProxiesInto(((TLRPC.TL_messageEntityTextUrl) entity).url, out);
                }
            }
        }
        if (msg.reply_markup instanceof TLRPC.TL_replyInlineMarkup) {
            TLRPC.TL_replyInlineMarkup markup = (TLRPC.TL_replyInlineMarkup) msg.reply_markup;
            if (markup.rows != null) {
                for (TL_keyboard.KeyboardInlineButtonRow row : markup.rows) {
                    if (row == null || row.buttons == null) continue;
                    for (TL_keyboard.KeyboardInlineButton btn : row.buttons) {
                        if (btn != null && btn.type instanceof TL_keyboard.TL_inlineButtonTypeUrl) {
                            parseProxiesInto(((TL_keyboard.TL_inlineButtonTypeUrl) btn.type).url, out);
                        }
                    }
                }
            }
        }
    }

    private static List<ProxySettings> fetchHttpCandidatesParallel() {
        final Map<String, ProxySettings> unique = Collections.synchronizedMap(new LinkedHashMap<>());
        final List<String> urls = new ArrayList<>();

        // Layer 1: VIP proxies published directly from Saragram private admin panel
        for (String vipLink : SaragramPanelClient.getVipProxyLinks()) {
            parseProxiesInto(vipLink, unique);
        }
        for (String feedUrl : SaragramPanelClient.getExtraProxyFeedUrls()) {
            urls.add(feedUrl);
        }

        String customUrl = SaragramConfig.getCustomProxySourceUrl();
        if (!TextUtils.isEmpty(customUrl) && (customUrl.startsWith("https://") || customUrl.startsWith("http://"))) {
            urls.add(customUrl);
        }

        Collections.addAll(urls, DIRECT_UNFILTERED_FEEDS);

        // Build diverse mirror URLs (spread across Iran-accessible reverse proxies & standard CDNs so at least several win fast).
        for (int i = 0; i < GITHUB_PROXY_FEEDS.length; i++) {
            String[] feed = GITHUB_PROXY_FEEDS[i];
            int m1 = i % 4; // Iran-friendly reverse proxy mirror
            int m2 = 4 + (i % 4); // Global CDN mirror
            urls.add(String.format(Locale.US, CDN_MIRRORS[m1], feed[0], feed[1], feed[2]));
            urls.add(String.format(Locale.US, CDN_MIRRORS[m2], feed[0], feed[1], feed[2]));
        }

        final ExecutorService pool = Executors.newFixedThreadPool(8);
        final CountDownLatch done = new CountDownLatch(urls.size());
        final AtomicBoolean stopEarly = new AtomicBoolean(false);

        for (String url : urls) {
            pool.execute(() -> {
                try {
                    if (stopEarly.get()) {
                        return;
                    }
                    String body = downloadText(url);
                    if (!TextUtils.isEmpty(body)) {
                        Map<String, ProxySettings> local = new LinkedHashMap<>();
                        parseProxiesInto(body, local);
                        if (!local.isEmpty()) {
                            synchronized (unique) {
                                unique.putAll(local);
                                if (unique.size() >= 140) {
                                    stopEarly.set(true);
                                }
                            }
                        }
                    }
                } catch (Throwable ignore) {
                } finally {
                    done.countDown();
                }
            });
        }

        long startMs = SystemClock.elapsedRealtime();
        try {
            while (SystemClock.elapsedRealtime() - startMs < FETCH_DEADLINE_MS) {
                if (stopEarly.get() || done.await(250, TimeUnit.MILLISECONDS)) {
                    break;
                }
            }
        } catch (InterruptedException ignore) {
        } finally {
            stopEarly.set(true);
            pool.shutdownNow();
        }

        synchronized (unique) {
            return new ArrayList<>(unique.values());
        }
    }

    private static String downloadText(String rawUrl) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(rawUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(true);
            conn.setConnectTimeout(3200);
            conn.setReadTimeout(4200);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 Saragram/" + BuildConfig.SARAGRAM_VERSION);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int total = 0;
            try (InputStream in = conn.getInputStream()) {
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                    total += n;
                    if (total > 512 * 1024) {
                        break;
                    }
                }
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static void persistCachedProxies(List<ProxySettings> fresh) {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null || fresh == null || fresh.isEmpty()) {
            return;
        }
        try {
            Map<String, ProxySettings> merged = new LinkedHashMap<>();
            for (ProxySettings s : fresh) {
                if (s != null && s.isValid()) {
                    merged.putIfAbsent(proxyKey(s), s);
                }
            }
            for (ProxySettings old : loadCachedProxies()) {
                if (merged.size() >= MAX_CACHED_PROXIES) break;
                merged.putIfAbsent(proxyKey(old), old);
            }
            JSONArray arr = new JSONArray();
            int count = 0;
            for (ProxySettings s : merged.values()) {
                if (count++ >= MAX_CACHED_PROXIES) break;
                JSONObject o = new JSONObject();
                o.put("h", s.getAddress());
                o.put("p", s.getPort());
                o.put("s", s.getSecret());
                arr.put(o);
            }
            ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CACHED_PROXIES, arr.toString())
                    .apply();
        } catch (Throwable ignore) {
        }
    }

    private static List<ProxySettings> loadCachedProxies() {
        List<ProxySettings> out = new ArrayList<>();
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return out;
        }
        try {
            String json = ctx.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE).getString(KEY_CACHED_PROXIES, "[]");
            JSONArray arr = new JSONArray(json);
            Map<String, ProxySettings> map = new LinkedHashMap<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                addIfValidMtproto(o.optString("h", ""), String.valueOf(o.optInt("p", 0)), o.optString("s", ""), map);
            }
            out.addAll(map.values());
        } catch (Throwable ignore) {
        }
        return out;
    }

    private static String proxyKey(ProxySettings s) {
        return s.getAddress().toLowerCase(Locale.US) + ":" + s.getPort() + ":" + s.getSecret();
    }

    public static void parseProxiesInto(String rawText, Map<String, ProxySettings> out) {
        if (TextUtils.isEmpty(rawText)) {
            return;
        }
        Matcher m = PROXY_LINK_PATTERN.matcher(rawText);
        while (m.find()) {
            try {
                String link = m.group().trim();
                ProxySettings parsed = ProxySettings.fromUri(Uri.parse(link));
                if (parsed != null && parsed.getType() == ProxySettings.Type.MTPROTO) {
                    addIfValidMtproto(parsed.getAddress(), String.valueOf(parsed.getPort()), parsed.getSecret(), out);
                    continue;
                }
                int q = link.indexOf('?');
                if (q >= 0) {
                    Uri uri = Uri.parse("https://t.me/proxy" + link.substring(q));
                    String server = uri.getQueryParameter("server");
                    if (TextUtils.isEmpty(server)) {
                        server = uri.getQueryParameter("host");
                    }
                    String portStr = uri.getQueryParameter("port");
                    String secret = uri.getQueryParameter("secret");
                    addIfValidMtproto(server, portStr, secret, out);
                }
            } catch (Exception ignore) {
            }
        }

        String trimmed = rawText.trim();
        if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
            try {
                JSONArray array = null;
                if (trimmed.startsWith("[")) {
                    array = new JSONArray(trimmed);
                } else {
                    JSONObject obj = new JSONObject(trimmed);
                    if (obj.has("proxies")) {
                        array = obj.optJSONArray("proxies");
                    } else if (obj.has("endpoints")) {
                        array = obj.optJSONArray("endpoints");
                    } else if (obj.has("data")) {
                        array = obj.optJSONArray("data");
                    }
                }
                if (array != null) {
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject item = array.optJSONObject(i);
                        if (item == null) {
                            continue;
                        }
                        String server = item.optString("server", item.optString("host", item.optString("ip", "")));
                        String portStr = item.optString("port", "");
                        String secret = item.optString("secret", "");
                        addIfValidMtproto(server, portStr, secret, out);
                    }
                }
            } catch (Exception ignore) {
            }
        }
    }

    private static boolean isJunkSecret(String secret) {
        if (TextUtils.isEmpty(secret) || secret.length() < 16) {
            return true;
        }
        char first = secret.charAt(0);
        for (int i = 1; i < secret.length(); i++) {
            if (secret.charAt(i) != first) {
                return false;
            }
        }
        return true;
    }

    private static boolean isFakeTlsSecret(String secret) {
        if (TextUtils.isEmpty(secret)) {
            return false;
        }
        String lower = secret.toLowerCase(Locale.US);
        return (lower.startsWith("ee") && secret.length() >= 34)
                || (secret.startsWith("7") && secret.length() >= 22);
    }

    private static boolean isPaddedSecret(String secret) {
        if (TextUtils.isEmpty(secret)) {
            return false;
        }
        return secret.toLowerCase(Locale.US).startsWith("dd") && secret.length() >= 34;
    }

    private static void addIfValidMtproto(String server, String portStr, String secret, Map<String, ProxySettings> out) {
        if (TextUtils.isEmpty(server) || TextUtils.isEmpty(portStr) || TextUtils.isEmpty(secret)) {
            return;
        }
        server = server.trim();
        secret = secret.trim();
        if (isJunkSecret(secret) || secret.length() > 512) {
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portStr.trim());
        } catch (Exception e) {
            return;
        }
        if (port <= 0 || port > 65535) {
            return;
        }
        if (server.contains(" ") || server.contains("/") || server.contains(":")) {
            return;
        }
        ProxySettings settings = ProxySettings.builder()
                .setType(ProxySettings.Type.MTPROTO)
                .setAddress(server)
                .setPort(port)
                .setSecret(secret)
                .build();
        if (!settings.isValid()) {
            return;
        }
        String key = proxyKey(settings);
        if (!out.containsKey(key)) {
            out.put(key, settings);
        }
    }

    private static List<ProxySettings> selectCandidatesForPing(List<ProxySettings> all, Set<String> channelKeys, int limit) {
        List<ProxySettings> fromChannels = new ArrayList<>();
        List<ProxySettings> fakeTls = new ArrayList<>();
        List<ProxySettings> padded = new ArrayList<>();
        List<ProxySettings> plain = new ArrayList<>();
        for (ProxySettings s : all) {
            if (channelKeys != null && channelKeys.contains(proxyKey(s))) {
                fromChannels.add(s);
                continue;
            }
            String secret = s.getSecret();
            if (isFakeTlsSecret(secret)) {
                fakeTls.add(s);
            } else if (isPaddedSecret(secret)) {
                padded.add(s);
            } else {
                plain.add(s);
            }
        }
        if (fakeTls.size() > 18) {
            Collections.shuffle(fakeTls.subList(18, fakeTls.size()));
        }
        if (padded.size() > 10) {
            Collections.shuffle(padded.subList(10, padded.size()));
        }
        List<ProxySettings> selected = new ArrayList<>(Math.min(limit, all.size()));
        for (ProxySettings s : fromChannels) {
            if (selected.size() >= limit) break;
            selected.add(s);
        }
        for (ProxySettings s : fakeTls) {
            if (selected.size() >= limit) break;
            selected.add(s);
        }
        for (ProxySettings s : padded) {
            if (selected.size() >= limit) break;
            selected.add(s);
        }
        if (selected.size() < 16) {
            for (ProxySettings s : plain) {
                if (selected.size() >= limit) break;
                selected.add(s);
            }
        }
        return selected;
    }

    private static final class PingResult {
        final ProxySettings settings;
        final long pingMs;
        final boolean fakeTls;
        final boolean fromChannel;

        PingResult(ProxySettings settings, long pingMs, boolean fakeTls, boolean fromChannel) {
            this.settings = settings;
            this.pingMs = pingMs;
            this.fakeTls = fakeTls;
            this.fromChannel = fromChannel;
        }

        long effectiveScore() {
            long score = pingMs;
            if (fakeTls) score -= 120L;
            if (fromChannel) score -= 80L;
            return score;
        }
    }

    private static long tcpConnectPingMs(String host, int port, int timeoutMs) {
        if (TextUtils.isEmpty(host) || port <= 0) {
            return -1L;
        }
        long start = SystemClock.elapsedRealtime();
        try (java.net.Socket sock = new java.net.Socket()) {
            sock.connect(new java.net.InetSocketAddress(host, port), timeoutMs);
            return Math.max(1L, SystemClock.elapsedRealtime() - start);
        } catch (Throwable ignore) {
            return -1L;
        }
    }

    private static void pingAndVerifyBest(int account, List<ProxySettings> candidates, Set<String> channelKeys, boolean manual, StatusListener listener) {
        // Phase 1: Pure TCP socket reachability check (zero MTProto auth_key traffic sent to Telegram!)
        Utilities.globalQueue.postRunnable(() -> {
            final List<PingResult> tcpAlive = Collections.synchronizedList(new ArrayList<>());
            ExecutorService pool = Executors.newFixedThreadPool(Math.min(12, Math.max(1, candidates.size())));
            CountDownLatch latch = new CountDownLatch(candidates.size());
            for (ProxySettings candidate : candidates) {
                final boolean isCh = channelKeys != null && channelKeys.contains(proxyKey(candidate));
                pool.execute(() -> {
                    try {
                        long ms = tcpConnectPingMs(candidate.getAddress(), candidate.getPort(), 2600);
                        if (ms > 0 && ms <= MAX_ACCEPTABLE_PING_MS) {
                            tcpAlive.add(new PingResult(candidate, ms, isFakeTlsSecret(candidate.getSecret()), isCh));
                        }
                    } finally {
                        latch.countDown();
                    }
                });
            }
            try {
                latch.await(PING_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ignore) {
            }
            pool.shutdownNow();

            List<PingResult> sorted;
            synchronized (tcpAlive) {
                sorted = new ArrayList<>(tcpAlive);
            }
            List<PingResult> fastOnly = new ArrayList<>();
            for (PingResult r : sorted) {
                if (r.pingMs <= FAST_PING_PREFERRED_MS) {
                    fastOnly.add(r);
                }
            }
            if (!fastOnly.isEmpty()) {
                sorted = fastOnly;
            }
            sorted.sort(Comparator.comparingLong(PingResult::effectiveScore).thenComparingLong(r -> r.pingMs));

            if (sorted.isEmpty()) {
                AndroidUtilities.runOnUIThread(() -> {
                    scanInProgress.set(false);
                    lastStatusText = SaragramStrings.get("proxy_status_none_reachable");
                    notifyListener(listener, lastStatusText, true, false);
                });
                return;
            }

            // Phase 2: Verify at most MAX_MTPROTO_VERIFY top candidates strictly ONE AT A TIME via checkProxy,
            // stopping on the very first verified working proxy to prevent AUTH_KEY_DROP_DUPLICATE.
            final List<PingResult> topCandidates = new ArrayList<>(sorted.subList(0, Math.min(MAX_MTPROTO_VERIFY, sorted.size())));
            final List<PingResult> backupTcp = new ArrayList<>(sorted.subList(0, Math.min(MAX_SAVED_HEALTHY, sorted.size())));
            AndroidUtilities.runOnUIThread(() -> verifyMtprotoSequentially(account, topCandidates, backupTcp, 0, manual, listener));
        });
    }

    private static void verifyMtprotoSequentially(int account, List<PingResult> topCandidates, List<PingResult> backupTcp, int idx, boolean manual, StatusListener listener) {
        if (!scanInProgress.get()) {
            return;
        }
        if (idx >= topCandidates.size()) {
            // Fall back to top TCP-verified candidate if checkProxy timed out on all 3
            startVerifiedFailover(account, backupTcp, manual, listener);
            return;
        }
        final PingResult candidate = topCandidates.get(idx);
        final AtomicBoolean stepDone = new AtomicBoolean(false);
        final Runnable stepTimeout = () -> {
            if (stepDone.compareAndSet(false, true)) {
                verifyMtprotoSequentially(account, topCandidates, backupTcp, idx + 1, manual, listener);
            }
        };
        AndroidUtilities.runOnUIThread(stepTimeout, 5000L);
        try {
            ConnectionsManager.getInstance(account).checkProxy(candidate.settings, time -> AndroidUtilities.runOnUIThread(() -> {
                if (!stepDone.compareAndSet(false, true)) {
                    return;
                }
                AndroidUtilities.cancelRunOnUIThread(stepTimeout);
                if (time > 0 && time <= MAX_ACCEPTABLE_PING_MS) {
                    List<PingResult> winnerFirst = new ArrayList<>();
                    winnerFirst.add(new PingResult(candidate.settings, time, candidate.fakeTls, candidate.fromChannel));
                    for (PingResult b : backupTcp) {
                        if (!proxyKey(b.settings).equals(proxyKey(candidate.settings))) {
                            winnerFirst.add(b);
                        }
                    }
                    startVerifiedFailover(account, winnerFirst, manual, listener);
                } else {
                    verifyMtprotoSequentially(account, topCandidates, backupTcp, idx + 1, manual, listener);
                }
            }));
        } catch (Throwable e) {
            FileLog.e(e);
            if (stepDone.compareAndSet(false, true)) {
                AndroidUtilities.cancelRunOnUIThread(stepTimeout);
                verifyMtprotoSequentially(account, topCandidates, backupTcp, idx + 1, manual, listener);
            }
        }
    }

    private static void startVerifiedFailover(int account, List<PingResult> sortedHealthy, boolean manual, StatusListener listener) {
        try {
            SharedConfig.loadProxyList();
            pruneUnavailableProxies(false);
            long elapsedNow = SystemClock.elapsedRealtime();
            List<SharedConfig.ProxyInfo> savedOrdered = new ArrayList<>();

            int count = Math.min(MAX_SAVED_HEALTHY, sortedHealthy.size());
            SharedConfig.ProxyInfo[] addedArr = new SharedConfig.ProxyInfo[count];
            for (int i = count - 1; i >= 0; i--) {
                PingResult r = sortedHealthy.get(i);
                SharedConfig.ProxyInfo info = new SharedConfig.ProxyInfo(r.settings);
                info.ping = r.pingMs;
                info.available = true;
                info.availableCheckTime = elapsedNow;
                SharedConfig.ProxyInfo added = SharedConfig.addProxy(info);
                added.ping = r.pingMs;
                added.available = true;
                added.availableCheckTime = elapsedNow;
                addedArr[i] = added;
            }
            for (int i = 0; i < count && savedOrdered.size() < MAX_FAILOVER_ATTEMPTS; i++) {
                if (addedArr[i] != null) {
                    savedOrdered.add(addedArr[i]);
                }
            }

            if (savedOrdered.isEmpty()) {
                scanInProgress.set(false);
                lastStatusText = SaragramStrings.get("proxy_status_none_reachable");
                notifyListener(listener, lastStatusText, true, false);
                return;
            }

            // Never force-enable Telegram's aggressive background proxy rotation (causes multi-IP AUTH_KEY_DROP)
            SharedConfig.saveProxyList();
            SharedConfig.saveConfig();

            failoverQueue.clear();
            failoverQueue.addAll(savedOrdered);
            failoverIndex = 0;
            failoverAccount = account;
            failoverManual = manual;
            failoverListener = listener;

            attemptCurrentFailoverCandidate();
        } catch (Exception e) {
            FileLog.e("SaragramProxyManager failover init failed", e);
            scanInProgress.set(false);
            lastStatusText = SaragramStrings.get("proxy_status_none_reachable");
            notifyListener(listener, lastStatusText, true, false);
        }
    }

    private static void attemptCurrentFailoverCandidate() {
        AndroidUtilities.cancelRunOnUIThread(failoverStepTimeout);
        if (failoverIndex < 0 || failoverIndex >= failoverQueue.size()) {
            StatusListener cb = failoverListener;
            boolean manual = failoverManual;
            cancelFailover();
            scanInProgress.set(false);
            lastStatusText = SaragramStrings.get("proxy_status_connect_failed");
            notifyListener(cb, lastStatusText, true, false);
            if (manual) {
                SaragramAccessibility.announce(lastStatusText);
            }
            return;
        }

        SharedConfig.ProxyInfo candidate = failoverQueue.get(failoverIndex);
        applyProxyNow(failoverAccount, candidate);

        int attemptNum = failoverIndex + 1;
        int total = failoverQueue.size();
        lastStatusText = SaragramStrings.format("proxy_status_verifying_fmt", attemptNum, total, (int) candidate.ping);
        notifyListener(failoverListener, lastStatusText, false, false);

        AndroidUtilities.runOnUIThread(failoverStepTimeout, VERIFY_CONNECT_TIMEOUT_MS);
    }

    private static void applyProxyNow(int account, SharedConfig.ProxyInfo info) {
        SharedConfig.currentProxy = info;
        SharedPreferences.Editor editor = MessagesController.getGlobalMainSettings().edit();
        info.settings.toSharedPreferences(editor);
        editor.putBoolean("proxy_enabled", true);
        editor.apply();

        ConnectionsManager.setProxySettings(true, info.settings);
        ConnectionsManager.getInstance(account).checkConnection();
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
    }

    private static void finishFailoverSuccess() {
        AndroidUtilities.cancelRunOnUIThread(failoverStepTimeout);
        long ping = -1L;
        if (failoverIndex >= 0 && failoverIndex < failoverQueue.size()) {
            SharedConfig.ProxyInfo winner = failoverQueue.get(failoverIndex);
            winner.available = true;
            winner.availableCheckTime = SystemClock.elapsedRealtime();
            ping = winner.ping;
            SharedConfig.saveProxyList();
        }
        pruneUnavailableProxies(true);
        StatusListener cb = failoverListener;
        boolean manual = failoverManual;
        cancelFailover();
        scanInProgress.set(false);

        lastConnectedPingMs = ping;
        lastStatusText = ping > 0
                ? SaragramStrings.format("proxy_status_connected_ping_fmt", (int) ping)
                : SaragramStrings.get("proxy_status_connected");
        notifyListener(cb, lastStatusText, true, true);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
        if (manual) {
            SaragramAccessibility.announce(lastStatusText);
        }
    }

    private static void notifyListener(StatusListener listener, String msg, boolean finished, boolean connected) {
        if (listener == null) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> listener.onStatusChanged(msg, finished, connected));
    }
}
