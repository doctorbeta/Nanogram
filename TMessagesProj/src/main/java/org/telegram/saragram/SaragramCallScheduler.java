package org.telegram.saragram;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.voip.VoIPHelper;
import org.telegram.ui.LaunchActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Local 1-on-1 private call scheduler using Saragram's Jalali/Gregorian date-time picker,
 * exact AlarmManager notification with 1-tap Start Call, and optional reminder message.
 */
public final class SaragramCallScheduler {

    private static final String PREFS_NAME = "saragram_scheduled_calls";
    private static final String KEY_ITEMS = "calls_json";

    public static final String EXTRA_CALL_ID = "saragram_call_id";
    public static final String EXTRA_CALL_ACCOUNT = "saragram_call_account";
    public static final String EXTRA_CALL_USER_ID = "saragram_call_user_id";
    public static final String EXTRA_CALL_USER_NAME = "saragram_call_user_name";
    public static final String EXTRA_CALL_VIDEO = "saragram_call_video";
    public static final String EXTRA_CALL_OPEN_CHAT_ONLY = "saragram_call_open_chat_only";

    public static final class ScheduledCall {
        public final int id;
        public final int account;
        public final long userId;
        public final String userName;
        public final boolean video;
        public final long triggerAtMs;

        public ScheduledCall(int id, int account, long userId, String userName, boolean video, long triggerAtMs) {
            this.id = id;
            this.account = account;
            this.userId = userId;
            this.userName = userName == null ? "" : userName;
            this.video = video;
            this.triggerAtMs = triggerAtMs;
        }
    }

