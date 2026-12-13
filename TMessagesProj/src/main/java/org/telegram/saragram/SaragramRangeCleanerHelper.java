package org.telegram.saragram;

import android.content.Context;

import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.util.ArrayList;

/**
 * Smart Range Message Cleaner: batch-deletes user's own loaded messages in a chat by count,
 * age, or media type with explicit confirmation (Feature #7).
 */
public final class SaragramRangeCleanerHelper {

    private SaragramRangeCleanerHelper() {
    }

    public static void showCleanerDialog(Context context, BaseFragment fragment, int account, long dialogId,
                                         ArrayList<MessageObject> loadedMessages) {
        if (context == null || loadedMessages == null || loadedMessages.isEmpty()) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] filters = fa ? new CharSequence[]{
                "آخرین ۵۰ پیام من (همه انواع)",
                "پیام‌های امروز من",
                "پیام‌های ۷ روز اخیر من",
                "فقط پیام‌های متنی من",
                "فقط ویس‌ها و فایل‌های صوتی من",
                "فقط عکس‌ها و ویدیوهای من"
        } : new CharSequence[]{
                "My last 50 messages (All)",
                "My messages from today",
                "My messages from last 7 days",
                "My text messages only",
                "My voice & audio notes only",
                "My photos & videos only"
        };

        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(SaragramStrings.get("v2_range_cleaner_action"));
        b.setItems(filters, (d, which) -> {
            ArrayList<Integer> ids = collectMatchingIds(loadedMessages, which);
            if (ids.isEmpty()) {
                if (fragment != null) {
                    SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "پیامی از شما با این فیلتر در صفحه فعلی پیدا نشد." : "No matching messages found.");
                }
                return;
            }
            String confirmMsg = fa
                    ? ("آیا مطمئنید می‌خواهید " + ids.size() + " پیام خود را برای همه حذف کنید؟")
                    : ("Delete " + ids.size() + " of your messages for everyone?");
            new AlertDialog.Builder(context)
                    .setTitle(SaragramStrings.get("v2_range_cleaner_action"))
                    .setMessage(confirmMsg)
                    .setPositiveButton(fa ? "حذف شود" : "Delete", (cd, cw) -> {
                        MessagesController.getInstance(account).deleteMessages(ids, null, null, dialogId, 0, true, 0);
                        if (fragment != null) {
                            SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa ? (ids.size() + " پیام پاکسازی شد.") : ("Deleted " + ids.size() + " messages."));
                        }
                    })
                    .setNegativeButton(SaragramStrings.get("cancel"), null)
                    .show();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) fragment.showDialog(b.create()); else b.show();
    }

    private static ArrayList<Integer> collectMatchingIds(ArrayList<MessageObject> list, int filterMode) {
        ArrayList<Integer> ids = new ArrayList<>();
        long nowSec = System.currentTimeMillis() / 1000L;
        for (int i = 0; i < list.size(); i++) {
            MessageObject m = list.get(i);
            if (m == null || !m.isOutOwner() || m.getId() <= 0 || m.messageOwner == null) continue;
            boolean match = false;
            switch (filterMode) {
                case 0:
                    match = ids.size() < 50;
                    break;
                case 1:
                    match = (nowSec - m.messageOwner.date) <= 86400L;
                    break;
                case 2:
                    match = (nowSec - m.messageOwner.date) <= 7L * 86400L;
                    break;
                case 3:
                    match = m.type == MessageObject.TYPE_TEXT && m.isMediaEmpty();
                    break;
                case 4:
                    match = m.isVoice() || m.isMusic();
                    break;
                case 5:
                    match = m.isPhoto() || m.isVideo() || m.isRoundVideo();
                    break;
            }
            if (match) {
                ids.add(m.getId());
                if (ids.size() >= 100) break;
            }
        }
        return ids;
    }
}
