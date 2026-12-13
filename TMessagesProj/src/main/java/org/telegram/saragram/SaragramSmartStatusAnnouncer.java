package org.telegram.saragram;

import android.text.TextUtils;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

/**
 * Announces a single clean TalkBack summary of the current chat's key state.
 */
public final class SaragramSmartStatusAnnouncer {

    private SaragramSmartStatusAnnouncer() {
    }

    public static void announceChatStatus(BaseFragment fragment, int account, long dialogId, TLRPC.User user, TLRPC.Chat chat, TLRPC.ChatFull chatInfo, boolean showBulletin) {
        boolean fa = SaragramStrings.isPersian();
        MessagesController mc = MessagesController.getInstance(account);
        TLRPC.Dialog dlg = mc.dialogs_dict.get(dialogId);

        StringBuilder sb = new StringBuilder();
        if (user != null) {
            sb.append(UserObject.getUserName(user));
            String status = LocaleController.formatUserStatus(account, user);
            if (!TextUtils.isEmpty(status)) {
                sb.append("، ").append(status);
            }
        } else if (chat != null) {
            sb.append(chat.title);
            int count = chatInfo != null && chatInfo.participants_count > 0 ? chatInfo.participants_count : chat.participants_count;
            if (count > 0) {
                sb.append(fa ? "، تعداد اعضا " : ", members ").append(count);
            }
        }

        if (dlg != null) {
            if (dlg.unread_count > 0) {
                sb.append(fa ? "، پیام خوانده‌نشده " : ", unread ").append(dlg.unread_count);
            }
            if (dlg.pinned) {
                sb.append(fa ? "، سنجاق‌شده" : ", pinned");
            }
        }
        if (mc.isDialogMuted(dialogId, 0)) {
            sb.append(fa ? "، بی‌صدا" : ", muted");
        }
        if (SaragramChatLockManager.isDialogLocked(dialogId)) {
            sb.append(fa ? "، قفل‌شده" : ", locked");
        }
        if (SaragramHiddenChatsManager.isHidden(dialogId)) {
            sb.append(fa ? "، در پوشه مخفی" : ", hidden");
        }
        if (SaragramConfig.isAnyGhostActive()) {
            sb.append(fa ? "، حالت روح فعال است" : ", ghost mode active");
        }

        String summary = fa ? SaragramStrings.toPersianDigits(sb.toString()) : sb.toString();
        if (!TextUtils.isEmpty(summary)) {
            SaragramAccessibility.announce(summary);
            if (showBulletin && fragment != null) {
                SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.info, summary);
            }
        }
    }
}
