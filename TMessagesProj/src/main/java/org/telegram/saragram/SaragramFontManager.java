package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.provider.OpenableColumns;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AnimatedTextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class SaragramFontManager {

    private static final String CUSTOM_FONT_FILENAME = "saragram_custom_font.ttf";
    private static final long MAX_FONT_BYTES = 16L * 1024L * 1024L;

    private static final ConcurrentHashMap<String, Typeface> CACHE = new ConcurrentHashMap<>();
    private static final AtomicInteger FONT_VERSION = new AtomicInteger(1);

    private SaragramFontManager() {
    }

    public static int getFontVersion() {
        return FONT_VERSION.get();
    }

    public static void invalidateCache() {
        CACHE.clear();
        FONT_VERSION.incrementAndGet();
    }

    public static boolean isCalligraphicFontActive() {
        int mode = SaragramConfig.getFontMode();
        return mode == SaragramConfig.FONT_NASTALIQ || mode == SaragramConfig.FONT_GULZAR;
    }

    public static boolean isEnglishCompositeFont(int mode) {
        return mode == SaragramConfig.FONT_POPPINS
                || mode == SaragramConfig.FONT_PLAYFAIR
                || mode == SaragramConfig.FONT_DANCING;
    }

    public static int getExtraLineSpacingDp() {
        int userExtra = SaragramConfig.getPersianLineSpacingDp();
        int mode = SaragramConfig.getFontMode();
        if (mode == SaragramConfig.FONT_NASTALIQ) {
            return Math.max(userExtra, 6);
        }
        if (mode == SaragramConfig.FONT_GULZAR) {
            return Math.max(userExtra, 5);
        }
        return Math.max(0, userExtra);
    }

    public static boolean isCustomFontActive() {
        int mode = SaragramConfig.getFontMode();
        int weightMode = SaragramConfig.getFontWeightMode();
        return mode != SaragramConfig.FONT_DEFAULT || weightMode != SaragramConfig.FONT_WEIGHT_NORMAL;
    }

    public static boolean isMonospace(Typeface tf) {
        if (tf == null) {
            return false;
        }
        return tf == Typeface.MONOSPACE || tf.equals(Typeface.MONOSPACE);
    }

    public static boolean isBoldTypeface(Typeface tf) {
        if (tf == null) {
            return false;
        }
        if (tf.isBold()) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                if (tf.getWeight() >= 500) {
                    return true;
                }
            } catch (Throwable ignore) {
            }
        }
        return tf == AndroidUtilities.mediumTypeface;
    }

    public static Typeface getRegularTypeface() {
        return resolveStyleTypeface(false, false);
    }

    public static Typeface getBoldTypeface() {
        return resolveStyleTypeface(true, false);
    }

    public static Typeface resolveStyleTypeface(boolean bold, boolean italic) {
        int mode = SaragramConfig.getFontMode();
        int weightMode = SaragramConfig.getFontWeightMode();
        if (mode == SaragramConfig.FONT_DEFAULT && weightMode == SaragramConfig.FONT_WEIGHT_NORMAL) {
            return null;
        }
        boolean effectiveBold = bold || weightMode == SaragramConfig.FONT_WEIGHT_BOLD;
        int style = (effectiveBold && italic) ? Typeface.BOLD_ITALIC
                : (effectiveBold ? Typeface.BOLD : (italic ? Typeface.ITALIC : Typeface.NORMAL));

        if (mode == SaragramConfig.FONT_DEFAULT || mode == SaragramConfig.FONT_SYSTEM) {
            String key = "sys:" + mode + ":" + style + ":" + weightMode;
            Typeface cached = CACHE.get(key);
            if (cached != null) {
                return cached;
            }
            Typeface resolved = applyWeight(Typeface.DEFAULT, effectiveBold, italic, style, weightMode);
            if (resolved != null) {
                CACHE.put(key, resolved);
            }
            return resolved;
        }

        String cacheKey = mode + ":" + style + ":" + weightMode;
        Typeface cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        Typeface loaded = loadForMode(mode, effectiveBold, italic, style, weightMode);
        if (loaded != null) {
            CACHE.put(cacheKey, loaded);
        }
        return loaded;
    }

    public static Typeface resolveTypeface(String assetPath) {
        int mode = SaragramConfig.getFontMode();
        int weightMode = SaragramConfig.getFontWeightMode();
        if (mode == SaragramConfig.FONT_DEFAULT && weightMode == SaragramConfig.FONT_WEIGHT_NORMAL) {
            return null;
        }
        String path = assetPath == null ? "" : assetPath.toLowerCase(Locale.US);
        if (path.contains("mono")) {
            return Typeface.MONOSPACE;
        }
        boolean bold = path.contains("medium") || path.contains("bold");
        boolean italic = path.contains("italic");
        return resolveStyleTypeface(bold, italic);
    }

    public static Typeface resolvePaintTypeface(Typeface requested) {
        if (isMonospace(requested)) {
            return requested;
        }
        if (!isCustomFontActive()) {
            return requested;
        }
        boolean bold = isBoldTypeface(requested);
        boolean italic = requested != null && requested.isItalic();
        Typeface resolved = resolveStyleTypeface(bold, italic);
        return resolved != null ? resolved : requested;
    }

    public static void applyToPaint(TextPaint paint, boolean bold) {
        if (paint == null) {
            return;
        }
        if (isCustomFontActive()) {
            Typeface tf = resolveStyleTypeface(bold, false);
            if (tf != null) {
                paint.setTypeface(tf);
                return;
            }
        }
        paint.setTypeface(bold ? AndroidUtilities.bold() : Typeface.DEFAULT);
    }

    public static void applyToViewTree(View root) {
        if (root == null) {
            return;
        }
        boolean active = isCustomFontActive();
        applyToViewTreeInternal(root, active);
    }

    private static void applyToViewTreeInternal(View view, boolean active) {
        if (view == null) {
            return;
        }
        if (view instanceof SimpleTextView) {
            ((SimpleTextView) view).refreshSaragramTypeface();
        } else if (view instanceof AnimatedTextView) {
            ((AnimatedTextView) view).refreshSaragramTypeface();
        } else if (view instanceof TextView) {
            TextView tv = (TextView) view;
            Typeface cur = tv.getTypeface();
            if (!isMonospace(cur)) {
                boolean bold = isBoldTypeface(cur);
                boolean italic = cur != null && cur.isItalic();
                Typeface target;
                if (active) {
                    target = resolveStyleTypeface(bold, italic);
                } else {
                    if (bold && italic) {
                        target = Typeface.create(AndroidUtilities.bold(), Typeface.BOLD_ITALIC);
                    } else if (bold) {
                        target = AndroidUtilities.bold();
                    } else if (italic) {
                        target = Typeface.defaultFromStyle(Typeface.ITALIC);
                    } else {
                        target = Typeface.DEFAULT;
                    }
                }
                if (target != null && cur != target) {
                    tv.setTypeface(target);
                }
                if (isCalligraphicFontActive()) {
                    tv.setIncludeFontPadding(true);
                    int extraDp = getExtraLineSpacingDp();
                    if (extraDp > 0) {
                        tv.setLineSpacing(AndroidUtilities.dp(extraDp), 1.0f);
                    }
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                applyToViewTreeInternal(vg.getChildAt(i), active);
            }
        }
    }

    public static void refreshAllUi(Activity activity) {
        AndroidUtilities.clearSaragramTypefaceCache();
        if (activity != null && activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                applyToViewTree(decor);
            }
        }
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
        for (int acc = 0; acc < UserConfig.MAX_ACCOUNT_COUNT; acc++) {
            if (UserConfig.getInstance(acc).isClientActivated()) {
                NotificationCenter.getInstance(acc).postNotificationName(NotificationCenter.dialogsNeedReload);
                NotificationCenter.getInstance(acc).postNotificationName(NotificationCenter.updateInterfaces, 0);
            }
        }
    }

    private static Typeface applyWeight(Typeface base, boolean bold, boolean italic, int style, int weightMode) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            int w = bold ? 700 : (weightMode == SaragramConfig.FONT_WEIGHT_MEDIUM ? 500 : 400);
            try {
                return Typeface.create(base, w, italic);
            } catch (Throwable ignore) {
            }
        }
        if (bold && italic) {
            return Typeface.create(base, Typeface.BOLD_ITALIC);
        } else if (bold || weightMode == SaragramConfig.FONT_WEIGHT_MEDIUM) {
            return Typeface.create(base, Typeface.BOLD);
        } else if (italic) {
            return Typeface.create(base, Typeface.ITALIC);
        }
        return base;
    }

    private static Typeface loadForMode(int mode, boolean bold, boolean italic, int style, int weightMode) {
        Context context = ApplicationLoader.applicationContext;
        if (context == null) {
            return null;
        }
        try {
            if (mode == SaragramConfig.FONT_CUSTOM) {
                File customFile = getCustomFontFile(context);
                if (!customFile.exists() || customFile.length() < 1024) {
                    return null;
                }
                Typeface base = CACHE.get("custom_base");
                if (base == null) {
                    base = Typeface.createFromFile(customFile);
                    if (base != null) {
                        CACHE.put("custom_base", base);
                    }
                }
                if (base == null) {
                    return null;
                }
                if (!bold && !italic && weightMode == SaragramConfig.FONT_WEIGHT_NORMAL) {
                    return base;
                }
                return applyWeight(base, bold, italic, style, weightMode);
            }

            String assetName = getBundledAsset(mode, bold);
            if (assetName == null) {
                return null;
            }
            Typeface base = buildCompositeOrSingleTypeface(context, mode, assetName, bold);
            if (base == null) {
                return null;
            }
            if (weightMode == SaragramConfig.FONT_WEIGHT_MEDIUM && !bold) {
                return applyWeight(base, false, italic, style, weightMode);
            }
            return italic ? Typeface.create(base, bold ? Typeface.BOLD_ITALIC : Typeface.ITALIC) : base;
        } catch (Throwable e) {
            FileLog.e("SaragramFontManager failed loading font mode " + mode, e);
            return null;
        }
    }

    private static Typeface buildCompositeOrSingleTypeface(Context context, int mode, String assetName, boolean bold) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && isEnglishCompositeFont(mode)) {
            try {
                android.graphics.fonts.Font primaryFont = new android.graphics.fonts.Font.Builder(context.getAssets(), assetName).build();
                android.graphics.fonts.FontFamily primaryFamily = new android.graphics.fonts.FontFamily.Builder(primaryFont).build();
                String faFallback = bold ? "fonts/saragram_vazirmatn_bold.ttf" : "fonts/saragram_vazirmatn_regular.ttf";
                android.graphics.fonts.Font fallbackFont = new android.graphics.fonts.Font.Builder(context.getAssets(), faFallback).build();
                android.graphics.fonts.FontFamily fallbackFamily = new android.graphics.fonts.FontFamily.Builder(fallbackFont).build();
                return new Typeface.CustomFallbackBuilder(primaryFamily)
                        .addCustomFallback(fallbackFamily)
                        .build();
            } catch (Throwable ignore) {
            }
        }
        return Typeface.createFromAsset(context.getAssets(), assetName);
    }

    private static String getBundledAsset(int mode, boolean bold) {
        switch (mode) {
            case SaragramConfig.FONT_VAZIRMATN:
                return bold ? "fonts/saragram_vazirmatn_bold.ttf" : "fonts/saragram_vazirmatn_regular.ttf";
            case SaragramConfig.FONT_SAHEL:
                return bold ? "fonts/saragram_sahel_bold.ttf" : "fonts/saragram_sahel_regular.ttf";
            case SaragramConfig.FONT_ESTEDAD:
                return bold ? "fonts/saragram_estedad_bold.ttf" : "fonts/saragram_estedad_regular.ttf";
            case SaragramConfig.FONT_SHABNAM:
                return bold ? "fonts/saragram_shabnam_bold.ttf" : "fonts/saragram_shabnam_regular.ttf";
            case SaragramConfig.FONT_NASTALIQ:
                return "fonts/saragram_nastaliq_regular.ttf";
            case SaragramConfig.FONT_GULZAR:
                return "fonts/saragram_gulzar_regular.ttf";
            case SaragramConfig.FONT_LALEZAR:
                return "fonts/saragram_lalezar_regular.ttf";
            case SaragramConfig.FONT_MARHEY:
                return "fonts/saragram_marhey_regular.ttf";
            case SaragramConfig.FONT_AMIRI:
                return bold ? "fonts/saragram_amiri_bold.ttf" : "fonts/saragram_amiri_regular.ttf";
            case SaragramConfig.FONT_POPPINS:
                return bold ? "fonts/saragram_poppins_bold.ttf" : "fonts/saragram_poppins_regular.ttf";
            case SaragramConfig.FONT_PLAYFAIR:
                return "fonts/saragram_playfair_regular.ttf";
            case SaragramConfig.FONT_DANCING:
                return "fonts/saragram_dancing_regular.ttf";
            default:
                return null;
        }
    }

    public static File getCustomFontFile(Context context) {
        return new File(context.getFilesDir(), CUSTOM_FONT_FILENAME);
    }

    public static boolean hasCustomFont(Context context) {
        if (context == null) {
            return false;
        }
        File f = getCustomFontFile(context);
        return f.exists() && f.length() >= 1024;
    }

    public static boolean importCustomFont(Context context, Uri uri) {
        if (context == null || uri == null) {
            return false;
        }
        File tempFile = new File(context.getFilesDir(), CUSTOM_FONT_FILENAME + ".tmp");
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return false;
            }
            byte[] header = new byte[4];
            int hRead = in.read(header);
            if (hRead < 4 || !isSupportedFontHeader(header)) {
                return false;
            }
            long total = hRead;
            try (FileOutputStream out = new FileOutputStream(tempFile)) {
                out.write(header, 0, hRead);
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > MAX_FONT_BYTES) {
                        tempFile.delete();
                        return false;
                    }
                    out.write(buf, 0, n);
                }
            }
            Typeface test = Typeface.createFromFile(tempFile);
            if (test == null) {
                tempFile.delete();
                return false;
            }
            File target = getCustomFontFile(context);
            if (target.exists()) {
                target.delete();
            }
            if (!tempFile.renameTo(target)) {
                tempFile.delete();
                return false;
            }
            String displayName = queryDisplayName(context, uri);
            if (TextUtils.isEmpty(displayName)) {
                displayName = SaragramStrings.get("font_custom");
            }
            SaragramConfig.setCustomFontName(displayName);
            SaragramConfig.setFontMode(SaragramConfig.FONT_CUSTOM);
            return true;
        } catch (Throwable e) {
            FileLog.e("SaragramFontManager importCustomFont failed", e);
            if (tempFile.exists()) {
                tempFile.delete();
            }
            return false;
        }
    }

    private static boolean isSupportedFontHeader(byte[] h) {
        if (h[0] == 0x00 && h[1] == 0x01 && h[2] == 0x00 && h[3] == 0x00) {
            return true;
        }
        String tag = new String(h, 0, 4);
        return "OTTO".equals(tag) || "true".equals(tag) || "ttcf".equals(tag);
    }

    private static String queryDisplayName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String name = cursor.getString(idx);
                    if (!TextUtils.isEmpty(name)) {
                        return name;
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        String last = uri.getLastPathSegment();
        return TextUtils.isEmpty(last) ? "" : last;
    }

    public static String getFontLabelForMode(int mode) {
        boolean fa = SaragramStrings.isPersian();
        switch (mode) {
            case SaragramConfig.FONT_SYSTEM:
                return SaragramStrings.get("font_system");
            case SaragramConfig.FONT_VAZIRMATN:
                return SaragramStrings.get("font_vazirmatn");
            case SaragramConfig.FONT_SAHEL:
                return SaragramStrings.get("font_sahel");
            case SaragramConfig.FONT_ESTEDAD:
                return SaragramStrings.get("font_estedad");
            case SaragramConfig.FONT_SHABNAM:
                return SaragramStrings.get("font_shabnam");
            case SaragramConfig.FONT_NASTALIQ:
                return fa ? "ایران نستعلیق (خوشنویسی فارسی)" : "IranNastaliq (Persian Calligraphy)";
            case SaragramConfig.FONT_GULZAR:
                return fa ? "گلزار (نستعلیق خوانا)" : "Gulzar (Nastaliq)";
            case SaragramConfig.FONT_LALEZAR:
                return fa ? "لاله‌زار (خطی و پوستری)" : "Lalezar (Display)";
            case SaragramConfig.FONT_MARHEY:
                return fa ? "مَرهی (دست‌نویس فانتزی)" : "Marhey (Handwritten)";
            case SaragramConfig.FONT_AMIRI:
                return fa ? "امیری (نسخ کلاسیک)" : "Amiri (Classic Naskh)";
            case SaragramConfig.FONT_POPPINS:
                return fa ? "پاپینز (انگلیسی مدرن — Poppins)" : "Poppins (Modern English)";
            case SaragramConfig.FONT_PLAYFAIR:
                return fa ? "پلی‌فر (انگلیسی مجله‌ای — Playfair)" : "Playfair Display (Editorial)";
            case SaragramConfig.FONT_DANCING:
                return fa ? "دنسینگ اسکریپت (دست‌نویس انگلیسی)" : "Dancing Script (English Cursive)";
            case SaragramConfig.FONT_CUSTOM:
                String name = SaragramConfig.getCustomFontName();
                return TextUtils.isEmpty(name) ? SaragramStrings.get("font_custom") : name;
            default:
                return SaragramStrings.get("font_default");
        }
    }

    public static Typeface loadPreviewTypeface(Context context, int mode) {
        if (context == null || mode == SaragramConfig.FONT_DEFAULT || mode == SaragramConfig.FONT_SYSTEM) {
            return Typeface.DEFAULT;
        }
        try {
            if (mode == SaragramConfig.FONT_CUSTOM) {
                File f = getCustomFontFile(context);
                return f.exists() ? Typeface.createFromFile(f) : Typeface.DEFAULT;
            }
            String asset = getBundledAsset(mode, false);
            return asset != null ? buildCompositeOrSingleTypeface(context, mode, asset, false) : Typeface.DEFAULT;
        } catch (Throwable ignore) {
            return Typeface.DEFAULT;
        }
    }

    public static String getCurrentFontLabel() {
        return getFontLabelForMode(SaragramConfig.getFontMode());
    }
}
