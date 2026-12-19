package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ChatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

/**
 * Saragram v2.1.1 Channel/Group Management & Power Ultra Tools (#41 - #50):
 * #41 Auto text/channel watermark on photos
 * #42 Scheduled Channel Post Queue (every X hours using Telegram native scheduleDate)
 * #43 Deleted Accounts bulk cleaner (contacts)
 * #44 Multi-account Unified Inbox across all active accounts
 * #45 Jalali Iranian events calendar + 25-min Pomodoro focus timer
 * #46 Built-in QR Code Studio (generate QR for link/text/my profile)
 * #47 Export contacts, channels & group links to CSV/TXT in Downloads/Saragram
 * #48 Independent font size delta for chat list vs inside chat
 * #49 Customize bottom chat composer buttons (hide Gift / Sticker / Bot buttons)
 * #50 Ultra-Lite Data & Battery Saver mode
 */
public final class SaragramPowerUltraTools {

    private static Runnable activePomodoroRunnable;
    private static long pomodoroEndAtMs = 0L;

    private SaragramPowerUltraTools() {
    }

    // -------------------------------------------------------------------------
    // #41 Auto Text / Channel Watermark on Photos
    // -------------------------------------------------------------------------

    public static void showWatermarkConfigDialog(Activity activity, Runnable onChanged) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText textEt = SaragramUi.createTextInput(
                activity,
                fa ? "متن یا آیدی کانال برای واترمارک (مثلاً @avanet_team)" : "Watermark text or @channel...",
                InputType.TYPE_CLASS_TEXT,
                false
        );
        textEt.setText(SaragramConfig.getPhotoWatermarkText());
        box.addView(textEt);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تنظیم واترمارک خودکار عکس‌ها" : "Photo Watermark Setup");
        b.setView(box);
        b.setPositiveButton(fa ? "ذخیره و فعال‌سازی" : "Save & Enable", (d, w) -> {
            String wm = textEt.getText() != null ? textEt.getText().toString().trim() : "";
            SaragramConfig.setPhotoWatermarkText(wm);
            SaragramConfig.setPhotoWatermarkEnabled(!TextUtils.isEmpty(wm));
            if (onChanged != null) onChanged.run();
        });
        b.setNeutralButton(fa ? "خاموش کردن" : "Disable", (d, w) -> {
            SaragramConfig.setPhotoWatermarkEnabled(false);
            if (onChanged != null) onChanged.run();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    public static void applyWatermarkAndSavePhoto(Activity activity, File photoFile) {
        if (activity == null || photoFile == null || !photoFile.exists()) return;
        String wm = SaragramConfig.getPhotoWatermarkText();
        boolean fa = SaragramStrings.isPersian();
        if (TextUtils.isEmpty(wm)) {
            showWatermarkConfigDialog(activity, () -> applyWatermarkAndSavePhoto(activity, photoFile));
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            File tmp = null;
            boolean ok = false;
            try {
                Bitmap src = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
                if (src != null) {
                    Bitmap mutable = src.copy(Bitmap.Config.ARGB_8888, true);
                    src.recycle();
                    Canvas canvas = new Canvas(mutable);
                    float textSize = Math.max(24f, mutable.getWidth() * 0.042f);
                    Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    bgPaint.setColor(0x88000000);
                    Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                    textPaint.setColor(Color.WHITE);
                    textPaint.setTextSize(textSize);
                    textPaint.setTypeface(AndroidUtilities.bold());
                    float tw = textPaint.measureText(wm);
                    float pad = textSize * 0.45f;
                    float left = mutable.getWidth() - tw - pad * 3f;
                    float top = mutable.getHeight() - textSize - pad * 2.5f;
                    canvas.drawRoundRect(left, top, mutable.getWidth() - pad, mutable.getHeight() - pad, pad * 0.5f, pad * 0.5f, bgPaint);
                    canvas.drawText(wm, left + pad, mutable.getHeight() - pad * 1.85f, textPaint);

                    String fname = "Saragram_WM_" + System.currentTimeMillis() + ".jpg";
                    tmp = new File(activity.getCacheDir(), fname);
                    try (FileOutputStream fos = new FileOutputStream(tmp)) {
                        mutable.compress(Bitmap.CompressFormat.JPEG, 92, fos);
                    }
                    mutable.recycle();
                    ok = SaragramMediaSaver.saveFileToSaragramDownloads(activity, tmp, fname, "image/jpeg", "Saragram");
                }
            } catch (Throwable ignore) {
            } finally {
                if (tmp != null) try { tmp.delete(); } catch (Throwable ignore) {}
            }
            final boolean finalOk = ok;
            AndroidUtilities.runOnUIThread(() -> {
                String msg = finalOk
                        ? (fa ? "عکس واترمارک‌شده در Downloads/Saragram ذخیره شد." : "Watermarked photo saved to Downloads/Saragram.")
                        : (fa ? "اعمال واترمارک ناموفق بود." : "Failed to apply watermark.");
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                SaragramAccessibility.announce(msg);
            });
        });
    }

    // -------------------------------------------------------------------------
    // #42 Scheduled Channel Post Queue (Every X Hours)
    // -------------------------------------------------------------------------

    public static void showChannelPostQueueDialog(Activity activity, int account, long dialogId) {
        if (activity == null || dialogId == 0) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText postsEt = SaragramUi.createTextInput(
                activity,
                fa ? "پست‌ها را با خط --- از هم جدا کنید..." : "Separate multiple posts with --- on its own line...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                true
        );
        EditText hoursEt = SaragramUi.createTextInput(
                activity,
                fa ? "فاصله انتشار (ساعت، مثلاً 2)" : "Interval between posts (hours, e.g. 2)",
                InputType.TYPE_CLASS_NUMBER,
                false
        );
        hoursEt.setText("2");
        box.addView(postsEt);
        box.addView(hoursEt);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "صف زمان‌بندی پست‌های کانال" : "Scheduled Channel Post Queue");
        b.setView(box);
        b.setPositiveButton(fa ? "زمان‌بندی صف" : "Schedule Queue", (d, w) -> {
            String raw = postsEt.getText() != null ? postsEt.getText().toString().trim() : "";
            int hours = 2;
            try {
                hours = Math.max(1, Math.min(168, Integer.parseInt(hoursEt.getText().toString().trim())));
            } catch (Throwable ignore) {
            }
            if (TextUtils.isEmpty(raw)) return;
            String[] posts = raw.split("\\n\\s*---\\s*\\n");
            int nowSec = ConnectionsManager.getInstance(account).getCurrentTime();
            int scheduled = 0;
            for (int i = 0; i < posts.length; i++) {
                String body = posts[i].trim();
                if (TextUtils.isEmpty(body)) continue;
                int scheduleDate = nowSec + ((i + 1) * hours * 3600);
                SendMessagesHelper.getInstance(account).sendMessage(
                        SendMessagesHelper.SendMessageParams.of(
                                body, dialogId, null, null, null, true, null, null, null, true, scheduleDate, 0, null, true
                        )
                );
                scheduled++;
            }
            String msg = fa
                    ? (scheduled + " پست با فاصله هر " + hours + " ساعت در صف زمان‌بندی تلگرام ثبت شد.")
                    : (scheduled + " posts queued every " + hours + " hour(s).");
            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
            SaragramAccessibility.announce(msg);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #43 Deleted Accounts Bulk Cleaner
    // -------------------------------------------------------------------------

    public static void showDeletedAccountsCleanerDialog(Activity activity, int account) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        MessagesController mc = MessagesController.getInstance(account);
        ContactsController cc = ContactsController.getInstance(account);
        ArrayList<TLRPC.User> deletedContacts = new ArrayList<>();
        if (cc.contacts != null) {
            for (int i = 0; i < cc.contacts.size(); i++) {
                TLRPC.TL_contact c = cc.contacts.get(i);
                if (c == null) continue;
                TLRPC.User u = mc.getUser(c.user_id);
                if (u != null && UserObject.isDeleted(u)) {
                    deletedContacts.add(u);
                }
            }
        }
        if (deletedContacts.isEmpty()) {
            String none = fa ? "هیچ مخاطب دیلیت اکانت‌شده‌ای پیدا نشد." : "No deleted-account contacts found.";
            Toast.makeText(activity, none, Toast.LENGTH_SHORT).show();
            SaragramAccessibility.announce(none);
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "پاک‌سازی اکانت‌های حذف‌شده" : "Deleted Accounts Cleaner");
        b.setMessage(fa
                ? ("تعداد " + deletedContacts.size() + " مخاطب «Deleted Account» در لیست مخاطبین شما پیدا شد. آیا همه را یک‌جا پاک کنیم؟")
                : ("Found " + deletedContacts.size() + " Deleted Accounts in your contacts. Remove them all?"));
        b.setPositiveButton(fa ? "حذف همه" : "Delete All", (d, w) -> {
            cc.deleteContact(deletedContacts, true);
            String done = fa ? (deletedContacts.size() + " مخاطب حذف‌شده پاک شد.") : ("Removed " + deletedContacts.size() + " deleted contacts.");
            Toast.makeText(activity, done, Toast.LENGTH_SHORT).show();
            SaragramAccessibility.announce(done);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #44 Multi-Account Unified Inbox
    // -------------------------------------------------------------------------

    public static void showUnifiedInboxDialog(BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) return;
        Activity activity = fragment.getParentActivity();
        boolean fa = SaragramStrings.isPersian();
        ArrayList<String> lines = new ArrayList<>();
        ArrayList<Integer> accounts = new ArrayList<>();
        ArrayList<Long> dialogIds = new ArrayList<>();

        for (int acc = 0; acc < UserConfig.MAX_ACCOUNT_COUNT; acc++) {
            UserConfig uc = UserConfig.getInstance(acc);
            if (!uc.isClientActivated()) continue;
            TLRPC.User me = uc.getCurrentUser();
            String accTag = me != null ? UserObject.getFirstName(me) : ("Acc #" + (acc + 1));
            MessagesController mc = MessagesController.getInstance(acc);
            ArrayList<TLRPC.Dialog> dialogs = mc.getAllDialogs();
            if (dialogs == null) continue;
            int addedForAcc = 0;
            for (int i = 0; i < dialogs.size() && addedForAcc < 15; i++) {
                TLRPC.Dialog d = dialogs.get(i);
                if (d == null || (d.unread_count <= 0 && !d.unread_mark)) continue;
                String title = SaragramChatUltraTools.resolveDialogTitle(mc, d.id);
                lines.add("[" + accTag + "] " + title + " (" + Math.max(1, d.unread_count) + ")");
                accounts.add(acc);
                dialogIds.add(d.id);
                addedForAcc++;
            }
        }
        if (lines.isEmpty()) {
            String msg = fa ? "در هیچ‌کدام از اکانت‌ها پیام خوانده‌نشده‌ای ندارید." : "No unread messages across your accounts.";
            Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
            SaragramAccessibility.announce(msg);
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? ("صندوق یکپارچه اکانت‌ها (" + lines.size() + ")") : ("Unified Multi-Account Inbox (" + lines.size() + ")"));
        b.setItems(lines.toArray(new CharSequence[0]), (d, which) -> {
            if (which >= 0 && which < dialogIds.size()) {
                int targetAcc = accounts.get(which);
                long did = dialogIds.get(which);
                if (targetAcc == fragment.getCurrentAccount()) {
                    SaragramChatUltraTools.openChatDialog(fragment, did);
                } else {
                    String hint = fa
                            ? "این چت متعلق به اکانت دیگر شماست؛ از منوی تغییر اکانت وارد آن شوید."
                            : "This chat belongs to another account; switch to that account to open it.";
                    Toast.makeText(activity, hint, Toast.LENGTH_LONG).show();
                    SaragramAccessibility.announce(hint);
                }
            }
        });
        b.setNegativeButton(SaragramStrings.get("close"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #45 Jalali Iranian Events Calendar & Pomodoro Focus Timer
    // -------------------------------------------------------------------------

    public static void showJalaliEventsAndPomodoroDialog(Activity activity) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        Calendar cal = Calendar.getInstance();
        int[] j = JalaliCalendar.gregorianToJalali(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
        String todayJalali = JalaliCalendar.formatFullDate(cal.getTimeInMillis());
        String event = getIranianEvent(j[1], j[2]);

        long remainSec = Math.max(0L, (pomodoroEndAtMs - System.currentTimeMillis()) / 1000L);
        String pomoStatus = remainSec > 0
                ? (fa ? ("تایمر تمرکز فعال: " + (remainSec / 60) + " دقیقه و " + (remainSec % 60) + " ثانیه باقی‌مانده") : ("Pomodoro active: " + (remainSec / 60) + "m " + (remainSec % 60) + "s left"))
                : (fa ? "تایمر تمرکز پومودورو غیرفعال است." : "Pomodoro focus timer is idle.");

        String msg = (fa ? "تاریخ امروز: " : "Today (Jalali): ") + todayJalali
                + "\n" + (fa ? "مناسبت: " : "Event: ") + (TextUtils.isEmpty(event) ? (fa ? "مناسبت خاصی ثبت نشده" : "None") : event)
                + "\n\n" + pomoStatus;

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تقویم شمسی و تایمر تمرکز پومودورو" : "Jalali Calendar & Pomodoro Timer");
        b.setMessage(msg);
        if (remainSec > 0) {
            b.setPositiveButton(fa ? "توقف پومودورو" : "Stop Pomodoro", (d, w) -> stopPomodoro(activity));
        } else {
            b.setPositiveButton(fa ? "شروع تمرکز ۲۵ دقیقه‌ای" : "Start 25m Focus", (d, w) -> startPomodoro(activity, 25));
            b.setNeutralButton(fa ? "استراحت ۵ دقیقه‌ای" : "5m Break", (d, w) -> startPomodoro(activity, 5));
        }
        b.setNegativeButton(SaragramStrings.get("close"), null);
        b.show();
    }

    private static void startPomodoro(Activity activity, int minutes) {
        stopPomodoro(null);
        boolean fa = SaragramStrings.isPersian();
        pomodoroEndAtMs = System.currentTimeMillis() + minutes * 60_000L;
        activePomodoroRunnable = () -> {
            pomodoroEndAtMs = 0L;
            String done = fa
                    ? ("زمان پومودورو (" + minutes + " دقیقه) به پایان رسید!")
                    : ("Pomodoro timer (" + minutes + " min) finished!");
            SaragramA11yUltraTools.playSineToneAsync(880.0, 140, 0.3f, 200L);
            SaragramAccessibility.announce(done);
            Context ctx = org.telegram.messenger.ApplicationLoader.applicationContext;
            if (ctx != null) Toast.makeText(ctx, done, Toast.LENGTH_LONG).show();
        };
        AndroidUtilities.runOnUIThread(activePomodoroRunnable, minutes * 60_000L);
        String started = fa ? ("تایمر " + minutes + " دقیقه‌ای شروع شد.") : ("Started " + minutes + "-minute timer.");
        Toast.makeText(activity, started, Toast.LENGTH_SHORT).show();
        SaragramAccessibility.announce(started);
    }

    private static void stopPomodoro(Activity activity) {
        if (activePomodoroRunnable != null) {
            AndroidUtilities.cancelRunOnUIThread(activePomodoroRunnable);
            activePomodoroRunnable = null;
        }
        pomodoroEndAtMs = 0L;
        if (activity != null) {
            Toast.makeText(activity, SaragramStrings.isPersian() ? "تایمر متوقف شد." : "Timer stopped.", Toast.LENGTH_SHORT).show();
        }
    }

    private static String getIranianEvent(int m, int d) {
        if (m == 1 && d >= 1 && d <= 4) return "عید نوروز";
        if (m == 1 && d == 12) return "روز جمهوری اسلامی";
        if (m == 1 && d == 13) return "روز طبیعت (سیزده‌بدر)";
        if (m == 2 && d == 12) return "روز معلم";
        if (m == 3 && d == 14) return "رحلت امام خمینی (ره)";
        if (m == 3 && d == 15) return "قیام ۱۵ خرداد";
        if (m == 6 && d == 1) return "روز پزشک";
        if (m == 7 && d == 1) return "آغاز سال تحصیلی";
        if (m == 7 && d == 23) return "روز جهانی عصای سفید";
        if (m == 9 && d == 16) return "روز دانشجو";
        if (m == 9 && d == 30) return "شب یلدا";
        if (m == 11 && d == 22) return "پیروزی انقلاب اسلامی";
        if (m == 12 && d == 29) return "روز ملی شدن صنعت نفت";
        return "";
    }

    // -------------------------------------------------------------------------
    // #46 Built-in QR Code Studio
    // -------------------------------------------------------------------------

    public static void showQrStudioDialog(Activity activity, BaseFragment fragment, int account) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText input = SaragramUi.createTextInput(
                activity,
                fa ? "متن، لینک یا آیدی برای ساخت کد QR..." : "Text, link, or @username for QR code...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                true
        );
        TLRPC.User me = UserConfig.getInstance(account).getCurrentUser();
        if (me != null && !TextUtils.isEmpty(me.username)) {
            input.setText("https://t.me/" + me.username);
        }
        box.addView(input);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "استودیوی ساخت کد QR" : "QR Code Studio");
        b.setView(box);
        b.setPositiveButton(fa ? "ساخت کد QR" : "Generate QR", (d, w) -> {
            String txt = input.getText() != null ? input.getText().toString().trim() : "";
            if (TextUtils.isEmpty(txt)) return;
            SaragramQrGenerator.showQrDialog(activity, fragment, fa ? "کد QR آماده شد" : "QR Code", txt);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #47 Export Contacts / Channels / Group Invite Links to CSV / TXT
    // -------------------------------------------------------------------------

    public static void showExportDataDialog(Activity activity, int account) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] items = new CharSequence[]{
                fa ? "خروجی لیست مخاطبین (CSV)" : "Export Contacts (CSV)",
                fa ? "خروجی لیست کانال‌ها و گروه‌ها (CSV)" : "Export Channels & Groups (CSV)"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "خروجی گرفتن به Downloads/Saragram" : "Export Data to Downloads/Saragram");
        b.setItems(items, (d, which) -> Utilities.globalQueue.postRunnable(() -> {
            StringBuilder csv = new StringBuilder();
            String fileName;
            MessagesController mc = MessagesController.getInstance(account);
            if (which == 0) {
                csv.append("Name,Username,Phone,UserId\n");
                ContactsController cc = ContactsController.getInstance(account);
                if (cc.contacts != null) {
                    for (TLRPC.TL_contact c : cc.contacts) {
                        TLRPC.User u = mc.getUser(c.user_id);
                        if (u == null) continue;
                        csv.append(csvEsc(UserObject.getUserName(u))).append(',')
                                .append(csvEsc(u.username)).append(',')
                                .append(csvEsc(u.phone)).append(',')
                                .append(u.id).append('\n');
                    }
                }
                fileName = "Saragram_Contacts_" + System.currentTimeMillis() + ".csv";
            } else {
                csv.append("Type,Title,Link,Members,Creator\n");
                ArrayList<TLRPC.Dialog> dialogs = mc.getAllDialogs();
                if (dialogs != null) {
                    for (TLRPC.Dialog dlg : dialogs) {
                        if (dlg == null || dlg.id >= 0) continue;
                        TLRPC.Chat c = mc.getChat(-dlg.id);
                        if (c == null) continue;
                        String type = ChatObject.isChannelAndNotMegaGroup(c) ? "Channel" : "Group";
                        String link = !TextUtils.isEmpty(c.username) ? ("https://t.me/" + c.username) : "";
                        csv.append(type).append(',')
                                .append(csvEsc(c.title)).append(',')
                                .append(csvEsc(link)).append(',')
                                .append(c.participants_count).append(',')
                                .append(c.creator).append('\n');
                    }
                }
                fileName = "Saragram_Chats_" + System.currentTimeMillis() + ".csv";
            }
            boolean ok = SaragramMediaSaver.saveTextToDownloads(activity, fileName, csv.toString());
            AndroidUtilities.runOnUIThread(() -> {
                String msg = ok
                        ? (fa ? ("فایل «" + fileName + "» در پوشه Downloads/Saragram ذخیره شد.") : ("Saved " + fileName + " to Downloads/Saragram."))
                        : (fa ? "خطا در ذخیره فایل خروجی." : "Failed to save export file.");
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                SaragramAccessibility.announce(msg);
            });
        }));
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    private static String csvEsc(String s) {
        if (s == null) return "";
        String clean = s.replace("\"", "\"\"").replace('\n', ' ');
        return "\"" + clean + "\"";
    }

    // -------------------------------------------------------------------------
    // #48 Independent Chat List Font Size Delta
    // -------------------------------------------------------------------------

    public static void showDialogFontDeltaDialog(Activity activity, Runnable onChanged) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        final int[] deltas = new int[]{-2, -1, 0, 1, 2, 4};
        CharSequence[] labels = new CharSequence[]{
                fa ? "کوچک‌تر (-2)" : "Smaller (-2)",
                fa ? "کمی کوچک‌تر (-1)" : "Slightly Smaller (-1)",
                fa ? "پیش‌فرض (0)" : "Default (0)",
                fa ? "کمی بزرگ‌تر (+1)" : "Slightly Larger (+1)",
                fa ? "بزرگ (+2)" : "Large (+2)",
                fa ? "خیلی بزرگ (+4)" : "Extra Large (+4)"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "اندازه فونت مستقل لیست چت‌ها" : "Independent Chat List Font Size");
        b.setItems(labels, (d, w) -> {
            SaragramConfig.setDialogListFontDeltaDp(deltas[w]);
            if (onChanged != null) onChanged.run();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #49 Customize Bottom Chat Composer Buttons
    // -------------------------------------------------------------------------

    public static void showComposerButtonsDialog(Activity activity, Runnable onChanged) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] items = new CharSequence[]{
                (SaragramConfig.isHideComposerGiftButton() ? "✓ " : "○ ") + (fa ? "مخفی کردن دکمه هدیه (Gift)" : "Hide Gift button"),
                (SaragramConfig.isHideComposerStickerButton() ? "✓ " : "○ ") + (fa ? "مخفی کردن دکمه استیکر/ایموجی" : "Hide Emoji/Sticker button"),
                (SaragramConfig.isHideComposerBotButton() ? "✓ " : "○ ") + (fa ? "مخفی کردن دکمه منوی ربات" : "Hide Bot menu button")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "شخصی‌سازی دکمه‌های نوار پایین چت" : "Customize Chat Composer Buttons");
        b.setItems(items, (d, w) -> {
            if (w == 0) SaragramConfig.setHideComposerGiftButton(!SaragramConfig.isHideComposerGiftButton());
            else if (w == 1) SaragramConfig.setHideComposerStickerButton(!SaragramConfig.isHideComposerStickerButton());
            else if (w == 2) SaragramConfig.setHideComposerBotButton(!SaragramConfig.isHideComposerBotButton());
            boolean any = SaragramConfig.isHideComposerGiftButton()
                    || SaragramConfig.isHideComposerStickerButton()
                    || SaragramConfig.isHideComposerBotButton();
            SaragramConfig.setCustomComposerButtonsEnabled(any);
            if (onChanged != null) onChanged.run();
            showComposerButtonsDialog(activity, onChanged);
        });
        b.setPositiveButton(SaragramStrings.get("ok"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #50 Ultra-Lite Data & Battery Saver Mode
    // -------------------------------------------------------------------------

    public static void applyUltraLitePreset(boolean enabled) {
        SaragramConfig.setUltraLiteDataSaverEnabled(enabled);
        if (enabled) {
            SaragramConfig.setDisableHeavyBlur(true);
            SaragramConfig.setDisableVideoGifAutoplay(true);
        }
    }
}
