package org.telegram.saragram;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

public class SaragramRemindersActivity extends UniversalFragment {

    private List<SaragramReminderManager.ReminderItem> current = new ArrayList<>();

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
        return SaragramStrings.get("reminders_title");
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
        current = SaragramReminderManager.getAllActive();
        if (current.isEmpty()) {
            items.add(UItem.asShadow(SaragramStrings.get("reminders_empty")));
            return;
        }
        for (int i = 0; i < current.size(); i++) {
            SaragramReminderManager.ReminderItem r = current.get(i);
            String title = (r.chatTitle.isEmpty() ? ("#" + r.msgId) : r.chatTitle) + " • " + SaragramReminderManager.formatTriggerTime(r.triggerAtMs);
            items.add(UItem.asButton(3000 + i, title, r.snippet));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        int idx = item.id - 3000;
        if (idx < 0 || idx >= current.size()) {
            return;
        }
        SaragramReminderManager.ReminderItem r = current.get(idx);
        Bundle args = new Bundle();
        if (r.dialogId > 0) {
            args.putLong("user_id", r.dialogId);
        } else {
            args.putLong("chat_id", -r.dialogId);
        }
        args.putInt("message_id", r.msgId);
        presentFragment(new ChatActivity(args));
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        int idx = item.id - 3000;
        if (idx < 0 || idx >= current.size() || getParentActivity() == null) {
            return false;
        }
        SaragramReminderManager.ReminderItem r = current.get(idx);
        AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
        b.setTitle(SaragramStrings.get("reminders_title"));
        b.setMessage(r.snippet);
        b.setPositiveButton(SaragramStrings.get("clear"), (d, w) -> {
            SaragramReminderManager.cancelReminder(getParentActivity(), r.id);
            SaragramUi.showBulletinSafe(this, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("reminder_cancelled"));
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        showDialog(b.create());
        return true;
    }
}
