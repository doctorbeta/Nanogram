package org.telegram.saragram;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;
import android.util.Base64;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Full Encode / Decode & Encryption toolkit:
 * Base64, Base32, Hex, Binary, URL, Unicode Escape, ROT13/Caesar, Morse, Reverse, MD5/SHA-256, and AES-256-GCM.
 */
public final class SaragramCodecManager {

    public static final String AES_PREFIX = "SGENC1:";
    private static final String BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final Map<Character, String> TO_MORSE = new HashMap<>();
    private static final Map<String, Character> FROM_MORSE = new HashMap<>();

    static {
        String[][] pairs = {
                {"A", ".-"}, {"B", "-..."}, {"C", "-.-."}, {"D", "-.."}, {"E", "."}, {"F", "..-."},
                {"G", "--."}, {"H", "...."}, {"I", ".."}, {"J", ".---"}, {"K", "-.-"}, {"L", ".-.."},
                {"M", "--"}, {"N", "-."}, {"O", "---"}, {"P", ".--."}, {"Q", "--.-"}, {"R", ".-."},
                {"S", "..."}, {"T", "-"}, {"U", "..-"}, {"V", "...-"}, {"W", ".--"}, {"X", "-..-"},
                {"Y", "-.--"}, {"Z", "--.."}, {"0", "-----"}, {"1", ".----"}, {"2", "..---"},
                {"3", "...--"}, {"4", "....-"}, {"5", "....."}, {"6", "-...."}, {"7", "--..."},
                {"8", "---.."}, {"9", "----."}, {" ", "/"}
        };
        for (String[] p : pairs) {
            TO_MORSE.put(p[0].charAt(0), p[1]);
            FROM_MORSE.put(p[1], p[0].charAt(0));
        }
    }

    public interface ResultCallback {
        void onResult(String output);
    }

    private SaragramCodecManager() {
    }

    public static String encodeBase64(String s) {
        return Base64.encodeToString(s.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
    }

    public static String decodeBase64(String s) {
        byte[] raw = Base64.decode(s.trim(), Base64.DEFAULT);
        return new String(raw, StandardCharsets.UTF_8);
    }

    public static String encodeBase32(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        StringBuilder out = new StringBuilder();
        int buffer = 0, bitsLeft = 0;
        for (byte b : bytes) {
            buffer = (buffer << 8) | (b & 0xFF);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                out.append(BASE32_ALPHABET.charAt((buffer >> (bitsLeft - 5)) & 31));
                bitsLeft -= 5;
            }
        }
        if (bitsLeft > 0) {
            out.append(BASE32_ALPHABET.charAt((buffer << (5 - bitsLeft)) & 31));
        }
        while (out.length() % 8 != 0) out.append('=');
        return out.toString();
    }

