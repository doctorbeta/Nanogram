package org.telegram.saragram;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Saragram 2.1.0 Chat & Messaging Pro Tools (Features #1-#10, all strictly opt-in / default OFF).
 */
public final class SaragramChatProTools {

    private static final String PREFS = "saragram_chat_pro";
    private static final Pattern CARD_RE = Pattern.compile("(?:\\d[ -]?){16}");
    private static final Pattern IBAN_RE = Pattern.compile("\\bIR\\d{24}\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern OTP_RE = Pattern.compile("(?<!\\d)(\\d{4,8})(?!\\d)");
    private static final Pattern TRACK_RE = Pattern.compile("(?<!\\d)(\\d{14,24})(?!\\d)");

    private SaragramChatProTools() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // --- Feature #1: Recurring Scheduled Messages (Daily / Weekly / Monthly) ---

    public static void showRecurringMessageDialog(Activity activity, BaseFragment fragment, int account, long dialogId) {
        if (!SaragramUi.isActivityUsable(activity) || dialogId == 0) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText msgInput = SaragramUi.addLabeledInput(box, activity,
                fa ? "متن پیام تکرارشونده:" : "Recurring message text:",
                fa ? "پیامی که خودکار ارسال شود..." : "Message to send automatically...",
                InputType.TYPE_CLASS_TEXT, true);

        final int[] intervalDays = new int[]{1};
        String[] periods = fa
                ? new String[]{"هر روز (روزانه)", "هر هفته (۷ روز)", "هر ماه (۳۰ روز)"}
                : new String[]{"Daily (1 day)", "Weekly (7 days)", "Monthly (30 days)"};
        final int[] daysMap = new int[]{1, 7, 30};

        android.widget.RadioGroup rg = new android.widget.RadioGroup(activity);
        rg.setOrientation(android.widget.RadioGroup.VERTICAL);
        rg.setPadding(0, AndroidUtilities.dp(10), 0, 0);
        int txtColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack);
        for (int i = 0; i < periods.length; i++) {
            final int idx = i;
            android.widget.RadioButton rb = new android.widget.RadioButton(activity);
            rb.setId(android.view.View.generateViewId());
            rb.setText(periods[i]);
            rb.setTextColor(txtColor);
            rb.setChecked(i == 0);
            rb.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) intervalDays[0] = daysMap[idx];
            });
            rg.addView(rb);
        }
        box.addView(rg);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "ارسال زمان‌بندی‌شده تکرارشونده" : "Recurring Scheduled Message");
        b.setView(box);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            String text = msgInput.getText() != null ? msgInput.getText().toString().trim() : "";
            if (TextUtils.isEmpty(text)) return;
            scheduleRecurring(activity, fragment, account, dialogId, text, intervalDays[0]);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    public static void scheduleRecurring(Context context, BaseFragment fragment, int account, long dialogId, String text, int everyDays) {
        if (context == null || dialogId == 0 || TextUtils.isEmpty(text)) return;
        int id = (int) (System.currentTimeMillis() & 0x7FFFFFFF);
        long intervalMs = Math.max(1, everyDays) * 24L * 60L * 60L * 1000L;
        long nextTrigger = System.currentTimeMillis() + intervalMs;
        try {
            SharedPreferences p = getPrefs();
            if (p != null) {
                JSONArray arr = new JSONArray(p.getString("recurring_json", "[]"));
                JSONObject o = new JSONObject();
                o.put("id", id);
                o.put("acc", account);
                o.put("did", dialogId);
                o.put("text", text);
                o.put("days", everyDays);
                o.put("next", nextTrigger);
                arr.put(o);
                p.edit().putString("recurring_json", arr.toString()).apply();
            }
            armRecurringAlarm(context, id, account, dialogId, text, everyDays, nextTrigger);
            SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, SaragramStrings.isPersian()
                    ? ("ارسال خودکار هر " + everyDays + " روز تنظیم شد.")
                    : ("Recurring message scheduled every " + everyDays + " day(s)."));
        } catch (Throwable ignore) {
        }
    }

    public static void armRecurringAlarm(Context context, int id, int account, long dialogId, String text, int everyDays, long triggerMs) {
        try {
            Intent intent = new Intent(context, SaragramRecurringMsgReceiver.class);
            intent.putExtra("id", id);
            intent.putExtra("acc", account);
            intent.putExtra("did", dialogId);
            intent.putExtra("text", text);
            intent.putExtra("days", everyDays);
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi);
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, triggerMs, pi);
                }
            }
        } catch (Throwable ignore) {
        }
    }

    // --- Feature #2: Advanced Combined Chat Filter (Sender + Jalali Date + Media Type) ---

    public static void showCombinedChatFilterDialog(Activity activity, BaseFragment fragment, int account, List<MessageObject> loadedMessages, JumpCallback onJump) {
        if (!SaragramUi.isActivityUsable(activity) || loadedMessages == null || loadedMessages.isEmpty()) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText keywordIn = SaragramUi.addLabeledInput(box, activity,
                fa ? "کلمه یا نام فرستنده (اختیاری):" : "Keyword or sender name (optional):",
                fa ? "مثلاً علی یا فاکتور..." : "e.g. Ali or invoice...",
                InputType.TYPE_CLASS_TEXT, false);

        final int[] mediaType = new int[]{0};
        String[] types = fa
                ? new String[]{"همه پیام‌ها", "فقط ویس / صوت", "فقط ویدیو", "فقط عکس", "فقط گیف", "فقط لینک‌ها", "فقط فایل / سند"}
                : new String[]{"All messages", "Voice / Audio", "Videos", "Photos", "GIFs", "Links", "Documents"};

        android.widget.RadioGroup rg = new android.widget.RadioGroup(activity);
        rg.setOrientation(android.widget.RadioGroup.VERTICAL);
        rg.setPadding(0, AndroidUtilities.dp(10), 0, 0);
        int txtColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack);
        for (int i = 0; i < types.length; i++) {
            final int idx = i;
            android.widget.RadioButton rb = new android.widget.RadioButton(activity);
            rb.setId(android.view.View.generateViewId());
            rb.setText(types[i]);
            rb.setTextColor(txtColor);
            rb.setChecked(i == 0);
            rb.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) mediaType[0] = idx;
            });
            rg.addView(rb);
        }
        box.addView(rg);

        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(box);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "فیلتر جستجوی ترکیبی داخل چت" : "Combined Chat Filter");
        b.setView(scroll);
        b.setPositiveButton(fa ? "جستجو" : "Filter", (d, w) -> {
            String q = keywordIn.getText() != null ? keywordIn.getText().toString().trim().toLowerCase(Locale.ROOT) : "";
            List<MessageObject> matches = new ArrayList<>();
            MessagesController mc = MessagesController.getInstance(account);
            for (MessageObject m : loadedMessages) {
                if (m == null || m.messageOwner == null) continue;
                if (!matchesMediaType(m, mediaType[0])) continue;
                if (!TextUtils.isEmpty(q)) {
                    String txt = m.messageText != null ? m.messageText.toString().toLowerCase(Locale.ROOT) : "";
                    String cap = m.caption != null ? m.caption.toString().toLowerCase(Locale.ROOT) : "";
                    String sender = "";
                    long fid = m.getFromChatId();
                    if (fid > 0) {
                        TLRPC.User u = mc.getUser(fid);
                        if (u != null) sender = UserObject.getUserName(u).toLowerCase(Locale.ROOT);
                    }
                    if (!txt.contains(q) && !cap.contains(q) && !sender.contains(q)) continue;
                }
                matches.add(m);
                if (matches.size() >= 60) break;
            }
            if (matches.isEmpty()) {
                SaragramUi.showErrorBulletinSafe(fragment, fa ? "هیچ پیامی با این فیلتر پیدا نشد." : "No messages matched this filter.");
                return;
            }
            CharSequence[] rows = new CharSequence[matches.size()];
            for (int i = 0; i < matches.size(); i++) {
                MessageObject m = matches.get(i);
                String date = SaragramConfig.isJalaliEnabled()
                        ? JalaliCalendar.formatDayMonth(m.messageOwner.date * 1000L)
                        : LocaleController.formatDate(m.messageOwner.date);
                String body = !TextUtils.isEmpty(m.messageText) ? m.messageText.toString() : (!TextUtils.isEmpty(m.caption) ? m.caption.toString() : "[Media]");
                if (body.length() > 65) body = body.substring(0, 65) + "…";
                rows[i] = date + " · " + body;
            }
            AlertDialog.Builder res = new AlertDialog.Builder(activity);
            res.setTitle(fa ? ("نتایج فیلتر (" + matches.size() + ")") : ("Filter Results (" + matches.size() + ")"));
            res.setItems(rows, (d2, idx) -> {
                if (onJump != null && idx >= 0 && idx < matches.size()) {
                    onJump.onJump(matches.get(idx).getId());
                }
            });
            res.setNegativeButton(SaragramStrings.get("cancel"), null);
            SaragramUi.showDialogSafe(activity, fragment, res);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    private static boolean matchesMediaType(MessageObject m, int type) {
        switch (type) {
            case 1: return m.isVoice() || m.isMusic();
            case 2: return m.isVideo() || m.isRoundVideo();
            case 3: return m.isPhoto();
            case 4: return m.isGif();
            case 5: {
                String t = m.messageText != null ? m.messageText.toString() : "";
                return t.contains("http://") || t.contains("https://") || t.contains("t.me/");
            }
            case 6: return m.isDocument();
            default: return true;
        }
    }

    public interface JumpCallback {
        void onJump(int messageId);
    }

    // --- Feature #3: Dynamic Template Variables ({name}, {date}, {time}) ---

    public static String expandTemplateVariables(String raw, int account, long dialogId) {
        if (TextUtils.isEmpty(raw) || !SaragramConfig.isSmartSnippetVarsEnabled()) {
            return raw;
        }
        String out = raw;
        if (out.contains("{name}")) {
            String peerName = "";
            try {
                MessagesController mc = MessagesController.getInstance(account);
                if (dialogId > 0) {
                    TLRPC.User u = mc.getUser(dialogId);
                    if (u != null) peerName = UserObject.getFirstName(u);
                } else if (dialogId < 0) {
                    TLRPC.Chat c = mc.getChat(-dialogId);
                    if (c != null && c.title != null) peerName = c.title;
                }
            } catch (Throwable ignore) {
            }
            out = out.replace("{name}", peerName);
        }
        if (out.contains("{date}")) {
            long now = System.currentTimeMillis();
            String dateStr = SaragramConfig.isJalaliEnabled()
                    ? JalaliCalendar.formatFullDate(now)
                    : new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(now));
            out = out.replace("{date}", dateStr);
        }
        if (out.contains("{time}")) {
            String timeStr = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
            out = out.replace("{time}", SaragramStrings.isPersian() ? SaragramStrings.toPersianDigits(timeStr) : timeStr);
        }
        return out;
    }

    // --- Feature #4: Delayed Undo-Send Queue (3-10s cancelable) ---

    public static void enqueueUndoSend(Activity activity, BaseFragment fragment, Runnable actualSend) {
        if (actualSend == null) return;
        int sec = SaragramConfig.getUndoSendDelaySeconds();
        if (!SaragramConfig.isUndoSendEnabled() || sec <= 0) {
            actualSend.run();
            return;
        }
        final boolean[] canceled = new boolean[]{false};
        final Runnable sendTask = () -> {
            if (!canceled[0]) {
                actualSend.run();
            }
        };
        AndroidUtilities.runOnUIThread(sendTask, sec * 1000L);
        if (SaragramUi.isActivityUsable(activity)) {
            boolean fa = SaragramStrings.isPersian();
            AlertDialog.Builder b = new AlertDialog.Builder(activity);
            b.setTitle(fa ? ("ارسال تا " + sec + " ثانیه دیگر") : ("Sending in " + sec + "s"));
            b.setMessage(fa ? "اگر منصرف شدید روی «لغو ارسال» بزنید." : "Tap Undo to cancel sending.");
            b.setPositiveButton(fa ? "ارسال همین الان" : "Send Now", (d, w) -> {
                AndroidUtilities.cancelRunOnUIThread(sendTask);
                if (!canceled[0]) {
                    canceled[0] = true;
                    actualSend.run();
                }
            });
            b.setNegativeButton(fa ? "لغو ارسال (Undo)" : "Undo Send", (d, w) -> {
                canceled[0] = true;
                AndroidUtilities.cancelRunOnUIThread(sendTask);
                SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "ارسال پیام لغو شد." : "Message sending canceled.");
            });
            AlertDialog dlg = b.create();
            SaragramUi.showDialogSafe(activity, fragment, b);
            AndroidUtilities.runOnUIThread(() -> {
                try {
                    if (dlg.isShowing()) dlg.dismiss();
                } catch (Throwable ignore) {
                }
            }, sec * 1000L);
        }
    }

    // --- Feature #5: 1-Tap Card / Sheba (IBAN) / Tracking / OTP Extractor ---

    public static void showSmartTokenExtractorDialog(Activity activity, BaseFragment fragment, String rawText) {
        if (!SaragramUi.isActivityUsable(activity) || TextUtils.isEmpty(rawText)) return;
        boolean fa = SaragramStrings.isPersian();
        String ascii = SaragramStrings.toAsciiDigits(rawText);
        Set<String> tokens = new LinkedHashSet<>();

        Matcher mIban = IBAN_RE.matcher(ascii);
        while (mIban.find()) {
            tokens.add((fa ? "شماره شبا: " : "IBAN: ") + mIban.group().toUpperCase(Locale.US));
        }
        Matcher mCard = CARD_RE.matcher(ascii);
        while (mCard.find()) {
            String digits = mCard.group().replaceAll("\\D", "");
            if (digits.length() == 16) {
                String bank = SaragramMediaProTools.detectIranianBank(digits);
                String bankPart = TextUtils.isEmpty(bank) ? "" : (" (" + bank + ")");
                tokens.add((fa ? "کارت" + bankPart + ": " : "Card" + bankPart + ": ") + digits);
            }
        }
        Matcher mTrack = TRACK_RE.matcher(ascii);
        while (mTrack.find()) {
            String d = mTrack.group(1);
            if (d.length() != 16) {
                tokens.add((fa ? "کد رهگیری: " : "Tracking: ") + d);
            }
        }
        Matcher mOtp = OTP_RE.matcher(ascii);
        while (mOtp.find()) {
            tokens.add((fa ? "کد تایید/عدد: " : "OTP/Code: ") + mOtp.group(1));
            if (tokens.size() >= 15) break;
        }
        if (tokens.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "شماره کارت، شبا یا کد تاییدی در این پیام یافت نشد." : "No card, IBAN, tracking, or OTP code found.");
            return;
        }
        final List<String> list = new ArrayList<>(tokens);
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "استخراج تک‌کلیکه اطلاعات (لمس = کپی)" : "1-Tap Smart Copy");
        b.setItems(list.toArray(new CharSequence[0]), (d, which) -> {
            if (which >= 0 && which < list.size()) {
                String item = list.get(which);
                int colon = item.indexOf(':');
                String val = colon >= 0 ? item.substring(colon + 1).trim() : item;
                AndroidUtilities.addToClipboard(val);
                SaragramUi.showCopyBulletinSafe(fragment, fa ? ("کپی شد: " + val) : ("Copied: " + val));
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #6: Merge Consecutive Selected Messages ---

    public static void mergeAndCopyMessages(BaseFragment fragment, List<MessageObject> selected) {
        if (selected == null || selected.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < selected.size(); i++) {
            MessageObject m = selected.get(i);
            if (m == null) continue;
            CharSequence txt = !TextUtils.isEmpty(m.messageText) ? m.messageText : m.caption;
            if (TextUtils.isEmpty(txt)) continue;
            if (sb.length() > 0) sb.append("\n\n");
            sb.append(txt.toString().trim());
        }
        if (sb.length() == 0) return;
        AndroidUtilities.addToClipboard(sb.toString());
        SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.isPersian()
                ? (selected.size() + " پیام ادغام و در کلیپ‌بورد کپی شد.")
                : ("Merged & copied " + selected.size() + " messages."));
    }

    // --- Feature #7: Per-Chat Local Auto-Prune (Own Old Messages) ---

    public static void setAutoPruneDays(long dialogId, int days) {
        SharedPreferences p = getPrefs();
        if (p == null || dialogId == 0) return;
        if (days <= 0) {
            p.edit().remove("prune_" + dialogId).apply();
        } else {
            p.edit().putInt("prune_" + dialogId, days).apply();
        }
    }

    public static int getAutoPruneDays(long dialogId) {
        SharedPreferences p = getPrefs();
        return (p == null || dialogId == 0) ? 0 : p.getInt("prune_" + dialogId, 0);
    }

    public static void pruneOwnMessagesIfDue(int account, long dialogId, List<MessageObject> messages) {
        if (!SaragramConfig.isLocalAutoPruneEnabled() || dialogId == 0 || messages == null || messages.isEmpty()) return;
        int days = getAutoPruneDays(dialogId);
        if (days <= 0) return;
        long cutoffSec = (System.currentTimeMillis() / 1000L) - (days * 86400L);
        ArrayList<Integer> toDelete = new ArrayList<>();
        for (MessageObject m : messages) {
            if (m != null && m.isOutOwner() && m.messageOwner != null && m.getId() > 0 && m.messageOwner.date < cutoffSec) {
                toDelete.add(m.getId());
                if (toDelete.size() >= 50) break;
            }
        }
        if (!toDelete.isEmpty()) {
            MessagesController.getInstance(account).deleteMessages(toDelete, null, null, dialogId, 0, true, 0);
        }
    }

    // --- Feature #8: Color-Coded Bookmark Tags (Work / Finance / Urgent / Idea) ---

    public static final String[] TAG_KEYS = new String[]{"none", "work", "finance", "urgent", "idea"};

    public static String getTagLabel(String key) {
        boolean fa = SaragramStrings.isPersian();
        if ("work".equals(key)) return fa ? "کاری (آبی)" : "Work (Blue)";
        if ("finance".equals(key)) return fa ? "مالی (سبز)" : "Finance (Green)";
        if ("urgent".equals(key)) return fa ? "فوری (قرمز)" : "Urgent (Red)";
        if ("idea".equals(key)) return fa ? "ایده (بنفش)" : "Idea (Purple)";
        return fa ? "بدون برچسب" : "No tag";
    }

    public static void setBookmarkTag(long dialogId, int msgId, String tagKey) {
        SharedPreferences p = getPrefs();
        if (p != null) {
            p.edit().putString("btag_" + dialogId + "_" + msgId, tagKey == null ? "none" : tagKey).apply();
        }
    }

    public static String getBookmarkTag(long dialogId, int msgId) {
        SharedPreferences p = getPrefs();
        return p != null ? p.getString("btag_" + dialogId + "_" + msgId, "none") : "none";
    }

    // --- Feature #9: Word-Level Accessible Edit History Diff View ---

    public static String buildAccessibleDiff(String oldText, String newText) {
        boolean fa = SaragramStrings.isPersian();
        String a = oldText == null ? "" : oldText.trim();
        String b = newText == null ? "" : newText.trim();
        if (a.equals(b)) {
            return fa ? "تغییری در متن وجود ندارد." : "No text differences.";
        }
        String[] wa = a.split("\\s+");
        String[] wb = b.split("\\s+");
        Set<String> setA = new LinkedHashSet<>();
        Set<String> setB = new LinkedHashSet<>();
        for (String s : wa) if (!s.isEmpty()) setA.add(s);
        for (String s : wb) if (!s.isEmpty()) setB.add(s);

        List<String> removed = new ArrayList<>();
        List<String> added = new ArrayList<>();
        for (String s : setA) if (!setB.contains(s)) removed.add(s);
        for (String s : setB) if (!setA.contains(s)) added.add(s);

        StringBuilder sb = new StringBuilder();
        sb.append(fa ? "متن قبلی:\n" : "Previous:\n").append(a).append("\n\n");
        sb.append(fa ? "متن جدید:\n" : "Updated:\n").append(b).append("\n\n");
        if (!removed.isEmpty()) {
            sb.append(fa ? "حذف‌شده‌ها: " : "Removed: ").append(TextUtils.join("، ", removed)).append("\n");
        }
        if (!added.isEmpty()) {
            sb.append(fa ? "اضافه‌شده‌ها: " : "Added: ").append(TextUtils.join("، ", added)).append("\n");
        }
        return sb.toString().trim();
    }

    // --- Feature #10: Scrollable Peek Chat without Sending Read Receipt ---

    public static void showScrollablePeekDialog(Activity activity, BaseFragment fragment, int account, long dialogId) {
        if (!SaragramUi.isActivityUsable(activity) || dialogId == 0) return;
        boolean fa = SaragramStrings.isPersian();
        MessagesController mc = MessagesController.getInstance(account);
        ArrayList<MessageObject> cached = mc.dialogMessage.get(dialogId);
        StringBuilder sb = new StringBuilder();
        if (cached != null && !cached.isEmpty()) {
            for (int i = cached.size() - 1; i >= 0; i--) {
                MessageObject m = cached.get(i);
                if (m == null || m.messageOwner == null) continue;
                String sender = m.isOutOwner() ? (fa ? "شما" : "You") : "";
                if (TextUtils.isEmpty(sender)) {
                    long fid = m.getFromChatId();
                    TLRPC.User u = fid > 0 ? mc.getUser(fid) : null;
                    sender = u != null ? UserObject.getFirstName(u) : (fa ? "پیام" : "Message");
                }
                String txt = !TextUtils.isEmpty(m.messageText) ? m.messageText.toString() : (!TextUtils.isEmpty(m.caption) ? m.caption.toString() : (fa ? "[رسانه]" : "[Media]"));
                String time = LocaleController.getInstance().getFormatterDay().format(m.messageOwner.date * 1000L);
                sb.append(sender).append(" (").append(time).append("):\n").append(txt).append("\n\n");
            }
        }
        if (sb.length() == 0) {
            sb.append(fa ? "پیامی در حافظه موقت این چت یافت نشد." : "No cached messages available for peek.");
        }
        ScrollView sv = new ScrollView(activity);
        TextView tv = new TextView(activity);
        tv.setText(sb.toString().trim());
        tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        tv.setTextSize(15f);
        tv.setTextIsSelectable(true);
        int p = AndroidUtilities.dp(18);
        tv.setPadding(p, AndroidUtilities.dp(10), p, AndroidUtilities.dp(10));
        sv.addView(tv);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "پیش‌نمایش بدون سین (قابل اسکرول)" : "Scrollable No-Read Peek");
        b.setView(sv);
        b.setPositiveButton(SaragramStrings.get("ok"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }
}
