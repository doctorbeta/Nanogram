package org.telegram.saragram;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts URLs, @mentions, #hashtags, phone numbers, and emails from a message into a clean clickable list.
 */
public final class SaragramEntityExtractor {

    private static final Pattern URL_PAT = Pattern.compile("(?:https?://|t\\.me/|www\\.)[^\\s<>\"'\\)\\]]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern MENTION_PAT = Pattern.compile("(?<![A-Za-z0-9_])@[A-Za-z][A-Za-z0-9_]{3,31}");
    private static final Pattern PHONE_PAT = Pattern.compile("(?:\\+?\\d[\\d\\-\\s]{7,15}\\d)");
    private static final Pattern EMAIL_PAT = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern HASHTAG_PAT = Pattern.compile("#[\\p{L}\\p{N}_]{2,40}");

    private SaragramEntityExtractor() {
    }

    public static void showExtractedEntities(Context context, BaseFragment fragment, MessageObject msg) {
        if (context == null || msg == null) {
            return;
        }
        CharSequence raw = !TextUtils.isEmpty(msg.messageText) ? msg.messageText : msg.caption;
        if (TextUtils.isEmpty(raw)) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("extract_entities_none"));
            }
            return;
        }
        String text = raw.toString();
        Set<String> found = new LinkedHashSet<>();
        collect(URL_PAT, text, found);
        collect(EMAIL_PAT, text, found);
        collect(MENTION_PAT, text, found);
        collect(PHONE_PAT, text, found);
        collect(HASHTAG_PAT, text, found);

        if (found.isEmpty()) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("extract_entities_none"));
            }
            return;
        }

        List<String> list = new ArrayList<>(found);
        CharSequence[] items = list.toArray(new CharSequence[0]);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("extract_entities_action"));
        builder.setItems(items, (d, which) -> {
            String item = list.get(which);
            handleEntityClick(context, fragment, item);
        });
        builder.setPositiveButton(SaragramStrings.get("extract_copy_all"), (d, w) -> {
            AndroidUtilities.addToClipboard(TextUtils.join("\n", list));
            if (fragment != null) {
                SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("acc_copied_announcement"));
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static void collect(Pattern pat, String text, Set<String> out) {
        Matcher m = pat.matcher(text);
        while (m.find()) {
            String val = m.group().trim();
            if (!val.isEmpty()) {
                out.add(val);
            }
        }
    }

    private static void handleEntityClick(Context context, BaseFragment fragment, String item) {
        AndroidUtilities.addToClipboard(item);
        if (item.startsWith("http://") || item.startsWith("https://") || item.startsWith("www.") || item.startsWith("t.me/")) {
            String url = item.startsWith("http") ? item : ("https://" + item);
            Browser.openUrl(context, url);
        } else if (item.startsWith("@") && fragment != null && fragment.getMessagesController() != null) {
            fragment.getMessagesController().openByUserName(item.substring(1), fragment, 1);
        } else if (item.matches("^[+0-9\\-\\s]{8,}$")) {
            try {
                Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + item.replaceAll("[\\s\\-]", "")));
                context.startActivity(dial);
            } catch (Throwable ignore) {
            }
        }
        if (fragment != null) {
            SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("acc_copied_announcement"));
        }
    }
}
