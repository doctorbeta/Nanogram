package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class SaragramMessageDetailsHelper {

    private SaragramMessageDetailsHelper() {
    }

    public static void show(Context context, BaseFragment fragment, MessageObject msg, long dialogId) {
        if (context == null || msg == null || msg.messageOwner == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        appendLine(sb, SaragramStrings.get("msg_details_id"), String.valueOf(msg.getId()));
        if (dialogId != 0) {
            appendLine(sb, SaragramStrings.get("msg_details_chat_id"), String.valueOf(dialogId));
        }
        long fromId = msg.getFromChatId();
        if (fromId != 0) {
            appendLine(sb, SaragramStrings.get("msg_details_sender_id"), String.valueOf(fromId));
        }
        if (msg.messageOwner.date > 0) {
            appendLine(sb, SaragramStrings.get("msg_details_date"), formatExactDateTime(msg.messageOwner.date * 1000L));
        }
        if (msg.messageOwner.edit_date > 0) {
            appendLine(sb, SaragramStrings.get("msg_details_edit_date"), formatExactDateTime(msg.messageOwner.edit_date * 1000L));
        }

        int dcId = 0;
        TLRPC.Document doc = msg.getDocument();
        if (doc != null) {
            String fileName = FileLoader.getDocumentFileName(doc);
            if (!TextUtils.isEmpty(fileName)) {
                appendLine(sb, SaragramStrings.get("msg_details_file"), fileName);
            }
            if (!TextUtils.isEmpty(doc.mime_type)) {
                appendLine(sb, SaragramStrings.get("msg_details_mime"), doc.mime_type);
            }
            if (doc.size > 0) {
                appendLine(sb, SaragramStrings.get("msg_details_size"), AndroidUtilities.formatFileSize(doc.size));
            }
            if (doc.dc_id > 0) {
                dcId = doc.dc_id;
            }
        } else if (msg.messageOwner.media != null && msg.messageOwner.media.photo != null && msg.messageOwner.media.photo.dc_id > 0) {
            dcId = msg.messageOwner.media.photo.dc_id;
        }
        if (dcId > 0) {
            appendLine(sb, SaragramStrings.get("msg_details_dc"), "DC" + dcId);
        }
        if (SaragramAntiDeleteManager.isDeleted(msg.currentAccount, dialogId, msg.getId())) {
            appendLine(sb, SaragramStrings.get("msg_details_status"), SaragramStrings.get("msg_deleted_tag"));
        }
        String editHistory = SaragramAntiDeleteManager.formatEditHistoryText(msg.currentAccount, dialogId, msg.getId(), msg.messageOwner.message);
        if (!TextUtils.isEmpty(editHistory)) {
            sb.append("\n\n").append(SaragramStrings.get("edit_history_title")).append(":\n").append(editHistory);
        }

        final String details = sb.toString().trim();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("msg_details_title"));
        builder.setMessage(details);
        builder.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> {
            AndroidUtilities.addToClipboard(details);
            if (fragment != null) {
                SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("profile_id_copied"));
            }
            SaragramAccessibility.announce(SaragramStrings.get("profile_id_copied"));
        });
        builder.setNegativeButton(SaragramStrings.get("ok"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static void appendLine(StringBuilder sb, String label, String value) {
        if (TextUtils.isEmpty(value)) {
            return;
        }
        if (sb.length() > 0) {
            sb.append('\n');
        }
        sb.append(label).append(": ").append(value);
    }

    private static String formatExactDateTime(long millis) {
        String timeStr = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(millis));
        if (SaragramConfig.isJalaliEnabled()) {
            String dateStr = JalaliCalendar.formatFullDate(millis);
            String full = dateStr + " - " + timeStr;
            return SaragramStrings.isPersian() ? SaragramStrings.toPersianDigits(full) : full;
        }
        String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(millis));
        return dateStr + " " + timeStr;
    }
}
