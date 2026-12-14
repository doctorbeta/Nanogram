package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Hidden Chats Vault manager: hides chosen dialogs from the main list & search results
 * and opens them only after Biometric/PIN (or empty vault on Decoy PIN).
 */
public final class SaragramHiddenChatsManager {

    private static final String PREFS_NAME = "saragram_hidden_chats";
    private static final String KEY_HIDDEN_IDS = "hidden_dialog_ids";

    private static volatile SharedPreferences prefs;

    private SaragramHiddenChatsManager() {
    }

    private static SharedPreferences getPrefs() {
        if (prefs == null && ApplicationLoader.applicationContext != null) {
            synchronized (SaragramHiddenChatsManager.class) {
                if (prefs == null) {
                    prefs = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
        return prefs;
    }

    public static boolean isHidden(long dialogId) {
        if (!SaragramConfig.isHiddenChatsEnabled() || dialogId == 0) {
            return false;
        }
        SharedPreferences p = getPrefs();
        if (p == null) {
            return false;
        }
        Set<String> set = p.getStringSet(KEY_HIDDEN_IDS, null);
        return set != null && set.contains(String.valueOf(dialogId));
    }

    public static List<Long> getAllHiddenIds() {
        List<Long> out = new ArrayList<>();
        SharedPreferences p = getPrefs();
        if (p == null) {
            return out;
        }
        Set<String> set = p.getStringSet(KEY_HIDDEN_IDS, null);
        if (set == null) {
            return out;
        }
        for (String s : set) {
            try {
                out.add(Long.parseLong(s));
            } catch (NumberFormatException ignore) {
            }
        }
        return out;
    }

    public static void setHidden(long dialogId, boolean hidden) {
        SharedPreferences p = getPrefs();
        if (p == null || dialogId == 0) {
            return;
        }
        Set<String> prev = p.getStringSet(KEY_HIDDEN_IDS, null);
        Set<String> next = prev == null ? new HashSet<>() : new HashSet<>(prev);
        if (hidden) {
            next.add(String.valueOf(dialogId));
        } else {
            next.remove(String.valueOf(dialogId));
        }
        p.edit().putStringSet(KEY_HIDDEN_IDS, next).apply();
        NotificationCenter.getInstance(UserConfig.selectedAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
    }

    public static void toggleHideForChat(BaseFragment fragment, long dialogId) {
        if (fragment == null || fragment.getParentActivity() == null || dialogId == 0) {
            return;
        }
        if (isHidden(dialogId)) {
            setHidden(dialogId, false);
            SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("hidden_chat_unhidden_done"));
            return;
        }
        if (!SaragramChatLockManager.hasPin()) {
            SaragramChatLockManager.promptCreatePin(fragment.getParentActivity(), fragment, () -> {
                setHidden(dialogId, true);
                SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("hidden_chat_hidden_done"));
            });
        } else {
            setHidden(dialogId, true);
            SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("hidden_chat_hidden_done"));
        }
    }

    public static void openVaultFromHost(BaseFragment host) {
        if (host == null || host.getParentActivity() == null) {
            return;
        }
        SaragramChatLockManager.promptVaultUnlock(
                host.getParentActivity(),
                host,
                () -> host.presentFragment(new SaragramHiddenChatsActivity(false)),
                () -> host.presentFragment(new SaragramHiddenChatsActivity(true))
        );
    }
}
