package org.telegram.saragram;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

/**
 * Full-screen Encode / Decode & AES Encryption studio inside Saragram Tools.
 */
public class SaragramCodecActivity extends BaseFragment {

    private final String initialText;
    private EditText inputEdit;
    private EditText passwordEdit;
    private EditText outputEdit;

    public SaragramCodecActivity() {
        this("");
    }

    public SaragramCodecActivity(String initialText) {
        this.initialText = initialText == null ? "" : initialText;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(SaragramStrings.get("codec_title"));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(16);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        inputEdit = makeEdit(context, SaragramStrings.get("codec_input_hint"), 3);
        inputEdit.setText(initialText);
        root.addView(inputEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        passwordEdit = makeEdit(context, SaragramStrings.get("codec_aes_pass_hint"), 1);
        root.addView(passwordEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        addRow(context, root, "تشخیص خودکار دیکد", v -> runOp(t -> {
            String d = SaragramCodecManager.autoDecode(t);
            if (TextUtils.isEmpty(d)) throw new RuntimeException("not detected");
            return d;
        }), "کپی خروجی", v -> copyOutput());

        addRow(context, root, "Base64 انکد", v -> runOp(SaragramCodecManager::encodeBase64),
                "Base64 دیکد", v -> runOp(SaragramCodecManager::decodeBase64));
        addRow(context, root, "Base32 انکد", v -> runOp(SaragramCodecManager::encodeBase32),
                "Base32 دیکد", v -> runOp(SaragramCodecManager::decodeBase32));
        addRow(context, root, "Hex انکد", v -> runOp(SaragramCodecManager::encodeHex),
                "Hex دیکد", v -> runOp(SaragramCodecManager::decodeHex));
        addRow(context, root, "Binary انکد", v -> runOp(SaragramCodecManager::encodeBinary),
                "Binary دیکد", v -> runOp(SaragramCodecManager::decodeBinary));
        addRow(context, root, "URL انکد", v -> runOp(SaragramCodecManager::encodeUrl),
                "URL دیکد", v -> runOp(SaragramCodecManager::decodeUrl));
        addRow(context, root, "Unicode انکد", v -> runOp(SaragramCodecManager::encodeUnicode),
                "Unicode دیکد", v -> runOp(SaragramCodecManager::decodeUnicode));
        addRow(context, root, "ROT13", v -> runOp(SaragramCodecManager::rot13),
                "معکوس متن", v -> runOp(SaragramCodecManager::reverse));
        addRow(context, root, "Morse انکد", v -> runOp(SaragramCodecManager::encodeMorse),
                "Morse دیکد", v -> runOp(SaragramCodecManager::decodeMorse));
        addRow(context, root, "AES-256 رمزنگاری", v -> runOp(t -> {
            String pw = passwordEdit.getText().toString();
            if (TextUtils.isEmpty(pw)) throw new RuntimeException("no pass");
            return SaragramCodecManager.encryptAes(t, pw);
        }), "AES-256 رمزگشایی", v -> runOp(t -> {
            String pw = passwordEdit.getText().toString();
            if (TextUtils.isEmpty(pw)) throw new RuntimeException("no pass");
            return SaragramCodecManager.decryptAes(t, pw);
        }));
        addRow(context, root, "هش SHA-256", v -> runOp(t -> SaragramCodecManager.hash(t, "SHA-256")),
                "هش MD5", v -> runOp(t -> SaragramCodecManager.hash(t, "MD5")));

        TextView outLbl = new TextView(context);
        outLbl.setText(SaragramStrings.get("codec_result_title"));
        outLbl.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
        outLbl.setTextSize(14);
        root.addView(outLbl, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 12, 0, 4));

        outputEdit = makeEdit(context, SaragramStrings.get("codec_output_hint"), 4);
        root.addView(outputEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        fragmentView = scroll;
        return fragmentView;
    }

    private EditText makeEdit(Context ctx, String hint, int minLines) {
        EditText e = new EditText(ctx);
        SaragramUi.styleEditText(e, null);
        e.setHint(hint);
        e.setMinLines(minLines);
        e.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        e.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        return e;
    }

    private void addRow(Context ctx, LinearLayout parent, String lbl1, View.OnClickListener l1, String lbl2, View.OnClickListener l2) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button b1 = new Button(ctx);
        b1.setText(lbl1);
        b1.setAllCaps(false);
        b1.setOnClickListener(l1);
        Button b2 = new Button(ctx);
        b2.setText(lbl2);
        b2.setAllCaps(false);
        b2.setOnClickListener(l2);
        row.addView(b1, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(b2, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 2));
    }

    private interface Op {
        String run(String input) throws Exception;
    }

    private void runOp(Op op) {
        String src = inputEdit.getText() != null ? inputEdit.getText().toString() : "";
        if (TextUtils.isEmpty(src)) {
            SaragramUi.showErrorBulletinSafe(this, SaragramStrings.get("codec_input_empty"));
            return;
        }
        try {
            String out = op.run(src);
            outputEdit.setText(out);
            SaragramAccessibility.announce(out);
        } catch (Throwable e) {
            SaragramUi.showErrorBulletinSafe(this, SaragramStrings.get("codec_failed"));
        }
    }

    private void copyOutput() {
        String res = outputEdit.getText() != null ? outputEdit.getText().toString() : "";
        if (TextUtils.isEmpty(res) || getParentActivity() == null) return;
        ClipboardManager cm = (ClipboardManager) getParentActivity().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("SaragramCodec", res));
        SaragramUi.showBulletinSafe(this, R.raw.copy, SaragramStrings.get("profile_id_copied"));
    }
}
