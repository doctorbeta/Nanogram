package org.telegram.saragram;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.text.TextUtils;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLoader;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Unlimited Local Favorite GIFs vault (stored on device to bypass Telegram's 200 cloud-GIF limit).
 */
public final class SaragramLocalGifsManager {

    private static final String PREFS_NAME = "saragram_local_gifs";
    private static final String KEY_ITEMS = "gifs_json";
    private static final String DIR_NAME = "saragram_local_gifs";

    public static final class LocalGif {
        public final String id;
        public final String label;
        public final String filePath;
        public final String mime;
        public final long savedAt;

        public LocalGif(String id, String label, String filePath, String mime, long savedAt) {
            this.id = id;
            this.label = label;
            this.filePath = filePath;
            this.mime = TextUtils.isEmpty(mime) ? "video/mp4" : mime;
            this.savedAt = savedAt;
        }
    }

    private SaragramLocalGifsManager() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static List<LocalGif> getAll() {
        List<LocalGif> out = new ArrayList<>();
        SharedPreferences p = getPrefs();
        if (p == null) {
            return out;
        }
        try {
            JSONArray arr = new JSONArray(p.getString(KEY_ITEMS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String path = o.optString("path", "");
                if (!TextUtils.isEmpty(path) && new File(path).exists()) {
                    out.add(new LocalGif(
                            o.optString("id", ""),
                            o.optString("label", "GIF"),
                            path,
                            o.optString("mime", "video/mp4"),
                            o.optLong("ts", 0L)
                    ));
                }
            }
        } catch (Throwable ignore) {
        }
        return out;
    }

    private static void saveAll(List<LocalGif> items) {
        SharedPreferences p = getPrefs();
        if (p == null) {
            return;
        }
        JSONArray arr = new JSONArray();
        for (LocalGif g : items) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", g.id);
                o.put("label", g.label);
                o.put("path", g.filePath);
                o.put("mime", g.mime);
                o.put("ts", g.savedAt);
                arr.put(o);
            } catch (Throwable ignore) {
            }
        }
        p.edit().putString(KEY_ITEMS, arr.toString()).apply();
    }

    public static void saveGifMessage(Context context, BaseFragment fragment, int account, MessageObject msg) {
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
        final String mime = (msg.getDocument() != null && !TextUtils.isEmpty(msg.getDocument().mime_type))
                ? msg.getDocument().mime_type : "video/mp4";
        final String ext = mime.contains("gif") ? "gif" : "mp4";
        final String id = "gif_" + System.currentTimeMillis() + "_" + msg.getId();
        String label = !TextUtils.isEmpty(msg.caption) ? msg.caption.toString().trim() : ("GIF #" + msg.getId());
        if (label.length() > 40) {
            label = label.substring(0, 40) + "…";
        }
        final String finalLabel = label;

        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            try {
                File dir = new File(context.getFilesDir(), DIR_NAME);
                if (!dir.exists()) dir.mkdirs();
                File dst = new File(dir, id + "." + ext);
                try (FileInputStream in = new FileInputStream(source); FileOutputStream out = new FileOutputStream(dst)) {
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                    out.flush();
                }
                List<LocalGif> list = getAll();
                list.add(0, new LocalGif(id, finalLabel, dst.getAbsolutePath(), mime, System.currentTimeMillis()));
                saveAll(list);
                ok = true;
            } catch (Throwable ignore) {
            }
            final boolean savedOk = ok;
            AndroidUtilities.runOnUIThread(() -> {
                if (fragment != null) {
                    if (savedOk) {
                        SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("local_gifs_saved"));
                    } else {
                        SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
                    }
                }
            });
        });
    }

    public static void remove(String id) {
        List<LocalGif> list = getAll();
        List<LocalGif> keep = new ArrayList<>();
        for (LocalGif g : list) {
            if (g.id.equals(id)) {
                try {
                    new File(g.filePath).delete();
                } catch (Throwable ignore) {
                }
            } else {
                keep.add(g);
            }
        }
        saveAll(keep);
    }

    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<String, Bitmap>(48) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return 1;
        }
    };

    public interface ThumbCallback {
        void onThumb(Bitmap bmp);
    }

    public static Bitmap getCachedThumb(String filePath) {
        return TextUtils.isEmpty(filePath) ? null : THUMB_CACHE.get(filePath);
    }

    public static void loadThumbnailAsync(LocalGif gif, ThumbCallback callback) {
        if (gif == null || TextUtils.isEmpty(gif.filePath) || callback == null) {
            return;
        }
        Bitmap cached = THUMB_CACHE.get(gif.filePath);
        if (cached != null && !cached.isRecycled()) {
            callback.onThumb(cached);
            return;
        }
        final String path = gif.filePath;
        final String mime = gif.mime;
        Utilities.globalQueue.postRunnable(() -> {
            Bitmap bmp = extractPreviewBitmap(path, mime);
            if (bmp != null && !bmp.isRecycled()) {
                THUMB_CACHE.put(path, bmp);
            }
            AndroidUtilities.runOnUIThread(() -> callback.onThumb(bmp));
        });
    }

    private static Bitmap extractPreviewBitmap(String path, String mime) {
        File f = new File(path);
        if (!f.exists() || f.length() < 64) {
            return null;
        }
        boolean isVideo = (mime != null && mime.contains("video")) || path.toLowerCase(java.util.Locale.US).endsWith(".mp4");
        if (isVideo) {
            MediaMetadataRetriever mmr = null;
            try {
                mmr = new MediaMetadataRetriever();
                mmr.setDataSource(path);
                Bitmap frame = mmr.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                if (frame == null) {
                    frame = mmr.getFrameAtTime();
                }
                if (frame != null) {
                    return scalePreview(frame, 220);
                }
            } catch (Throwable ignore) {
            } finally {
                if (mmr != null) {
                    try {
                        mmr.release();
                    } catch (Throwable ignore) {
                    }
                }
            }
        }
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, opts);
            int maxDim = Math.max(opts.outWidth, opts.outHeight);
            opts.inSampleSize = maxDim > 240 ? Math.max(1, maxDim / 220) : 1;
            opts.inJustDecodeBounds = false;
            Bitmap decoded = BitmapFactory.decodeFile(path, opts);
            return decoded != null ? scalePreview(decoded, 220) : null;
        } catch (Throwable ignore) {
            return null;
        }
    }

    private static Bitmap scalePreview(Bitmap src, int maxSide) {
        if (src == null) return null;
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= maxSide && h <= maxSide) return src;
        float scale = (float) maxSide / (float) Math.max(w, h);
        int nw = Math.max(1, Math.round(w * scale));
        int nh = Math.max(1, Math.round(h * scale));
        Bitmap out = Bitmap.createScaledBitmap(src, nw, nh, true);
        if (out != src) {
            src.recycle();
        }
        return out;
    }

    /**
     * Copies the local GIF out of private getFilesDir() into Telegram's MEDIA_DIR_CACHE
     * (avoiding SendMessagesHelper's isInternalUri rejection) and sends it as a true animated GIF.
     */
    public static void sendToDialog(int account, long dialogId, LocalGif gif) {
        sendToDialog(account, dialogId, gif, null);
    }

    public static void sendToDialog(int account, long dialogId, LocalGif gif, BaseFragment fragment) {
        if (gif == null || dialogId == 0 || TextUtils.isEmpty(gif.filePath)) {
            return;
        }
        final File src = new File(gif.filePath);
        if (!src.exists() || src.length() == 0) {
            SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                File cacheDir = FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE);
                if (cacheDir != null && !cacheDir.exists()) {
                    cacheDir.mkdirs();
                }
                boolean isGifImg = (gif.mime != null && gif.mime.contains("gif"))
                        || gif.filePath.toLowerCase(java.util.Locale.US).endsWith(".gif");
                String ext = isGifImg ? "gif" : "mp4";
                String outName = Integer.MIN_VALUE + "_" + SharedConfig.getLastLocalId() + "_sggif." + ext;
                File cacheFile = new File(cacheDir, outName);
                try (FileInputStream in = new FileInputStream(src);
                     FileOutputStream out = new FileOutputStream(cacheFile)) {
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                    out.flush();
                }

                if (isGifImg) {
                    final String sendPath = cacheFile.getAbsolutePath();
                    AndroidUtilities.runOnUIThread(() -> {
                        SendMessagesHelper.prepareSendingDocument(
                                AccountInstance.getInstance(account),
                                sendPath,
                                sendPath,
                                null,
                                null,
                                "image/gif",
                                dialogId,
                                null,
                                null,
                                null,
                                null,
                                null,
                                true,
                                0,
                                null,
                                null,
                                false
                        );
                    });
                    return;
                }

                // True animated MP4 GIF with TL_documentAttributeAnimated + video metadata + thumbnail
                int w = 320;
                int h = 320;
                double durSec = 2.0;
                Bitmap thumbBmp = null;
                MediaMetadataRetriever mmr = null;
                try {
                    mmr = new MediaMetadataRetriever();
                    mmr.setDataSource(cacheFile.getAbsolutePath());
                    String sw = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
                    String sh = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
                    String sd = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    String rot = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                    if (!TextUtils.isEmpty(sw)) w = Math.max(16, Integer.parseInt(sw));
                    if (!TextUtils.isEmpty(sh)) h = Math.max(16, Integer.parseInt(sh));
                    if (!TextUtils.isEmpty(sd)) durSec = Math.max(0.5, Long.parseLong(sd) / 1000.0);
                    if ("90".equals(rot) || "270".equals(rot)) {
                        int tmp = w;
                        w = h;
                        h = tmp;
                    }
                    thumbBmp = mmr.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                    if (thumbBmp == null) {
                        thumbBmp = mmr.getFrameAtTime();
                    }
                } catch (Throwable ignore) {
                } finally {
                    if (mmr != null) {
                        try {
                            mmr.release();
                        } catch (Throwable ignore) {
                        }
                    }
                }

                TLRPC.TL_document doc = new TLRPC.TL_document();
                doc.id = 0;
                doc.access_hash = 0;
                doc.file_reference = new byte[0];
                doc.date = ConnectionsManager.getInstance(account).getCurrentTime();
                doc.mime_type = "video/mp4";
                doc.size = cacheFile.length();
                doc.dc_id = 0;

                TLRPC.TL_documentAttributeFilename fname = new TLRPC.TL_documentAttributeFilename();
                fname.file_name = "animation.gif.mp4";
                doc.attributes.add(fname);
                doc.attributes.add(new TLRPC.TL_documentAttributeAnimated());

                TLRPC.TL_documentAttributeVideo vidAttr = new TLRPC.TL_documentAttributeVideo();
                vidAttr.w = w;
                vidAttr.h = h;
                vidAttr.duration = durSec;
                vidAttr.supports_streaming = true;
                doc.attributes.add(vidAttr);

                if (thumbBmp != null && !thumbBmp.isRecycled()) {
                    TLRPC.PhotoSize thumb = ImageLoader.scaleAndSaveImage(thumbBmp, 320, 320, 80, false);
                    if (thumb != null) {
                        doc.thumbs.add(thumb);
                        doc.flags |= 1;
                    }
                    thumbBmp.recycle();
                }

                final String sendPath = cacheFile.getAbsolutePath();
                AndroidUtilities.runOnUIThread(() -> {
                    SendMessagesHelper.getInstance(account).sendMessage(
                            SendMessagesHelper.SendMessageParams.of(
                                    doc,
                                    null,
                                    sendPath,
                                    dialogId,
                                    null,
                                    null,
                                    null,
                                    null,
                                    null,
                                    null,
                                    true,
                                    0,
                                    0,
                                    0,
                                    null,
                                    null,
                                    false
                            )
                    );
                });
            } catch (Throwable ignore) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
            }
        });
    }

    public static void importFromUri(Context context, BaseFragment fragment, Uri uri, Runnable onDone) {
        if (context == null || uri == null) return;
        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            try {
                String mime = context.getContentResolver().getType(uri);
                if (TextUtils.isEmpty(mime)) mime = "image/gif";
                String ext = mime.contains("mp4") || mime.contains("video") ? "mp4" : "gif";
                String id = "gif_imp_" + System.currentTimeMillis();
                File dir = new File(context.getFilesDir(), DIR_NAME);
                if (!dir.exists()) dir.mkdirs();
                File dst = new File(dir, id + "." + ext);
                long copied = 0L;
                try (InputStream in = context.getContentResolver().openInputStream(uri);
                     FileOutputStream out = new FileOutputStream(dst)) {
                    if (in == null) return;
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        out.write(buf, 0, n);
                        copied += n;
                    }
                    out.flush();
                }
                if (copied > 512) {
                    List<LocalGif> list = getAll();
                    list.add(0, new LocalGif(id, "GIF " + (list.size() + 1), dst.getAbsolutePath(), mime, System.currentTimeMillis()));
                    saveAll(list);
                    ok = true;
                } else {
                    dst.delete();
                }
            } catch (Throwable ignore) {
            }
            final boolean imported = ok;
            AndroidUtilities.runOnUIThread(() -> {
                if (imported) {
                    if (onDone != null) onDone.run();
                    if (fragment != null) {
                        SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, SaragramStrings.get("local_gifs_saved"));
                    }
                } else if (fragment != null) {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
                }
            });
        });
    }

    public static void copyCloudGifs(Context context, BaseFragment fragment, int account, Runnable onDone) {
        if (context == null) return;
        ArrayList<TLRPC.Document> cloudGifs = MediaDataController.getInstance(account).getRecentGifs();
        if (cloudGifs == null || cloudGifs.isEmpty()) {
            if (fragment != null) {
                SaragramUi.showBulletinSafe(fragment, R.raw.info, SaragramStrings.get("local_gifs_empty"));
            }
            return;
        }
        final ArrayList<TLRPC.Document> snapshot = new ArrayList<>(cloudGifs);
        Utilities.globalQueue.postRunnable(() -> {
            int added = 0;
            try {
                File dir = new File(context.getFilesDir(), DIR_NAME);
                if (!dir.exists()) dir.mkdirs();
                List<LocalGif> existing = getAll();
                Set<String> seenIds = new HashSet<>();
                for (LocalGif g : existing) seenIds.add(g.id);
                for (TLRPC.Document doc : snapshot) {
                    if (doc == null) continue;
                    String id = "cloud_" + doc.id;
                    if (seenIds.contains(id)) continue;
                    File src = FileLoader.getInstance(account).getPathToAttach(doc, true);
                    if (src == null || !src.exists() || src.length() < 512) continue;
                    String mime = !TextUtils.isEmpty(doc.mime_type) ? doc.mime_type : "video/mp4";
                    String ext = mime.contains("gif") ? "gif" : "mp4";
                    File dst = new File(dir, id + "." + ext);
                    try (FileInputStream in = new FileInputStream(src); FileOutputStream out = new FileOutputStream(dst)) {
                        byte[] buf = new byte[16384];
                        int n;
                        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                    }
                    existing.add(0, new LocalGif(id, "Cloud GIF #" + (existing.size() + 1), dst.getAbsolutePath(), mime, System.currentTimeMillis()));
                    seenIds.add(id);
                    added++;
                }
                if (added > 0) saveAll(existing);
            } catch (Throwable ignore) {
            }
            final int count = added;
            AndroidUtilities.runOnUIThread(() -> {
                if (onDone != null) onDone.run();
                if (fragment != null) {
                    SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, SaragramStrings.format("local_gifs_copied_fmt", count));
                }
            });
        });
    }
}
