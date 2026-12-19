package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ChatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Saragram v2.1.1 Smart Chat & Messaging Ultra Tools (#1 - #10):
 * #1 Contact online alert with ready message
 * #2 One-tap Unread & Mentions filter
 * #3 Cross-group user message search
 * #4 Local message edit history (before/after versions)
 * #5 Saved Messages categorized tabs (Text, Links, Voice, Files, Photos)
 * #6 Text snippets (/card -> full text expansion)
 * #7 Auto-archive stale muted channels inactive > X days
 * #8 Per-chat cache size inspection & 1-tap clean
 * #9 Finglish-to-Persian converter
 * #10 Offline 3-line long-post summarizer
 */
public final class SaragramChatUltraTools {

    private static final String PREFS = "saragram_chat_ultra_v211";
    private static final String KEY_SNIPPETS_JSON = "snippets_json";
    private static final String KEY_EDIT_HISTORY_JSON = "edit_history_json";
    private static final String KEY_ONLINE_WATCH_JSON = "online_watch_json";

    private static final ConcurrentHashMap<Long, String> pendingOnlineWatch = new ConcurrentHashMap<>();
    private static volatile boolean watchLoaded = false;

    private SaragramChatUltraTools() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // -------------------------------------------------------------------------
    // #1 Contact Online Alert with Ready Message
    // -------------------------------------------------------------------------

    private static void ensureWatchLoaded() {
        if (watchLoaded) return;
        watchLoaded = true;
        SharedPreferences p = getPrefs();
        if (p == null) return;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_ONLINE_WATCH_JSON, "{}"));
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                long uid = Long.parseLong(k);
                String msg = obj.optString(k, "");
                pendingOnlineWatch.put(uid, msg);
            }
        } catch (Throwable ignore) {
        }
    }

    private static void saveWatchMap() {
        SharedPreferences p = getPrefs();
        if (p == null) return;
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<Long, String> e : pendingOnlineWatch.entrySet()) {
                obj.put(String.valueOf(e.getKey()), e.getValue() == null ? "" : e.getValue());
            }
            p.edit().putString(KEY_ONLINE_WATCH_JSON, obj.toString()).apply();
        } catch (Throwable ignore) {
        }
    }

    public static void showOnlineWatchDialog(Activity activity, long userId, String userName) {
        if (activity == null || userId <= 0) return;
        ensureWatchLoaded();
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText input = SaragramUi.createTextInput(
                activity,
                fa ? "متن پیام آماده (اختیاری)..." : "Ready message text (optional)...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                true
        );
        String existing = pendingOnlineWatch.get(userId);
        if (!TextUtils.isEmpty(existing)) {
            input.setText(existing);
        }
        box.addView(input);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? ("خبر آنلاین شدن " + userName) : ("Online alert for " + userName));
        b.setMessage(fa
                ? "به محض آنلاین شدن این مخاطب، به شما خبر داده می‌شود و در صورت نوشتن متن، آماده ارسال خواهد بود."
                : "You will be notified as soon as this contact comes online, with your ready message.");
        b.setView(box);
        b.setPositiveButton(fa ? "فعال‌سازی هشدار" : "Set Alert", (d, w) -> {
            String msg = input.getText() != null ? input.getText().toString().trim() : "";
            pendingOnlineWatch.put(userId, msg);
            saveWatchMap();
            SaragramConfig.setOnlineWatchNotifyEnabled(true);
            String toast = fa ? ("هشدار آنلاین شدن برای " + userName + " ثبت شد.") : ("Online alert set for " + userName);
            Toast.makeText(activity, toast, Toast.LENGTH_SHORT).show();
            SaragramAccessibility.announce(toast);
        });
        if (pendingOnlineWatch.containsKey(userId)) {
            b.setNeutralButton(fa ? "حذف هشدار" : "Remove", (d, w) -> {
                pendingOnlineWatch.remove(userId);
                saveWatchMap();
            });
        }
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    public static void onUserStatusUpdated(int account, long userId, TLRPC.UserStatus status) {
        if (!SaragramConfig.isOnlineWatchNotifyEnabled() || userId <= 0 || !(status instanceof TLRPC.TL_userStatusOnline)) {
            return;
        }
        ensureWatchLoaded();
        if (!pendingOnlineWatch.containsKey(userId)) {
            return;
        }
        String readyText = pendingOnlineWatch.remove(userId);
        saveWatchMap();
        AndroidUtilities.runOnUIThread(() -> {
            TLRPC.User user = MessagesController.getInstance(account).getUser(userId);
            String name = user != null ? UserObject.getUserName(user) : String.valueOf(userId);
            boolean fa = SaragramStrings.isPersian();
            String alert = fa ? (name + " الان آنلاین شد!") : (name + " is now online!");
            SaragramAccessibility.announce(alert);
            SaragramA11yUltraTools.playSineToneAsync(1046.5, 90, 0.25f, 500L);
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx != null) {
                Toast.makeText(ctx, alert, Toast.LENGTH_LONG).show();
            }
            if (!TextUtils.isEmpty(readyText)) {
                SendMessagesHelper.getInstance(account).sendMessage(
                        SendMessagesHelper.SendMessageParams.of(readyText, userId)
                );
            }
        });
    }

    // -------------------------------------------------------------------------
    // #2 One-Tap Unread & Mentions Filter
    // -------------------------------------------------------------------------

    public static void showUnreadAndMentionsDialog(BaseFragment fragment, int account) {
        if (fragment == null || fragment.getParentActivity() == null) return;
        Activity activity = fragment.getParentActivity();
        MessagesController mc = MessagesController.getInstance(account);
        ArrayList<TLRPC.Dialog> dialogs = mc.getAllDialogs();
        boolean fa = SaragramStrings.isPersian();
        ArrayList<String> labels = new ArrayList<>();
        ArrayList<Long> dialogIds = new ArrayList<>();

        if (dialogs != null) {
            for (int i = 0; i < dialogs.size(); i++) {
                TLRPC.Dialog d = dialogs.get(i);
                if (d == null) continue;
                int unread = d.unread_count;
                int mentions = d.unread_mentions_count;
                int reactions = d.unread_reactions_count;
                if (unread <= 0 && mentions <= 0 && reactions <= 0 && !d.unread_mark) {
                    continue;
                }
                String title = resolveDialogTitle(mc, d.id);
                StringBuilder line = new StringBuilder(title);
                if (mentions > 0) {
                    line.append(fa ? " • @" : " • @").append(mentions).append(fa ? " منشن" : " mentions");
                }
                if (unread > 0) {
                    line.append(" • ").append(unread).append(fa ? " خوانده‌نشده" : " unread");
                } else if (d.unread_mark) {
                    line.append(fa ? " • نشان‌دار" : " • Marked unread");
                }
                labels.add(line.toString());
                dialogIds.add(d.id);
                if (labels.size() >= 80) break;
            }
        }
        if (labels.isEmpty()) {
            String emptyMsg = fa ? "هیچ چت خوانده‌نشده یا منشنی ندارید." : "You have no unread chats or mentions.";
            Toast.makeText(activity, emptyMsg, Toast.LENGTH_SHORT).show();
            SaragramAccessibility.announce(emptyMsg);
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? ("خوانده‌نشده‌ها و منشن‌ها (" + labels.size() + ")") : ("Unread & Mentions (" + labels.size() + ")"));
        b.setItems(labels.toArray(new CharSequence[0]), (dlg, which) -> {
            if (which >= 0 && which < dialogIds.size()) {
                openChatDialog(fragment, dialogIds.get(which));
            }
        });
        b.setNegativeButton(SaragramStrings.get("close"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #3 Cross-Group User Message Search
    // -------------------------------------------------------------------------

    public static void showCrossGroupUserSearchDialog(BaseFragment fragment, int account, long userId, String userName) {
        if (fragment == null || fragment.getParentActivity() == null || userId <= 0) return;
        Activity activity = fragment.getParentActivity();
        boolean fa = SaragramStrings.isPersian();

        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText queryInput = SaragramUi.createTextInput(
                activity,
                fa ? "کلمه کلیدی (خالی = همه پیام‌های این کاربر)..." : "Keyword (blank = all messages)...",
                InputType.TYPE_CLASS_TEXT,
                false
        );
        box.addView(queryInput);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? ("جست‌وجوی پیام‌های " + userName + " در گروه‌های مشترک") : ("Search " + userName + " across shared groups"));
        b.setView(box);
        b.setPositiveButton(fa ? "جست‌وجو" : "Search", (d, w) -> {
            String query = queryInput.getText() != null ? queryInput.getText().toString().trim() : "";
            runCrossGroupSearch(fragment, account, userId, userName, query);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    private static void runCrossGroupSearch(BaseFragment fragment, int account, long userId, String userName, String query) {
        Activity activity = fragment.getParentActivity();
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        MessagesController mc = MessagesController.getInstance(account);
        TLRPC.User user = mc.getUser(userId);
        if (user == null) return;

        AlertDialog spinner = new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER);
        spinner.setMessage(fa ? "در حال بررسی گروه‌های مشترک..." : "Scanning shared groups...");
        try {
            spinner.show();
        } catch (Throwable ignore) {
        }

        TLRPC.TL_messages_getCommonChats req = new TLRPC.TL_messages_getCommonChats();
        req.user_id = mc.getInputUser(user);
        req.limit = 30;
        ConnectionsManager.getInstance(account).sendRequest(req, (res, err) -> AndroidUtilities.runOnUIThread(() -> {
            try {
                spinner.dismiss();
            } catch (Throwable ignore) {
            }
            if (!(res instanceof TLRPC.messages_Chats)) {
                Toast.makeText(activity, fa ? "گروه مشترکی پیدا نشد." : "No common groups found.", Toast.LENGTH_SHORT).show();
                return;
            }
            TLRPC.messages_Chats chats = (TLRPC.messages_Chats) res;
            mc.putChats(chats.chats, false);
            if (chats.chats.isEmpty()) {
                Toast.makeText(activity, fa ? "گروه مشترکی با این کاربر ندارید." : "No common groups with this user.", Toast.LENGTH_SHORT).show();
                return;
            }
            ArrayList<String> names = new ArrayList<>();
            ArrayList<TLRPC.Chat> list = new ArrayList<>();
            for (TLRPC.Chat c : chats.chats) {
                if (c == null) continue;
                names.add(c.title + (TextUtils.isEmpty(query) ? "" : (" — «" + query + "»")));
                list.add(c);
            }
            AlertDialog.Builder pick = new AlertDialog.Builder(activity);
            pick.setTitle(fa ? ("گروه‌های مشترک با " + userName + " (" + list.size() + ")") : ("Shared groups with " + userName));
            pick.setItems(names.toArray(new CharSequence[0]), (dlg, which) -> {
                if (which >= 0 && which < list.size()) {
                    TLRPC.Chat target = list.get(which);
                    Bundle args = new Bundle();
                    args.putLong("chat_id", target.id);
                    ChatActivity chatAct = new ChatActivity(args);
                    fragment.presentFragment(chatAct);
                    AndroidUtilities.runOnUIThread(() -> {
                        try {
                            chatAct.openSearchWithText(query);
                        } catch (Throwable ignore) {
                        }
                    }, 450L);
                }
            });
            pick.setNegativeButton(SaragramStrings.get("close"), null);
            pick.show();
        }));
    }

    // -------------------------------------------------------------------------
    // #4 Local Message Edit History (Before / After Versions)
    // -------------------------------------------------------------------------

    public static void recordEditVersion(long dialogId, int messageId, String oldText, String newText) {
        if (!SaragramConfig.isLocalEditHistoryEnabled()) return;
        if (dialogId == 0 || messageId <= 0 || TextUtils.isEmpty(oldText)) return;
        if (TextUtils.equals(oldText.trim(), newText == null ? "" : newText.trim())) return;
        Utilities.globalQueue.postRunnable(() -> {
            SharedPreferences p = getPrefs();
            if (p == null) return;
            try {
                JSONObject root = new JSONObject(p.getString(KEY_EDIT_HISTORY_JSON, "{}"));
                String key = dialogId + "_" + messageId;
                JSONArray arr = root.optJSONArray(key);
                if (arr == null) arr = new JSONArray();
                JSONObject entry = new JSONObject();
                entry.put("ts", System.currentTimeMillis());
                entry.put("text", oldText.length() > 1200 ? oldText.substring(0, 1200) : oldText);
                arr.put(entry);
                while (arr.length() > 8) {
                    arr.remove(0);
                }
                root.put(key, arr);
                if (root.length() > 150) {
                    Iterator<String> it = root.keys();
                    if (it.hasNext()) {
                        root.remove(it.next());
                    }
                }
                p.edit().putString(KEY_EDIT_HISTORY_JSON, root.toString()).apply();
            } catch (Throwable ignore) {
            }
        });
    }

    public static boolean hasEditHistory(long dialogId, int messageId) {
        if (!SaragramConfig.isLocalEditHistoryEnabled() || dialogId == 0 || messageId <= 0) return false;
        SharedPreferences p = getPrefs();
        if (p == null) return false;
        String raw = p.getString(KEY_EDIT_HISTORY_JSON, "");
        return !TextUtils.isEmpty(raw) && raw.contains("\"" + dialogId + "_" + messageId + "\"");
    }

    public static void showEditHistoryDialog(Context context, long dialogId, int messageId) {
        if (context == null) return;
        boolean fa = SaragramStrings.isPersian();
        SharedPreferences p = getPrefs();
        StringBuilder sb = new StringBuilder();
        try {
            JSONObject root = new JSONObject(p != null ? p.getString(KEY_EDIT_HISTORY_JSON, "{}") : "{}");
            JSONArray arr = root.optJSONArray(dialogId + "_" + messageId);
            if (arr != null && arr.length() > 0) {
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o == null) continue;
                    String time = fmt.format(new Date(o.optLong("ts", 0L)));
                    sb.append(fa ? "نسخه قبلی #" : "Previous version #").append(i + 1)
                            .append(" (").append(time).append("):\n")
                            .append(o.optString("text", ""))
                            .append("\n\n");
                }
            }
        } catch (Throwable ignore) {
        }
        String out = sb.toString().trim();
        if (TextUtils.isEmpty(out)) {
            out = fa ? "نسخه قبلی برای این پیام روی دستگاه ثبت نشده است." : "No previous versions recorded locally for this message.";
        }
        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(fa ? "تاریخچه ویرایش پیام" : "Message Edit History");
        b.setMessage(out);
        final String copyStr = out;
        b.setPositiveButton(SaragramStrings.get("ok"), null);
        b.setNeutralButton(fa ? "کپی متن" : "Copy", (d, w) -> {
            AndroidUtilities.addToClipboard(copyStr);
            SaragramAccessibility.announce(fa ? "تاریخچه ویرایش کپی شد." : "Edit history copied.");
        });
        b.show();
    }

    // -------------------------------------------------------------------------
    // #5 Saved Messages Categorized Tabs (Text, Links, Voice, Files, Photos)
    // -------------------------------------------------------------------------

    public static void showSavedMessagesTabsDialog(BaseFragment fragment, int account) {
        if (fragment == null || fragment.getParentActivity() == null) return;
        Activity activity = fragment.getParentActivity();
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] cats = new CharSequence[]{
                fa ? "متن‌ها و یادداشت‌ها" : "Texts & Notes",
                fa ? "لینک‌ها" : "Links",
                fa ? "پیام‌های صوتی (ویس)" : "Voice Messages",
                fa ? "فایل‌ها و اسناد" : "Files & Documents",
                fa ? "عکس‌ها" : "Photos"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "دسته‌بندی پیام‌های ذخیره‌شده" : "Saved Messages Categories");
        b.setItems(cats, (d, which) -> searchSavedMessagesCategory(fragment, account, which, cats[which].toString()));
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    private static void searchSavedMessagesCategory(BaseFragment fragment, int account, int catIndex, String title) {
        Activity activity = fragment.getParentActivity();
        if (activity == null) return;
        long selfId = UserConfig.getInstance(account).getClientUserId();
        boolean fa = SaragramStrings.isPersian();

        TLRPC.TL_messages_search req = new TLRPC.TL_messages_search();
        req.peer = MessagesController.getInstance(account).getInputPeer(selfId);
        req.q = "";
        req.limit = 40;
        switch (catIndex) {
            case 1: req.filter = new TLRPC.TL_inputMessagesFilterUrl(); break;
            case 2: req.filter = new TLRPC.TL_inputMessagesFilterVoice(); break;
            case 3: req.filter = new TLRPC.TL_inputMessagesFilterDocument(); break;
            case 4: req.filter = new TLRPC.TL_inputMessagesFilterPhotos(); break;
            default: req.filter = new TLRPC.TL_inputMessagesFilterEmpty(); break;
        }
        AlertDialog spin = new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER);
        spin.setMessage(fa ? "در حال دریافت پیام‌های ذخیره‌شده..." : "Loading Saved Messages...");
        try { spin.show(); } catch (Throwable ignore) {}

        ConnectionsManager.getInstance(account).sendRequest(req, (res, err) -> AndroidUtilities.runOnUIThread(() -> {
            try { spin.dismiss(); } catch (Throwable ignore) {}
            if (!(res instanceof TLRPC.messages_Messages)) {
                Toast.makeText(activity, fa ? "موردی پیدا نشد." : "No items found.", Toast.LENGTH_SHORT).show();
                return;
            }
            TLRPC.messages_Messages msgs = (TLRPC.messages_Messages) res;
            ArrayList<String> items = new ArrayList<>();
            ArrayList<Integer> msgIds = new ArrayList<>();
            for (TLRPC.Message m : msgs.messages) {
                if (m == null) continue;
                if (catIndex == 0 && (m.media != null && !(m.media instanceof TLRPC.TL_messageMediaEmpty))) {
                    continue;
                }
                String preview = !TextUtils.isEmpty(m.message)
                        ? m.message.replace('\n', ' ').trim()
                        : (title + " #" + m.id);
                if (preview.length() > 64) preview = preview.substring(0, 64) + "…";
                items.add(preview);
                msgIds.add(m.id);
            }
            if (items.isEmpty()) {
                Toast.makeText(activity, fa ? "در این دسته پیامی وجود ندارد." : "No messages in this category.", Toast.LENGTH_SHORT).show();
                return;
            }
            AlertDialog.Builder resDlg = new AlertDialog.Builder(activity);
            resDlg.setTitle(title + " (" + items.size() + ")");
            resDlg.setItems(items.toArray(new CharSequence[0]), (dlg, w) -> {
                if (w >= 0 && w < msgIds.size()) {
                    Bundle args = new Bundle();
                    args.putLong("user_id", selfId);
                    args.putInt("message_id", msgIds.get(w));
                    fragment.presentFragment(new ChatActivity(args));
                }
            });
            resDlg.setNegativeButton(SaragramStrings.get("close"), null);
            resDlg.show();
        }));
    }

    // -------------------------------------------------------------------------
    // #6 Text Snippets (/card -> full text expansion)
    // -------------------------------------------------------------------------

    public static LinkedHashMap<String, String> getSnippets() {
        LinkedHashMap<String, String> out = new LinkedHashMap<>();
        SharedPreferences p = getPrefs();
        if (p == null) return out;
        try {
            JSONObject obj = new JSONObject(p.getString(KEY_SNIPPETS_JSON, "{}"));
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                String v = obj.optString(k, "");
                if (!TextUtils.isEmpty(k) && !TextUtils.isEmpty(v)) {
                    out.put(k, v);
                }
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    private static void saveSnippets(Map<String, String> map) {
        SharedPreferences p = getPrefs();
        if (p == null) return;
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, String> e : map.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
            p.edit().putString(KEY_SNIPPETS_JSON, obj.toString()).apply();
        } catch (Throwable ignore) {
        }
    }

    public static String expandSnippetIfMatched(String input) {
        if (!SaragramConfig.isTextSnippetsEnabled() || TextUtils.isEmpty(input)) {
            return input;
        }
        String trimmed = input.trim();
        if (!trimmed.startsWith("/")) {
            return input;
        }
        LinkedHashMap<String, String> map = getSnippets();
        if (map.isEmpty()) return input;
        String exact = map.get(trimmed);
        if (!TextUtils.isEmpty(exact)) {
            return exact;
        }
        String result = input;
        for (Map.Entry<String, String> e : map.entrySet()) {
            String key = e.getKey();
            if (result.contains(key)) {
                result = result.replace(key, e.getValue());
            }
        }
        return result;
    }

    public static void showSnippetsManagerDialog(Activity activity) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        LinkedHashMap<String, String> map = getSnippets();
        ArrayList<String> keys = new ArrayList<>(map.keySet());
        ArrayList<String> labels = new ArrayList<>();
        labels.add(fa ? "+ افزودن میانبر متنی جدید" : "+ Add new text snippet");
        for (String k : keys) {
            String val = map.get(k);
            String preview = val != null && val.length() > 40 ? val.substring(0, 40) + "…" : val;
            labels.add(k + "  ←  " + preview);
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "میانبرهای متنی سریع (Snippets)" : "Quick Text Snippets");
        b.setItems(labels.toArray(new CharSequence[0]), (d, which) -> {
            if (which == 0) {
                showAddEditSnippetDialog(activity, "", "");
            } else {
                String k = keys.get(which - 1);
                showAddEditSnippetDialog(activity, k, map.get(k));
            }
        });
        b.setNegativeButton(SaragramStrings.get("close"), null);
        b.show();
    }

    private static void showAddEditSnippetDialog(Activity activity, String oldKey, String oldVal) {
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText keyField = SaragramUi.createTextInput(activity, fa ? "کد میانبر (مثلاً /card)" : "Trigger (e.g. /card)", InputType.TYPE_CLASS_TEXT, false);
        EditText valField = SaragramUi.createTextInput(activity, fa ? "متن کامل جایگزین..." : "Full replacement text...", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, true);
        if (!TextUtils.isEmpty(oldKey)) keyField.setText(oldKey);
        if (!TextUtils.isEmpty(oldVal)) valField.setText(oldVal);
        box.addView(keyField);
        box.addView(valField);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "ویرایش میانبر متنی" : "Edit Text Snippet");
        b.setView(box);
        b.setPositiveButton(fa ? "ذخیره" : "Save", (d, w) -> {
            String k = keyField.getText() != null ? keyField.getText().toString().trim() : "";
            String v = valField.getText() != null ? valField.getText().toString().trim() : "";
            if (TextUtils.isEmpty(k) || TextUtils.isEmpty(v)) return;
            if (!k.startsWith("/")) k = "/" + k;
            LinkedHashMap<String, String> map = getSnippets();
            if (!TextUtils.isEmpty(oldKey) && !oldKey.equals(k)) {
                map.remove(oldKey);
            }
            map.put(k, v);
            saveSnippets(map);
            SaragramConfig.setTextSnippetsEnabled(true);
            Toast.makeText(activity, fa ? ("میانبر " + k + " ذخیره شد.") : ("Saved snippet " + k), Toast.LENGTH_SHORT).show();
        });
        if (!TextUtils.isEmpty(oldKey)) {
            b.setNeutralButton(fa ? "حذف" : "Delete", (d, w) -> {
                LinkedHashMap<String, String> map = getSnippets();
                map.remove(oldKey);
                saveSnippets(map);
            });
        }
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #7 Auto-Archive Stale Muted Channels Inactive > X Days
    // -------------------------------------------------------------------------

    public static void runAutoArchiveStaleMutedChannels(Activity activity, int account, boolean showToast) {
        if (!SaragramConfig.isAutoArchiveStaleChannelsEnabled() && !showToast) return;
        MessagesController mc = MessagesController.getInstance(account);
        ArrayList<TLRPC.Dialog> dialogs = mc.getAllDialogs();
        if (dialogs == null) return;
        int days = SaragramConfig.getAutoArchiveStaleDays();
        int cutoffSec = (int) (System.currentTimeMillis() / 1000L) - (days * 86400);
        int archived = 0;
        for (int i = 0; i < dialogs.size(); i++) {
            TLRPC.Dialog d = dialogs.get(i);
            if (d == null || d.id >= 0 || d.folder_id == 1 || d.pinned) continue;
            TLRPC.Chat chat = mc.getChat(-d.id);
            if (chat == null || !ChatObject.isChannelAndNotMegaGroup(chat) || chat.creator) continue;
            if (!mc.isDialogMuted(d.id, 0)) continue;
            if (d.last_message_date > 0 && d.last_message_date < cutoffSec) {
                mc.addDialogToFolder(d.id, 1, 0, 0);
                archived++;
            }
        }
        if (showToast && activity != null) {
            boolean fa = SaragramStrings.isPersian();
            String msg = archived > 0
                    ? (fa ? (archived + " کانال بی‌صدا و غیرفعال به آرشیو منتقل شد.") : (archived + " inactive muted channels archived."))
                    : (fa ? ("کانال بی‌صدا با بیش از " + days + " روز غیرفعالی پیدا نشد.") : ("No muted channels inactive for over " + days + " days."));
            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
            SaragramAccessibility.announce(msg);
        }
    }

    // -------------------------------------------------------------------------
    // #8 Per-Chat Cache Size & 1-Tap Clean
    // -------------------------------------------------------------------------

    public static void showPerChatCacheCleanDialog(Activity activity, int account, long dialogId, String chatTitle, ArrayList<MessageObject> loadedMessages) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        Utilities.globalQueue.postRunnable(() -> {
            ArrayList<File> filesToClean = new ArrayList<>();
            long totalBytes = 0L;
            FileLoader loader = FileLoader.getInstance(account);
            if (loadedMessages != null) {
                for (int i = 0; i < loadedMessages.size(); i++) {
                    MessageObject m = loadedMessages.get(i);
                    if (m == null || m.messageOwner == null) continue;
                    try {
                        File f = loader.getPathToMessage(m.messageOwner);
                        if (f != null && f.exists() && f.isFile()) {
                            filesToClean.add(f);
                            totalBytes += f.length();
                        }
                    } catch (Throwable ignore) {
                    }
                }
            }
            final long finalBytes = totalBytes;
            final int finalCount = filesToClean.size();
            AndroidUtilities.runOnUIThread(() -> {
                AlertDialog.Builder b = new AlertDialog.Builder(activity);
                b.setTitle(fa ? ("کش اختصاصی چت: " + chatTitle) : ("Chat Cache: " + chatTitle));
                b.setMessage(fa
                        ? ("تعداد فایل‌های کش‌شده در این چت: " + finalCount + "\nحجم قابل آزادسازی: " + AndroidUtilities.formatFileSize(finalBytes))
                        : ("Cached files in this chat: " + finalCount + "\nReclaimable size: " + AndroidUtilities.formatFileSize(finalBytes)));
                if (finalCount > 0) {
                    b.setPositiveButton(fa ? "پاک‌سازی کش این چت" : "Clean Chat Cache", (d, w) -> {
                        Utilities.globalQueue.postRunnable(() -> {
                            long freed = 0L;
                            for (File f : filesToClean) {
                                long sz = f.length();
                                if (f.delete()) freed += sz;
                            }
                            final long finalFreed = freed;
                            AndroidUtilities.runOnUIThread(() -> {
                                String done = fa
                                        ? ("کش این چت پاک شد (" + AndroidUtilities.formatFileSize(finalFreed) + " آزاد شد).")
                                        : ("Chat cache cleaned (" + AndroidUtilities.formatFileSize(finalFreed) + " freed).");
                                Toast.makeText(activity, done, Toast.LENGTH_SHORT).show();
                                SaragramAccessibility.announce(done);
                            });
                        });
                    });
                }
                b.setNegativeButton(SaragramStrings.get("close"), null);
                b.show();
            });
        });
    }

    // -------------------------------------------------------------------------
    // #9 Finglish-to-Persian Converter
    // -------------------------------------------------------------------------

    private static final Map<String, String> FINGLISH_DICT = new HashMap<>();

    static {
        FINGLISH_DICT.put("salam", "سلام");
        FINGLISH_DICT.put("slm", "سلام");
        FINGLISH_DICT.put("khoobi", "خوبی");
        FINGLISH_DICT.put("khobi", "خوبی");
        FINGLISH_DICT.put("khob", "خوب");
        FINGLISH_DICT.put("khoob", "خوب");
        FINGLISH_DICT.put("chetor", "چطور");
        FINGLISH_DICT.put("chetori", "چطوری");
        FINGLISH_DICT.put("dadash", "داداش");
        FINGLISH_DICT.put("refigh", "رفیق");
        FINGLISH_DICT.put("merci", "مرسی");
        FINGLISH_DICT.put("mersi", "مرسی");
        FINGLISH_DICT.put("mamnoon", "ممنون");
        FINGLISH_DICT.put("mamnon", "ممنون");
        FINGLISH_DICT.put("khodahafez", "خداحافظ");
        FINGLISH_DICT.put("khoda", "خدا");
        FINGLISH_DICT.put("farda", "فردا");
        FINGLISH_DICT.put("emrooz", "امروز");
        FINGLISH_DICT.put("dirooz", "دیروز");
        FINGLISH_DICT.put("alan", "الان");
        FINGLISH_DICT.put("bale", "بله");
        FINGLISH_DICT.put("are", "آره");
        FINGLISH_DICT.put("na", "نه");
        FINGLISH_DICT.put("man", "من");
        FINGLISH_DICT.put("to", "تو");
        FINGLISH_DICT.put("shoma", "شما");
        FINGLISH_DICT.put("ma", "ما");
        FINGLISH_DICT.put("baraye", "برای");
        FINGLISH_DICT.put("ba", "با");
        FINGLISH_DICT.put("be", "به");
        FINGLISH_DICT.put("az", "از");
        FINGLISH_DICT.put("dar", "در");
        FINGLISH_DICT.put("ke", "که");
        FINGLISH_DICT.put("in", "این");
        FINGLISH_DICT.put("oon", "اون");
        FINGLISH_DICT.put("an", "آن");
        FINGLISH_DICT.put("che", "چه");
        FINGLISH_DICT.put("khabar", "خبر");
        FINGLISH_DICT.put("koja", "کجا");
        FINGLISH_DICT.put("kojayi", "کجایی");
        FINGLISH_DICT.put("chera", "چرا");
        FINGLISH_DICT.put("bashe", "باشه");
        FINGLISH_DICT.put("ok", "باشه");
        FINGLISH_DICT.put("lotfan", "لطفاً");
        FINGLISH_DICT.put("bebakhshid", "ببخشید");
        FINGLISH_DICT.put("dost", "دوست");
        FINGLISH_DICT.put("doost", "دوست");
        FINGLISH_DICT.put("mikham", "می‌خوام");
        FINGLISH_DICT.put("mikoni", "می‌کنی");
        FINGLISH_DICT.put("chikar", "چیکار");
        FINGLISH_DICT.put("shab", "شب");
        FINGLISH_DICT.put("sobh", "صبح");
        FINGLISH_DICT.put("bekheir", "بخیر");
        FINGLISH_DICT.put("saragram", "ساراگرام");
        FINGLISH_DICT.put("telegram", "تلگرام");
    }

    public static String convertFinglishToPersian(String input) {
        if (TextUtils.isEmpty(input)) return "";
        String[] tokens = input.split("(?<=\\s)|(?=\\s)");
        StringBuilder out = new StringBuilder();
        for (String tok : tokens) {
            if (tok.trim().isEmpty()) {
                out.append(tok);
                continue;
            }
            String lower = tok.toLowerCase(Locale.US);
            // Keep URLs, @mentions, #hashtags and pure numbers intact
            if (lower.startsWith("http") || lower.startsWith("@") || lower.startsWith("#") || !lower.matches(".*[a-z].*")) {
                out.append(tok);
                continue;
            }
            String dictHit = FINGLISH_DICT.get(lower);
            if (dictHit != null) {
                out.append(dictHit);
                continue;
            }
            out.append(transliterateFinglishWord(lower));
        }
        return out.toString();
    }

    private static String transliterateFinglishWord(String w) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        int n = w.length();
        while (i < n) {
            if (i + 1 < n) {
                String pair = w.substring(i, i + 2);
                if (pair.equals("sh")) { sb.append('ش'); i += 2; continue; }
                if (pair.equals("ch")) { sb.append('چ'); i += 2; continue; }
                if (pair.equals("kh")) { sb.append('خ'); i += 2; continue; }
                if (pair.equals("gh")) { sb.append('غ'); i += 2; continue; }
                if (pair.equals("zh")) { sb.append('ژ'); i += 2; continue; }
                if (pair.equals("oo") || pair.equals("ou")) { sb.append('و'); i += 2; continue; }
                if (pair.equals("ee")) { sb.append('ی'); i += 2; continue; }
                if (pair.equals("aa")) { sb.append(i == 0 ? 'آ' : 'ا'); i += 2; continue; }
                if (pair.equals("ey") || pair.equals("ei")) { sb.append('ی'); i += 2; continue; }
            }
            char c = w.charAt(i);
            switch (c) {
                case 'a': sb.append(i == 0 ? 'ا' : (i == n - 1 ? 'ا' : 'ا')); break;
                case 'b': sb.append('ب'); break;
                case 'c': sb.append('ک'); break;
                case 'd': sb.append('د'); break;
                case 'e': if (i == 0) sb.append('ا'); else if (i == n - 1) sb.append('ه'); break;
                case 'f': sb.append('ف'); break;
                case 'g': sb.append('گ'); break;
                case 'h': sb.append('ه'); break;
                case 'i': sb.append(i == 0 ? "ای" : "ی"); break;
                case 'j': sb.append('ج'); break;
                case 'k': sb.append('ک'); break;
                case 'l': sb.append('ل'); break;
                case 'm': sb.append('م'); break;
                case 'n': sb.append('ن'); break;
                case 'o': sb.append(i == 0 ? "او" : "و"); break;
                case 'p': sb.append('پ'); break;
                case 'q': sb.append('ق'); break;
                case 'r': sb.append('ر'); break;
                case 's': sb.append('س'); break;
                case 't': sb.append('ت'); break;
                case 'u': sb.append('و'); break;
                case 'v': sb.append('و'); break;
                case 'w': sb.append('و'); break;
                case 'x': sb.append("کس"); break;
                case 'y': sb.append('ی'); break;
                case 'z': sb.append('ز'); break;
                default: sb.append(c); break;
            }
            i++;
        }
        return sb.toString();
    }

    public interface TextApplyCallback {
        void onApply(String convertedText);
    }

    public static void showFinglishDialog(Activity activity, String initialText, TextApplyCallback callback) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText input = SaragramUi.createTextInput(
                activity,
                fa ? "متن فینگلیش را بنویسید (مثلاً salam dadash khoobi)" : "Type Finglish text...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                true
        );
        if (!TextUtils.isEmpty(initialText)) {
            input.setText(initialText);
        }
        box.addView(input);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تبدیل فینگلیش به فارسی" : "Finglish to Persian Converter");
        b.setView(box);
        b.setPositiveButton(fa ? "تبدیل و درج" : "Convert & Insert", (d, w) -> {
            String src = input.getText() != null ? input.getText().toString() : "";
            String out = convertFinglishToPersian(src);
            if (callback != null) {
                callback.onApply(out);
            } else {
                AndroidUtilities.addToClipboard(out);
                Toast.makeText(activity, out, Toast.LENGTH_LONG).show();
            }
            SaragramAccessibility.announce(out);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #10 Offline 3-Line Long-Post Summarizer
    // -------------------------------------------------------------------------

    public static String summarizeTextLocally(String text) {
        if (TextUtils.isEmpty(text)) return "";
        String cleaned = text.replaceAll("\\s+", " ").trim();
        if (cleaned.length() <= 160) return cleaned;

        String[] rawSentences = cleaned.split("(?<=[.!؟?\\n])\\s+");
        if (rawSentences.length <= 3) {
            return cleaned.length() > 320 ? cleaned.substring(0, 320) + "…" : cleaned;
        }

        // Frequency-based extractive sentence scoring (100% offline, works for Persian & English)
        Map<String, Integer> wordFreq = new HashMap<>();
        for (String s : rawSentences) {
            for (String w : s.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
                if (w.length() >= 3) {
                    Integer c = wordFreq.get(w);
                    wordFreq.put(w, c == null ? 1 : c + 1);
                }
            }
        }
        final double[] scores = new double[rawSentences.length];
        Integer[] order = new Integer[rawSentences.length];
        for (int i = 0; i < rawSentences.length; i++) {
            order[i] = i;
            String s = rawSentences[i].trim();
            double sc = 0.0;
            String[] words = s.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+");
            int cnt = 0;
            for (String w : words) {
                if (w.length() >= 3) {
                    Integer f = wordFreq.get(w);
                    if (f != null) sc += f;
                    cnt++;
                }
            }
            if (cnt > 0) sc /= Math.sqrt(cnt);
            if (i == 0) sc *= 1.35; // Lead sentence bonus
            scores[i] = sc;
        }
        Arrays.sort(order, (a, b) -> Double.compare(scores[b], scores[a]));
        List<Integer> topIdx = new ArrayList<>();
        for (int i = 0; i < Math.min(3, order.length); i++) {
            topIdx.add(order[i]);
        }
        Collections.sort(topIdx);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < topIdx.size(); i++) {
            if (i > 0) out.append("\n");
            out.append("• ").append(rawSentences[topIdx.get(i)].trim());
        }
        return out.toString();
    }

    public static void showPostSummaryDialog(Context context, String fullText) {
        if (context == null || TextUtils.isEmpty(fullText)) return;
        boolean fa = SaragramStrings.isPersian();
        String summary = summarizeTextLocally(fullText);
        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(fa ? "خلاصه ۳ خطی متن" : "3-Line Post Summary");
        b.setMessage(summary);
        b.setPositiveButton(SaragramStrings.get("ok"), null);
        b.setNeutralButton(fa ? "کپی خلاصه" : "Copy Summary", (d, w) -> {
            AndroidUtilities.addToClipboard(summary);
            SaragramAccessibility.announce(fa ? "خلاصه متن کپی شد." : "Summary copied.");
        });
        b.show();
        SaragramAccessibility.announce(summary);
    }

    // -------------------------------------------------------------------------
    // Shared Helpers
    // -------------------------------------------------------------------------

    static String resolveDialogTitle(MessagesController mc, long dialogId) {
        if (dialogId > 0) {
            TLRPC.User u = mc.getUser(dialogId);
            if (u != null) return UserObject.getUserName(u);
        } else if (dialogId < 0) {
            TLRPC.Chat c = mc.getChat(-dialogId);
            if (c != null && !TextUtils.isEmpty(c.title)) return c.title;
        }
        return String.valueOf(dialogId);
    }

    static void openChatDialog(BaseFragment fragment, long dialogId) {
        Bundle args = new Bundle();
        if (dialogId > 0) {
            args.putLong("user_id", dialogId);
        } else {
            args.putLong("chat_id", -dialogId);
        }
        fragment.presentFragment(new ChatActivity(args));
    }
}
