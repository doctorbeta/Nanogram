package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;

import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Combines Scheduled Smart DND with VIP Whitelist (#21), Unknown DM Anti-Spam Guard (#22),
 * Local Online Watcher (#27), and Custom Event Audio Cues (#45).
 */
public final class SaragramDndManager {

    private static final String PREFS = "saragram_dnd_watch";
    private static final String KEY_VIP_SET = "vip_dialogs";
    private static final String KEY_WATCH_SET = "online_watch_users";

    private static final Pattern SPAM_LINK_PATTERN = Pattern.compile(
            "(https?://|t\\.me/|@\\w+|\\b(?:bet|casino|vpn|crypto|airdrop|پروکسی|سود|شرط|فیلترشکن)\\b)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Map<Long, Boolean> lastOnlineState = new HashMap<>();
    private static final Map<Long, Long> lastWatchAlertMs = new HashMap<>();

    private SaragramDndManager() {
    }

    private static SharedPreferences prefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isVipDialog(long dialogId) {
        SharedPreferences p = prefs();
        if (p == null) return false;
        Set<String> set = p.getStringSet(KEY_VIP_SET, null);
        return set != null && set.contains(String.valueOf(dialogId));
    }

    public static boolean toggleVipDialog(long dialogId) {
        SharedPreferences p = prefs();
        if (p == null) return false;
        Set<String> set = new HashSet<>();
        Set<String> cur = p.getStringSet(KEY_VIP_SET, null);
        if (cur != null) set.addAll(cur);
        String k = String.valueOf(dialogId);
        boolean added;
        if (set.contains(k)) {
            set.remove(k);
            added = false;
        } else {
            set.add(k);
            added = true;
        }
        p.edit().putStringSet(KEY_VIP_SET, set).apply();
        return added;
    }

    public static boolean isDndSilencingNow(long dialogId) {
        if (!SaragramConfig.isScheduledDndEnabled()) return false;
        if (dialogId != 0 && isVipDialog(dialogId)) return false;
        int start = SaragramConfig.getDndStartHour();
        int end = SaragramConfig.getDndEndHour();
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (start == end) return false;
        if (start < end) {
            return hour >= start && hour < end;
        }
        // Overnight window (e.g., 23:00 -> 07:00)
        return hour >= start || hour < end;
    }

    /**
     * Returns true if an incoming private message looks like unsolicited spam from an unknown sender.
     */
    public static boolean isSuspiciousUnknownDm(int account, long userId, String messageText) {
        if (!SaragramConfig.isUnknownDmGuardEnabled() || userId <= 0 || TextUtils.isEmpty(messageText)) {
            return false;
        }
        try {
            if (ContactsController.getInstance(account).isContact(userId)) {
                return false;
            }
        } catch (Throwable ignore) {
        }
        return SPAM_LINK_PATTERN.matcher(messageText).find();
    }

    public static boolean isWatchingUser(long userId) {
        SharedPreferences p = prefs();
        if (p == null) return false;
        Set<String> set = p.getStringSet(KEY_WATCH_SET, null);
        return set != null && set.contains(String.valueOf(userId));
    }

    public static boolean toggleWatchUser(long userId) {
        SharedPreferences p = prefs();
        if (p == null) return false;
        Set<String> set = new HashSet<>();
        Set<String> cur = p.getStringSet(KEY_WATCH_SET, null);
        if (cur != null) set.addAll(cur);
        String k = String.valueOf(userId);
        boolean added;
        if (set.contains(k)) {
            set.remove(k);
            added = false;
        } else {
            set.add(k);
            added = true;
        }
        p.edit().putStringSet(KEY_WATCH_SET, set).apply();
        return added;
    }

    public static void onUserStatusUpdated(TLRPC.User user) {
        if (!SaragramConfig.isLocalOnlineWatchEnabled() || user == null || user.id <= 0) return;
        if (!isWatchingUser(user.id)) return;
        boolean nowOnline = user.status instanceof TLRPC.TL_userStatusOnline;
        Boolean prev = lastOnlineState.put(user.id, nowOnline);
        if (nowOnline && (prev == null || !prev)) {
            long now = System.currentTimeMillis();
            Long lastAlert = lastWatchAlertMs.get(user.id);
            if (lastAlert != null && (now - lastAlert) < 120_000L) return;
            lastWatchAlertMs.put(user.id, now);
            String name = UserObject.getUserName(user);
            String msg = SaragramStrings.isPersian() ? (name + " آنلاین شد") : (name + " is now online");
            AndroidUtilities.runOnUIThread(() -> {
                playEventTone(EVENT_ONLINE);
                SaragramAccessibility.announce(msg);
                try {
                    SaragramUi.showToastSafe(ApplicationLoader.applicationContext, msg, android.widget.Toast.LENGTH_SHORT);
                } catch (Throwable ignore) {
                }
            });
        }
    }

    public static final int EVENT_SENT = 1;
    public static final int EVENT_RECEIVED = 2;
    public static final int EVENT_ONLINE = 3;

    public static void playEventTone(int eventType) {
        if (!SaragramConfig.isCustomEventSoundsEnabled()) return;
        int tone = eventType == EVENT_SENT ? ToneGenerator.TONE_PROP_BEEP
                : eventType == EVENT_ONLINE ? ToneGenerator.TONE_PROP_ACK
                : ToneGenerator.TONE_PROP_PROMPT;
        new Thread(() -> {
            ToneGenerator tg = null;
            try {
                tg = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55);
                tg.startTone(tone, 65);
                Thread.sleep(95);
            } catch (Throwable ignore) {
            } finally {
                if (tg != null) {
                    try { tg.release(); } catch (Throwable ignore) {}
                }
            }
        }, "SaragramEventTone").start();
    }
}
