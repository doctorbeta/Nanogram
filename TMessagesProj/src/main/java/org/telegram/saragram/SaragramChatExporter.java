package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Exports loaded chat messages to a clean UTF-8 TXT file with Jalali timestamps in Downloads/Saragram.
 */
public final class SaragramChatExporter {

    private SaragramChatExporter() {
    }

    public static void exportChat(Context context, BaseFragment fragment, int account, String chatTitle, List<MessageObject> rawMessages) {
        if (context == null) {
            return;
        }
        if (rawMessages == null || rawMessages.isEmpty()) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("chat_analytics_empty"));
            }
            return;
        }

        final List<MessageObject> snapshot = new ArrayList<>();
        for (MessageObject m : rawMessages) {
            if (m != null && m.messageOwner != null && !m.isDateObject) {
                snapshot.add(m);
            }
        }
        if (snapshot.isEmpty()) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("chat_analytics_empty"));
            }
            return;
        }
        Collections.sort(snapshot, (a, b) -> Integer.compare(a.messageOwner.date, b.messageOwner.date));

        final String safeTitle = SaragramMediaSaver.sanitizeFileName(TextUtils.isEmpty(chatTitle) ? "Chat" : chatTitle);
        int[] today = JalaliCalendar.fromMillis(System.currentTimeMillis());
        final String fileName = "Saragram_" + safeTitle + "_" + String.format(Locale.US, "%04d-%02d-%02d", today[0], today[1], today[2]) + ".txt";

        Utilities.globalQueue.postRunnable(() -> {
            MessagesController mc = MessagesController.getInstance(account);
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
            StringBuilder sb = new StringBuilder();
            sb.append("=== ").append(TextUtils.isEmpty(chatTitle) ? "Saragram Chat Export" : chatTitle).append(" ===\n\n");

            for (MessageObject m : snapshot) {
                long ms = m.messageOwner.date * 1000L;
                String dateStr = SaragramConfig.isJalaliEnabled()
                        ? JalaliCalendar.formatFullDate(ms)
                        : new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(ms));
                String timeStr = timeFmt.format(new Date(ms));
                String sender = resolveSender(mc, m.getFromChatId());

                sb.append("[").append(dateStr).append(" ").append(timeStr).append("] ");
                if (!TextUtils.isEmpty(sender)) {
                    sb.append(sender).append(": ");
                }
                CharSequence body = !TextUtils.isEmpty(m.messageText) ? m.messageText : m.caption;
                if (!TextUtils.isEmpty(body)) {
                    sb.append(body.toString().trim());
                } else if (m.isVoice()) {
                    sb.append("[Voice]");
                } else if (m.isRoundVideo()) {
                    sb.append("[Video Message]");
                } else if (m.isPhoto()) {
                    sb.append("[Photo]");
                } else if (m.isVideo()) {
                    sb.append("[Video]");
                } else if (m.getDocument() != null) {
                    sb.append("[File]");
                } else {
                    sb.append("[Message #").append(m.getId()).append("]");
                }
                sb.append("\n");
            }

            boolean ok = SaragramMediaSaver.saveTextToDownloads(context, fileName, sb.toString());
            AndroidUtilities.runOnUIThread(() -> {
                if (fragment == null) {
                    return;
                }
                if (ok) {
                    String msg = SaragramStrings.format("chat_export_done_fmt", snapshot.size(), fileName);
                    SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, msg);
                    SaragramAccessibility.announce(msg);
                } else {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("chat_export_failed"));
                }
            });
        });
    }

    private static String resolveSender(MessagesController mc, long id) {
        if (id > 0) {
            TLRPC.User u = mc.getUser(id);
            if (u != null) return UserObject.getUserName(u);
        } else if (id < 0) {
            TLRPC.Chat c = mc.getChat(-id);
            if (c != null && !TextUtils.isEmpty(c.title)) return c.title;
        }
        return "";
    }
}
