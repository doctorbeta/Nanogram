package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Base64;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationsController;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.SessionsActivity;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Saragram v2.1.1 Privacy & Security Ultra Tools (#21 - #30):
 * #21 Decoy / Fake PIN (hides secret/locked chats in stealth mode)
 * #22 Lock Settings & Active Sessions (Devices)
 * #23 Instant alert on new device login + quick terminate button
 * #24 Hide phone number & username in drawer / settings
 * #25 Per-chat outgoing message self-destruct timer
 * #26 2-step confirmation before voice/video calls, voice send, sticker send
 * #27 Iranian banking / Shaparak & suspicious link phishing shield
 * #28 Incognito Exit auto-clear cache & search history
 * #29 AES-256-GCM password-encrypted settings backup & restore
 * #30 Auto-mute & archive unknown private senders
 */
public final class SaragramPrivacyUltraTools {

    private static volatile boolean decoyStealthModeActive = false;

    private SaragramPrivacyUltraTools() {
    }

    // -------------------------------------------------------------------------
    // #21 Decoy / Fake PIN
    // -------------------------------------------------------------------------

    private static String hashPin(String pin) {
        if (TextUtils.isEmpty(pin)) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(("sg_decoy_v1:" + pin.trim()).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : dig) {
                sb.append(String.format(Locale.US, "%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Throwable ignore) {
            return "";
        }
    }

    public static boolean matchesDecoyPin(String entered) {
        if (!SaragramConfig.isDecoyPinEnabled() || TextUtils.isEmpty(entered)) {
            return false;
        }
        String saved = SaragramConfig.getDecoyPinHash();
        return !TextUtils.isEmpty(saved) && saved.equals(hashPin(entered));
    }

    public static void activateDecoyStealthMode(Activity activity) {
        decoyStealthModeActive = true;
        SaragramChatLockManager.lockAllSessions();
        if (activity != null) {
            boolean fa = SaragramStrings.isPersian();
            Toast.makeText(activity, fa ? "قفل ساراگرام باز شد." : "Saragram unlocked.", Toast.LENGTH_SHORT).show();
        }
    }

    public static void exitDecoyStealthMode() {
        decoyStealthModeActive = false;
    }

    public static boolean isDecoyStealthActive() {
        return decoyStealthModeActive;
    }

    public static void showDecoyPinSetupDialog(Activity activity) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText pinField = SaragramUi.createTextInput(
                activity,
                fa ? "رمز نمایشی ۴ تا ۸ رقمی..." : "Enter 4-8 digit decoy PIN...",
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD,
                false
        );
        box.addView(pinField);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تنظیم رمز نمایشی (Decoy PIN)" : "Setup Decoy PIN");
        b.setMessage(fa
                ? "اگر شخصی شما را مجبور به باز کردن قفل ساراگرام کرد، با وارد کردن این رمز نمایشی، برنامه در حالت مخفی باز می‌شود و چت‌های مخفی و قفل‌شده پنهان می‌مانند."
                : "Entering this decoy PIN unlocks Saragram in stealth mode while keeping hidden and locked chats concealed.");
        b.setView(box);
        b.setPositiveButton(fa ? "ذخیره رمز نمایشی" : "Save Decoy PIN", (d, w) -> {
            String pin = pinField.getText() != null ? pinField.getText().toString().trim() : "";
            if (pin.length() < 4) {
                Toast.makeText(activity, fa ? "رمز باید حداقل ۴ رقم باشد." : "PIN must be at least 4 digits.", Toast.LENGTH_SHORT).show();
                return;
            }
            SaragramConfig.setDecoyPinHash(hashPin(pin));
            SaragramConfig.setDecoyPinEnabled(true);
            Toast.makeText(activity, fa ? "رمز نمایشی فعال شد." : "Decoy PIN enabled.", Toast.LENGTH_SHORT).show();
        });
        if (SaragramConfig.isDecoyPinEnabled()) {
            b.setNeutralButton(fa ? "غیرفعال کردن" : "Disable", (d, w) -> {
                SaragramConfig.setDecoyPinEnabled(false);
                SaragramConfig.setDecoyPinHash("");
                decoyStealthModeActive = false;
            });
        }
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #22 Lock Settings & Active Sessions (Devices)
    // -------------------------------------------------------------------------

    public static void guardSettingsOrDevices(Activity activity, Runnable onUnlocked) {
        if (onUnlocked == null) return;
        if (!SaragramConfig.isSettingsDevicesLockEnabled() || !SaragramChatLockManager.hasPin()) {
            onUnlocked.run();
            return;
        }
        SaragramChatLockManager.promptUnlock(activity, null, -1001L, onUnlocked, null);
    }

    // -------------------------------------------------------------------------
    // #23 Instant Alert on New Device Login + Quick Terminate
    // -------------------------------------------------------------------------

    public static void showNewDeviceAlertDialog(Activity activity, BaseFragment currentFragment, int account, String deviceInfo) {
        if (activity == null || activity.isFinishing() || !SaragramConfig.isNewDeviceAlertEnabled()) {
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        String details = TextUtils.isEmpty(deviceInfo)
                ? (fa ? "یک دستگاه جدید وارد حساب تلگرام شما شده است." : "A new device has just logged into your Telegram account.")
                : deviceInfo;
        SaragramAccessibility.announce(fa ? "هشدار امنیتی! ورود دستگاه جدید به حساب شما شناسایی شد." : "Security alert! New device login detected.");
        SaragramA11yUltraTools.playSineToneAsync(1396.9, 120, 0.3f, 500L);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "هشدار امنیتی: نشست جدید!" : "Security Alert: New Login!");
        b.setMessage(details);
        b.setPositiveButton(fa ? "مشاهده و قطع نشست" : "Inspect & Terminate", (d, w) -> {
            if (currentFragment != null) {
                currentFragment.presentFragment(new SessionsActivity(0));
            }
        });
        b.setNegativeButton(fa ? "خودم بودم" : "It was me", null);
        try {
            b.show();
        } catch (Throwable ignore) {
        }
    }

    // -------------------------------------------------------------------------
    // #24 Hide Phone Number & Username in Drawer / Settings
    // -------------------------------------------------------------------------

    public static String maskPhoneIfHidden(String rawPhone) {
        if (!SaragramConfig.isHidePhoneAndIdEnabled()) {
            return rawPhone;
        }
        return SaragramStrings.isPersian() ? "شماره مخفی شده" : "Phone hidden";
    }

    public static String maskUsernameIfHidden(String rawUsername) {
        if (!SaragramConfig.isHidePhoneAndIdEnabled()) {
            return rawUsername;
        }
        return SaragramStrings.isPersian() ? "آیدی مخفی شده" : "Username hidden";
    }

    // -------------------------------------------------------------------------
    // #25 Per-Chat Outgoing Message Self-Destruct Timer
    // -------------------------------------------------------------------------

    public static void scheduleOutgoingSelfDestruct(int account, long dialogId, int messageId) {
        if (!SaragramConfig.isSelfDestructOutMsgEnabled() || dialogId == 0 || messageId <= 0) {
            return;
        }
        int sec = SaragramConfig.getSelfDestructOutSeconds();
        AndroidUtilities.runOnUIThread(() -> {
            try {
                ArrayList<Integer> ids = new ArrayList<>();
                ids.add(messageId);
                MessagesController.getInstance(account).deleteMessages(ids, null, null, dialogId, 0, true, 0);
            } catch (Throwable ignore) {
            }
        }, sec * 1000L);
    }

    public static void showSelfDestructTimerPicker(Activity activity, Runnable onUpdated) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        final int[] secs = new int[]{0, 15, 30, 60, 300, 1800, 3600};
        CharSequence[] labels = new CharSequence[]{
                fa ? "خاموش" : "Off",
                fa ? "۱۵ ثانیه" : "15 seconds",
                fa ? "۳۰ ثانیه" : "30 seconds",
                fa ? "۱ دقیقه" : "1 minute",
                fa ? "۵ دقیقه" : "5 minutes",
                fa ? "۳۰ دقیقه" : "30 minutes",
                fa ? "۱ ساعت" : "1 hour"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تایمر حذف خودکار پیام‌های ارسالی" : "Outgoing Self-Destruct Timer");
        b.setItems(labels, (d, w) -> {
            if (secs[w] == 0) {
                SaragramConfig.setSelfDestructOutMsgEnabled(false);
            } else {
                SaragramConfig.setSelfDestructOutSeconds(secs[w]);
                SaragramConfig.setSelfDestructOutMsgEnabled(true);
            }
            if (onUpdated != null) onUpdated.run();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #26 2-Step Confirmation Before Calls, Voice Send, Sticker Send
    // -------------------------------------------------------------------------

    public static void confirmActionBeforeProceed(Activity activity, String actionTitle, String actionMessage, Runnable onConfirmed) {
        if (onConfirmed == null) return;
        if (activity == null || !SaragramConfig.isConfirmCallAndVoiceEnabled()) {
            onConfirmed.run();
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(TextUtils.isEmpty(actionTitle) ? (fa ? "تایید قبل از انجام عملیات" : "Confirm Action") : actionTitle);
        b.setMessage(actionMessage);
        b.setPositiveButton(fa ? "بله، انجام شود" : "Yes, Proceed", (d, w) -> onConfirmed.run());
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #27 Iranian Banking / Shaparak Phishing Shield
    // -------------------------------------------------------------------------

    private static final String[] IRAN_SENSITIVE_BRANDS = new String[]{
            "shaparak", "behpardakht", "sadad", "asanpardakht", "saman", "mellat", "melli",
            "tejarat", "pasargad", "saderat", "keshavarzi", "refah", "postbank", "sepah",
            "adliran", "sana", "eblagh", "ablagh", "mygov", "saham", "edalat", "yarane", "taxgov"
    };

    private static final String[] SUSPICIOUS_TLDS = new String[]{
            ".xyz", ".top", ".tk", ".ml", ".ga", ".cf", ".gq", ".click", ".buzz", ".monster", ".icu", ".shop", ".online"
    };

    public static String analyzePhishingRisk(String rawUrl) {
        if (!SaragramConfig.isPhishingShieldV2Enabled() || TextUtils.isEmpty(rawUrl)) {
            return null;
        }
        boolean fa = SaragramStrings.isPersian();
        try {
            Uri uri = Uri.parse(rawUrl.trim());
            String host = uri.getHost();
            String path = uri.getPath() != null ? uri.getPath().toLowerCase(Locale.US) : "";
            if (TextUtils.isEmpty(host)) return null;
            String h = host.toLowerCase(Locale.US);

            // 1. Direct APK download link warning
            if (path.endsWith(".apk")) {
                return fa
                        ? "هشدار امنیتی: این لینک مستقیم به یک فایل نصبی APK اشاره دارد و ممکن است بدافزار بانکی یا سرقت اطلاعات باشد!"
                        : "Security Warning: This link points directly to an installable .APK file!";
            }
            // 2. Punycode / Homograph IDN spoof
            if (h.contains("xn--")) {
                return fa
                        ? "هشدار فیشینگ: این دامنه از کاراکترهای جعلی (Punycode) برای شبیه‌سازی سایت‌های معتبر استفاده می‌کند!"
                        : "Phishing Warning: Punycode/homograph domain detected!";
            }
            // 3. Raw IP address URL
            if (h.matches("^\\d{1,3}(\\.\\d{1,3}){3}$")) {
                return fa
                        ? "هشدار امنیتی: این لینک به جای دامنه معتبر، مستقیم به یک آدرس IP متصل می‌شود!"
                        : "Security Warning: Direct IP address URL detected!";
            }
            // 4. Fake Iranian Banking / Shaparak / Sana / Adliran lookalike check
            boolean isLegitIr = h.endsWith(".shaparak.ir") || h.equals("shaparak.ir")
                    || h.endsWith(".adliran.ir") || h.endsWith(".gov.ir")
                    || h.endsWith(".bmi.ir") || h.endsWith(".bankmellat.ir");
            if (!isLegitIr) {
                for (String brand : IRAN_SENSITIVE_BRANDS) {
                    if (h.contains(brand) || path.contains(brand)) {
                        return fa
                                ? ("هشدار فیشینگ بانکی/قضایی: این لینک نام «" + brand + "» را جعل کرده ولی روی دامنه رسمی شاپرک/دولتی نیست! دامنه واقعی: " + h)
                                : ("Phishing Warning: Impersonates '" + brand + "' on non-official domain: " + h);
                    }
                }
            }
            // 5. High-risk disposable TLD
            for (String tld : SUSPICIOUS_TLDS) {
                if (h.endsWith(tld)) {
                    return fa
                            ? ("هشدار امنیتی: دامنه «" + h + "» از پسوند پرریسک استفاده می‌کند. از وارد کردن اطلاعات کارت بانکی خودداری کنید.")
                            : ("Security Warning: Domain '" + h + "' uses a high-risk TLD.");
                }
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // #28 Incognito Exit Auto-Clear Cache & Search History
    // -------------------------------------------------------------------------

    public static void onAppExitOrBackgroundClean() {
        if (!SaragramConfig.isIncognitoExitCleanEnabled()) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                Context ctx = ApplicationLoader.applicationContext;
                if (ctx != null) {
                    ctx.getSharedPreferences("search_history", Context.MODE_PRIVATE).edit().clear().apply();
                    java.io.File cache = ctx.getCacheDir();
                    if (cache != null && cache.isDirectory()) {
                        java.io.File[] children = cache.listFiles();
                        if (children != null) {
                            for (java.io.File f : children) {
                                if (f.isFile() && f.getName().endsWith(".tmp")) {
                                    f.delete();
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignore) {
            }
        });
    }

    // -------------------------------------------------------------------------
    // #29 AES-256-GCM Password-Encrypted Settings Backup & Restore
    // -------------------------------------------------------------------------

    public static void showEncryptedBackupDialog(Activity activity) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] items = new CharSequence[]{
                fa ? "ساخت نسخه پشتیبان رمزنگاری‌شده (AES-256) در Downloads/Saragram" : "Create AES-256 Encrypted Backup in Downloads/Saragram",
                fa ? "بازیابی تنظیمات از متن رمزنگاری‌شده (کلیپ‌بورد)" : "Restore Settings from Encrypted Backup Text"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "پشتیبان رمزنگاری‌شده AES-256" : "AES-256 Encrypted Backup");
        b.setItems(items, (d, which) -> {
            if (which == 0) {
                promptPasswordForExport(activity);
            } else {
                promptPasswordForRestore(activity);
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    private static void promptPasswordForExport(Activity activity) {
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText passField = SaragramUi.createTextInput(
                activity,
                fa ? "رمز عبور دلخواه برای رمزنگاری فایل..." : "Password to encrypt backup...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                false
        );
        box.addView(passField);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "رمزگذاری پشتیبان تنظیمات" : "Encrypt Settings Backup");
        b.setView(box);
        b.setPositiveButton(fa ? "رمزنگاری و ذخیره" : "Encrypt & Save", (d, w) -> {
            String pass = passField.getText() != null ? passField.getText().toString() : "";
            if (pass.length() < 4) {
                Toast.makeText(activity, fa ? "رمز عبور باید حداقل ۴ کاراکتر باشد." : "Password must be at least 4 characters.", Toast.LENGTH_SHORT).show();
                return;
            }
            Utilities.globalQueue.postRunnable(() -> {
                String payload = exportSettingsEncryptedBase64(pass);
                boolean saved = false;
                if (!TextUtils.isEmpty(payload)) {
                    String fname = "Saragram_Backup_" + System.currentTimeMillis() + ".sgenc.txt";
                    saved = SaragramMediaSaver.saveTextToDownloads(activity, fname, payload);
                }
                final boolean ok = saved;
                final String finalPayload = payload;
                AndroidUtilities.runOnUIThread(() -> {
                    if (ok) {
                        AndroidUtilities.addToClipboard(finalPayload);
                        String msg = fa ? "پشتیبان رمزنگاری‌شده AES-256 در Downloads/Saragram ذخیره و در کلیپ‌بورد کپی شد." : "AES-256 backup saved to Downloads/Saragram & copied.";
                        Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                        SaragramAccessibility.announce(msg);
                    } else {
                        Toast.makeText(activity, fa ? "خطا در ساخت پشتیبان رمزنگاری‌شده." : "Failed to create encrypted backup.", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    private static void promptPasswordForRestore(Activity activity) {
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText dataField = SaragramUi.createTextInput(
                activity,
                fa ? "متن فایل پشتیبان .sgenc.txt را اینجا جای‌گذاری کنید..." : "Paste encrypted backup text here...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                true
        );
        EditText passField = SaragramUi.createTextInput(
                activity,
                fa ? "رمز عبور فایل پشتیبان..." : "Backup password...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                false
        );
        box.addView(dataField);
        box.addView(passField);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "بازیابی پشتیبان AES-256" : "Restore AES-256 Backup");
        b.setView(box);
        b.setPositiveButton(fa ? "رمزگشایی و بازیابی" : "Decrypt & Restore", (d, w) -> {
            String raw = dataField.getText() != null ? dataField.getText().toString().trim() : "";
            String pass = passField.getText() != null ? passField.getText().toString() : "";
            Utilities.globalQueue.postRunnable(() -> {
                int restored = importSettingsEncryptedBase64(raw, pass);
                AndroidUtilities.runOnUIThread(() -> {
                    if (restored >= 0) {
                        String msg = fa ? (restored + " تنظیم با موفقیت بازیابی شد.") : (restored + " settings restored successfully.");
                        Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                        SaragramAccessibility.announce(msg);
                    } else {
                        Toast.makeText(activity, fa ? "رمز عبور اشتباه یا فایل نامعتبر است." : "Wrong password or invalid backup.", Toast.LENGTH_LONG).show();
                    }
                });
            });
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    public static String exportSettingsEncryptedBase64(String password) {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return null;
            SharedPreferences p = ctx.getSharedPreferences("saragram_config", Context.MODE_PRIVATE);
            JSONObject root = new JSONObject();
            for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                if (e.getKey() == null || e.getValue() == null) continue;
                Object v = e.getValue();
                if (v instanceof Boolean || v instanceof Integer || v instanceof Long || v instanceof String) {
                    root.put(e.getKey(), v);
                }
            }
            byte[] plain = root.toString().getBytes(StandardCharsets.UTF_8);
            byte[] salt = new byte[16];
            byte[] iv = new byte[12];
            SecureRandom rng = new SecureRandom();
            rng.nextBytes(salt);
            rng.nextBytes(iv);
            SecretKeySpec key = deriveAes256Key(password, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] ct = cipher.doFinal(plain);
            JSONObject env = new JSONObject();
            env.put("v", 1);
            env.put("alg", "AES-256-GCM");
            env.put("salt", Base64.encodeToString(salt, Base64.NO_WRAP));
            env.put("iv", Base64.encodeToString(iv, Base64.NO_WRAP));
            env.put("ct", Base64.encodeToString(ct, Base64.NO_WRAP));
            return "SGENC1:" + Base64.encodeToString(env.toString().getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        } catch (Throwable ignore) {
            return null;
        }
    }

    public static int importSettingsEncryptedBase64(String encoded, String password) {
        try {
            if (TextUtils.isEmpty(encoded) || TextUtils.isEmpty(password)) return -1;
            String b64 = encoded.startsWith("SGENC1:") ? encoded.substring(7).trim() : encoded.trim();
            JSONObject env = new JSONObject(new String(Base64.decode(b64, Base64.DEFAULT), StandardCharsets.UTF_8));
            byte[] salt = Base64.decode(env.getString("salt"), Base64.DEFAULT);
            byte[] iv = Base64.decode(env.getString("iv"), Base64.DEFAULT);
            byte[] ct = Base64.decode(env.getString("ct"), Base64.DEFAULT);
            SecretKeySpec key = deriveAes256Key(password, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            byte[] plain = cipher.doFinal(ct);
            JSONObject root = new JSONObject(new String(plain, StandardCharsets.UTF_8));
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return -1;
            SharedPreferences.Editor ed = ctx.getSharedPreferences("saragram_config", Context.MODE_PRIVATE).edit();
            int count = 0;
            java.util.Iterator<String> it = root.keys();
            while (it.hasNext()) {
                String k = it.next();
                Object v = root.opt(k);
                if (v instanceof Boolean) { ed.putBoolean(k, (Boolean) v); count++; }
                else if (v instanceof Integer) { ed.putInt(k, (Integer) v); count++; }
                else if (v instanceof Long) { ed.putLong(k, (Long) v); count++; }
                else if (v instanceof String) { ed.putString(k, (String) v); count++; }
            }
            ed.apply();
            return count;
        } catch (Throwable ignore) {
            return -1;
        }
    }

    private static SecretKeySpec deriveAes256Key(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
        SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return new SecretKeySpec(f.generateSecret(spec).getEncoded(), "AES");
    }

    // -------------------------------------------------------------------------
    // #30 Auto-Mute & Archive Unknown Private Senders
    // -------------------------------------------------------------------------

    public static void handleIncomingUnknownPrivateMessage(int account, long dialogId) {
        if (!SaragramConfig.isAutoMuteArchiveUnknownsEnabled() || dialogId <= 0) {
            return;
        }
        if (dialogId == UserConfig.getInstance(account).getClientUserId() || dialogId == 777000L) {
            return;
        }
        MessagesController mc = MessagesController.getInstance(account);
        TLRPC.User user = mc.getUser(dialogId);
        if (user == null || user.contact || user.bot || user.support || user.self) {
            return;
        }
        if (ContactsController.getInstance(account).contactsDict.get(dialogId) != null) {
            return;
        }
        try {
            NotificationsController.getInstance(account).muteDialog(dialogId, 0, true);
            mc.addDialogToFolder(dialogId, 1, 0, 0);
        } catch (Throwable ignore) {
        }
    }
}
