package org.telegram.saragram;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Local message reminder alarm manager: schedules offline AlarmManager reminders pointing straight back to a message.
 */
public final class SaragramReminderManager {

    private static final String PREFS_NAME = "saragram_reminders";
    private static final String KEY_ITEMS = "reminders_json";

    public static final String EXTRA_REMINDER_ID = "saragram_reminder_id";
    public static final String EXTRA_DIALOG_ID = "saragram_reminder_dialog_id";
    public static final String EXTRA_MSG_ID = "saragram_reminder_msg_id";
    public static final String EXTRA_ACCOUNT = "saragram_reminder_account";
    public static final String EXTRA_CHAT_TITLE = "saragram_reminder_chat_title";
    public static final String EXTRA_SNIPPET = "saragram_reminder_snippet";

    public static final class ReminderItem {
        public final int id;
        public final int account;
        public final long dialogId;
        public final int msgId;
        public final long triggerAtMs;
        public final String chatTitle;
        public final String snippet;

        public ReminderItem(int id, int account, long dialogId, int msgId, long triggerAtMs, String chatTitle, String snippet) {
            this.id = id;
            this.account = account;
            this.dialogId = dialogId;
            this.msgId = msgId;
            this.triggerAtMs = triggerAtMs;
            this.chatTitle = chatTitle == null ? "" : chatTitle;
            this.snippet = snippet == null ? "" : snippet;
        }
    }

