package org.telegram.saragram;

import android.graphics.Color;

import org.telegram.ui.ActionBar.Theme;

/**
 * Forces pure pitch-black (#000000) surfaces on dark themes when AMOLED Pitch-Black mode is active.
 */
public final class SaragramAmoledTheme {

    private static final int PURE_BLACK = Color.BLACK;
    private static final int NEAR_BLACK_SURFACE = 0xFF0A0A0D;
    private static final int SUBTLE_DIVIDER = 0xFF18181F;

    private SaragramAmoledTheme() {
    }

    public static int maybeOverrideColor(int key, int original) {
        if (SaragramThemeStudio.isActive()) {
            return SaragramThemeStudio.maybeOverrideColor(key, original);
        }
        if (!SaragramConfig.isAmoledPitchBlack() || !Theme.isCurrentThemeDark()) {
            return original;
        }
        if (key == Theme.key_windowBackgroundWhite
                || key == Theme.key_windowBackgroundGray
                || key == Theme.key_actionBarDefault
                || key == Theme.key_chats_actionBackground
                || key == Theme.key_chat_messagePanelBackground
                || key == Theme.key_dialogBackground
                || key == Theme.key_dialogBackgroundGray
                || key == Theme.key_chat_wallpaper
                || key == Theme.key_profile_actionBackground) {
            return PURE_BLACK;
        }
        if (key == Theme.key_chat_inBubble
                || key == Theme.key_actionBarDefaultSubmenuBackground
                || key == Theme.key_chats_pinnedOverlay) {
            return NEAR_BLACK_SURFACE;
        }
        if (key == Theme.key_divider || key == Theme.key_windowBackgroundGrayShadow) {
            return SUBTLE_DIVIDER;
        }
        return original;
    }
}
