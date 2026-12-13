package org.telegram.saragram;

import android.app.Activity;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Safe, rate-limited Group Member Transfer helper (opt-in, strictly default OFF).
 * Requires manual user selection, caps each batch to 20 users, inserts a 3.5s safety delay
 * between invites, handles privacy restrictions gracefully, and aborts immediately on PEER_FLOOD / FLOOD_WAIT.
 */
public final class SaragramMemberTransferHelper {

    private static final int MAX_SAFE_BATCH = 20;
    private static final long INVITE_DELAY_MS = 3500L;

    private SaragramMemberTransferHelper() {
    }

    public static void startTransferFlow(Activity activity, BaseFragment fragment, int account, long sourceChatId, ArrayList<TLObject> participants) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();

        List<TLRPC.User> candidates = extractValidUsers(account, participants);
        if (candidates.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa
                    ? "هیچ عضو قابل انتقالی در این لیست یافت نشد (لیست اعضا را کمی اسکرول کنید)."
                    : "No transferable members loaded yet.");
            return;
        }

        // Step 1: Anti-flood / anti-report explicit safety warning
        AlertDialog.Builder warn = new AlertDialog.Builder(activity);
        warn.setTitle(fa ? "انتقال امن اعضای گروه" : "Safe Group Member Transfer");
        warn.setMessage(fa
                ? "هشدار امنیتی ضدریپورت:\n"
                + "• تلگرام روی افزودن انبوه اعضا محدودیت سخت‌گیرانه دارد.\n"
                + "• در هر نوبت حداکثر ۲۰ عضو به‌صورت دستی قابل انتخاب است و بین هر دعوت ۳.۵ ثانیه تاخیر ایمن اعمال می‌شود.\n"
                + "• کاربرانی که دعوت به گروه را در حریم خصوصی بسته‌اند رد می‌شوند و در صورت دریافت هشدار Flood عملیات فوراً برای حفظ امنیت اکانت شما متوقف می‌شود.\n\n"
                + "آیا مایل به انتخاب اعضا هستید؟"
                : "Anti-Report Safety Notice:\n"
                + "• Telegram strictly limits bulk invitations.\n"
                + "• You may manually pick up to 20 members per batch with a 3.5s safety delay between invites.\n"
                + "• Privacy-restricted users are skipped and any FLOOD/PEER_FLOOD response aborts immediately to protect your account.\n\n"
                + "Continue to select members?");
        warn.setPositiveButton(fa ? "ادامه و انتخاب اعضا" : "Select Members", (d, w) -> showMemberPicker(activity, fragment, account, sourceChatId, candidates));
        warn.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, warn);
    }

    private static List<TLRPC.User> extractValidUsers(int account, ArrayList<TLObject> participants) {
        List<TLRPC.User> out = new ArrayList<>();
        if (participants == null) return out;
        MessagesController mc = MessagesController.getInstance(account);
        long selfId = UserConfig.getInstance(account).getClientUserId();
        Set<Long> seen = new HashSet<>();
        for (TLObject obj : participants) {
            long uid = 0;
            if (obj instanceof TLRPC.ChannelParticipant) {
                TLRPC.ChannelParticipant cp = (TLRPC.ChannelParticipant) obj;
                if (cp.peer instanceof TLRPC.TL_peerUser) {
                    uid = cp.peer.user_id;
                } else {
                    uid = cp.user_id;
                }
            } else if (obj instanceof TLRPC.ChatParticipant) {
                uid = ((TLRPC.ChatParticipant) obj).user_id;
            }
            if (uid <= 0 || uid == selfId || !seen.add(uid)) continue;
            TLRPC.User u = mc.getUser(uid);
            if (u == null || u.bot || u.deleted || u.self) continue;
            out.add(u);
            if (out.size() >= 150) break;
        }
        return out;
    }

    private static void showMemberPicker(Activity activity, BaseFragment fragment, int account, long sourceChatId, List<TLRPC.User> candidates) {
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] names = new CharSequence[candidates.size()];
        boolean[] checked = new boolean[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            TLRPC.User u = candidates.get(i);
            String uname = !TextUtils.isEmpty(u.username) ? (" (@" + u.username + ")") : "";
            names[i] = UserObject.getUserName(u) + uname;
        }

        android.widget.LinearLayout listBox = new android.widget.LinearLayout(activity);
        listBox.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(16);
        listBox.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));
        int textColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack);

        for (int i = 0; i < candidates.size(); i++) {
            final int idx = i;
            android.widget.CheckBox cb = new android.widget.CheckBox(activity);
            cb.setText(names[i]);
            cb.setTextColor(textColor);
            cb.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(8), AndroidUtilities.dp(6), AndroidUtilities.dp(8));
            cb.setOnCheckedChangeListener((btn, isChecked) -> {
                if (isChecked) {
                    int count = 0;
                    for (boolean c : checked) if (c) count++;
                    if (count >= MAX_SAFE_BATCH) {
                        btn.setChecked(false);
                        SaragramUi.showErrorBulletinSafe(fragment, fa
                                ? ("برای جلوگیری از ریپورت، حداکثر " + MAX_SAFE_BATCH + " نفر در هر نوبت مجاز است.")
                                : ("Maximum " + MAX_SAFE_BATCH + " users per safe batch."));
                        return;
                    }
                    checked[idx] = true;
                } else {
                    checked[idx] = false;
                }
            });
            listBox.addView(cb);
        }

        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(listBox);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa
                ? ("انتخاب اعضا (حداکثر " + MAX_SAFE_BATCH + " نفر)")
                : ("Select Members (max " + MAX_SAFE_BATCH + ")"));
        b.setView(scroll);
        b.setPositiveButton(fa ? "انتخاب گروه/کانال مقصد" : "Choose Destination", (d, w) -> {
            List<TLRPC.User> chosen = new ArrayList<>();
            for (int i = 0; i < candidates.size(); i++) {
                if (checked[i]) chosen.add(candidates.get(i));
            }
            if (chosen.isEmpty()) {
                SaragramUi.showErrorBulletinSafe(fragment, fa ? "هیچ عضوی انتخاب نشد." : "No members selected.");
                return;
            }
            showDestinationPicker(activity, fragment, account, sourceChatId, chosen);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    private static void showDestinationPicker(Activity activity, BaseFragment fragment, int account, long sourceChatId, List<TLRPC.User> chosen) {
        boolean fa = SaragramStrings.isPersian();
        MessagesController mc = MessagesController.getInstance(account);
        ArrayList<TLRPC.Dialog> dialogs = mc.getAllDialogs();
        List<TLRPC.Chat> targets = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        if (dialogs != null) {
            for (TLRPC.Dialog d : dialogs) {
                if (d == null || d.id >= 0) continue;
                long cid = -d.id;
                if (cid == sourceChatId || !seen.add(cid)) continue;
                TLRPC.Chat c = mc.getChat(cid);
                if (c != null && !c.left && !c.kicked && ChatObject.canAddUsers(c)) {
                    targets.add(c);
                }
            }
        }
        if (targets.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa
                    ? "هیچ گروه یا کانالی که مجوز افزودن عضو داشته باشید پیدا نشد."
                    : "No destination groups/channels with add-user permission found.");
            return;
        }
        CharSequence[] labels = new CharSequence[targets.size()];
        for (int i = 0; i < targets.size(); i++) {
            TLRPC.Chat c = targets.get(i);
            String kind = ChatObject.isChannelAndNotMegaGroup(c)
                    ? (fa ? "کانال" : "Channel")
                    : (fa ? "گروه" : "Group");
            labels[i] = c.title + " (" + kind + ")";
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa
                ? ("مقصد انتقال (" + chosen.size() + " عضو)")
                : ("Destination (" + chosen.size() + " members)"));
        b.setItems(labels, (d, which) -> {
            if (which >= 0 && which < targets.size()) {
                runThrottledInvites(activity, fragment, account, targets.get(which), chosen);
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    private static void runThrottledInvites(Activity activity, BaseFragment fragment, int account, TLRPC.Chat targetChat, List<TLRPC.User> users) {
        boolean fa = SaragramStrings.isPersian();
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa
                ? ("شروع انتقال امن " + users.size() + " عضو به «" + targetChat.title + "»...")
                : ("Starting safe transfer of " + users.size() + " members to " + targetChat.title + "..."));
        final int[] stats = new int[]{0, 0, 0}; // [invited, skippedPrivacyOrDup, errors]
        final boolean[] abortedFlood = new boolean[]{false};
        inviteNext(activity, fragment, account, targetChat, users, 0, stats, abortedFlood);
    }

    private static void inviteNext(Activity activity, BaseFragment fragment, int account, TLRPC.Chat targetChat,
                                   List<TLRPC.User> users, int idx, int[] stats, boolean[] abortedFlood) {
        if (abortedFlood[0] || idx >= users.size()) {
            showFinalSummary(activity, fragment, targetChat, stats, abortedFlood[0]);
            return;
        }
        TLRPC.User u = users.get(idx);
        MessagesController mc = MessagesController.getInstance(account);
        TLRPC.InputUser inputUser = mc.getInputUser(u);
        TLObject req;
        if (ChatObject.isChannel(targetChat)) {
            TLRPC.TL_channels_inviteToChannel r = new TLRPC.TL_channels_inviteToChannel();
            r.channel = mc.getInputChannel(targetChat.id);
            r.users.add(inputUser);
            req = r;
        } else {
            TLRPC.TL_messages_addChatUser r = new TLRPC.TL_messages_addChatUser();
            r.chat_id = targetChat.id;
            r.user_id = inputUser;
            r.fwd_limit = 50;
            req = r;
        }
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (error == null) {
                stats[0]++;
                if (response instanceof TLRPC.TL_messages_invitedUsers) {
                    mc.processUpdates(((TLRPC.TL_messages_invitedUsers) response).updates, false);
                }
            } else {
                String txt = error.text != null ? error.text : "";
                if (txt.contains("PEER_FLOOD") || txt.contains("FLOOD_WAIT")) {
                    abortedFlood[0] = true;
                    showFinalSummary(activity, fragment, targetChat, stats, true);
                    return;
                } else if (txt.contains("PRIVACY") || txt.contains("ALREADY") || txt.contains("CHANNELS_TOO_MUCH") || txt.contains("USER_NOT_MUTUAL_CONTACT")) {
                    stats[1]++;
                } else {
                    stats[2]++;
                }
            }
            if (idx + 1 < users.size()) {
                AndroidUtilities.runOnUIThread(
                        () -> inviteNext(activity, fragment, account, targetChat, users, idx + 1, stats, abortedFlood),
                        INVITE_DELAY_MS
                );
            } else {
                showFinalSummary(activity, fragment, targetChat, stats, false);
            }
        }));
    }

    private static void showFinalSummary(Activity activity, BaseFragment fragment, TLRPC.Chat targetChat, int[] stats, boolean floodAborted) {
        boolean fa = SaragramStrings.isPersian();
        String msg = fa
                ? ("مقصد: " + targetChat.title + "\n"
                + "دعوت موفق: " + stats[0] + "\n"
                + "رد شده (حریم خصوصی یا عضو قبلی): " + stats[1] + "\n"
                + "خطاهای دیگر: " + stats[2]
                + (floodAborted ? "\n\nهشدار: محدودیت Flood از تلگرام دریافت شد و عملیات برای حفظ امنیت اکانت فوراً متوقف شد." : ""))
                : ("Destination: " + targetChat.title + "\n"
                + "Invited: " + stats[0] + "\n"
                + "Skipped (privacy/already member): " + stats[1] + "\n"
                + "Other errors: " + stats[2]
                + (floodAborted ? "\n\nStopped early due to Telegram FLOOD/PEER_FLOOD protection." : ""));
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "نتیجه انتقال اعضای گروه" : "Member Transfer Summary");
        b.setMessage(msg);
        b.setPositiveButton(SaragramStrings.get("ok"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
        SaragramAccessibility.announce(msg);
    }
}