    private SaragramCallScheduler() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static List<ScheduledCall> getAllActive() {
        List<ScheduledCall> out = new ArrayList<>();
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
                if (trig > now - 60_000L) {
                    out.add(new ScheduledCall(
                            o.optInt("id", 0),
                            o.optInt("acc", 0),
                            o.optLong("uid", 0L),
                            o.optString("name", ""),
                            o.optBoolean("vid", false),
                            trig
                    ));
                }
            }
        } catch (Throwable ignore) {
        }
        out.sort((a, b) -> Long.compare(a.triggerAtMs, b.triggerAtMs));
        return out;
    }

    private static void saveAll(List<ScheduledCall> items) {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return;
        }
        JSONArray arr = new JSONArray();
        for (ScheduledCall c : items) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", c.id);
                o.put("acc", c.account);
                o.put("uid", c.userId);
                o.put("name", c.userName);
                o.put("vid", c.video);
                o.put("t", c.triggerAtMs);
                arr.put(o);
            } catch (Throwable ignore) {
            }
        }
        p.edit().putString(KEY_ITEMS, arr.toString()).apply();
    }

    public static void showScheduleDialog(Context context, BaseFragment fragment, int account, TLRPC.User user) {
        if (context == null || user == null) {
            return;
        }
        final String displayName = UserObject.getUserName(user);
        final Calendar defCal = Calendar.getInstance();
        defCal.add(Calendar.MINUTE, 15);
        final boolean useJalali = SaragramConfig.isJalaliEnabled();

        ScrollView scroll = new ScrollView(context);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(18);
        root.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));
        scroll.addView(root);

        // Call type selector: Voice / Video
        RadioGroup typeGroup = new RadioGroup(context);
        typeGroup.setOrientation(LinearLayout.HORIZONTAL);
        RadioButton voiceRadio = new RadioButton(context);
        voiceRadio.setId(1001);
        voiceRadio.setText(SaragramStrings.get("call_schedule_voice"));
        voiceRadio.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        voiceRadio.setChecked(true);
        RadioButton videoRadio = new RadioButton(context);
        videoRadio.setId(1002);
        videoRadio.setText(SaragramStrings.get("call_schedule_video"));
        videoRadio.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        typeGroup.addView(voiceRadio, rlp);
        typeGroup.addView(videoRadio, rlp);
        root.addView(typeGroup);

        // Date row (Jalali or Gregorian)
        LinearLayout dateRow = new LinearLayout(context);
        dateRow.setOrientation(LinearLayout.HORIZONTAL);
        dateRow.setGravity(Gravity.CENTER);
        dateRow.setPadding(0, AndroidUtilities.dp(8), 0, AndroidUtilities.dp(4));

        NumberPicker yearPicker = new NumberPicker(context);
        NumberPicker monthPicker = new NumberPicker(context);
        NumberPicker dayPicker = new NumberPicker(context);

        if (useJalali) {
            int[] today = JalaliCalendar.fromMillis(defCal.getTimeInMillis());
            yearPicker.setMinValue(today[0]);
            yearPicker.setMaxValue(today[0] + 2);
            yearPicker.setValue(today[0]);
            yearPicker.setContentDescription(SaragramStrings.get("jalali_year"));

            String[] months = JalaliCalendar.getMonthNames();
            monthPicker.setMinValue(1);
            monthPicker.setMaxValue(12);
            monthPicker.setDisplayedValues(months);
            monthPicker.setValue(today[1]);
            monthPicker.setContentDescription(SaragramStrings.get("jalali_month"));

            dayPicker.setMinValue(1);
            dayPicker.setMaxValue(today[1] <= 6 ? 31 : 30);
            dayPicker.setValue(Math.min(today[2], dayPicker.getMaxValue()));
            dayPicker.setContentDescription(SaragramStrings.get("jalali_day"));

            monthPicker.setOnValueChangedListener((p, o, n) -> {
                int maxDay = n <= 6 ? 31 : (n == 12 ? 29 : 30);
                dayPicker.setMaxValue(maxDay);
            });
        } else {
            int gy = defCal.get(Calendar.YEAR);
            int gm = defCal.get(Calendar.MONTH) + 1;
            int gd = defCal.get(Calendar.DAY_OF_MONTH);
            yearPicker.setMinValue(gy);
            yearPicker.setMaxValue(gy + 2);
            yearPicker.setValue(gy);
            yearPicker.setContentDescription(SaragramStrings.get("jalali_year"));

            monthPicker.setMinValue(1);
            monthPicker.setMaxValue(12);
            monthPicker.setValue(gm);
            monthPicker.setContentDescription(SaragramStrings.get("jalali_month"));

            dayPicker.setMinValue(1);
            dayPicker.setMaxValue(defCal.getActualMaximum(Calendar.DAY_OF_MONTH));
            dayPicker.setValue(gd);
            dayPicker.setContentDescription(SaragramStrings.get("jalali_day"));

            monthPicker.setOnValueChangedListener((p, o, n) -> {
                Calendar tmp = Calendar.getInstance();
                tmp.set(yearPicker.getValue(), n - 1, 1);
                dayPicker.setMaxValue(tmp.getActualMaximum(Calendar.DAY_OF_MONTH));
            });
        }

        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        dateRow.addView(dayPicker, plp);
        dateRow.addView(monthPicker, plp);
        dateRow.addView(yearPicker, plp);
        root.addView(dateRow);

        // Time row (Hour : Minute)
        LinearLayout timeRow = new LinearLayout(context);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        timeRow.setGravity(Gravity.CENTER);
        timeRow.setPadding(0, AndroidUtilities.dp(4), 0, AndroidUtilities.dp(8));

        NumberPicker hourPicker = new NumberPicker(context);
        hourPicker.setMinValue(0);
        hourPicker.setMaxValue(23);
        hourPicker.setValue(defCal.get(Calendar.HOUR_OF_DAY));
        hourPicker.setFormatter(val -> String.format(Locale.US, "%02d", val));
        hourPicker.setContentDescription(SaragramStrings.get("call_schedule_hour"));

        TextView colon = new TextView(context);
        colon.setText(" : ");
        colon.setTextSize(20);
        colon.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        colon.setImportantForAccessibility(TextView.IMPORTANT_FOR_ACCESSIBILITY_NO);

        NumberPicker minutePicker = new NumberPicker(context);
        minutePicker.setMinValue(0);
        minutePicker.setMaxValue(59);
        minutePicker.setValue(defCal.get(Calendar.MINUTE));
        minutePicker.setFormatter(val -> String.format(Locale.US, "%02d", val));
        minutePicker.setContentDescription(SaragramStrings.get("call_schedule_minute"));

        timeRow.addView(hourPicker, plp);
        timeRow.addView(colon);
        timeRow.addView(minutePicker, plp);
        root.addView(timeRow);

        // Optional checkbox to notify contact with a reminder message
        CheckBox sendReminderCheck = new CheckBox(context);
        sendReminderCheck.setText(SaragramStrings.get("call_schedule_send_reminder"));
        sendReminderCheck.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        sendReminderCheck.setChecked(false);
        root.addView(sendReminderCheck);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("call_schedule_title") + (TextUtils.isEmpty(displayName) ? "" : (" — " + displayName)));
        builder.setView(scroll);
        builder.setPositiveButton(SaragramStrings.get("call_schedule_confirm"), (d, w) -> {
            Calendar target = Calendar.getInstance();
            if (useJalali) {
                long dayStart = JalaliCalendar.toMillis(yearPicker.getValue(), monthPicker.getValue(), dayPicker.getValue());
                target.setTimeInMillis(dayStart);
            } else {
                target.set(Calendar.YEAR, yearPicker.getValue());
                target.set(Calendar.MONTH, monthPicker.getValue() - 1);
                target.set(Calendar.DAY_OF_MONTH, dayPicker.getValue());
            }
            target.set(Calendar.HOUR_OF_DAY, hourPicker.getValue());
            target.set(Calendar.MINUTE, minutePicker.getValue());
            target.set(Calendar.SECOND, 0);
            target.set(Calendar.MILLISECOND, 0);

            long triggerMs = target.getTimeInMillis();
            if (triggerMs <= System.currentTimeMillis() + 10_000L) {
                String err = SaragramStrings.get("call_schedule_past_error");
                if (fragment != null) {
                    SaragramUi.showErrorBulletinSafe(fragment, err);
                }
                SaragramAccessibility.announce(err);
                return;
            }
            boolean isVideo = videoRadio.isChecked();
            boolean sendReminder = sendReminderCheck.isChecked();
            scheduleCall(context, fragment, account, user.id, displayName, isVideo, triggerMs, sendReminder);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    public static void scheduleCall(Context context, BaseFragment fragment, int account, long userId, String userName,
                                    boolean video, long triggerAtMs, boolean sendReminderMsg) {
        if (context == null || userId <= 0) {
            return;
        }
        int id = (int) ((System.currentTimeMillis() & 0x7FFFFFFF) ^ ((int) userId * 17));
        ScheduledCall item = new ScheduledCall(id, account, userId, userName, video, triggerAtMs);
        List<ScheduledCall> all = getAllActive();
        all.add(item);
        saveAll(all);

        Intent intent = new Intent(context, SaragramCallAlarmReceiver.class);
        intent.putExtra(EXTRA_CALL_ID, id);
        intent.putExtra(EXTRA_CALL_ACCOUNT, account);
        intent.putExtra(EXTRA_CALL_USER_ID, userId);
        intent.putExtra(EXTRA_CALL_USER_NAME, item.userName);
        intent.putExtra(EXTRA_CALL_VIDEO, video);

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

        String formattedTime = formatCallTime(triggerAtMs);
        if (sendReminderMsg) {
            try {
                String callTypeStr = SaragramStrings.get(video ? "call_schedule_video" : "call_schedule_voice");
                String msgText = SaragramStrings.format("call_schedule_reminder_msg_fmt", callTypeStr, formattedTime);
                SendMessagesHelper.getInstance(account).sendMessage(
                        SendMessagesHelper.SendMessageParams.of(msgText, userId)
                );
            } catch (Throwable ignore) {
            }
        }

        String doneMsg = SaragramStrings.format("call_schedule_done_fmt", item.userName, formattedTime);
        if (fragment != null) {
            SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, doneMsg);
        }
        SaragramAccessibility.announce(doneMsg);
    }

    public static void cancelCall(Context context, int id) {
        List<ScheduledCall> all = getAllActive();
        List<ScheduledCall> keep = new ArrayList<>();
        for (ScheduledCall c : all) {
            if (c.id != id) {
                keep.add(c);
            }
        }
        saveAll(keep);
        if (context != null) {
            try {
                Intent intent = new Intent(context, SaragramCallAlarmReceiver.class);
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
        List<ScheduledCall> all = getAllActive();
        List<ScheduledCall> keep = new ArrayList<>();
        for (ScheduledCall c : all) {
            if (c.id != id) {
                keep.add(c);
            }
        }
        saveAll(keep);
    }

    public static void handleLaunchIntent(LaunchActivity activity, int account, long userId, boolean video, boolean openChatOnly) {
        if (activity == null || userId <= 0) {
            return;
        }
        Bundle args = new Bundle();
        args.putLong("user_id", userId);
        activity.presentFragment(new ChatActivity(args));
        if (openChatOnly) {
            return;
        }
        AndroidUtilities.runOnUIThread(() -> {
            try {
                TLRPC.User user = MessagesController.getInstance(account).getUser(userId);
                if (user != null) {
                    TLRPC.UserFull userFull = MessagesController.getInstance(account).getUserFull(userId);
                    boolean canVideo = userFull != null ? userFull.video_calls_available : video;
                    VoIPHelper.startCall(user, video, canVideo, activity, userFull, AccountInstance.getInstance(account));
                }
            } catch (Throwable ignore) {
            }
        }, 400);
    }

    public static String formatCallTime(long ms) {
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
