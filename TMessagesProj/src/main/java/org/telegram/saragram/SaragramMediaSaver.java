package org.telegram.saragram;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class SaragramMediaSaver {

    private SaragramMediaSaver() {
    }

    public static void saveVoiceOrRoundVideo(Context context, BaseFragment fragment, int account, MessageObject msg) {
        if (context == null || msg == null || msg.messageOwner == null) {
            return;
        }
        File source = FileLoader.getInstance(account).getPathToMessage(msg.messageOwner);
        if (source == null || !source.exists() || source.length() == 0) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_not_downloaded"));
            }
            return;
        }

        final boolean isRound = msg.isRoundVideo();
        final String ext = isRound ? "mp4" : "ogg";
        final String mime = isRound ? "video/mp4" : "audio/ogg";
        final String prefix = isRound ? "Saragram_VideoNote_" : "Saragram_Voice_";
        long ts = msg.messageOwner.date > 0 ? msg.messageOwner.date * 1000L : System.currentTimeMillis();
        String datePart;
        if (SaragramConfig.isJalaliEnabled()) {
            int[] j = JalaliCalendar.fromMillis(ts);
            String timePart = new SimpleDateFormat("HH-mm-ss", Locale.US).format(new Date(ts));
            datePart = String.format(Locale.US, "%04d-%02d-%02d_%s", j[0], j[1], j[2], timePart);
        } else {
            datePart = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date(ts));
        }
        final String fileName = prefix + datePart + "_" + msg.getId() + "." + ext;
        String subFolder = "Saragram";
        if (SaragramConfig.isChannelSubfolderSaveEnabled()) {
            long did = msg.getDialogId();
            if (did < 0) {
                org.telegram.tgnet.TLRPC.Chat ch = org.telegram.messenger.MessagesController.getInstance(account).getChat(-did);
                if (ch != null && !TextUtils.isEmpty(ch.title)) {
                    subFolder = SaragramNetworkProTools.resolveChannelSubfolder(ch.title);
                }
            }
        }
        final String targetSubFolder = subFolder;

        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = saveFileToSaragramDownloads(context, source, fileName, mime, targetSubFolder);
            AndroidUtilities.runOnUIThread(() -> {
                if (fragment == null) {
                    return;
                }
                if (ok) {
                    String doneMsg = SaragramStrings.format("save_voice_done_fmt", fileName);
                    SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, doneMsg);
                    SaragramAccessibility.announce(doneMsg);
                } else {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
                }
            });
        });
    }

    public static Uri copyToCustomDirectory(Context context, File source, String fileName, String mime) {
        if (context == null || source == null || !source.exists()) {
            return null;
        }
        String treeStr = SaragramConfig.getCustomDownloadDirUri();
        if (TextUtils.isEmpty(treeStr)) {
            return null;
        }
        try {
            Uri treeUri = Uri.parse(treeStr);
            String docId = DocumentsContract.getTreeDocumentId(treeUri);
            Uri parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId);
            ContentResolver resolver = context.getContentResolver();
            String safeName = TextUtils.isEmpty(fileName) ? source.getName() : fileName;
            String safeMime = TextUtils.isEmpty(mime) ? "application/octet-stream" : mime;
            Uri created = DocumentsContract.createDocument(resolver, parentDocUri, safeMime, safeName);
            if (created == null) {
                return null;
            }
            try (InputStream in = new FileInputStream(source);
                 OutputStream out = resolver.openOutputStream(created)) {
                if (out == null) {
                    return null;
                }
                copyStream(in, out);
            }
            return created;
        } catch (Throwable ignore) {
            return null;
        }
    }

    private static boolean copyToDownloads(Context context, File source, String fileName, String mime) {
        return saveFileToSaragramDownloads(context, source, fileName, mime, "Saragram");
    }

    public static boolean saveFileToSaragramDownloads(Context context, File source, String fileName, String mime, String relativeSubfolder) {
        Uri customSaved = copyToCustomDirectory(context, source, fileName, mime);
        if (customSaved != null) {
            return true;
        }
        String sub = TextUtils.isEmpty(relativeSubfolder) ? "Saragram" : relativeSubfolder;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, mime);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + sub);
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    return false;
                }
                try (InputStream in = new FileInputStream(source);
                     OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) {
                        return false;
                    }
                    copyStream(in, out);
                }
                return true;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), sub);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                File target = new File(dir, fileName);
                try (InputStream in = new FileInputStream(source);
                     OutputStream out = new FileOutputStream(target)) {
                    copyStream(in, out);
                }
                return true;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private static void copyStream(InputStream in, OutputStream out) throws Exception {
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
        }
        out.flush();
    }

    public static void promptExportVoiceWithCustomName(Context context, BaseFragment fragment, int account, MessageObject msg) {
        if (context == null || msg == null || msg.messageOwner == null) {
            return;
        }
        File source = FileLoader.getInstance(account).getPathToMessage(msg.messageOwner);
        if (source == null || !source.exists() || source.length() == 0) {
            if (fragment != null) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_not_downloaded"));
            }
            return;
        }
        final boolean isRound = msg.isRoundVideo();
        final String ext = isRound ? "mp4" : "ogg";
        final String mime = isRound ? "video/mp4" : "audio/ogg";
        long ts = msg.messageOwner.date > 0 ? msg.messageOwner.date * 1000L : System.currentTimeMillis();
        int[] j = JalaliCalendar.fromMillis(ts);
        String defaultBase = (isRound ? "VideoNote_" : "Voice_") + String.format(Locale.US, "%04d-%02d-%02d_%d", j[0], j[1], j[2], msg.getId());

        android.widget.FrameLayout container = new android.widget.FrameLayout(context);
        android.widget.EditText input = new android.widget.EditText(context);
        input.setSingleLine(true);
        input.setText(defaultBase);
        input.setSelection(defaultBase.length());
        input.setHint(SaragramStrings.get("export_voice_name_hint"));
        input.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
        input.setHintTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        container.addView(input, org.telegram.ui.Components.LayoutHelper.createFrame(
                org.telegram.ui.Components.LayoutHelper.MATCH_PARENT,
                org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT, 0, 24, 8, 24, 0));

        org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("export_voice_action"));
        builder.setView(container);
        builder.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            String base = sanitizeFileName(input.getText() != null ? input.getText().toString().trim() : defaultBase);
            String fileName = base + "." + ext;
            runExportVoice(context, fragment, source, fileName, mime, false);
        });
        builder.setNeutralButton(SaragramStrings.get("export_and_share"), (d, w) -> {
            String base = sanitizeFileName(input.getText() != null ? input.getText().toString().trim() : defaultBase);
            String fileName = base + "." + ext;
            runExportVoice(context, fragment, source, fileName, mime, true);
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static void runExportVoice(Context context, BaseFragment fragment, File source, String fileName, String mime, boolean shareAfter) {
        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = copyToDownloads(context, source, fileName, mime);
            File shareCopy = null;
            if (ok && shareAfter) {
                try {
                    File cacheDir = new File(context.getFilesDir(), "cache/saragram_share");
                    if (!cacheDir.exists()) cacheDir.mkdirs();
                    shareCopy = new File(cacheDir, fileName);
                    try (InputStream in = new FileInputStream(source); OutputStream out = new FileOutputStream(shareCopy)) {
                        copyStream(in, out);
                    }
                } catch (Throwable ignore) {
                    shareCopy = null;
                }
            }
            final File finalShare = shareCopy;
            AndroidUtilities.runOnUIThread(() -> {
                if (ok) {
                    String doneMsg = SaragramStrings.format("save_voice_done_fmt", fileName);
                    if (fragment != null) {
                        SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, doneMsg);
                    }
                    SaragramAccessibility.announce(doneMsg);
                    if (shareAfter && finalShare != null && finalShare.exists()) {
                        shareFile(context, finalShare, mime);
                    }
                } else if (fragment != null) {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
                }
            });
        });
    }

    public static boolean saveTextToDownloads(Context context, String fileName, String textContent) {
        if (context == null || TextUtils.isEmpty(fileName) || textContent == null) {
            return false;
        }
        try {
            File tmp = new File(context.getCacheDir(), "saragram_txt_" + System.currentTimeMillis() + ".txt");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(textContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                fos.flush();
            }
            boolean ok = copyToDownloads(context, tmp, fileName, "text/plain");
            tmp.delete();
            return ok;
        } catch (Throwable e) {
            return false;
        }
    }

    public static void shareFile(Context context, File file, String mime) {
        if (context == null || file == null || !file.exists()) {
            return;
        }
        try {
            Uri uri = androidx.core.content.FileProvider.getUriForFile(
                    context, org.telegram.messenger.ApplicationLoader.getApplicationId() + ".provider", file);
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_SEND);
            intent.setType(mime);
            intent.putExtra(android.content.Intent.EXTRA_STREAM, uri);
            intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION | android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(android.content.Intent.createChooser(intent, file.getName()));
        } catch (Throwable ignore) {
        }
    }

    public static void saveTimedMedia(Context context, int account, MessageObject msg, android.graphics.Bitmap fallbackBitmap) {
        if (context == null || msg == null || msg.messageOwner == null) {
            return;
        }
        final Context appCtx = context.getApplicationContext();
        final org.telegram.tgnet.TLRPC.Document doc = msg.getDocument();
        final boolean isGif = doc != null && MessageObject.isGifDocument(doc);
        final boolean isVideo = doc != null && !isGif;
        final String ext = isGif ? "gif" : (isVideo ? "mp4" : "jpg");
        final String mime = isGif ? "image/gif" : (isVideo ? "video/mp4" : "image/jpeg");

        long ts = msg.messageOwner.date > 0 ? msg.messageOwner.date * 1000L : System.currentTimeMillis();
        String datePart;
        if (SaragramConfig.isJalaliEnabled()) {
            int[] j = JalaliCalendar.fromMillis(ts);
            String timePart = new SimpleDateFormat("HH-mm-ss", Locale.US).format(new Date(ts));
            datePart = String.format(Locale.US, "%04d-%02d-%02d_%s", j[0], j[1], j[2], timePart);
        } else {
            datePart = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date(ts));
        }
        final String fileName = "Saragram_Timed_" + datePart + "_" + msg.getId() + "." + ext;

        // Snapshot bitmap on UI thread before background work in case viewer closes quickly.
        final android.graphics.Bitmap bitmapCopy;
        if (!isVideo && !isGif && fallbackBitmap != null && !fallbackBitmap.isRecycled()) {
            android.graphics.Bitmap tmpCopy = null;
            try {
                tmpCopy = fallbackBitmap.copy(android.graphics.Bitmap.Config.ARGB_8888, false);
            } catch (Throwable ignore) {
            }
            bitmapCopy = tmpCopy;
        } else {
            bitmapCopy = null;
        }

        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            File tempDecrypted = null;
            try {
                File source = null;
                if (!TextUtils.isEmpty(msg.messageOwner.attachPath)) {
                    File attach = new File(msg.messageOwner.attachPath);
                    if (attach.exists() && attach.length() > 0) {
                        source = attach;
                    }
                }
                if (source == null) {
                    File candidate = msg.isLivePhoto() && doc != null
                            ? FileLoader.getInstance(account).getPathToAttach(doc, null, true)
                            : FileLoader.getInstance(account).getPathToMessage(msg.messageOwner);
                    if (candidate != null && candidate.exists() && candidate.length() > 0) {
                        source = candidate;
                    } else if (candidate != null) {
                        File enc = new File(candidate.getAbsolutePath() + ".enc");
                        File keyFile = new File(FileLoader.getInternalCacheDir(), enc.getName() + ".key");
                        if (enc.exists() && enc.length() > 0 && keyFile.exists()) {
                            tempDecrypted = new File(appCtx.getCacheDir(), "saragram_timed_dec_" + System.currentTimeMillis() + "." + ext);
                            try (org.telegram.messenger.secretmedia.EncryptedFileInputStream in =
                                         new org.telegram.messenger.secretmedia.EncryptedFileInputStream(enc, keyFile);
                                 FileOutputStream out = new FileOutputStream(tempDecrypted)) {
                                copyStream(in, out);
                            }
                            if (tempDecrypted.exists() && tempDecrypted.length() > 0) {
                                source = tempDecrypted;
                            }
                        }
                    }
                }

                if (source == null && bitmapCopy != null && !bitmapCopy.isRecycled()) {
                    tempDecrypted = new File(appCtx.getCacheDir(), "saragram_timed_bmp_" + System.currentTimeMillis() + ".jpg");
                    try (FileOutputStream out = new FileOutputStream(tempDecrypted)) {
                        bitmapCopy.compress(android.graphics.Bitmap.CompressFormat.JPEG, 96, out);
                        out.flush();
                    }
                    if (tempDecrypted.exists() && tempDecrypted.length() > 0) {
                        source = tempDecrypted;
                    }
                }

                if (source != null && source.exists() && source.length() > 0) {
                    ok = saveMediaToGalleryOrDownloads(appCtx, source, fileName, mime, isVideo);
                }
            } catch (Throwable ignore) {
            } finally {
                if (tempDecrypted != null && tempDecrypted.exists()) {
                    tempDecrypted.delete();
                }
                if (bitmapCopy != null && !bitmapCopy.isRecycled()) {
                    bitmapCopy.recycle();
                }
            }

            final boolean savedOk = ok;
            AndroidUtilities.runOnUIThread(() -> {
                String feedback = savedOk
                        ? SaragramStrings.format("save_timed_media_done_fmt", fileName)
                        : SaragramStrings.get("save_timed_media_failed");
                SaragramUi.showToastSafe(appCtx, feedback, android.widget.Toast.LENGTH_SHORT);
                SaragramAccessibility.announce(feedback);
            });
        });
    }

    private static boolean saveMediaToGalleryOrDownloads(Context context, File source, String fileName, String mime, boolean isVideo) {
        Uri customSaved = copyToCustomDirectory(context, source, fileName, mime);
        if (customSaved != null) {
            return true;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                Uri collection;
                if (isVideo) {
                    values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/Saragram");
                    collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                } else {
                    values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Saragram");
                    collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                }
                Uri uri = resolver.insert(collection, values);
                if (uri != null) {
                    try (InputStream in = new FileInputStream(source);
                         OutputStream out = resolver.openOutputStream(uri)) {
                        if (out != null) {
                            copyStream(in, out);
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        return copyToDownloads(context, source, fileName, mime);
    }

    public static String sanitizeFileName(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return "Saragram_File";
        }
        String cleaned = raw.replaceAll("[\\\\/:*?\"<>|\\r\\n]", "_").trim();
        return cleaned.isEmpty() ? "Saragram_File" : cleaned;
    }
}
