package org.telegram.saragram;

import android.app.Activity;
import android.os.SystemClock;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Saragram 2.1.0 Network, Channel, Cross-Account & System Pro Suite (Features #41-#49, all strictly default OFF).
 */
public final class SaragramNetworkProTools {

    private static final String[][] TELEGRAM_DCS = new String[][]{
            {"DC1 (Miami, US)", "149.154.175.53"},
            {"DC2 (Amsterdam, NL)", "149.154.167.51"},
            {"DC3 (Miami, US)", "149.154.175.100"},
            {"DC4 (Amsterdam, NL)", "149.154.167.91"},
            {"DC5 (Singapore, SG)", "91.108.56.130"}
    };

    private SaragramNetworkProTools() {
    }

    // --- Feature #41: Live Multi-Proxy Benchmark & Auto-Failover ---

    public static void runLiveProxyBenchmark(Activity activity, BaseFragment fragment) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        final List<SharedConfig.ProxyInfo> snapshot = new ArrayList<>(SharedConfig.proxyList);
        if (snapshot.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "هیچ پروکسی‌ای ثبت نشده است." : "No proxies configured yet.");
            return;
        }
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa
                ? ("در حال بنچمارک همزمان " + snapshot.size() + " پروکسی...")
                : ("Benchmarking " + snapshot.size() + " proxies..."));
        Utilities.globalQueue.postRunnable(() -> {
            final List<long[]> results = new ArrayList<>();
            for (int i = 0; i < snapshot.size(); i++) {
                SharedConfig.ProxyInfo p = snapshot.get(i);
                long ping = (p != null && p.settings != null) ? tcpPingMs(p.settings.getAddress(), p.settings.getPort(), 2500) : -1L;
                if (p != null) {
                    p.ping = ping > 0 ? ping : 0;
                    p.available = ping > 0;
                }
                results.add(new long[]{i, ping > 0 ? ping : 999999L});
            }
            Collections.sort(results, (a, b) -> Long.compare(a[1], b[1]));
            SharedConfig.ProxyInfo fastest = null;
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < Math.min(12, results.size()); k++) {
                SharedConfig.ProxyInfo p = snapshot.get((int) results.get(k)[0]);
                if (p == null || p.settings == null) continue;
                long ms = results.get(k)[1];
                if (ms < 999999L && fastest == null) fastest = p;
                sb.append(k + 1).append(". ").append(p.settings.getAddress()).append(":").append(p.settings.getPort()).append(" — ")
                        .append(ms < 999999L ? (ms + " ms") : (fa ? "قطع" : "Offline")).append("\n");
            }
            final SharedConfig.ProxyInfo best = fastest;
            final String report = sb.toString().trim();
            AndroidUtilities.runOnUIThread(() -> {
                if (best != null && best.settings != null && SaragramConfig.isProxyAutoFailoverEnabled()) {
                    SharedConfig.currentProxy = best;
                    SharedConfig.saveProxyList();
                    ConnectionsManager.setProxySettings(true, best.settings);
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
                }
                AlertDialog.Builder b = new AlertDialog.Builder(activity);
                b.setTitle(fa ? "نتیجه بنچمارک زنده پروکسی‌ها" : "Live Proxy Benchmark");
                b.setMessage(report + (best != null && best.settings != null
                        ? (fa ? ("\n\nسریع‌ترین پروکسی: " + best.settings.getAddress() + " (" + best.ping + " ms)") : ("\n\nFastest: " + best.settings.getAddress() + " (" + best.ping + " ms)"))
                        : ""));
                b.setPositiveButton(SaragramStrings.get("ok"), null);
                SaragramUi.showDialogSafe(activity, fragment, b);
            });
        });
    }

    private static long tcpPingMs(String host, int port, int timeoutMs) {
        if (TextUtils.isEmpty(host) || port <= 0) return -1L;
        long start = SystemClock.elapsedRealtime();
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(host, port), timeoutMs);
            return Math.max(1L, SystemClock.elapsedRealtime() - start);
        } catch (Throwable ignore) {
            return -1L;
        }
    }

    // --- Feature #42: Per-Category Storage & Cache Usage Analyzer ---

    public static void showStorageAnalyzerDialog(Activity activity, BaseFragment fragment) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال تحلیل فضای مصرفی..." : "Analyzing storage usage...");
        Utilities.globalQueue.postRunnable(() -> {
            int[] dirs = new int[]{
                    FileLoader.MEDIA_DIR_IMAGE,
                    FileLoader.MEDIA_DIR_VIDEO,
                    FileLoader.MEDIA_DIR_AUDIO,
                    FileLoader.MEDIA_DIR_DOCUMENT,
                    FileLoader.MEDIA_DIR_CACHE
            };
            String[] names = fa
                    ? new String[]{"عکس‌ها", "ویدیوها", "ویس و صوت", "فایل‌ها و اسناد", "کش موقت"}
                    : new String[]{"Photos", "Videos", "Audio/Voice", "Documents", "Temp Cache"};
            long total = 0L;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < dirs.length; i++) {
                long sz = dirSize(FileLoader.getDirectory(dirs[i]));
                total += sz;
                sb.append("• ").append(names[i]).append(": ").append(AndroidUtilities.formatFileSize(sz)).append("\n");
            }
            sb.append("\n").append(fa ? "مجموع فضای کش رسانه: " : "Total cached media: ")
                    .append(AndroidUtilities.formatFileSize(total));
            final String msg = sb.toString();
            AndroidUtilities.runOnUIThread(() -> {
                if (!SaragramUi.isActivityUsable(activity)) return;
                AlertDialog.Builder b = new AlertDialog.Builder(activity);
                b.setTitle(fa ? "آمارگیر مصرف حافظه ساراگرام" : "Saragram Storage Analyzer");
                b.setMessage(msg);
                b.setPositiveButton(SaragramStrings.get("ok"), null);
                b.setNeutralButton(fa ? "پاکسازی کش موقت" : "Clear Temp Cache", (d, w) -> {
                    Utilities.globalQueue.postRunnable(() -> {
                        deleteDirContents(FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE));
                        SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa ? "کش موقت پاکسازی شد." : "Temporary cache cleared.");
                    });
                });
                SaragramUi.showDialogSafe(activity, fragment, b);
            });
        });
    }

    private static long dirSize(File f) {
        if (f == null || !f.exists()) return 0L;
        if (f.isFile()) return f.length();
        long sum = 0L;
        File[] list = f.listFiles();
        if (list != null) {
            for (File c : list) sum += dirSize(c);
        }
        return sum;
    }

    private static void deleteDirContents(File f) {
        if (f == null || !f.exists() || !f.isDirectory()) return;
        File[] list = f.listFiles();
        if (list == null) return;
        for (File c : list) {
            try {
                if (c.isDirectory()) deleteDirContents(c);
                c.delete();
            } catch (Throwable ignore) {
            }
        }
    }

    // --- Feature #43: Smart Channel Post Cloner (Swap Source @handle with Own Channel Signature) ---

    public static String clonePostWithOwnSignature(String rawText) {
        if (TextUtils.isEmpty(rawText)) return "";
        String cleaned = rawText
                .replaceAll("@[A-Za-z0-9_]{4,}", "")
                .replaceAll("https?://t\\.me/[A-Za-z0-9_/+\\-]+", "")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
        String ownSig = SaragramConfig.getChannelClonerSignature();
        if (!TextUtils.isEmpty(ownSig)) {
            cleaned = cleaned + "\n\n" + ownSig.trim();
        }
        return cleaned;
    }

    // --- Feature #44: Cross-Account Quick Forward to Own Accounts ---

    public static void showCrossAccountForwardDialog(Activity activity, BaseFragment fragment, int fromAccount, MessageObject msg) {
        if (!SaragramUi.isActivityUsable(activity) || msg == null) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence rawText = !TextUtils.isEmpty(msg.messageText) ? msg.messageText : msg.caption;
        if (TextUtils.isEmpty(rawText)) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "این پیام متن یا کپشن برای انتقال بین اکانت ندارد." : "Selected message has no text/caption to cross-account copy.");
            return;
        }
        List<Integer> accounts = new ArrayList<>();
        List<CharSequence> labels = new ArrayList<>();
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            if (a == fromAccount) continue;
            UserConfig uc = UserConfig.getInstance(a);
            if (uc.isClientActivated()) {
                TLRPC.User u = uc.getCurrentUser();
                accounts.add(a);
                labels.add(u != null ? UserObject.getUserName(u) : ("Account #" + (a + 1)));
            }
        }
        if (accounts.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "اکانت فعال دیگری در ساراگرام ندارید." : "No other active accounts in Saragram.");
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "ارسال به پیام‌های ذخیره‌شده اکانت دیگر" : "Send to Another Own Account");
        b.setItems(labels.toArray(new CharSequence[0]), (d, which) -> {
            if (which >= 0 && which < accounts.size()) {
                int targetAcc = accounts.get(which);
                long selfId = UserConfig.getInstance(targetAcc).getClientUserId();
                SendMessagesHelper.getInstance(targetAcc).sendMessage(
                        SendMessagesHelper.SendMessageParams.of(rawText.toString(), selfId)
                );
                SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa
                        ? ("به پیام‌های ذخیره‌شده «" + labels.get(which) + "» ارسال شد.")
                        : ("Sent to Saved Messages of " + labels.get(which)));
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #46: Channel Subfolder Auto-Save Helper ---

    public static String resolveChannelSubfolder(String chatTitle) {
        if (!SaragramConfig.isChannelSubfolderSaveEnabled() || TextUtils.isEmpty(chatTitle)) {
            return "Saragram";
        }
        String safe = chatTitle.replaceAll("[\\\\/:*?\"<>|\\r\\n]+", "_").trim();
        if (safe.length() > 40) safe = safe.substring(0, 40).trim();
        return TextUtils.isEmpty(safe) ? "Saragram" : ("Saragram/" + safe);
    }

    // --- Feature #47: Channel Hashtag Index Builder ---

    public static void showChannelHashtagIndexDialog(Activity activity, BaseFragment fragment, long chatId, List<MessageObject> messages) {
        if (!SaragramUi.isActivityUsable(activity) || messages == null || messages.isEmpty()) return;
        boolean fa = SaragramStrings.isPersian();
        Pattern tagRe = Pattern.compile("#[\\p{L}\\p{N}_]{2,40}");
        Map<String, List<Integer>> byTag = new LinkedHashMap<>();
        for (MessageObject m : messages) {
            if (m == null || m.getId() <= 0) continue;
            CharSequence txt = !TextUtils.isEmpty(m.messageText) ? m.messageText : m.caption;
            if (TextUtils.isEmpty(txt)) continue;
            Matcher matcher = tagRe.matcher(txt);
            while (matcher.find()) {
                String tag = matcher.group();
                List<Integer> ids = byTag.get(tag);
                if (ids == null) {
                    ids = new ArrayList<>();
                    byTag.put(tag, ids);
                }
                if (!ids.contains(m.getId())) ids.add(m.getId());
            }
        }
        if (byTag.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "هشتگی در پیام‌های بارگذاری‌شده یافت نشد." : "No hashtags found in loaded messages.");
            return;
        }
        StringBuilder index = new StringBuilder();
        index.append(fa ? "فهرست مطالب کانال:\n\n" : "Channel Hashtag Index:\n\n");
        for (Map.Entry<String, List<Integer>> e : byTag.entrySet()) {
            index.append(e.getKey()).append(" (").append(e.getValue().size()).append(")\n");
            for (int i = 0; i < Math.min(5, e.getValue().size()); i++) {
                index.append("  https://t.me/c/").append(Math.abs(chatId)).append("/").append(e.getValue().get(i)).append("\n");
            }
        }
        final String result = index.toString().trim();
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? ("فهرست هشتگ‌ها (" + byTag.size() + ")") : ("Hashtag Index (" + byTag.size() + ")"));
        b.setMessage(result);
        b.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> {
            AndroidUtilities.addToClipboard(result);
            SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("acc_copied_announcement"));
        });
        b.setNegativeButton(SaragramStrings.get("ok"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #48: Auto Day/Night + AMOLED Theme Scheduler ---

    public static void checkAutoDayNightAmoledSchedule() {
        if (!SaragramConfig.isAutoDayNightAmoledEnabled()) return;
        try {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            int startH = SaragramConfig.getAutoNightStartHour();
            int endH = SaragramConfig.getAutoNightEndHour();
            boolean isNight = startH > endH
                    ? (hour >= startH || hour < endH)
                    : (hour >= startH && hour < endH);
            boolean currentlyDark = Theme.isCurrentThemeDark();
            if (isNight && (!currentlyDark || !SaragramConfig.isAmoledPitchBlack())) {
                SaragramConfig.setAmoledPitchBlack(true);
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
            } else if (!isNight && SaragramConfig.isAmoledPitchBlack()) {
                SaragramConfig.setAmoledPitchBlack(false);
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
            }
        } catch (Throwable ignore) {
        }
    }

    // --- Feature #49: Live DC1-DC5 Telegram Datacenter Latency Monitor ---

    public static void showDatacenterMonitorDialog(Activity activity, BaseFragment fragment, int account) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال تست پینگ ۵ دیتاسنتر تلگرام..." : "Pinging Telegram DC1–DC5...");
        final int currentDc = ConnectionsManager.getInstance(account).getCurrentDatacenterId();
        Utilities.globalQueue.postRunnable(() -> {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < TELEGRAM_DCS.length; i++) {
                long ms = tcpPingMs(TELEGRAM_DCS[i][1], 443, 3000);
                boolean isMine = (i + 1) == currentDc;
                sb.append(TELEGRAM_DCS[i][0]);
                if (isMine) sb.append(fa ? " [دیتاسنتر شما]" : " [Your DC]");
                sb.append(": ").append(ms > 0 ? (ms + " ms") : (fa ? "بدون پاسخ / نیاز به پروکسی" : "Unreachable")).append("\n");
            }
            final String msg = sb.toString().trim();
            AndroidUtilities.runOnUIThread(() -> {
                if (!SaragramUi.isActivityUsable(activity)) return;
                AlertDialog.Builder b = new AlertDialog.Builder(activity);
                b.setTitle(fa ? "مانیتور زنده دیتاسنترهای تلگرام" : "Live DC1–DC5 Latency Monitor");
                b.setMessage(msg);
                b.setPositiveButton(SaragramStrings.get("ok"), null);
                SaragramUi.showDialogSafe(activity, fragment, b);
            });
        });
    }
}
