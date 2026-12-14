package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Local Chat Analytics Dashboard summarizing loaded messages, media breakdown, top senders & date span.
 */
public final class SaragramChatAnalytics {

    private SaragramChatAnalytics() {
    }

    public static void showAnalyticsDialog(Context context, BaseFragment fragment, int account, String chatTitle, List<MessageObject> messages) {
        if (context == null) {
            return;
        }
        if (messages == null || messages.isEmpty()) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("chat_analytics_empty"));
            }
            return;
        }

        int total = 0;
        int photos = 0;
        int videos = 0;
        int voices = 0;
        int files = 0;
        int texts = 0;
        long totalMediaBytes = 0L;
        long oldestSec = Long.MAX_VALUE;
        long newestSec = 0L;
        Map<Long, Integer> senderCounts = new HashMap<>();

        for (MessageObject m : messages) {
            if (m == null || m.messageOwner == null || m.isDateObject) {
                continue;
            }
            total++;
            long d = m.messageOwner.date;
            if (d > 0) {
                if (d < oldestSec) oldestSec = d;
                if (d > newestSec) newestSec = d;
            }
            if (m.isPhoto()) {
                photos++;
            } else if (m.isVideo() || m.isRoundVideo()) {
                videos++;
            } else if (m.isVoice() || m.isMusic()) {
                voices++;
            } else if (m.getDocument() != null) {
                files++;
            } else {
                texts++;
            }
            if (m.getDocument() != null && m.getDocument().size > 0) {
                totalMediaBytes += m.getDocument().size;
            }
            long fromId = m.getFromChatId();
            if (fromId != 0) {
                Integer prev = senderCounts.get(fromId);
                senderCounts.put(fromId, prev == null ? 1 : prev + 1);
            }
        }

        if (total == 0) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("chat_analytics_empty"));
            }
            return;
        }

        boolean fa = SaragramStrings.isPersian();
        StringBuilder sb = new StringBuilder();
        if (!TextUtils.isEmpty(chatTitle)) {
            sb.append(chatTitle).append("\n\n");
        }
        sb.append(fa ? "تعداد پیام‌های بررسی‌شده: " : "Analyzed messages: ").append(total).append("\n");
        sb.append(fa ? "متنی: " : "Text: ").append(texts)
                .append(fa ? " | عکس: " : " | Photos: ").append(photos)
                .append(fa ? " | ویدیو: " : " | Videos: ").append(videos).append("\n");
        sb.append(fa ? "ویس/صدا: " : "Voice/Audio: ").append(voices)
                .append(fa ? " | فایل: " : " | Files: ").append(files).append("\n");
        if (totalMediaBytes > 0) {
            sb.append(fa ? "حجم رسانه‌ها: " : "Media size: ").append(AndroidUtilities.formatFileSize(totalMediaBytes)).append("\n");
        }
        if (oldestSec < Long.MAX_VALUE && newestSec > 0) {
            String fromStr = SaragramConfig.isJalaliEnabled() ? JalaliCalendar.formatFullDate(oldestSec * 1000L) : String.valueOf(oldestSec);
            String toStr = SaragramConfig.isJalaliEnabled() ? JalaliCalendar.formatFullDate(newestSec * 1000L) : String.valueOf(newestSec);
            sb.append(fa ? "بازه زمانی: " : "Date span: ").append(fromStr).append(" — ").append(toStr).append("\n");
        }

        if (!senderCounts.isEmpty()) {
            List<Map.Entry<Long, Integer>> top = new ArrayList<>(senderCounts.entrySet());
            Collections.sort(top, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
            MessagesController mc = MessagesController.getInstance(account);
            sb.append("\n").append(fa ? "فعال‌ترین فرستنده‌ها:" : "Top senders:").append("\n");
            for (int i = 0; i < Math.min(5, top.size()); i++) {
                long uid = top.get(i).getKey();
                int cnt = top.get(i).getValue();
                int pct = Math.max(1, Math.round(cnt * 100f / total));
                String name = resolveSender(mc, uid);
                sb.append(i + 1).append(". ").append(name).append(": ").append(cnt).append(" (").append(pct).append("%)\n");
            }
        }

        String report = fa ? SaragramStrings.toPersianDigits(sb.toString().trim()) : sb.toString().trim();

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("chat_analytics_action"));
        builder.setMessage(report);
        builder.setPositiveButton(SaragramStrings.get("ok"), null);
        builder.setNeutralButton(SaragramStrings.get("copy_text"), (d, w) -> {
            AndroidUtilities.addToClipboard(report);
            if (fragment != null) {
                SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("acc_copied_announcement"));
            }
        });
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static String resolveSender(MessagesController mc, long id) {
        if (id > 0) {
            TLRPC.User u = mc.getUser(id);
            if (u != null) return UserObject.getUserName(u);
        } else if (id < 0) {
            TLRPC.Chat c = mc.getChat(-id);
            if (c != null && !TextUtils.isEmpty(c.title)) return c.title;
        }
        return String.valueOf(id);
    }
}
