package org.telegram.saragram;

import android.content.Context;
import android.text.TextUtils;

import org.json.JSONArray;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.ChatActivityEnterView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class SaragramTranslator {

    private SaragramTranslator() {
    }

    public static void translateAndShow(Context context, BaseFragment fragment, String rawText) {
        if (context == null || TextUtils.isEmpty(rawText)) {
            return;
        }
        String trimmed = rawText.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        String defaultTarget = containsPersianChars(trimmed) ? "en" : "fa";
        translateWithTarget(context, fragment, trimmed, defaultTarget);
    }

    public static void translateComposerText(Context context, BaseFragment fragment, ChatActivityEnterView enterView) {
        if (context == null || enterView == null || enterView.getEditField() == null) {
            return;
        }
        CharSequence cur = enterView.getEditField().getText();
        String raw = cur != null ? cur.toString().trim() : "";
        if (raw.isEmpty()) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("outgoing_translate_empty"));
            }
            return;
        }
        String target = SaragramConfig.getOutgoingTranslateTarget();
        if ("en".equals(target) && !containsPersianChars(raw)) {
            target = "fa";
        }
        final String finalTarget = target;
        AlertDialog progress = new AlertDialog(context, AlertDialog.ALERT_TYPE_SPINNER);
        progress.setCanCancel(true);
        final boolean[] cancelled = new boolean[]{false};
        progress.setOnCancelListener(d -> cancelled[0] = true);
        try {
            progress.show();
        } catch (Exception ignore) {
        }
        Utilities.globalQueue.postRunnable(() -> {
            String result = fetchGoogleTranslation(raw, finalTarget);
            AndroidUtilities.runOnUIThread(() -> {
                try {
                    progress.dismiss();
                } catch (Exception ignore) {
                }
                if (cancelled[0]) {
                    return;
                }
                if (TextUtils.isEmpty(result)) {
                    if (fragment != null) {
                        SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("gtranslate_failed"));
                    }
                    return;
                }
                enterView.setFieldText(result);
                enterView.getEditField().setSelection(result.length());
                SaragramAccessibility.announce(SaragramStrings.get("outgoing_translate_done"));
                if (fragment != null) {
                    SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("outgoing_translate_done"));
                }
            });
        });
    }

    private static void translateWithTarget(Context context, BaseFragment fragment, String text, String targetLang) {
        AlertDialog progress = new AlertDialog(context, AlertDialog.ALERT_TYPE_SPINNER);
        progress.setCanCancel(true);
        final boolean[] cancelled = new boolean[]{false};
        progress.setOnCancelListener(d -> cancelled[0] = true);
        try {
            progress.show();
        } catch (Exception ignore) {
        }

        Utilities.globalQueue.postRunnable(() -> {
            String result = fetchGoogleTranslation(text, targetLang);
            AndroidUtilities.runOnUIThread(() -> {
                try {
                    progress.dismiss();
                } catch (Exception ignore) {
                }
                if (cancelled[0]) {
                    return;
                }
                if (TextUtils.isEmpty(result)) {
                    if (fragment != null) {
                        SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("gtranslate_failed"));
                    }
                    return;
                }
                String otherLang = "fa".equals(targetLang) ? "en" : "fa";
                String switchLabel = "fa".equals(targetLang)
                        ? SaragramStrings.get("gtranslate_to_en")
                        : SaragramStrings.get("gtranslate_to_fa");

                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle(SaragramStrings.get("gtranslate_title"));
                builder.setMessage(result);
                builder.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> {
                    AndroidUtilities.addToClipboard(result);
                    if (fragment != null) {
                        SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("profile_id_copied"));
                    }
                    SaragramAccessibility.announce(SaragramStrings.get("profile_id_copied"));
                });
                builder.setNeutralButton(switchLabel, (d, w) -> translateWithTarget(context, fragment, text, otherLang));
                builder.setNegativeButton(SaragramStrings.get("ok"), null);
                if (fragment != null) {
                    fragment.showDialog(builder.create());
                } else {
                    builder.show();
                }
            });
        });
    }

    private static String fetchGoogleTranslation(String text, String targetLang) {
        HttpURLConnection conn = null;
        try {
            String limited = text.length() > 3500 ? text.substring(0, 3500) : text;
            String encoded = URLEncoder.encode(limited, "UTF-8");
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
                    + targetLang + "&dt=t&q=" + encoded;
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() != 200) {
                return null;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            try (InputStream in = conn.getInputStream()) {
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
            String body = new String(out.toByteArray(), StandardCharsets.UTF_8);
            JSONArray root = new JSONArray(body);
            JSONArray sentences = root.optJSONArray(0);
            if (sentences == null) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < sentences.length(); i++) {
                JSONArray part = sentences.optJSONArray(i);
                if (part != null) {
                    String piece = part.optString(0, "");
                    if (!TextUtils.isEmpty(piece)) {
                        sb.append(piece);
                    }
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static boolean containsPersianChars(String text) {
        int persian = 0;
        int latin = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= '\u0600' && c <= '\u06FF') || (c >= '\uFB50' && c <= '\uFDFF')) {
                persian++;
            } else if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) {
                latin++;
            }
        }
        return persian > latin;
    }
}
