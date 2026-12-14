package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Privately logs and announces incoming Telegram screenshot events (Secret Chats & view-once media).
 */
public final class SaragramScreenshotTracker {

    private static final String PREFS_NAME = "saragram_screenshot_log";
    private static final String KEY_LOG = "events_json";
    private static final int MAX_EVENTS = 60;

    private SaragramScreenshotTracker() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void onIncomingMessage(BaseFragment fragment, int account, MessageObject msg) {
        if (!SaragramConfig.isScreenshotAlertEnabled() || msg == null || msg.messageOwner == null || msg.isOutOwner()) {
            return;
        }
        if (!(msg.messageOwner.action instanceof TLRPC.TL_messageActionScreenshotTaken)) {
            return;
        }
        String who = resolveWho(account, msg);
        logEvent(who, msg.getDialogId());
        String alertText = SaragramStrings.format("screenshot_detected_fmt", who);
        SaragramAccessibility.announce(alertText);
        if (fragment != null) {
            try {
                SaragramUi.showErrorBulletinSafe(fragment, alertText);
            } catch (Throwable ignore) {
            }
        }
    }

    private static String resolveWho(int account, MessageObject msg) {
        long uid = msg.getFromChatId();
        if (uid > 0) {
            TLRPC.User u = MessagesController.getInstance(account).getUser(uid);
            if (u != null) {
                return UserObject.getUserName(u);
            }
        }
        return SaragramStrings.isPersian() ? "طرف مقابل" : "Contact";
    }

    private static void logEvent(String who, long dialogId) {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return;
        }
        try {
            JSONArray prev = new JSONArray(p.getString(KEY_LOG, "[]"));
            JSONObject e = new JSONObject();
            e.put("ts", System.currentTimeMillis());
            e.put("who", who);
            e.put("did", dialogId);
            JSONArray next = new JSONArray();
            next.put(e);
            for (int i = 0; i < Math.min(prev.length(), MAX_EVENTS - 1); i++) {
                next.put(prev.get(i));
            }
            p.edit().putString(KEY_LOG, next.toString()).apply();
        } catch (Throwable ignore) {
        }
    }

    public static void showLogDialog(Context context, BaseFragment fragment) {
        if (context == null) {
            return;
        }
        List<String> rows = new ArrayList<>();
        SharedPreferences p = getPrefs();
        if (p != null) {
            try {
                JSONArray arr = new JSONArray(p.getString(KEY_LOG, "[]"));
                SimpleDateFormat tf = new SimpleDateFormat("HH:mm", Locale.US);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    long ts = o.optLong("ts", 0L);
                    String who = o.optString("who", "");
                    String dateStr = SaragramConfig.isJalaliEnabled()
                            ? JalaliCalendar.formatFullDate(ts)
                            : new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(ts));
                    String timeStr = tf.format(new Date(ts));
                    if (SaragramStrings.isPersian()) timeStr = SaragramStrings.toPersianDigits(timeStr);
                    rows.add(who + " — " + dateStr + " (" + timeStr + ")");
                }
            } catch (Throwable ignore) {
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("screenshot_log_title"));
        builder.setMessage(rows.isEmpty() ? SaragramStrings.get("screenshot_log_empty") : TextUtils.join("\n\n", rows));
        builder.setPositiveButton(SaragramStrings.get("ok"), null);
        if (!rows.isEmpty() && p != null) {
            builder.setNeutralButton(SaragramStrings.get("clear"), (d, w) -> p.edit().remove(KEY_LOG).apply());
        }
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }
}
