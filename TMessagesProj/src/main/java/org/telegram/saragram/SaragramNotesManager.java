package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

public final class SaragramNotesManager {

    private static final String PREFS_NAME = "saragram_notes";
    private static volatile SharedPreferences prefs;

    private SaragramNotesManager() {
    }

    private static SharedPreferences getPrefs() {
        if (prefs == null && ApplicationLoader.applicationContext != null) {
            synchronized (SaragramNotesManager.class) {
                if (prefs == null) {
                    prefs = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
        return prefs;
    }

    public static String getNote(long dialogId) {
        if (dialogId == 0) {
            return "";
        }
        SharedPreferences p = getPrefs();
        return p != null ? p.getString("note_" + dialogId, "") : "";
    }

    public static void setNote(long dialogId, String note) {
        if (dialogId == 0) {
            return;
        }
        SharedPreferences p = getPrefs();
        if (p != null) {
            String trimmed = note == null ? "" : note.trim();
            if (trimmed.isEmpty()) {
                p.edit().remove("note_" + dialogId).apply();
            } else {
                p.edit().putString("note_" + dialogId, trimmed).apply();
            }
        }
    }

    public static void showEditDialog(Context context, BaseFragment fragment, long dialogId, Runnable onSaved) {
        if (context == null || dialogId == 0) {
            return;
        }
        FrameLayout container = new FrameLayout(context);
        EditText input = new EditText(context);
        SaragramUi.styleEditText(input, null);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(2);
        input.setMaxLines(6);
        input.setHint(SaragramStrings.get("profile_note_hint"));
        input.setText(getNote(dialogId));
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        container.addView(input, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT,
                LayoutHelper.WRAP_CONTENT,
                0,
                24, 8, 24, 0
        ));

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("profile_note_label"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            setNote(dialogId, input.getText() != null ? input.getText().toString() : "");
            if (fragment != null) {
                SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("profile_note_saved"));
            }
            if (onSaved != null) {
                onSaved.run();
            }
        });
        if (!TextUtils.isEmpty(getNote(dialogId))) {
            builder.setNeutralButton(SaragramStrings.get("clear"), (d, w) -> {
                setNote(dialogId, "");
                if (onSaved != null) {
                    onSaved.run();
                }
            });
        }
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }
}
