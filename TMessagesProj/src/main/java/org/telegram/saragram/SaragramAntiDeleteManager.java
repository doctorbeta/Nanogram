package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Local Anti-Delete marker store & Edit History archive. Strictly opt-in (default OFF).
 */
public final class SaragramAntiDeleteManager {

    private static final String PREFS_DELETED = "saragram_deleted_msgs";
    private static final String PREFS_EDITS = "saragram_edit_history";
    private static final int MAX_EDIT_VERSIONS = 12;

    private static volatile SharedPreferences deletedPrefs;
    private static volatile SharedPreferences editPrefs;
    private static final Set<String> deletedCache = Collections.synchronizedSet(new HashSet<>());
    private static volatile boolean cacheLoaded = false;

    private SaragramAntiDeleteManager() {
    }

    private static SharedPreferences getDeletedPrefs() {
        if (deletedPrefs == null && ApplicationLoader.applicationContext != null) {
            synchronized (SaragramAntiDeleteManager.class) {
                if (deletedPrefs == null) {
                    deletedPrefs = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_DELETED, Context.MODE_PRIVATE);
                }
            }
        }
        return deletedPrefs;
    }

    private static SharedPreferences getEditPrefs() {
        if (editPrefs == null && ApplicationLoader.applicationContext != null) {
            synchronized (SaragramAntiDeleteManager.class) {
                if (editPrefs == null) {
                    editPrefs = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_EDITS, Context.MODE_PRIVATE);
                }
            }
        }
        return editPrefs;
    }

    private static void ensureCacheLoaded() {
        if (cacheLoaded) {
            return;
        }
        SharedPreferences p = getDeletedPrefs();
        if (p == null) {
            return;
        }
        synchronized (SaragramAntiDeleteManager.class) {
            if (!cacheLoaded) {
                deletedCache.addAll(p.getAll().keySet());
                cacheLoaded = true;
            }
        }
    }

    private static String makeKey(int account, long dialogId, int msgId) {
        return account + "_" + dialogId + "_" + msgId;
    }

    public static void markDeleted(int account, long dialogId, List<Integer> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        ensureCacheLoaded();
        SharedPreferences p = getDeletedPrefs();
        SharedPreferences.Editor ed = p != null ? p.edit() : null;
        long now = System.currentTimeMillis();
        for (Integer id : msgIds) {
            if (id == null || id <= 0) {
                continue;
            }
            String key = makeKey(account, dialogId, id);
            deletedCache.add(key);
            if (ed != null) {
                ed.putLong(key, now);
            }
        }
        if (ed != null) {
            ed.apply();
        }
    }

    public static boolean isDeleted(int account, long dialogId, int msgId) {
        if (!SaragramConfig.isAntiDeleteEnabled() || msgId <= 0) {
            return false;
        }
        ensureCacheLoaded();
        if (deletedCache.contains(makeKey(account, dialogId, msgId))) {
            return true;
        }
        // Private/basic-group delete updates arrive with dialogId == 0
        if (dialogId != 0L && deletedCache.contains(makeKey(account, 0L, msgId))) {
            return true;
        }
        return false;
    }

    public static boolean isDeletedStyled(int account, long dialogId, int msgId) {
        return SaragramConfig.isAntiDeleteStyleEnabled() && isDeleted(account, dialogId, msgId);
    }

    public static String getDeletedTagText() {
        String custom = SaragramConfig.getAntiDeleteCustomTag();
        return TextUtils.isEmpty(custom) ? SaragramStrings.get("msg_deleted_tag") : custom;
    }

    public static CharSequence buildStyledDeletedTag() {
        String text = getDeletedTagText();
        if (!SaragramConfig.isAntiDeleteStyleEnabled()) {
            return text;
        }
        int color = SaragramConfig.getAntiDeleteTagColor();
        if (color == 0) {
            return text;
        }
        android.text.SpannableString span = new android.text.SpannableString(text);
        span.setSpan(new android.text.style.ForegroundColorSpan(color), 0, text.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return span;
    }

    public static void recordEdit(int account, long dialogId, int msgId, String oldText, String newText, int editDateSec) {
        if (!SaragramConfig.isSaveEditHistoryEnabled() || msgId <= 0 || TextUtils.isEmpty(oldText)) {
            return;
        }
        if (oldText.equals(newText)) {
            return;
        }
        SharedPreferences p = getEditPrefs();
        if (p == null) {
            return;
        }
        String key = makeKey(account, dialogId, msgId);
        try {
            String existing = p.getString(key, "[]");
            JSONArray arr = new JSONArray(existing);
            if (arr.length() > 0) {
                JSONObject last = arr.optJSONObject(arr.length() - 1);
                if (last != null && oldText.equals(last.optString("text"))) {
                    return;
                }
            }
            JSONObject entry = new JSONObject();
            entry.put("text", oldText);
            entry.put("ts", editDateSec > 0 ? editDateSec * 1000L : System.currentTimeMillis());
            arr.put(entry);
            while (arr.length() > MAX_EDIT_VERSIONS) {
                JSONArray trimmed = new JSONArray();
                for (int i = 1; i < arr.length(); i++) {
                    trimmed.put(arr.get(i));
                }
                arr = trimmed;
            }
            p.edit().putString(key, arr.toString()).apply();
        } catch (Exception ignore) {
        }
    }

    public static boolean hasEditHistory(int account, long dialogId, int msgId) {
        if (msgId <= 0) {
            return false;
        }
        SharedPreferences p = getEditPrefs();
        return p != null && p.contains(makeKey(account, dialogId, msgId));
    }

    public static String formatEditHistoryText(int account, long dialogId, int msgId, String currentText) {
        SharedPreferences p = getEditPrefs();
        if (p == null) {
            return "";
        }
        String raw = p.getString(makeKey(account, dialogId, msgId), null);
        if (TextUtils.isEmpty(raw)) {
            return "";
        }
        try {
            JSONArray arr = new JSONArray(raw);
            if (arr.length() == 0) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                long ts = obj.optLong("ts", 0L);
                String dateStr = ts > 0
                        ? (SaragramConfig.isJalaliEnabled()
                            ? JalaliCalendar.formatFullDate(ts) + " " + timeFmt.format(new Date(ts))
                            : LocaleController.getInstance().getFormatterYear().format(ts) + " " + timeFmt.format(new Date(ts)))
                        : "";
                if (sb.length() > 0) {
                    sb.append("\n\n");
                }
                sb.append(SaragramStrings.format("edit_history_version_fmt", i + 1, dateStr));
                sb.append("\n").append(obj.optString("text", ""));
            }
            if (!TextUtils.isEmpty(currentText)) {
                sb.append("\n\n").append(SaragramStrings.get("edit_history_current")).append("\n").append(currentText);
                if (SaragramConfig.isEditDiffViewEnabled() && arr.length() > 0) {
                    JSONObject lastObj = arr.optJSONObject(arr.length() - 1);
                    String lastOld = lastObj != null ? lastObj.optString("text", "") : "";
                    String diff = SaragramChatProTools.buildAccessibleDiff(lastOld, currentText);
                    if (!TextUtils.isEmpty(diff)) {
                        sb.append("\n\n").append(SaragramStrings.isPersian() ? "مقایسه تفاوت تغییرات:\n" : "Edit Diff:\n").append(diff);
                    }
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static void showEditHistoryDialog(Context context, BaseFragment fragment, int account, long dialogId, int msgId, String currentText) {
        if (context == null) {
            return;
        }
        String body = formatEditHistoryText(account, dialogId, msgId, currentText);
        if (TextUtils.isEmpty(body)) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("edit_history_title"));
        builder.setMessage(body);
        builder.setPositiveButton(SaragramStrings.get("ok"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    public static void clearAll() {
        deletedCache.clear();
        SharedPreferences dp = getDeletedPrefs();
        if (dp != null) {
            dp.edit().clear().apply();
        }
        SharedPreferences ep = getEditPrefs();
        if (ep != null) {
            ep.edit().clear().apply();
        }
    }
}