    public static String decodeBase32(String s) {
        String clean = s.trim().toUpperCase(Locale.US).replace("=", "").replaceAll("\\s+", "");
        byte[] out = new byte[clean.length() * 5 / 8];
        int buffer = 0, bitsLeft = 0, idx = 0;
        for (int i = 0; i < clean.length(); i++) {
            int val = BASE32_ALPHABET.indexOf(clean.charAt(i));
            if (val < 0) throw new IllegalArgumentException("Invalid Base32");
            buffer = (buffer << 5) | val;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                out[idx++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xFF);
                bitsLeft -= 8;
            }
        }
        return new String(out, 0, idx, StandardCharsets.UTF_8);
    }

    public static String encodeHex(String s) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format(Locale.US, "%02x", x & 0xff));
        return sb.toString();
    }

    public static String decodeHex(String s) {
        String clean = s.replaceAll("\\s+", "");
        if (clean.length() % 2 != 0) throw new IllegalArgumentException("Invalid Hex");
        byte[] out = new byte[clean.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(clean.substring(i * 2, i * 2 + 2), 16);
        }
        return new String(out, StandardCharsets.UTF_8);
    }

    public static String encodeBinary(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (i > 0) sb.append(' ');
            int v = bytes[i] & 0xFF;
            for (int bit = 7; bit >= 0; bit--) sb.append(((v >> bit) & 1) == 1 ? '1' : '0');
        }
        return sb.toString();
    }

    public static String decodeBinary(String s) {
        String[] parts = s.trim().split("\\s+");
        byte[] out = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            out[i] = (byte) Integer.parseInt(parts[i], 2);
        }
        return new String(out, StandardCharsets.UTF_8);
    }

    public static String encodeUrl(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (Throwable e) {
            return s;
        }
    }

    public static String decodeUrl(String s) {
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (Throwable e) {
            return s;
        }
    }

    public static String encodeUnicode(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            sb.append(String.format(Locale.US, "\\u%04x", (int) c));
        }
        return sb.toString();
    }

    public static String decodeUnicode(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '\\' && i + 5 < s.length() && s.charAt(i + 1) == 'u') {
                try {
                    int code = Integer.parseInt(s.substring(i + 2, i + 6), 16);
                    sb.append((char) code);
                    i += 5;
                    continue;
                } catch (Throwable ignore) {
                }
            }
            sb.append(s.charAt(i));
        }
        return sb.toString();
    }

    public static String rot13(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'a' && c <= 'z') sb.append((char) ('a' + (c - 'a' + 13) % 26));
            else if (c >= 'A' && c <= 'Z') sb.append((char) ('A' + (c - 'A' + 13) % 26));
            else sb.append(c);
        }
        return sb.toString();
    }

    public static String encodeMorse(String s) {
        String up = s.toUpperCase(Locale.US);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < up.length(); i++) {
            String m = TO_MORSE.get(up.charAt(i));
            if (m != null) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(m);
            }
        }
        return sb.toString();
    }

    public static String decodeMorse(String s) {
        String[] parts = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            Character c = FROM_MORSE.get(p);
            if (c != null) sb.append(c);
        }
        return sb.toString();
    }

    public static String reverse(String s) {
        return new StringBuilder(s).reverse().toString();
    }

    public static String hash(String s, String algo) {
        try {
            MessageDigest md = MessageDigest.getInstance(algo);
            byte[] dig = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte b : dig) sb.append(String.format(Locale.US, "%02x", b & 0xff));
            return sb.toString();
        } catch (Throwable e) {
            return "";
        }
    }

    public static String encryptAes(String plain, String password) throws Exception {
        byte[] keyBytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(128, iv));
        byte[] enc = c.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] joined = new byte[iv.length + enc.length];
        System.arraycopy(iv, 0, joined, 0, iv.length);
        System.arraycopy(enc, 0, joined, iv.length, enc.length);
        return AES_PREFIX + Base64.encodeToString(joined, Base64.NO_WRAP);
    }

    public static String decryptAes(String cipherText, String password) throws Exception {
        String body = cipherText.trim();
        if (body.startsWith(AES_PREFIX)) body = body.substring(AES_PREFIX.length());
        byte[] raw = Base64.decode(body, Base64.DEFAULT);
        if (raw.length < 16) throw new IllegalArgumentException("Invalid AES payload");
        byte[] iv = new byte[12];
        byte[] enc = new byte[raw.length - 12];
        System.arraycopy(raw, 0, iv, 0, 12);
        System.arraycopy(raw, 12, enc, 0, enc.length);
        byte[] keyBytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(128, iv));
        return new String(c.doFinal(enc), StandardCharsets.UTF_8);
    }

    public static String autoDecode(String input) {
        if (TextUtils.isEmpty(input)) return "";
        String t = input.trim();
        try {
            if (t.matches("^([01]{8}\\s*)+$")) return decodeBinary(t);
        } catch (Throwable ignore) {
        }
        try {
            if (t.contains("\\u")) {
                String u = decodeUnicode(t);
                if (!u.equals(t)) return u;
            }
        } catch (Throwable ignore) {
        }
        try {
            if (t.matches("^[0-9a-fA-F\\s]+$") && t.replaceAll("\\s+", "").length() >= 4 && t.replaceAll("\\s+", "").length() % 2 == 0) {
                String h = decodeHex(t);
                if (isMostlyPrintable(h)) return h;
            }
        } catch (Throwable ignore) {
        }
        try {
            if (t.contains("%") && t.matches(".*%[0-9A-Fa-f]{2}.*")) {
                String u = decodeUrl(t);
                if (!u.equals(t)) return u;
            }
        } catch (Throwable ignore) {
        }
        try {
            if (t.matches("^[.\\-/\\s]+$") && t.length() >= 2) {
                String m = decodeMorse(t);
                if (!TextUtils.isEmpty(m)) return m;
            }
        } catch (Throwable ignore) {
        }
        try {
            if (t.length() >= 4 && t.matches("^[A-Za-z0-9+/=\\r\\n]+$")) {
                String b = decodeBase64(t);
                if (isMostlyPrintable(b)) return b;
            }
        } catch (Throwable ignore) {
        }
        return "";
    }

    private static boolean isMostlyPrintable(String s) {
        if (TextUtils.isEmpty(s)) return false;
        int bad = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\r' && c != '\t') bad++;
        }
        return bad * 5 <= s.length();
    }

    public static void showQuickCodecDialog(Activity activity, BaseFragment fragment, String sourceText, ResultCallback onReplaceDraft) {
        if (activity == null || TextUtils.isEmpty(sourceText)) return;
        final String text = sourceText.trim();
        CharSequence[] options = {
                SaragramStrings.get("codec_auto_decode"),
                "Base64 -> انکد",
                "Base64 -> دیکد",
                "Hex -> انکد",
                "Hex -> دیکد",
                "Binary -> انکد",
                "Binary -> دیکد",
                "URL -> انکد / دیکد",
                "AES-256 -> رمزنگاری با رمز",
                "AES-256 -> رمزگشایی با رمز",
                "SHA-256 / MD5 هش",
                SaragramStrings.get("codec_open_full")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(SaragramStrings.get("codec_title"));
        b.setItems(options, (d, which) -> {
            try {
                if (which == 8 || which == 9) {
                    promptAesPassword(activity, fragment, text, which == 8, onReplaceDraft);
                    return;
                }
                if (which == 11) {
                    if (fragment != null) {
                        fragment.presentFragment(new SaragramCodecActivity(text));
                    }
                    return;
                }
                String res;
                switch (which) {
                    case 0:
                        if (text.startsWith(AES_PREFIX)) {
                            promptAesPassword(activity, fragment, text, false, onReplaceDraft);
                            return;
                        }
                        res = autoDecode(text);
                        if (TextUtils.isEmpty(res)) {
                            if (fragment != null) SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("codec_auto_failed"));
                            return;
                        }
                        break;
                    case 1: res = encodeBase64(text); break;
                    case 2: res = decodeBase64(text); break;
                    case 3: res = encodeHex(text); break;
                    case 4: res = decodeHex(text); break;
                    case 5: res = encodeBinary(text); break;
                    case 6: res = decodeBinary(text); break;
                    case 7: res = text.contains("%") ? decodeUrl(text) : encodeUrl(text); break;
                    case 10: res = "SHA-256:\n" + hash(text, "SHA-256") + "\n\nMD5:\n" + hash(text, "MD5"); break;
                    default: return;
                }
                showResultDialog(activity, fragment, res, onReplaceDraft);
            } catch (Throwable e) {
                if (fragment != null) {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("codec_failed"));
                }
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) fragment.showDialog(b.create());
        else b.show();
    }

    private static void promptAesPassword(Activity activity, BaseFragment fragment, String text, boolean encrypt, ResultCallback onReplaceDraft) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));
        EditText pw = SaragramUi.addLabeledInput(
                box, activity,
                SaragramStrings.isPersian() ? "رمز عبور:" : "Password:",
                SaragramStrings.get("codec_aes_pass_hint"),
                android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD,
                false
        );
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(encrypt ? "رمزنگاری AES-256" : "رمزگشایی AES-256");
        b.setView(box);
        b.setPositiveButton(SaragramStrings.get("ok"), (d, w) -> {
            String pass = pw.getText() != null ? pw.getText().toString() : "";
            if (TextUtils.isEmpty(pass)) return;
            try {
                String res = encrypt ? encryptAes(text, pass) : decryptAes(text, pass);
                showResultDialog(activity, fragment, res, onReplaceDraft);
            } catch (Throwable e) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("codec_aes_wrong_pass"));
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    private static void showResultDialog(Activity activity, BaseFragment fragment, String result, ResultCallback onReplaceDraft) {
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(SaragramStrings.get("codec_result_title"));
        b.setMessage(result);
        b.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("SaragramCodec", result));
            if (fragment != null) SaragramUi.showBulletinSafe(fragment, R.raw.copy, SaragramStrings.get("profile_id_copied"));
        });
        if (onReplaceDraft != null) {
            b.setNeutralButton(SaragramStrings.get("codec_insert_chat"), (d, w) -> onReplaceDraft.onResult(result));
        }
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) fragment.showDialog(b.create());
        else b.show();
    }
}
