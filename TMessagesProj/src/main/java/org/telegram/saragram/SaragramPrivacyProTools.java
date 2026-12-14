package org.telegram.saragram;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.SystemClock;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Base64;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Saragram 2.1.0 Privacy, Security & Anti-Spam Pro Suite (Features #31-#40, all strictly opt-in / default OFF).
 */
public final class SaragramPrivacyProTools {

    private static final String PREFS = "saragram_privacy_pro";
    private static volatile long lastUserInteractionMs = SystemClock.elapsedRealtime();

    private static final String[] IRAN_PHISHING_TOKENS = new String[]{
            "shaparak", "adliran", "sana", "eblagh", "yarane", "sahami", "melli", "mellat",
            "saderat", "tejarat", "sepah", "hamrah", "irancell", "rahvar", "police", "bank"
    };
    private static final String[] OFFICIAL_SAFE_DOMAINS = new String[]{
            "shaparak.ir", "adliran.ir", "bmi.ir", "bankmellat.ir", "bsi.ir", "tejaratbank.ir",
            "banksepah.ir", "mci.ir", "irancell.ir", "telegram.org", "t.me", "oxintec.ir", "github.com"
    };

    private SaragramPrivacyProTools() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // --- Feature #31: App Launcher Disguise / Camouflage (Default / Calculator / Notes) ---

    public static void showCamouflageDialog(Activity activity, BaseFragment fragment) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        int cur = SaragramConfig.getAppDisguiseMode();
        CharSequence[] opts = fa
                ? new String[]{"آیکون اصلی ساراگرام (پیش‌فرض)", "مخفی‌سازی با ظاهر ماشین‌حساب (Calculator)", "مخفی‌سازی با ظاهر یادداشت (Notes)"}
                : new String[]{"Default Saragram Icon", "Disguise as Calculator", "Disguise as Notes"};
        for (int i = 0; i < opts.length; i++) {
            if (i == cur) opts[i] = "✓ " + opts[i];
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تغییر آیکون لانچر (مخفی‌سازی)" : "Launcher App Camouflage");
        b.setItems(opts, (d, which) -> {
            SaragramConfig.setAppDisguiseMode(which);
            applyLauncherCamouflage(activity, which);
            SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa
                    ? "آیکون لانچر تغییر کرد (ممکن است چند ثانیه طول بکشد)."
                    : "Launcher icon updated (may take a few seconds).");
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    public static void applyLauncherCamouflage(Context context, int mode) {
        if (context == null) return;
        try {
            PackageManager pm = context.getPackageManager();
            String pkg = context.getPackageName();
            String[] aliases = new String[]{
                    "org.telegram.messenger.DefaultIcon",
                    "org.telegram.saragram.CalcAlias",
                    "org.telegram.saragram.NotesAlias"
            };
            int target = Math.max(0, Math.min(2, mode));
            for (int i = 0; i < aliases.length; i++) {
                ComponentName cn = new ComponentName(pkg, aliases[i]);
                int state = (i == target)
                        ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                try {
                    pm.setComponentEnabledSetting(cn, state, PackageManager.DONT_KILL_APP);
                } catch (Throwable ignore) {
                }
            }
        } catch (Throwable ignore) {
        }
    }

    // --- Feature #32: Intruder Failed-PIN Audit Log ---

    public static void recordFailedPinAttempt(String contextTag) {
        if (!SaragramConfig.isIntruderLogEnabled()) return;
        SharedPreferences p = getPrefs();
        if (p == null) return;
        int fails = p.getInt("consecutive_fails", 0) + 1;
        int threshold = SaragramConfig.getIntruderAttemptThreshold();
        p.edit().putInt("consecutive_fails", fails).apply();
        if (fails >= threshold) {
            final long eventTs = System.currentTimeMillis();
            final String tag = contextTag == null ? "lock" : contextTag;
            appendIntruderLogEntry(p, eventTs, fails, tag, "");
            p.edit().putInt("consecutive_fails", 0).apply();
            if (SaragramConfig.isIntruderSelfieEnabled()) {
                SaragramIntruderCamera.captureSilentSelfieIfEnabled(ApplicationLoader.applicationContext, savedFileName -> {
                    SharedPreferences sp = getPrefs();
                    if (sp != null && !TextUtils.isEmpty(savedFileName)) {
                        attachSelfieToLatestLog(sp, eventTs, savedFileName);
                    }
                });
            }
        }
    }

    private static void appendIntruderLogEntry(SharedPreferences p, long ts, int fails, String where, String photoName) {
        try {
            JSONArray arr = new JSONArray(p.getString("intruder_log", "[]"));
            JSONObject o = new JSONObject();
            o.put("ts", ts);
            o.put("fails", fails);
            o.put("where", where);
            if (!TextUtils.isEmpty(photoName)) o.put("photo", photoName);
            JSONArray next = new JSONArray();
            next.put(o);
            for (int i = 0; i < arr.length() && i < 29; i++) next.put(arr.get(i));
            p.edit().putString("intruder_log", next.toString()).apply();
        } catch (Throwable ignore) {
        }
    }

    private static void attachSelfieToLatestLog(SharedPreferences p, long ts, String photoName) {
        try {
            JSONArray arr = new JSONArray(p.getString("intruder_log", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null && o.optLong("ts", 0) == ts) {
                    o.put("photo", photoName);
                    p.edit().putString("intruder_log", arr.toString()).apply();
                    return;
                }
            }
        } catch (Throwable ignore) {
        }
    }

    public static void resetFailedPinCounter() {
        SharedPreferences p = getPrefs();
        if (p != null) p.edit().putInt("consecutive_fails", 0).apply();
    }

    public static void showIntruderLogDialog(Activity activity, BaseFragment fragment) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        SharedPreferences p = getPrefs();
        StringBuilder sb = new StringBuilder();
        try {
            JSONArray arr = p != null ? new JSONArray(p.getString("intruder_log", "[]")) : new JSONArray();
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                long ts = o.optLong("ts", 0);
                String t = SaragramConfig.isJalaliEnabled()
                        ? (JalaliCalendar.formatFullDate(ts) + " " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date(ts)))
                        : fmt.format(new Date(ts));
                String photo = o.optString("photo", "");
                sb.append("• ").append(t).append(" — ")
                        .append(fa ? (o.optInt("fails", 3) + " بار رمز اشتباه") : (o.optInt("fails", 3) + " failed PIN attempts"));
                if (!TextUtils.isEmpty(photo)) {
                    sb.append(fa ? (" [سلفی ذخیره شد در گالری: " + photo + "]") : (" [Selfie saved: " + photo + "]"));
                }
                sb.append("\n");
            }
        } catch (Throwable ignore) {
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "گزارش تلاش‌های ناموفق رمز (تله متجاوز)" : "Intruder Attempt Log");
        b.setMessage(sb.length() > 0 ? sb.toString().trim()
                : (fa ? "هیچ تلاش مشکوکی ثبت نشده است." : "No failed intrusion attempts logged."));
        b.setPositiveButton(SaragramStrings.get("ok"), null);
        if (sb.length() > 0) {
            b.setNeutralButton(SaragramStrings.get("clear"), (d, w) -> {
                if (p != null) p.edit().remove("intruder_log").apply();
            });
        }
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #33: Per-Chat Ghost Mode Scope Dialog ---

    public static void showPerChatGhostScopeDialog(Activity activity, BaseFragment fragment) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        int curScope = SaragramGhostManager.getPerChatScopeMode();
        CharSequence[] modes = fa
                ? new String[]{"همه چت‌ها (سراسری)", "فقط چت‌های موجود در لیست حالت روح", "همه چت‌ها به جز چت‌های استثنا شده"}
                : new String[]{"All chats (global)", "Only selected chats (whitelist)", "All except selected chats (blacklist)"};
        CharSequence[] displayModes = new CharSequence[modes.length];
        for (int i = 0; i < modes.length; i++) {
            displayModes[i] = (i == curScope ? "✓ " : "") + modes[i];
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "محدوده اعمال حالت روح" : "Per-Chat Ghost Scope");
        b.setItems(displayModes, (d, which) -> {
            SaragramGhostManager.setPerChatScopeMode(which);
            SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, modes[which]);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #34: Iranian Phishing & Scam URL Shield ---

    public static String inspectSuspiciousPhishingUrl(String url) {
        if (!SaragramConfig.isPhishingShieldEnabled() || TextUtils.isEmpty(url)) return null;
        boolean fa = SaragramStrings.isPersian();
        try {
            String low = url.trim().toLowerCase(Locale.US);
            Uri uri = Uri.parse(low);
            String host = uri.getHost();
            if (TextUtils.isEmpty(host)) return null;
            for (String safe : OFFICIAL_SAFE_DOMAINS) {
                if (host.equals(safe) || host.endsWith("." + safe)) {
                    return null;
                }
            }
            if (low.endsWith(".apk") || low.contains(".apk?")) {
                return fa ? "هشدار امنیتی: این لینک مستقیم فایل نصبی APK دانلود می‌کند و ممکن است بدافزار/فیشینگ باشد."
                        : "Security Warning: Direct APK download link may be malware/phishing.";
            }
            if (host.startsWith("xn--")) {
                return fa ? "هشدار امنیتی: دامنه جعلی هم‌شکل (Punycode) شناسایی شد."
                        : "Security Warning: Punycode lookalike domain detected.";
            }
            for (String tok : IRAN_PHISHING_TOKENS) {
                if (host.contains(tok)) {
                    return fa ? ("هشدار فیشینگ احتمالی: دامنه «" + host + "» شبیه درگاه بانکی یا سامانه رسمی است اما دامنه اصلی نیست!")
                            : ("Possible Phishing: Host '" + host + "' mimics an official banking/gov portal.");
                }
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    // --- Feature #35: Deep PDF/Media Metadata Cleaner ---

    public static void scrubFileMetadataIfEnabled(String path) {
        if (!SaragramConfig.isDeepMetadataCleanerEnabled() || TextUtils.isEmpty(path)) return;
        SaragramExifCleaner.stripIfEnabled(path);
        String low = path.toLowerCase(Locale.US);
        if (low.endsWith(".pdf")) {
            try {
                File f = new File(path);
                if (!f.exists() || f.length() > 15L * 1024L * 1024L) return;
                byte[] bytes = new byte[(int) f.length()];
                try (java.io.FileInputStream fis = new java.io.FileInputStream(f)) {
                    int off = 0, n;
                    while (off < bytes.length && (n = fis.read(bytes, off, bytes.length - off)) > 0) off += n;
                }
                String raw = new String(bytes, StandardCharsets.ISO_8859_1);
                String cleaned = raw.replaceAll("/(Author|Creator|Producer)\\s*\\([^)]{1,120}\\)", "/$1 ()");
                if (!cleaned.equals(raw)) {
                    try (FileOutputStream fos = new FileOutputStream(f)) {
                        fos.write(cleaned.getBytes(StandardCharsets.ISO_8859_1));
                        fos.flush();
                    }
                }
            } catch (Throwable ignore) {
            }
        }
    }

    // --- Feature #36: Auto-Lock Inactivity Timeout ---

    public static void markUserInteraction() {
        lastUserInteractionMs = SystemClock.elapsedRealtime();
    }

    public static void checkAutoLockOnResume(Activity activity) {
        int mins = SaragramConfig.getAutoLockTimeoutMinutes();
        if (mins <= 0 || !SaragramUi.isActivityUsable(activity)) return;
        long elapsed = SystemClock.elapsedRealtime() - lastUserInteractionMs;
        if (elapsed >= mins * 60_000L) {
            lastUserInteractionMs = SystemClock.elapsedRealtime();
            SaragramSecurityExtras.triggerPanicLock(activity);
        }
    }

    // --- Feature #37: 2-Step Destructive Action Guard ---

    public static void confirmDestructiveAction(Activity activity, BaseFragment fragment, String actionTitle, Runnable onConfirmed) {
        if (onConfirmed == null) return;
        if (!SaragramConfig.isDestructiveActionGuardEnabled() || !SaragramUi.isActivityUsable(activity)) {
            onConfirmed.run();
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تایید نهایی عملیات حساس" : "2-Step Destructive Guard");
        b.setMessage(fa
                ? ("آیا کاملاً مطمئن هستید که می‌خواهید «" + actionTitle + "» را انجام دهید؟ این کار قابل بازگشت نیست.")
                : ("Are you sure you want to proceed with '" + actionTitle + "'? This cannot be undone."));
        b.setPositiveButton(fa ? "بله، مطمئنم" : "Yes, Proceed", (d, w) -> onConfirmed.run());
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #38: Smart Anti-Spam Keyword Filter for Unknown DMs ---

    public static boolean isSpamUnknownMessage(String text) {
        if (!SaragramConfig.isAntiSpamFilterEnabled() || TextUtils.isEmpty(text)) return false;
        String low = text.toLowerCase(Locale.ROOT);
        String custom = SaragramConfig.getAntiSpamKeywords();
        String merged = TextUtils.isEmpty(custom)
                ? "وام فوری,شرط بندی,کازینو,صیغه,درآمد میلیونی,کانال سیگنال رایگان"
                : custom;
        for (String kw : merged.split("[,،\n]+")) {
            String k = kw.trim().toLowerCase(Locale.ROOT);
            if (k.length() >= 3 && low.contains(k)) {
                return true;
            }
        }
        return false;
    }

    // --- Feature #39: Active Session Watchdog ---

    public static void checkActiveSessions(Activity activity, BaseFragment fragment, int account, boolean showAlways) {
        if (!SaragramConfig.isSessionWatchdogEnabled() && !showAlways) return;
        TL_account.getAuthorizations req = new TL_account.getAuthorizations();
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {
            if (error != null || !(response instanceof TL_account.authorizations)) return;
            TL_account.authorizations auths = (TL_account.authorizations) response;
            SharedPreferences p = getPrefs();
            Set<String> known = p != null ? p.getStringSet("known_sessions_" + account, null) : null;
            Set<String> current = new HashSet<>();
            List<String> newOnes = new ArrayList<>();
            StringBuilder allInfo = new StringBuilder();
            for (TLRPC.TL_authorization a : auths.authorizations) {
                if (a == null) continue;
                String h = String.valueOf(a.hash);
                current.add(h);
                String desc = a.device_model + " · " + a.app_name + " (" + a.country + ")";
                allInfo.append("• ").append(desc).append("\n");
                if (known != null && !known.isEmpty() && !known.contains(h) && !a.current) {
                    newOnes.add(desc);
                }
            }
            if (p != null) {
                p.edit().putStringSet("known_sessions_" + account, current).apply();
            }
            final boolean fa = SaragramStrings.isPersian();
            final String newJoined = TextUtils.join("\n", newOnes);
            final String allText = allInfo.toString().trim();
            final int totalSessions = current.size();
            final boolean hasNew = !newOnes.isEmpty();
            if (hasNew || showAlways) {
                AndroidUtilities.runOnUIThread(() -> {
                    if (!SaragramUi.isActivityUsable(activity)) return;
                    AlertDialog.Builder b = new AlertDialog.Builder(activity);
                    if (hasNew) {
                        b.setTitle(fa ? "هشدار ورود دستگاه جدید!" : "New Active Session Detected!");
                        b.setMessage((fa ? "نشست جدید روی اکانت شما شناسایی شد:\n" : "Unrecognized session detected:\n") + newJoined);
                    } else {
                        b.setTitle(fa ? ("نشست‌های فعال (" + totalSessions + ")") : ("Active Sessions (" + totalSessions + ")"));
                        b.setMessage(allText);
                    }
                    b.setPositiveButton(SaragramStrings.get("ok"), null);
                    SaragramUi.showDialogSafe(activity, fragment, b);
                });
            }
        });
    }

    // --- Feature #40: AES-256 Encrypted Full Saragram Backup / Restore ---

    public static void showEncryptedBackupDialog(Activity activity, BaseFragment fragment) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText passIn = SaragramUi.addLabeledInput(box, activity,
                fa ? "رمز عبور رمزنگاری (حداقل ۴ کاراکتر):" : "Encryption password (min 4 chars):",
                fa ? "رمز عبور امن..." : "Strong password...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, false);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "پشتیبان‌گیری رمزنگاری‌شده AES-256" : "AES-256 Encrypted Backup");
        b.setView(box);
        b.setPositiveButton(fa ? "ساخت و کپی بکاپ رمزنگاری‌شده" : "Encrypt & Copy Backup", (d, w) -> {
            String pass = passIn.getText() != null ? passIn.getText().toString() : "";
            if (pass.length() < 4) {
                SaragramUi.showErrorBulletinSafe(fragment, fa ? "رمز عبور حداقل ۴ کاراکتر باشد." : "Password must be at least 4 characters.");
                return;
            }
            try {
                JSONObject bundle = new JSONObject();
                bundle.put("v", "2.1.0");
                bundle.put("ts", System.currentTimeMillis());
                bundle.put("custom_lang", SaragramCustomLanguageManager.exportToJsonString());
                String cipherText = encryptAesGcm(bundle.toString(), pass);
                AndroidUtilities.addToClipboard("SGENC1:" + cipherText);
                SaragramUi.showCopyBulletinSafe(fragment, fa
                        ? "بکاپ رمزنگاری‌شده AES-256 ساخته و کپی شد."
                        : "AES-256 encrypted backup copied to clipboard.");
            } catch (Throwable ignore) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
            }
        });
        b.setNeutralButton(fa ? "بازیابی از کلیپ‌بورد" : "Restore from Clipboard", (d, w) -> {
            String pass = passIn.getText() != null ? passIn.getText().toString() : "";
            if (pass.length() < 4) return;
            try {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                CharSequence clip = (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0)
                        ? cm.getPrimaryClip().getItemAt(0).coerceToText(activity) : null;
                if (clip == null || !clip.toString().startsWith("SGENC1:")) {
                    SaragramUi.showErrorBulletinSafe(fragment, fa ? "بکاپ رمزنگاری‌شده SGENC1 در کلیپ‌بورد یافت نشد." : "No SGENC1 encrypted backup in clipboard.");
                    return;
                }
                String plain = decryptAesGcm(clip.toString().substring(7).trim(), pass);
                JSONObject bundle = new JSONObject(plain);
                String cl = bundle.optString("custom_lang", "");
                if (!TextUtils.isEmpty(cl)) {
                    SaragramCustomLanguageManager.importFromJsonString(cl);
                }
                SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa ? "بکاپ رمزنگاری‌شده با موفقیت بازیابی شد." : "Encrypted backup restored.");
            } catch (Throwable ignore) {
                SaragramUi.showErrorBulletinSafe(fragment, fa ? "رمز عبور اشتباه است یا بکاپ خراب است." : "Wrong password or corrupted backup.");
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    private static String encryptAesGcm(String plain, String password) throws Exception {
        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        SecureRandom sr = new SecureRandom();
        sr.nextBytes(salt);
        sr.nextBytes(iv);
        SecretKeySpec key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] enc = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] combined = new byte[salt.length + iv.length + enc.length];
        System.arraycopy(salt, 0, combined, 0, salt.length);
        System.arraycopy(iv, 0, combined, salt.length, iv.length);
        System.arraycopy(enc, 0, combined, salt.length + iv.length, enc.length);
        return Base64.encodeToString(combined, Base64.NO_WRAP);
    }

    private static String decryptAesGcm(String b64, String password) throws Exception {
        byte[] combined = Base64.decode(b64, Base64.NO_WRAP);
        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        byte[] enc = new byte[combined.length - 28];
        System.arraycopy(combined, 0, salt, 0, 16);
        System.arraycopy(combined, 16, iv, 0, 12);
        System.arraycopy(combined, 28, enc, 0, enc.length);
        SecretKeySpec key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        return new String(cipher.doFinal(enc), StandardCharsets.UTF_8);
    }

    private static SecretKeySpec deriveKey(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
        byte[] keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }
}
