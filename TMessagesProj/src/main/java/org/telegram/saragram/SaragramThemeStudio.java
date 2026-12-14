package org.telegram.saragram;

import android.app.Activity;
import android.graphics.Color;

import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.Theme;

/**
 * Ready-made designer chat themes (Blue & Black, Royal Crimson, Emerald, Violet, AMOLED Gold,
 * Ocean, Midnight Navy, Rose Gold) plus full Custom Bubble/Header/Background color overrides.
 * Defaults to PRESET_DEFAULT (0 = untouched Telegram theme).
 */
public final class SaragramThemeStudio {

    public static final int PRESET_DEFAULT = 0;
    public static final int PRESET_BLUE_BLACK = 1;
    public static final int PRESET_CRIMSON = 2;
    public static final int PRESET_EMERALD = 3;
    public static final int PRESET_VIOLET = 4;
    public static final int PRESET_AMOLED_GOLD = 5;
    public static final int PRESET_OCEAN = 6;
    public static final int PRESET_NAVY = 7;
    public static final int PRESET_ROSE_GOLD = 8;
    public static final int PRESET_CUSTOM = 9;

    public static final class Palette {
        public final int id;
        public final String nameFa;
        public final String nameEn;
        public final int outBubble;
        public final int inBubble;
        public final int header;
        public final int chatBg;

        public Palette(int id, String nameFa, String nameEn, int outBubble, int inBubble, int header, int chatBg) {
            this.id = id;
            this.nameFa = nameFa;
            this.nameEn = nameEn;
            this.outBubble = outBubble;
            this.inBubble = inBubble;
            this.header = header;
            this.chatBg = chatBg;
        }
    }

    public static final Palette[] PRESETS = new Palette[]{
            new Palette(PRESET_BLUE_BLACK, "آبی و مشکی (پیام من آبی، پیام طرف مشکی)", "Blue & Black",
                    0xFF1D63ED, 0xFF161920, 0xFF0F172A, 0xFF090C12),
            new Palette(PRESET_CRIMSON, "زرشکی سلطنتی (زرشکی و مشکی مخملی)", "Royal Crimson",
                    0xFF8F1D3E, 0xFF1E1318, 0xFF5B1026, 0xFF11090D),
            new Palette(PRESET_EMERALD, "زمردی شب (سبز زمردی و تیره)", "Night Emerald",
                    0xFF0F7657, 0xFF131E1B, 0xFF094D38, 0xFF08110E),
            new Palette(PRESET_VIOLET, "بنفش کهکشانی (بنفش و ذغالی)", "Cosmic Violet",
                    0xFF6633B3, 0xFF1B1626, 0xFF401D78, 0xFF0E0B16),
            new Palette(PRESET_AMOLED_GOLD, "طلایی آمولد (طلایی روی مشکی مطلق)", "AMOLED Gold",
                    0xFF966A12, 0xFF15130D, 0xFF1B1506, 0xFF000000),
            new Palette(PRESET_OCEAN, "اقیانوسی (فیروزه‌ای و شب)", "Deep Ocean",
                    0xFF0E7490, 0xFF101D24, 0xFF084C61, 0xFF071218),
            new Palette(PRESET_NAVY, "سرمه‌ای کلاسیک (سرمه‌ای و آبی شب)", "Midnight Navy",
                    0xFF1E40AF, 0xFF151E32, 0xFF172554, 0xFF0A1020),
            new Palette(PRESET_ROSE_GOLD, "رزگلد و شرابی (رزگلد روی تیره گرم)", "Rose Gold",
                    0xFFAD4D6E, 0xFF22171C, 0xFF6F2A43, 0xFF140D11),
    };

    private static int cachedBgColor = 0;
    private static android.graphics.drawable.ColorDrawable cachedBgDrawable;

    private SaragramThemeStudio() {
    }

    public static android.graphics.drawable.Drawable getCachedBackgroundDrawable() {
        Palette pal = getActivePalette();
        if (pal == null) {
            return null;
        }
        if (cachedBgDrawable == null || cachedBgColor != pal.chatBg) {
            cachedBgColor = pal.chatBg;
            cachedBgDrawable = new android.graphics.drawable.ColorDrawable(pal.chatBg);
        }
        return cachedBgDrawable;
    }

    public static boolean isActive() {
        return SaragramConfig.getChatThemePreset() != PRESET_DEFAULT;
    }

    public static Palette getActivePalette() {
        int preset = SaragramConfig.getChatThemePreset();
        if (preset == PRESET_DEFAULT) {
            return null;
        }
        if (preset == PRESET_CUSTOM) {
            return new Palette(
                    PRESET_CUSTOM,
                    "تم شخصی‌سازی‌شده",
                    "Custom Theme",
                    SaragramConfig.getCustomThemeOutBubble(),
                    SaragramConfig.getCustomThemeInBubble(),
                    SaragramConfig.getCustomThemeHeader(),
                    SaragramConfig.getCustomThemeChatBg()
            );
        }
        for (Palette p : PRESETS) {
            if (p.id == preset) {
                return p;
            }
        }
        return null;
    }

