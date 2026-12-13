package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Built-in offline Quick Notes & To-Do Checklist screen.
 */
public class SaragramQuickNotesActivity extends UniversalFragment {

    private static final int ID_ADD_NOTE = 100;
    private static final int ID_EXPORT_TXT = 101;
    private static final int ID_BASE_NOTE = 5000;

    private List<SaragramQuickNotesManager.NoteItem> current = new ArrayList<>();

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return SaragramStrings.get("quick_notes_title");
    }

    @Override
    public void onResume() {
        super.onResume();
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(false);
        }
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asButton(ID_ADD_NOTE, "+ " + SaragramStrings.get("quick_notes_add")));
        current = SaragramQuickNotesManager.getAll();
        if (current.isEmpty()) {
            items.add(UItem.asShadow(SaragramStrings.get("quick_notes_empty")));
            return;
        }
        for (int i = 0; i < current.size(); i++) {
            SaragramQuickNotesManager.NoteItem n = current.get(i);
            String prefix = (n.pinned ? "★ " : "") + (n.isTodo ? (n.done ? "[✓] " : "[ ] ") : "");
            String sub = TextUtils.isEmpty(n.body) ? "" : n.body;
            if (n.isTodo) {
                items.add(UItem.asCheck(ID_BASE_NOTE + i, prefix + n.title).setChecked(n.done));
            } else {
                items.add(UItem.asButton(ID_BASE_NOTE + i, prefix + n.title, sub));
            }
        }
        items.add(UItem.asShadow(null));
        items.add(UItem.asButton(ID_EXPORT_TXT, SaragramStrings.get("quick_notes_export")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_ADD_NOTE) {
            showEditorDialog(null);
            return;
        }
        if (item.id == ID_EXPORT_TXT && getParentActivity() != null) {
            String fileName = SaragramQuickNotesManager.buildExportFileName();
            boolean ok = SaragramMediaSaver.saveTextToDownloads(getParentActivity(), fileName, SaragramQuickNotesManager.exportAllToText());
            if (ok) {
                SaragramUi.showBulletinSafe(this, org.telegram.messenger.R.raw.contact_check, SaragramStrings.format("quick_notes_exported_fmt", fileName));
            } else {
                SaragramUi.showErrorBulletinSafe(this, SaragramStrings.get("chat_export_failed"));
            }
            return;
        }
        int idx = item.id - ID_BASE_NOTE;
        if (idx < 0 || idx >= current.size()) {
            return;
        }
        SaragramQuickNotesManager.NoteItem n = current.get(idx);
        if (n.isTodo) {
            SaragramQuickNotesManager.toggleDone(n.id);
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        } else {
            showEditorDialog(n);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        int idx = item.id - ID_BASE_NOTE;
        if (idx < 0 || idx >= current.size() || getParentActivity() == null) {
            return false;
        }
        SaragramQuickNotesManager.NoteItem n = current.get(idx);
        String[] actions = new String[]{
                SaragramStrings.get("quick_notes_pin"),
                SaragramStrings.get("copy_text"),
                SaragramStrings.get("clear")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(n.title);
        b.setItems(actions, (d, which) -> {
            if (which == 0) {
                SaragramQuickNotesManager.togglePin(n.id);
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            } else if (which == 1) {
                AndroidUtilities.addToClipboard(TextUtils.isEmpty(n.body) ? n.title : (n.title + "\n" + n.body));
                SaragramUi.showCopyBulletinSafe(this, SaragramStrings.get("acc_copied_announcement"));
            } else if (which == 2) {
                SaragramQuickNotesManager.delete(n.id);
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            }
        });
        showDialog(b.create());
        return true;
    }

    private void showEditorDialog(SaragramQuickNotesManager.NoteItem existing) {
        Context ctx = getParentActivity();
        if (ctx == null) {
            return;
        }
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));

        EditText titleIn = new EditText(ctx);
        SaragramUi.styleEditText(titleIn, null);
        titleIn.setSingleLine(true);
        titleIn.setHint(SaragramStrings.get("quick_notes_hint_title"));
        titleIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        titleIn.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        if (existing != null) titleIn.setText(existing.title);
        box.addView(titleIn);

        EditText bodyIn = new EditText(ctx);
        SaragramUi.styleEditText(bodyIn, null);
        bodyIn.setMinLines(3);
        bodyIn.setHint(SaragramStrings.get("quick_notes_hint_body"));
        bodyIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        bodyIn.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        if (existing != null) bodyIn.setText(existing.body);
        box.addView(bodyIn);

        CheckBox todoCheck = new CheckBox(ctx);
        todoCheck.setText(SaragramStrings.get("quick_notes_is_todo"));
        todoCheck.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        todoCheck.setChecked(existing != null && existing.isTodo);
        box.addView(todoCheck);

        CheckBox pinCheck = new CheckBox(ctx);
        pinCheck.setText(SaragramStrings.get("quick_notes_pin"));
        pinCheck.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        pinCheck.setChecked(existing != null && existing.pinned);
        box.addView(pinCheck);

        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle(SaragramStrings.get("quick_notes_add"));
        b.setView(box);
        b.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            String t = titleIn.getText() != null ? titleIn.getText().toString() : "";
            String body = bodyIn.getText() != null ? bodyIn.getText().toString() : "";
            SaragramQuickNotesManager.addOrUpdate(existing != null ? existing.id : null, t, body, todoCheck.isChecked(), pinCheck.isChecked());
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(b.create());
    }
}
