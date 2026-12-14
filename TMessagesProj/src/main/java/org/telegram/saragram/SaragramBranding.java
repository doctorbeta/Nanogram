package org.telegram.saragram;

import android.text.TextUtils;

import org.telegram.messenger.R;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SaragramBranding {

    // Matches standalone "Telegram" (any case) while avoiding URLs, domains, handles, and identifiers.
    private static final Pattern EN_TELEGRAM = Pattern.compile(
            "(?<![A-Za-z0-9_./@:])([Tt][Ee][Ll][Ee][Gg][Rr][Aa][Mm])(?![A-Za-z0-9_]|\\.(?:org|me|dog|com|net|io|app))",
            Pattern.UNICODE_CASE
    );

    // Matches Persian/Arabic spellings (including diacritics, Kashida \u0640, or zero-width joiners).
    private static final Pattern FA_AR_TELEGRAM = Pattern.compile(
            "ت[\u064B-\u065F\u0640\u200C\u200D]?ل[\u064B-\u065F\u0640\u200C\u200D]?[یي]?[\u0640\u200C]?[گغ][\u0640\u200C]?رام|ت[\u064B-\u065F\u0640\u200C\u200D]?[یي]ل[یي]جرام|تل[یي]جرام"
    );

    private static final Pattern RU_TELEGRAM = Pattern.compile("Телеграм", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private SaragramBranding() {
    }

    public static String rebrand(String key, String value) {
        return rebrand(key, 0, value);
    }

    public static String rebrand(String key, int stringRes, String value) {
        if (stringRes == R.string.AppName || stringRes == R.string.AppNameBeta || stringRes == R.string.Page1Title
                || "AppName".equals(key) || "AppNameBeta".equals(key) || "Page1Title".equals(key)) {
            return SaragramStrings.get("app_name");
        }
        if (TextUtils.isEmpty(value)) {
            return value;
        }
        if (key != null && (key.endsWith("Url") || key.endsWith("URL"))) {
            return value;
        }
        if (value.startsWith("http://") || value.startsWith("https://") || value.startsWith("tg://") || value.startsWith("mailto:")) {
            return value;
        }

        String out = value;
        if (mayContainBrand(out)) {
            if (containsAsciiT(out)) {
                Matcher m = EN_TELEGRAM.matcher(out);
                if (m.find()) {
                    StringBuffer sb = new StringBuffer(out.length());
                    do {
                        String match = m.group(1);
                        String rep;
                        if ("TELEGRAM".equals(match)) {
                            rep = "SARAGRAM";
                        } else if ("telegram".equals(match)) {
                            rep = "saragram";
                        } else {
                            rep = "Saragram";
                        }
                        m.appendReplacement(sb, rep);
                    } while (m.find());
                    m.appendTail(sb);
                    out = sb.toString();
                }
            }
            if (containsPersianT(out)) {
                out = FA_AR_TELEGRAM.matcher(out).replaceAll("ساراگرام");
            }
            if (containsCyrillicT(out)) {
                out = RU_TELEGRAM.matcher(out).replaceAll("Saragram");
            }
        }
        return SaragramCustomLanguageManager.apply(key, stringRes, out);
    }

    /**
     * Guards header/title CharSequences so "Telegram" / "تلگرام" can never appear in ActionBar or Stories titles.
     */
    public static CharSequence rebrandHeader(CharSequence value) {
        if (TextUtils.isEmpty(value)) {
            return value;
        }
        String raw = value.toString();
        if (!mayContainBrand(raw)) {
            return value;
        }
        String fixed = rebrand(null, 0, raw);
        return TextUtils.equals(raw, fixed) ? value : fixed;
    }

    private static boolean mayContainBrand(String s) {
        for (int i = 0, n = s.length(); i < n; i++) {
            char c = s.charAt(i);
            if (c == 'T' || c == 't' || c == 'ت' || c == 'Т' || c == 'т') {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAsciiT(String s) {
        return s.indexOf('T') >= 0 || s.indexOf('t') >= 0;
    }

    private static boolean containsPersianT(String s) {
        return s.indexOf('ت') >= 0;
    }

    private static boolean containsCyrillicT(String s) {
        return s.indexOf('Т') >= 0 || s.indexOf('т') >= 0;
    }
}