    public static String getCurrentThemeLabel() {
        int preset = SaragramConfig.getChatThemePreset();
        boolean fa = SaragramStrings.isPersian();
        if (preset == PRESET_DEFAULT) {
            return fa ? "پیش‌فرض تلگرام" : "Telegram Default";
        }
        if (preset == PRESET_CUSTOM) {
            return fa ? "تم شخصی‌سازی‌شده" : "Custom Theme";
        }
        for (Palette p : PRESETS) {
            if (p.id == preset) {
                return fa ? p.nameFa : p.nameEn;
            }
        }
        return fa ? "پیش‌فرض تلگرام" : "Telegram Default";
    }

    public static void applyLiveRefresh(Activity activity) {
        try {
            if (activity != null) {
                Theme.reloadAllResources(activity);
            }
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
        } catch (Throwable ignore) {
        }
    }

    public static int maybeOverrideColor(int key, int original) {
        Palette pal = getActivePalette();
        if (pal == null) {
            return original;
        }

        // Outgoing bubble (my messages) + kill default gradient so our solid accent shines cleanly
        if (key == Theme.key_chat_outBubble) {
            return pal.outBubble;
        }
        if (key == Theme.key_chat_outBubbleGradient1
                || key == Theme.key_chat_outBubbleGradient2
                || key == Theme.key_chat_outBubbleGradient3
                || key == Theme.key_chat_outBubbleGradientAnimated) {
            return 0;
        }
        if (key == Theme.key_chat_outBubbleSelected) {
            return adjustBrightness(pal.outBubble, isDark(pal.outBubble) ? 1.18f : 0.88f);
        }
        if (key == Theme.key_chat_messageTextOut) {
            return isDark(pal.outBubble) ? 0xFFFFFFFF : 0xFF111827;
        }
        if (key == Theme.key_chat_outTimeText
                || key == Theme.key_chat_outSentCheck
                || key == Theme.key_chat_outSentCheckRead
                || key == Theme.key_chat_outReplyNameText
                || key == Theme.key_chat_outReplyMessageText
                || key == Theme.key_chat_outReplyLine) {
            return isDark(pal.outBubble) ? 0xD9FFFFFF : 0xCC1F2937;
        }
        if (key == Theme.key_chat_messageLinkOut) {
            return isDark(pal.outBubble) ? 0xFFE0F2FE : 0xFF1D4ED8;
        }

        // Incoming bubble (other person's messages)
        if (key == Theme.key_chat_inBubble) {
            return pal.inBubble;
        }
        if (key == Theme.key_chat_inBubbleSelected) {
            return adjustBrightness(pal.inBubble, isDark(pal.inBubble) ? 1.22f : 0.90f);
        }
        if (key == Theme.key_chat_messageTextIn) {
            return isDark(pal.inBubble) ? 0xFFF3F4F6 : 0xFF111827;
        }
        if (key == Theme.key_chat_inTimeText
                || key == Theme.key_chat_inReplyMessageText) {
            return isDark(pal.inBubble) ? 0xB8E5E7EB : 0xB84B5563;
        }
        if (key == Theme.key_chat_inReplyLine
                || key == Theme.key_chat_inReplyNameText
                || key == Theme.key_chat_messageLinkIn) {
            return ensureReadableAccent(pal.outBubble, pal.inBubble);
        }

        // Action bar / header
        if (key == Theme.key_actionBarDefault) {
            return pal.header;
        }
        if (key == Theme.key_actionBarDefaultTitle
                || key == Theme.key_actionBarDefaultIcon) {
            return isDark(pal.header) ? 0xFFFFFFFF : 0xFF111827;
        }
        if (key == Theme.key_actionBarDefaultSubtitle) {
            return isDark(pal.header) ? 0xCCFFFFFF : 0xCC374151;
        }

        // Chat background & input panel
        if (key == Theme.key_chat_wallpaper
                || key == Theme.key_chat_wallpaper_gradient_to1
                || key == Theme.key_chat_wallpaper_gradient_to2
                || key == Theme.key_chat_wallpaper_gradient_to3) {
            return pal.chatBg;
        }
        if (key == Theme.key_chat_messagePanelBackground) {
            return adjustBrightness(pal.chatBg, isDark(pal.chatBg) ? 1.35f : 0.96f);
        }
        if (key == Theme.key_chat_messagePanelText) {
            int panelBg = adjustBrightness(pal.chatBg, isDark(pal.chatBg) ? 1.35f : 0.96f);
            return isDark(panelBg) ? 0xFFF3F4F6 : 0xFF111827;
        }
        if (key == Theme.key_chats_actionBackground) {
            return pal.outBubble;
        }

        return original;
    }

    public static boolean isDark(int color) {
        double lum = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
        return lum < 0.55;
    }

    private static int adjustBrightness(int color, float factor) {
        int r = Math.min(255, Math.max(0, Math.round(Color.red(color) * factor)));
        int g = Math.min(255, Math.max(0, Math.round(Color.green(color) * factor)));
        int b = Math.min(255, Math.max(0, Math.round(Color.blue(color) * factor)));
        return Color.argb(255, r, g, b);
    }

    private static int ensureReadableAccent(int accent, int bg) {
        if (isDark(bg) && isDark(accent)) {
            int r = Math.min(255, Color.red(accent) + 95);
            int g = Math.min(255, Color.green(accent) + 95);
            int b = Math.min(255, Color.blue(accent) + 95);
            return Color.argb(255, r, g, b);
        }
        return accent;
    }
}
