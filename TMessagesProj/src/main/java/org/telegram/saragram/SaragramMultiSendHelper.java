package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Multi-Send / Broadcast helper: sends a direct, non-forwarded message to multiple selected chats.
 */
public final class SaragramMultiSendHelper {

    private SaragramMultiSendHelper() {
    }

    public static void startMultiSend(Context context, BaseFragment fragment, int account, String initialText) {
        if (context == null) {
            return;
        }
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setMinLines(3);
        input.setHint(SaragramStrings.get("multi_send_msg_hint"));
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        if (!TextUtils.isEmpty(initialText)) {
            input.setText(initialText);
            input.setSelection(initialText.length());
        }
        container.addView(input, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 20, 8, 20, 0));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("multi_send_action"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("multi_send_pick_chats"), (d, w) -> {
            String text = input.getText() != null ? input.getText().toString().trim() : "";
            if (!text.isEmpty()) {
                showChatPicker(context, fragment, account, text);
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static void showChatPicker(Context context, BaseFragment fragment, int account, String messageText) {
        MessagesController mc = MessagesController.getInstance(account);
        ArrayList<TLRPC.Dialog> allDialogs = mc.getAllDialogs();
        List<Long> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (int i = 0; i < allDialogs.size() && ids.size() < 40; i++) {
            TLRPC.Dialog dlg = allDialogs.get(i);
            if (dlg == null || dlg.id == 0 || DialogObject.isEncryptedDialog(dlg.id)) {
                continue;
            }
            String title = resolveDialogName(mc, dlg.id);
            if (!TextUtils.isEmpty(title)) {
                ids.add(dlg.id);
                names.add(title);
            }
        }
        if (ids.isEmpty()) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("multi_send_none"));
            }
            return;
        }

        CharSequence[] items = names.toArray(new CharSequence[0]);
        boolean[] checked = new boolean[ids.size()];

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("multi_send_pick_chats"));
        builder.setMultiChoiceItems(items, checked, (dialog, which, isChecked) -> checked[which] = isChecked);
        builder.setPositiveButton(SaragramStrings.get("send_action"), (d, w) -> {
            List<Long> targets = new ArrayList<>();
            for (int i = 0; i < checked.length; i++) {
                if (checked[i]) {
                    targets.add(ids.get(i));
                }
            }
            if (targets.isEmpty()) {
                if (fragment != null) {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("multi_send_none"));
                }
                return;
            }
            sendToTargets(fragment, account, targets, messageText);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        builder.show();
    }

    private static void sendToTargets(BaseFragment fragment, int account, List<Long> targets, String messageText) {
        SendMessagesHelper smh = SendMessagesHelper.getInstance(account);
        for (int i = 0; i < targets.size(); i++) {
            final long dialogId = targets.get(i);
            final boolean isLast = (i == targets.size() - 1);
            AndroidUtilities.runOnUIThread(() -> {
                String finalText = applyAutoSignature(account, dialogId, messageText);
                smh.sendMessage(SendMessagesHelper.SendMessageParams.of(finalText, dialogId));
                if (isLast && fragment != null) {
                    String done = SaragramStrings.format("multi_send_done_fmt", targets.size());
                    SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, done);
                    SaragramAccessibility.announce(done);
                }
            }, i * 260L);
        }
    }

    public static String applyAutoSignature(int account, long dialogId, String text) {
        int mode = SaragramConfig.getAutoSignatureMode();
        if (mode == SaragramConfig.AUTO_SIG_OFF || TextUtils.isEmpty(text)) {
            return text;
        }
        String sig = SaragramConfig.getAutoSignatureText();
        if (TextUtils.isEmpty(sig)) {
            return text;
        }
        if (mode == SaragramConfig.AUTO_SIG_CHANNELS) {
            if (dialogId >= 0) {
                return text;
            }
            TLRPC.Chat chat = MessagesController.getInstance(account).getChat(-dialogId);
            if (chat == null || !ChatObject.isChannelAndNotMegaGroup(chat)) {
                return text;
            }
        }
        if (text.endsWith(sig)) {
            return text;
        }
        return text + "\n\n" + sig;
    }

    public static String resolveDialogName(MessagesController mc, long dialogId) {
        if (dialogId > 0) {
            TLRPC.User u = mc.getUser(dialogId);
            return u != null ? UserObject.getUserName(u) : "";
        } else {
            TLRPC.Chat c = mc.getChat(-dialogId);
            return c != null && !TextUtils.isEmpty(c.title) ? c.title : "";
        }
    }
}