    private SaragramReminderManager() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static List<ReminderItem> getAllActive() {
        List<ReminderItem> out = new ArrayList<>();
        SharedPreferences p = getPrefs();
        if (p == null) {
            return out;
        }
        long now = System.currentTimeMillis();
        try {
            JSONArray arr = new JSONArray(p.getString(KEY_ITEMS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                long trig = o.optLong("t", 0L);
                if (trig > now - 60000L) {
                    out.add(new ReminderItem(
                            o.optInt("id", 0),
                            o.optInt("acc", 0),
                            o.optLong("did", 0L),
                            o.optInt("mid", 0),
                            trig,
                            o.optString("ct", ""),
                            o.optString("sn", "")
                    ));
                }
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    private static void saveAll(List<ReminderItem> items) {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return;
        }
        JSONArray arr = new JSONArray();
        for (ReminderItem r : items) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("acc", r.account);
                o.put("did", r.dialogId);
                o.put("mid", r.msgId);
                o.put("t", r.triggerAtMs);
                o.put("ct", r.chatTitle);
                o.put("sn", r.snippet);
                arr.put(o);
            } catch (Throwable ignore) {
            }
        }
        p.edit().putString(KEY_ITEMS, arr.toString()).apply();
    }

    public static void showReminderPicker(Context context, BaseFragment fragment, int account, long dialogId, String chatTitle, MessageObject msg) {
        if (context == null || msg == null) {
            return;
        }
        String snippet = "";
        if (!TextUtils.isEmpty(msg.messageText)) {
            snippet = msg.messageText.toString().replace('\n', ' ').trim();
        } else if (!TextUtils.isEmpty(msg.caption)) {
            snippet = msg.caption.toString().replace('\n', ' ').trim();
        } else {
            snippet = "#" + msg.getId();
        }
        if (snippet.length() > 110) {
            snippet = snippet.substring(0, 110) + "…";
        }
        final String finalSnippet = snippet;

        String[] options = new String[]{
                SaragramStrings.get("reminder_15m"),
                SaragramStrings.get("reminder_30m"),
                SaragramStrings.get("reminder_1h"),
                SaragramStrings.get("reminder_3h"),
                SaragramStrings.get("reminder_tomorrow"),
                SaragramStrings.get("reminder_custom_min")
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("reminder_set_action"));
        builder.setItems(options, (d, which) -> {
            long now = System.currentTimeMillis();
            long targetMs;
            if (which == 0) {
                targetMs = now + 15L * 60_000L;
            } else if (which == 1) {
                targetMs = now + 30L * 60_000L;
            } else if (which == 2) {
                targetMs = now + 60L * 60_000L;
            } else if (which == 3) {
                targetMs = now + 180L * 60_000L;
            } else if (which == 4) {
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_YEAR, 1);
                cal.set(Calendar.HOUR_OF_DAY, 9);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                targetMs = cal.getTimeInMillis();
            } else {
                promptCustomMinutes(context, fragment, account, dialogId, chatTitle, msg.getId(), finalSnippet);
                return;
            }
            scheduleReminder(context, fragment, account, dialogId, msg.getId(), targetMs, chatTitle, finalSnippet);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static void promptCustomMinutes(Context context, BaseFragment fragment, int account, long dialogId, String chatTitle, int msgId, String snippet) {
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(SaragramStrings.get("reminder_custom_hint"));
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(input, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 24, 8, 24, 0));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("reminder_custom_min"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("ok"), (d, w) -> {
            try {
                long mins = Long.parseLong(input.getText() != null ? input.getText().toString().trim() : "0");
                if (mins >= 1 && mins <= 43200) {
                    scheduleReminder(context, fragment, account, dialogId, msgId, System.currentTimeMillis() + mins * 60_000L, chatTitle, snippet);
                }
            } catch (NumberFormatException ignore) {
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    public static void scheduleReminder(Context context, BaseFragment fragment, int account, long dialogId, int msgId, long triggerAtMs, String chatTitle, String snippet) {
        if (context == null) {
            return;
        }
        int id = (int) ((System.currentTimeMillis() & 0x7FFFFFFF) ^ (msgId * 31));
        ReminderItem item = new ReminderItem(id, account, dialogId, msgId, triggerAtMs, chatTitle, snippet);
        List<ReminderItem> all = getAllActive();
        all.add(0, item);
        saveAll(all);

        Intent intent = new Intent(context, SaragramReminderReceiver.class);
        intent.putExtra(EXTRA_REMINDER_ID, id);
        intent.putExtra(EXTRA_ACCOUNT, account);
        intent.putExtra(EXTRA_DIALOG_ID, dialogId);
        intent.putExtra(EXTRA_MSG_ID, msgId);
        intent.putExtra(EXTRA_CHAT_TITLE, item.chatTitle);
        intent.putExtra(EXTRA_SNIPPET, item.snippet);

        PendingIntent pi = PendingIntent.getBroadcast(
                context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
                }
            }
        } catch (Throwable ignore) {
        }

        String formatted = formatTriggerTime(triggerAtMs);
        String msg = SaragramStrings.format("reminder_scheduled_fmt", formatted);
        if (fragment != null) {
            SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, msg);
        }
        SaragramAccessibility.announce(msg);
    }

    public static void cancelReminder(Context context, int id) {
        List<ReminderItem> all = getAllActive();
        List<ReminderItem> keep = new ArrayList<>();
        for (ReminderItem r : all) {
            if (r.id != id) {
                keep.add(r);
            }
        }
        saveAll(keep);
        if (context != null) {
            try {
                Intent intent = new Intent(context, SaragramReminderReceiver.class);
                PendingIntent pi = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
                AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
                if (am != null && pi != null) {
                    am.cancel(pi);
                }
            } catch (Throwable ignore) {
            }
        }
    }

    public static void removeFired(int id) {
        List<ReminderItem> all = getAllActive();
        List<ReminderItem> keep = new ArrayList<>();
        for (ReminderItem r : all) {
            if (r.id != id) {
                keep.add(r);
            }
        }
        saveAll(keep);
    }

    public static String formatTriggerTime(long ms) {
        String datePart = SaragramConfig.isJalaliEnabled()
                ? JalaliCalendar.formatDayMonth(ms)
                : new SimpleDateFormat("MMM d", Locale.US).format(new Date(ms));
        String timePart = new SimpleDateFormat("HH:mm", Locale.US).format(new Date(ms));
        if (SaragramStrings.isPersian()) {
            timePart = SaragramStrings.toPersianDigits(timePart);
        }
        return datePart + " " + timePart;
    }
}
