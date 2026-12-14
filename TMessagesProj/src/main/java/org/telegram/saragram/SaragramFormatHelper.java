package org.telegram.saragram;

import android.content.Context;
import android.text.Editable;

import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ChatActivityEnterView;
import org.telegram.ui.Components.EditTextCaption;
import org.telegram.ui.Components.QuoteSpan;

/**
 * One-tap Quick Format tool for the chat composer (Spoiler, Quote, Code, Bold, Italic, Strike, Underline).
 */
public final class SaragramFormatHelper {

    private SaragramFormatHelper() {
    }

    public static void showQuickFormatDialog(Context context, BaseFragment fragment, ChatActivityEnterView enterView) {
        if (context == null || enterView == null) {
            return;
        }
        EditTextCaption edit = enterView.getEditField();
        if (edit == null || edit.getText() == null || edit.getText().length() == 0) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("text_tools_empty"));
            }
            return;
        }

        String[] items = new String[]{
                SaragramStrings.get("fmt_spoiler"),
                SaragramStrings.get("fmt_quote"),
                SaragramStrings.get("fmt_mono"),
                SaragramStrings.get("fmt_bold"),
                SaragramStrings.get("fmt_italic"),
                SaragramStrings.get("fmt_strike"),
                SaragramStrings.get("fmt_underline")
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("quick_format_action"));
        builder.setItems(items, (d, which) -> applyFormat(edit, fragment, which));
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static void applyFormat(EditTextCaption edit, BaseFragment fragment, int which) {
        Editable ed = edit.getText();
        if (ed == null || ed.length() == 0) {
            return;
        }
        int start = edit.getSelectionStart();
        int end = edit.getSelectionEnd();
        if (start < 0 || end < 0 || start == end) {
            start = 0;
            end = ed.length();
            edit.setSelection(start, end);
        } else if (start > end) {
            int tmp = start;
            start = end;
            end = tmp;
            edit.setSelection(start, end);
        }

        try {
            switch (which) {
                case 0:
                    edit.makeSelectedSpoiler();
                    break;
                case 1:
                    QuoteSpan.putQuoteToEditable(ed, start, end, false);
                    break;
                case 2:
                    edit.makeSelectedMono();
                    break;
                case 3:
                    edit.makeSelectedBold();
                    break;
                case 4:
                    edit.makeSelectedItalic();
                    break;
                case 5:
                    edit.makeSelectedStrike();
                    break;
                case 6:
                    edit.makeSelectedUnderline();
                    break;
                default:
                    break;
            }
            if (fragment != null) {
                SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("fmt_applied"));
            }
            SaragramAccessibility.announce(SaragramStrings.get("fmt_applied"));
        } catch (Throwable ignore) {
        }
    }
}
