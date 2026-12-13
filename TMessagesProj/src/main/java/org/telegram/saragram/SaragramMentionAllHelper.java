package org.telegram.saragram;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ChatActivityEnterView;
import org.telegram.ui.Components.URLSpanUserMention;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SaragramMentionAllHelper {

    private static final int MAX_MENTIONS = 80;

    private SaragramMentionAllHelper() {
    }

    public static void insertMentionAll(
            BaseFragment fragment,
            int account,
            TLRPC.Chat chat,
            TLRPC.ChatFull chatInfo,
            ChatActivityEnterView enterView
    ) {
        if (fragment == null || enterView == null || enterView.getEditField() == null) {
            return;
        }
        MessagesController mc = MessagesController.getInstance(account);
        if (chatInfo != null && chatInfo.participants != null
                && chatInfo.participants.participants != null
                && !chatInfo.participants.participants.isEmpty()) {
            List<TLRPC.User> users = new ArrayList<>();
            for (TLRPC.ChatParticipant p : chatInfo.participants.participants) {
                if (p != null && p.user_id != 0) {
                    TLRPC.User u = mc.getUser(p.user_id);
                    if (u != null) {
                        users.add(u);
                    }
                }
            }
            applyMentions(fragment, account, users, enterView);
            return;
        }

        if (chat != null && ChatObject.isChannel(chat) && !ChatObject.isChannelAndNotMegaGroup(chat)) {
            TLRPC.TL_channels_getParticipants req = new TLRPC.TL_channels_getParticipants();
            req.channel = MessagesController.getInputChannel(chat);
            req.filter = new TLRPC.TL_channelParticipantsRecent();
            req.offset = 0;
            req.limit = MAX_MENTIONS;
            req.hash = 0;
            ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                if (fragment.getParentActivity() == null || enterView.getEditField() == null) {
                    return;
                }
                if (response instanceof TLRPC.TL_channels_channelParticipants) {
                    TLRPC.TL_channels_channelParticipants res = (TLRPC.TL_channels_channelParticipants) response;
                    mc.putUsers(res.users, false);
                    applyMentions(fragment, account, res.users, enterView);
                } else {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("mention_all_no_members"));
                }
            }));
            return;
        }

        SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("mention_all_no_members"));
    }

    private static void applyMentions(
            BaseFragment fragment,
            int account,
            List<TLRPC.User> users,
            ChatActivityEnterView enterView
    ) {
        if (users == null || users.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("mention_all_no_members"));
            return;
        }
        long selfId = UserConfig.getInstance(account).getClientUserId();
        SpannableStringBuilder sb = new SpannableStringBuilder();
        Set<Long> seen = new HashSet<>();
        int count = 0;

        for (TLRPC.User user : users) {
            if (user == null || user.id == 0 || user.id == selfId || user.bot || UserObject.isDeleted(user) || !seen.add(user.id)) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            String username = UserObject.getPublicUsername(user);
            if (!TextUtils.isEmpty(username)) {
                sb.append('@').append(username);
            } else {
                String name = !TextUtils.isEmpty(user.first_name) ? user.first_name : "User";
                int start = sb.length();
                sb.append(name);
                sb.setSpan(new URLSpanUserMention(String.valueOf(user.id), 3), start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            count++;
            if (count >= MAX_MENTIONS) {
                break;
            }
        }

        if (count == 0) {
            SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("mention_all_no_members"));
            return;
        }
        sb.append(' ');
        CharSequence existing = enterView.getEditField().getText();
        SpannableStringBuilder finalText = new SpannableStringBuilder();
        if (!TextUtils.isEmpty(existing)) {
            finalText.append(existing).append('\n');
        }
        finalText.append(sb);
        enterView.setFieldText(finalText);
        enterView.getEditField().setSelection(finalText.length());
        String msg = SaragramStrings.format("mention_all_inserted_fmt", count);
        SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, msg);
        SaragramAccessibility.announce(msg);
    }
}
