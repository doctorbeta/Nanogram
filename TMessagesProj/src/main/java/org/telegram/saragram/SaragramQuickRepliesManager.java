package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ChatActivityEnterView;

import java.util.ArrayList;
import java.util.List;

/**
 * Saved Quick Reply templates (title + message body) for 1-tap insertion in any chat.
 */
public final class SaragramQuickRepliesManager {

    private static final String PREFS_NAME = "saragram_quick_replies";
    private static final String KEY_ITEMS = "items_json";

    public static final class Template {
        public final String title;
        public final String body;

        public Template(String title, String body) {
            this.title = title;
            this.body = body;
        }
    }

    private SaragramQuickRepliesManager() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static List<Template> getAll() {
        List<Template> out = new ArrayList<>();
        SharedPreferences p = getPrefs();
        if (p == null) {
            return out;
        }
        try {
            JSONArray arr = new JSONArray(p.getString(KEY_ITEMS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) {
                    String t = o.optString("t", "");
                    String b = o.optString("b", "");
                    if (!TextUtils.isEmpty(b)) {
                        out.add(new Template(TextUtils.isEmpty(t) ? b : t, b));
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    private static void saveAll(List<Template> list) {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return;
        }
        JSONArray arr = new JSONArray();
        for (Template tpl : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("t", tpl.title);
                o.put("b", tpl.body);
                arr.put(o);
            } catch (Throwable ignore) {
            }
        }
        p.edit().putString(KEY_ITEMS, arr.toString()).apply();
    }

    public static void addTemplate(String title, String body) {
        if (TextUtils.isEmpty(body)) {
            return;
        }
        List<Template> list = getAll();
        String safeTitle = TextUtils.isEmpty(title) ? (body.length() > 28 ? body.substring(0, 28) + "…" : body) : title.trim();
        list.add(0, new Template(safeTitle, body));
        saveAll(list);
    }

    public static void removeAt(int index) {
        List<Template> list = getAll();
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            saveAll(list);
        }
    }

    public static void showInsertDialog(Context context, BaseFragment fragment, ChatActivityEnterView enterView) {
        if (context == null || enterView == null || enterView.getEditField() == null) {
            return;
        }
        List<Template> list = getAll();
        if (list.isEmpty()) {
            showAddDialog(context, fragment, () -> showInsertDialog(context, fragment, enterView));
            return;
        }
        String[] labels = new String[list.size() + 1];
        for (int i = 0; i < list.size(); i++) {
            Template t = list.get(i);
            String preview = t.body.replace('\n', ' ');
            if (preview.length() > 42) {
                preview = preview.substring(0, 42) + "…";
            }
            labels[i] = t.title + " — " + preview;
        }
        labels[list.size()] = "+ " + SaragramStrings.get("quick_replies_add");

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("quick_replies_action"));
        builder.setItems(labels, (d, which) -> {
            if (which == list.size()) {
                showAddDialog(context, fragment, () -> showInsertDialog(context, fragment, enterView));
                return;
            }
            Template chosen = list.get(which);
            String expanded = expandVariables(chosen.body);
            if (fragment instanceof org.telegram.ui.ChatActivity) {
                org.telegram.ui.ChatActivity ca = (org.telegram.ui.ChatActivity) fragment;
                expanded = SaragramChatProTools.expandTemplateVariables(expanded, ca.getCurrentAccount(), ca.getDialogId());
            }
            Editable ed = enterView.getEditField().getText();
            if (ed != null) {
                int start = Math.max(0, enterView.getEditField().getSelectionStart());
                if (ed.length() > 0 && start > 0 && !Character.isWhitespace(ed.charAt(start - 1))) {
                    ed.insert(start, " " + expanded);
                } else {
                    ed.insert(start, expanded);
                }
            }
        });
        builder.setNeutralButton(SaragramStrings.get("quick_replies_manage"), (d, w) -> showManageDialog(context, fragment));
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    public static String expandVariables(String raw) {
        if (TextUtils.isEmpty(raw)) return raw;
        long now = System.currentTimeMillis();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(now);
        int[] j = JalaliCalendar.fromMillis(now);
        String jalaliDate = String.format(java.util.Locale.US, "%04d/%02d/%02d", j[0], j[1], j[2]);
        String timeStr = String.format(java.util.Locale.US, "%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE));
        String dayName = JalaliCalendar.formatDayMonth(now);
        if (SaragramStrings.isPersian()) {
            jalaliDate = SaragramStrings.toPersianDigits(jalaliDate);
            timeStr = SaragramStrings.toPersianDigits(timeStr);
        }
        return raw
                .replace("{تاریخ}", jalaliDate).replace("{date}", jalaliDate)
                .replace("{ساعت}", timeStr).replace("{time}", timeStr)
                .replace("{روز}", dayName).replace("{day}", dayName);
    }

    public static void showManageDialog(Context context, BaseFragment fragment) {
        if (context == null) {
            return;
        }
        List<Template> list = getAll();
        if (list.isEmpty()) {
            showAddDialog(context, fragment, null);
            return;
        }
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            labels[i] = list.get(i).title + ": " + list.get(i).body;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("quick_replies_manage"));
        builder.setItems(labels, (d, which) -> {
            AlertDialog.Builder del = new AlertDialog.Builder(context);
            del.setTitle(list.get(which).title);
            del.setMessage(list.get(which).body);
            del.setPositiveButton(SaragramStrings.get("clear"), (d2, w2) -> {
                removeAt(which);
                showManageDialog(context, fragment);
            });
            del.setNegativeButton(SaragramStrings.get("cancel"), null);
            if (fragment != null) fragment.showDialog(del.create());
            else del.show();
        });
        builder.setPositiveButton(SaragramStrings.get("quick_replies_add"), (d, w) -> showAddDialog(context, fragment, () -> showManageDialog(context, fragment)));
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    public static void showAddDialog(Context context, BaseFragment fragment, Runnable onAdded) {
        if (context == null) {
            return;
        }
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));

        EditText titleIn = new EditText(context);
        SaragramUi.styleEditText(titleIn, null);
        titleIn.setSingleLine(true);
        titleIn.setHint(SaragramStrings.get("quick_replies_title_hint"));
        titleIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        titleIn.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        box.addView(titleIn);

        EditText bodyIn = new EditText(context);
        SaragramUi.styleEditText(bodyIn, null);
        bodyIn.setMinLines(3);
        bodyIn.setHint(SaragramStrings.get("quick_replies_body_hint"));
        bodyIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        bodyIn.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        box.addView(bodyIn);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("quick_replies_add"));
        builder.setView(box);
        builder.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            String t = titleIn.getText() != null ? titleIn.getText().toString().trim() : "";
            String b = bodyIn.getText() != null ? bodyIn.getText().toString().trim() : "";
            if (!b.isEmpty()) {
                addTemplate(t, b);
                if (fragment != null) {
                    SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("quick_replies_saved"));
                }
                if (onAdded != null) {
                    onAdded.run();
                }
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }
}
