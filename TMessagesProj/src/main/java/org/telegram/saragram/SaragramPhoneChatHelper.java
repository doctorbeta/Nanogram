package org.telegram.saragram;

import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

public final class SaragramPhoneChatHelper {

    private SaragramPhoneChatHelper() {
    }

    public static void showDialog(BaseFragment fragment, int currentAccount) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        Context context = fragment.getParentActivity();
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_PHONE);
        input.setHint(SaragramStrings.get("direct_phone_hint"));
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(input, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT,
                LayoutHelper.WRAP_CONTENT,
                0,
                24, 8, 24, 0
        ));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("direct_phone_title"));
        builder.setMessage(SaragramStrings.get("direct_phone_desc"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("open_chat_action"), (d, w) -> {
            String raw = input.getText() != null ? input.getText().toString() : "";
            String normalized = normalizePhone(raw);
            if (TextUtils.isEmpty(normalized)) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("direct_phone_invalid"));
                return;
            }
            resolveAndOpen(fragment, currentAccount, normalized);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        fragment.showDialog(builder.create());
    }

    private static String normalizePhone(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '۰' && c <= '۹') {
                sb.append((char) ('0' + (c - '۰')));
            } else if (c >= '٠' && c <= '٩') {
                sb.append((char) ('0' + (c - '٠')));
            } else if (c >= '0' && c <= '9') {
                sb.append(c);
            } else if (c == '+' && sb.length() == 0) {
                sb.append('+');
            }
        }
        String cleaned = sb.toString();
        if (cleaned.startsWith("00")) {
            cleaned = "+" + cleaned.substring(2);
        } else if (cleaned.startsWith("09") && cleaned.length() == 11) {
            cleaned = "+98" + cleaned.substring(1);
        } else if (!cleaned.startsWith("+") && cleaned.length() >= 7) {
            cleaned = "+" + cleaned;
        }
        return cleaned.length() >= 8 ? cleaned : "";
    }

    private static void resolveAndOpen(BaseFragment fragment, int account, String phone) {
        Context context = fragment.getParentActivity();
        if (context == null) {
            return;
        }
        AlertDialog progress = new AlertDialog(context, AlertDialog.ALERT_TYPE_SPINNER);
        progress.setCanCancel(true);
        TLRPC.TL_contacts_resolvePhone req = new TLRPC.TL_contacts_resolvePhone();
        req.phone = phone;
        int reqId = ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            try {
                progress.dismiss();
            } catch (Exception ignore) {
            }
            if (response instanceof TLRPC.TL_contacts_resolvedPeer) {
                TLRPC.TL_contacts_resolvedPeer res = (TLRPC.TL_contacts_resolvedPeer) response;
                MessagesController mc = MessagesController.getInstance(account);
                mc.putUsers(res.users, false);
                mc.putChats(res.chats, false);
                long did = DialogObject.getPeerDialogId(res.peer);
                if (did > 0) {
                    Bundle args = new Bundle();
                    args.putLong("user_id", did);
                    fragment.presentFragment(new ChatActivity(args));
                    return;
                }
            }
            SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("direct_phone_not_found"));
        }));
        progress.setOnCancelListener(d -> ConnectionsManager.getInstance(account).cancelRequest(reqId, true));
        try {
            progress.show();
        } catch (Exception ignore) {
        }
    }
}
