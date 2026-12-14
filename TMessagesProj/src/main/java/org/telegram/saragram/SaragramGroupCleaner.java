package org.telegram.saragram;

import android.content.Context;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.util.ArrayList;

public final class SaragramGroupCleaner {

    private SaragramGroupCleaner() {
    }

    public static void confirmAndDeleteMyMessages(BaseFragment fragment, int account, long dialogId) {
        if (fragment == null || fragment.getParentActivity() == null || dialogId == 0) {
            return;
        }
        Context context = fragment.getParentActivity();
        AlertDialog.Builder confirm = new AlertDialog.Builder(context);
        confirm.setTitle(SaragramStrings.get("delete_my_msgs_title"));
        confirm.setMessage(SaragramStrings.get("delete_my_msgs_confirm"));
        confirm.setPositiveButton(SaragramStrings.get("delete_action"), (d, w) -> runCleanup(fragment, account, dialogId));
        confirm.setNegativeButton(SaragramStrings.get("cancel"), null);
        fragment.showDialog(confirm.create());
    }

    private static void runCleanup(BaseFragment fragment, int account, long dialogId) {
        Context context = fragment.getParentActivity();
        if (context == null) {
            return;
        }
        TLRPC.InputPeer peer = MessagesController.getInstance(account).getInputPeer(dialogId);
        if (peer == null) {
            return;
        }
        AlertDialog progress = new AlertDialog(context, AlertDialog.ALERT_TYPE_SPINNER);
        progress.setCanCancel(true);
        final boolean[] cancelled = new boolean[]{false};
        final int[] totalDeleted = new int[]{0};
        progress.setOnCancelListener(d -> cancelled[0] = true);
        try {
            progress.show();
        } catch (Exception ignore) {
        }
        fetchNextPage(fragment, account, dialogId, peer, 0, cancelled, totalDeleted, progress);
    }

    private static void fetchNextPage(
            BaseFragment fragment,
            int account,
            long dialogId,
            TLRPC.InputPeer peer,
            int offsetId,
            boolean[] cancelled,
            int[] totalDeleted,
            AlertDialog progress
    ) {
        if (cancelled[0]) {
            finish(fragment, totalDeleted[0], progress);
            return;
        }
        TLRPC.TL_messages_search req = new TLRPC.TL_messages_search();
        req.peer = peer;
        req.q = "";
        req.from_id = new TLRPC.TL_inputPeerSelf();
        req.filter = new TLRPC.TL_inputMessagesFilterEmpty();
        req.offset_id = offsetId;
        req.limit = 100;

        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (cancelled[0] || error != null || !(response instanceof TLRPC.messages_Messages)) {
                finish(fragment, totalDeleted[0], progress);
                return;
            }
            TLRPC.messages_Messages res = (TLRPC.messages_Messages) response;
            if (res.messages == null || res.messages.isEmpty()) {
                finish(fragment, totalDeleted[0], progress);
                return;
            }
            ArrayList<Integer> ids = new ArrayList<>(res.messages.size());
            int nextOffset = offsetId;
            for (TLRPC.Message msg : res.messages) {
                if (msg == null) {
                    continue;
                }
                if (nextOffset == 0 || msg.id < nextOffset) {
                    nextOffset = msg.id;
                }
                if (!(msg instanceof TLRPC.TL_messageService)) {
                    ids.add(msg.id);
                }
            }
            if (!ids.isEmpty()) {
                MessagesController.getInstance(account).deleteMessages(ids, null, null, dialogId, 0, true, 0);
                totalDeleted[0] += ids.size();
            }
            if (res.messages.size() < 100 || nextOffset == offsetId) {
                finish(fragment, totalDeleted[0], progress);
                return;
            }
            final int next = nextOffset;
            AndroidUtilities.runOnUIThread(
                    () -> fetchNextPage(fragment, account, dialogId, peer, next, cancelled, totalDeleted, progress),
                    350L
            );
        }));
    }

    private static void finish(BaseFragment fragment, int count, AlertDialog progress) {
        try {
            progress.dismiss();
        } catch (Exception ignore) {
        }
        String text = count > 0
                ? SaragramStrings.format("delete_my_msgs_done_fmt", count)
                : SaragramStrings.get("delete_my_msgs_none");
        if (fragment != null) {
            SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, text);
        }
        SaragramAccessibility.announce(text);
    }
}
