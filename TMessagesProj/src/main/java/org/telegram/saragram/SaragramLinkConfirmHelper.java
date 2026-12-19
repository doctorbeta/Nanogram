package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.AlertDialog;

public final class SaragramLinkConfirmHelper {

    private SaragramLinkConfirmHelper() {
    }

    public static boolean showIfNeeded(Context context, Uri uri, Runnable onProceed) {
        if (context == null || uri == null || onProceed == null) {
            return false;
        }
        if (!(context instanceof Activity)) {
            return false;
        }
        Activity act = (Activity) context;
        if (act.isFinishing()) {
            return false;
        }
        String fullUrl = uri.toString();
        String phishingWarning = SaragramPrivacyUltraTools.analyzePhishingRisk(fullUrl);
        if (TextUtils.isEmpty(phishingWarning)) {
            phishingWarning = SaragramPrivacyProTools.inspectSuspiciousPhishingUrl(fullUrl);
        }
        if (!TextUtils.isEmpty(phishingWarning)) {
            AlertDialog.Builder phish = new AlertDialog.Builder(act);
            phish.setTitle(SaragramStrings.isPersian() ? "سپر ضد فیشینگ ساراگرام" : "Saragram Phishing Shield");
            phish.setMessage(phishingWarning + "\n\n" + fullUrl);
            phish.setPositiveButton(SaragramStrings.isPersian() ? "باز کردن با مسئولیت خودم" : "Open Anyway", (d, w) -> onProceed.run());
            phish.setNegativeButton(SaragramStrings.get("cancel"), null);
            SaragramUi.showDialogSafe(act, null, phish);
            return true;
        }
        if (SaragramSecurityExtras.isShortenedUrl(fullUrl)) {
            SaragramSecurityExtras.expandAndConfirmUrl(act, null, fullUrl, onProceed);
            return true;
        }
        if (!SaragramConfig.isConfirmExternalLinks()) {
            return false;
        }
        String host = uri.getHost();
        String msg = !TextUtils.isEmpty(host)
                ? SaragramStrings.format("confirm_link_msg_fmt", host, fullUrl)
                : fullUrl;

        AlertDialog.Builder builder = new AlertDialog.Builder(act);
        builder.setTitle(SaragramStrings.get("confirm_link_title"));
        builder.setMessage(msg);
        builder.setPositiveButton(SaragramStrings.get("open_link_action"), (d, w) -> onProceed.run());
        builder.setNeutralButton(SaragramStrings.get("copy_action"), (d, w) -> {
            AndroidUtilities.addToClipboard(fullUrl);
            SaragramAccessibility.announce(SaragramStrings.get("profile_id_copied"));
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        try {
            builder.show();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
