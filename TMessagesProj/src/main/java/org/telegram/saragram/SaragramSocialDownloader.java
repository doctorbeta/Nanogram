package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * In-app Social Media Downloader (YouTube, Instagram, TikTok, X, Aparat, SoundCloud, etc.)
 * powered by the Saragram foreign bridge (https://oxintec.ir/sgpanel/api/v1/social/*).
 * Strictly opt-in (default OFF). Saves directly to Downloads/Saragram/Social via MediaStore
 * and supports one-tap sending directly into the active chat.
 */
public final class SaragramSocialDownloader {

    private static final String BASE_URL = "https://oxintec.ir/sgpanel/api/v1/social";

    private SaragramSocialDownloader() {
    }

    public static void showDownloaderDialog(Activity activity, BaseFragment fragment, int account, long dialogId, String prefillUrl) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText urlInput = SaragramUi.addLabeledInput(
                box,
                activity,
                fa ? "لینک یوتیوب، اینستاگرام، تیک‌تاک، ایکس، آپارات و...:" : "YouTube, Instagram, TikTok, X, Aparat URL:",
                "https://...",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI,
                false
        );

        String initial = prefillUrl;
        if (TextUtils.isEmpty(initial)) {
            initial = readUrlFromClipboard(activity);
        }
        if (!TextUtils.isEmpty(initial)) {
            urlInput.setText(initial);
            urlInput.setSelection(initial.length());
        }

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "دانلودر یوتیوب و شبکه‌های اجتماعی" : "Social Media Downloader");
        b.setView(box);
        b.setPositiveButton(fa ? "بررسی و انتخاب کیفیت" : "Inspect & Download", (d, w) -> {
            String url = urlInput.getText() != null ? urlInput.getText().toString().trim() : "";
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                SaragramUi.showErrorBulletinSafe(fragment, fa ? "لطفاً یک لینک معتبر (شروع با https://) وارد کنید." : "Please enter a valid http/https URL.");
                return;
            }
            inspectUrlAsync(activity, fragment, account, dialogId, url);
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    private static String readUrlFromClipboard(Context context) {
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence txt = cm.getPrimaryClip().getItemAt(0).coerceToText(context);
                if (txt != null) {
                    String s = txt.toString().trim();
                    if (s.startsWith("http://") || s.startsWith("https://")) {
                        return s;
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        return "";
    }

    private static void inspectUrlAsync(Activity activity, BaseFragment fragment, int account, long dialogId, String url) {
        boolean fa = SaragramStrings.isPersian();
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال بررسی لینک از طریق سرور..." : "Inspecting media link...");
        Utilities.globalQueue.postRunnable(() -> {
            try {
                JSONObject reqBody = new JSONObject();
                reqBody.put("url", url);
                HttpURLConnection conn = (HttpURLConnection) new URL(BASE_URL + "/inspect").openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(45000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("User-Agent", "Saragram/2.1.0");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(reqBody.toString().getBytes(StandardCharsets.UTF_8));
                }
                int code = conn.getResponseCode();
                InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                String respStr = readAll(is);
                conn.disconnect();

                JSONObject json = new JSONObject(respStr);
                if (!json.optBoolean("ok", false)) {
                    String err = json.optString("error", fa ? "بررسی لینک ناموفق بود." : "Failed to inspect link.");
                    SaragramUi.showErrorBulletinSafe(fragment, err);
                    return;
                }
                String title = json.optString("title", "Saragram_Media");
                String uploader = json.optString("uploader", "");
                String extractor = json.optString("extractor", "");
                int durSec = json.optInt("duration", 0);
                JSONArray fmts = json.optJSONArray("formats");

                final String[] fmtIds;
                final CharSequence[] fmtLabels;
                if (fmts != null && fmts.length() > 0) {
                    fmtIds = new String[fmts.length()];
                    fmtLabels = new CharSequence[fmts.length()];
                    for (int i = 0; i < fmts.length(); i++) {
                        JSONObject f = fmts.optJSONObject(i);
                        fmtIds[i] = f != null ? f.optString("id", "720p") : "720p";
                        fmtLabels[i] = f != null ? f.optString(fa ? "label_fa" : "label_en", fmtIds[i]) : "720p";
                    }
                } else {
                    fmtIds = new String[]{"720p", "360p", "1080p", "mp3"};
                    fmtLabels = fa
                            ? new String[]{"ویدیو باکیفیت (720p MP4)", "ویدیو کم‌حجم (360p MP4)", "ویدیو فول‌اچ‌دی (1080p MP4)", "فقط صوت (MP3 192k)"}
                            : new String[]{"HD Video (720p MP4)", "Compact Video (360p MP4)", "Full HD Video (1080p MP4)", "Audio Only (MP3 192k)"};
                }

                String meta = title;
                if (!TextUtils.isEmpty(extractor)) meta += "\n" + extractor;
                if (!TextUtils.isEmpty(uploader)) meta += " · " + uploader;
                if (durSec > 0) meta += " · " + String.format(java.util.Locale.US, "%d:%02d", durSec / 60, durSec % 60);
                final String finalTitle = title;
                final String finalMeta = meta;

                AndroidUtilities.runOnUIThread(() -> {
                    if (!SaragramUi.isActivityUsable(activity)) return;
                    AlertDialog.Builder b = new AlertDialog.Builder(activity);
                    b.setTitle(finalMeta);
                    b.setItems(fmtLabels, (d, which) -> {
                        if (which >= 0 && which < fmtIds.length) {
                            downloadFormatAsync(activity, fragment, account, dialogId, url, fmtIds[which], finalTitle);
                        }
                    });
                    b.setNegativeButton(SaragramStrings.get("cancel"), null);
                    SaragramUi.showDialogSafe(activity, fragment, b);
                });
            } catch (Throwable e) {
                SaragramUi.showErrorBulletinSafe(fragment, fa
                        ? "اتصال به سرور دانلودر برقرار نشد. اینترنت را بررسی کنید."
                        : "Could not reach downloader server.");
            }
        });
    }

    private static void downloadFormatAsync(Activity activity, BaseFragment fragment, int account, long dialogId, String url, String fmt, String title) {
        boolean fa = SaragramStrings.isPersian();
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa
                ? ("در حال دریافت (" + fmt + ")... لطفاً چند لحظه صبر کنید.")
                : ("Downloading (" + fmt + ")... please wait."));
        Utilities.globalQueue.postRunnable(() -> {
            File cacheFile = null;
            try {
                String dlUrl = BASE_URL + "/download?url=" + Uri.encode(url) + "&fmt=" + Uri.encode(fmt);
                HttpURLConnection conn = (HttpURLConnection) new URL(dlUrl).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(20000);
                conn.setReadTimeout(180000);
                conn.setRequestProperty("User-Agent", "Saragram/2.1.0");
                int code = conn.getResponseCode();
                if (code != 200) {
                    String errBody = readAll(conn.getErrorStream());
                    conn.disconnect();
                    String errMsg = fa ? "دانلود ناموفق بود." : "Download failed.";
                    try {
                        JSONObject ej = new JSONObject(errBody);
                        if (!TextUtils.isEmpty(ej.optString("error"))) errMsg = ej.optString("error");
                    } catch (Throwable ignore) {
                    }
                    SaragramUi.showErrorBulletinSafe(fragment, errMsg);
                    return;
                }

                String ext = "mp3".equals(fmt) ? "mp3" : "mp4";
                String mime = "mp3".equals(fmt) ? "audio/mpeg" : "video/mp4";
                String safeName = SaragramMediaSaver.sanitizeFileName(title);
                if (safeName.length() > 55) safeName = safeName.substring(0, 55).trim();
                String fileName = safeName + "_" + fmt + "." + ext;

                File cacheDir = FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE);
                if (cacheDir == null || !cacheDir.exists()) cacheDir = activity.getCacheDir();
                cacheFile = new File(cacheDir, "sg_social_" + System.currentTimeMillis() + "." + ext);

                try (InputStream in = new BufferedInputStream(conn.getInputStream());
                     FileOutputStream out = new FileOutputStream(cacheFile)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                    out.flush();
                }
                conn.disconnect();

                if (!cacheFile.exists() || cacheFile.length() < 512) {
                    SaragramUi.showErrorBulletinSafe(fragment, fa ? "فایل دانلودشده ناقص است." : "Downloaded file is empty.");
                    return;
                }

                boolean saved = SaragramMediaSaver.saveFileToSaragramDownloads(
                        activity.getApplicationContext(), cacheFile, fileName, mime, "Saragram/Social");
                final File finalCache = cacheFile;
                final String finalFileName = fileName;
                final String finalMime = mime;

                AndroidUtilities.runOnUIThread(() -> {
                    if (!SaragramUi.isActivityUsable(activity)) return;
                    String msg = saved
                            ? (fa ? ("با موفقیت در Downloads/Saragram/Social ذخیره شد:\n" + finalFileName)
                                : ("Saved to Downloads/Saragram/Social:\n" + finalFileName))
                            : (fa ? "فایل دریافت شد (آماده اشتراک‌گذاری/ارسال)." : "File downloaded (ready to share/send).");
                    AlertDialog.Builder b = new AlertDialog.Builder(activity);
                    b.setTitle(fa ? "دانلود کامل شد" : "Download Complete");
                    b.setMessage(msg);
                    if (dialogId != 0) {
                        b.setPositiveButton(fa ? "ارسال در همین چت" : "Send in This Chat", (d, w) -> {
                            SendMessagesHelper.prepareSendingDocument(
                                    org.telegram.messenger.AccountInstance.getInstance(account),
                                    finalCache.getAbsolutePath(),
                                    finalCache.getAbsolutePath(),
                                    null,
                                    null,
                                    finalMime,
                                    dialogId,
                                    null, null, null, null, null,
                                    true, 0, null, null, false);
                            SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa ? "در حال ارسال در چت..." : "Sending in chat...");
                        });
                    } else {
                        b.setPositiveButton(SaragramStrings.get("ok"), null);
                    }
                    b.setNeutralButton(fa ? "اشتراک‌گذاری" : "Share", (d, w) ->
                            SaragramMediaSaver.shareFile(activity, finalCache, finalMime));
                    if (dialogId != 0) {
                        b.setNegativeButton(SaragramStrings.get("ok"), null);
                    }
                    SaragramUi.showDialogSafe(activity, fragment, b);
                });
            } catch (Throwable e) {
                SaragramUi.showErrorBulletinSafe(fragment, fa
                        ? "خطا در دریافت فایل از سرور دانلودر."
                        : "Error downloading media from server.");
            }
        });
    }

    private static String readAll(InputStream is) {
        if (is == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
            return sb.toString();
        } catch (Throwable ignore) {
            return "";
        }
    }
}
