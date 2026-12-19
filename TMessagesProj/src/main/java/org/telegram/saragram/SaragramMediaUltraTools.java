package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.media.MediaRecorder;
import android.media.audiofx.LoudnessEnhancer;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Locale;

/**
 * Saragram v2.1.1 Media, Audio & Video Ultra Tools (#31 - #40):
 * #31 1-tap extract audio track from video to M4A (saved in Downloads/Saragram)
 * #32 Independent playback speed & pitch control
 * #33 Continuous Channel Music Player (Play All / Shuffle / Track Picker)
 * #34 Smart photo pre-send compressor with configurable JPEG quality
 * #35 1-tap photo to 512x512 WebP sticker maker
 * #36 Voice <-> Round Video audio/media conversion helper
 * #37 Manual microphone source selector for recording
 * #38 Quiet voice auto-gain booster (LoudnessEnhancer up to +18 dB)
 * #39 Night / Wi-Fi-only scheduled download queue
 * #40 Pre-send MP3 ID3v2 tag editor (Title / Artist / Album)
 */
public final class SaragramMediaUltraTools {

    private static LoudnessEnhancer activeVoiceGainEnhancer;
    private static int activeVoiceGainSessionId = 0;

    private static final ArrayList<QueuedDownload> downloadQueue = new ArrayList<>();

    public static final class QueuedDownload {
        public final String title;
        public final long dialogId;
        public final int messageId;

        public QueuedDownload(String title, long dialogId, int messageId) {
            this.title = title;
            this.dialogId = dialogId;
            this.messageId = messageId;
        }
    }

    private SaragramMediaUltraTools() {
    }

    // -------------------------------------------------------------------------
    // #31 1-Tap Extract Audio from Video (MediaExtractor + MediaMuxer -> M4A)
    // -------------------------------------------------------------------------

    public static void extractAudioFromVideo(Activity activity, File videoFile, String baseName) {
        if (activity == null || videoFile == null || !videoFile.exists()) {
            if (activity != null) {
                boolean fa = SaragramStrings.isPersian();
                Toast.makeText(activity, fa ? "ابتدا ویدیو را کامل دانلود کنید." : "Please download the video first.", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        AlertDialog spin = new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER);
        spin.setMessage(fa ? "در حال استخراج صدای ویدیو..." : "Extracting audio from video...");
        try { spin.show(); } catch (Throwable ignore) {}

        Utilities.globalQueue.postRunnable(() -> {
            File outFile = null;
            boolean ok = false;
            MediaExtractor extractor = null;
            MediaMuxer muxer = null;
            try {
                extractor = new MediaExtractor();
                extractor.setDataSource(videoFile.getAbsolutePath());
                int audioTrack = -1;
                MediaFormat audioFormat = null;
                for (int i = 0; i < extractor.getTrackCount(); i++) {
                    MediaFormat f = extractor.getTrackFormat(i);
                    String mime = f.getString(MediaFormat.KEY_MIME);
                    if (mime != null && mime.startsWith("audio/")) {
                        audioTrack = i;
                        audioFormat = f;
                        break;
                    }
                }
                if (audioTrack >= 0 && audioFormat != null) {
                    extractor.selectTrack(audioTrack);
                    String cleanName = (TextUtils.isEmpty(baseName) ? "Saragram_Audio" : baseName).replaceAll("[^a-zA-Z0-9._-]", "_");
                    if (!cleanName.endsWith(".m4a")) cleanName += ".m4a";
                    outFile = new File(activity.getCacheDir(), cleanName);
                    muxer = new MediaMuxer(outFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                    int dstTrack = muxer.addTrack(audioFormat);
                    muxer.start();
                    ByteBuffer buf = ByteBuffer.allocate(256 * 1024);
                    MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
                    while (true) {
                        int sz = extractor.readSampleData(buf, 0);
                        if (sz < 0) break;
                        info.offset = 0;
                        info.size = sz;
                        info.presentationTimeUs = extractor.getSampleTime();
                        info.flags = extractor.getSampleFlags();
                        muxer.writeSampleData(dstTrack, buf, info);
                        extractor.advance();
                    }
                    muxer.stop();
                    ok = SaragramMediaSaver.saveFileToSaragramDownloads(activity, outFile, cleanName, "audio/mp4", "Saragram");
                }
            } catch (Throwable ignore) {
            } finally {
                if (muxer != null) try { muxer.release(); } catch (Throwable ignore) {}
                if (extractor != null) try { extractor.release(); } catch (Throwable ignore) {}
                if (outFile != null) try { outFile.delete(); } catch (Throwable ignore) {}
            }
            final boolean finalOk = ok;
            AndroidUtilities.runOnUIThread(() -> {
                try { spin.dismiss(); } catch (Throwable ignore) {}
                String msg = finalOk
                        ? (fa ? "صدا با موفقیت استخراج و در پوشه Downloads/Saragram ذخیره شد." : "Audio extracted to Downloads/Saragram.")
                        : (fa ? "این ویدیو ترک صوتی سازگار برای استخراج نداشت." : "Could not extract audio track from this video.");
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                SaragramAccessibility.announce(msg);
            });
        });
    }

    // -------------------------------------------------------------------------
    // #32 Independent Playback Speed & Pitch Control
    // -------------------------------------------------------------------------

    public static float getEffectivePitch(float speed) {
        if (SaragramConfig.isIndependentSpeedPitchEnabled()) {
            return SaragramConfig.getPlaybackPitchFactor();
        }
        return speed > 1.0f ? 0.98f : 1.0f;
    }

    public static void showPitchControlDialog(Activity activity, Runnable onChanged) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        final float[] vals = new float[]{0.75f, 0.85f, 1.0f, 1.15f, 1.25f, 1.5f};
        CharSequence[] labels = new CharSequence[]{
                fa ? "بم (0.75x)" : "Deep (0.75x)",
                fa ? "کمی بم (0.85x)" : "Slightly Deep (0.85x)",
                fa ? "طبیعی (1.0x)" : "Normal (1.0x)",
                fa ? "کمی زیر (1.15x)" : "Slightly High (1.15x)",
                fa ? "زیر (1.25x)" : "High (1.25x)",
                fa ? "خیلی زیر (1.5x)" : "Very High (1.5x)"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تنظیم مستقل زیر و بمی صدا (Pitch)" : "Independent Audio Pitch");
        b.setItems(labels, (d, w) -> {
            SaragramConfig.setPlaybackPitchFactor(vals[w]);
            SaragramConfig.setIndependentSpeedPitchEnabled(Math.abs(vals[w] - 1.0f) >= 0.02f);
            if (onChanged != null) onChanged.run();
            Toast.makeText(activity, labels[w], Toast.LENGTH_SHORT).show();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #33 Continuous Channel Music Player
    // -------------------------------------------------------------------------

    public static void showChannelMusicPlayerDialog(Activity activity, ArrayList<MessageObject> chatMessages) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        ArrayList<MessageObject> tracks = new ArrayList<>();
        if (chatMessages != null) {
            for (int i = 0; i < chatMessages.size(); i++) {
                MessageObject m = chatMessages.get(i);
                if (m != null && m.isMusic()) {
                    tracks.add(m);
                }
            }
        }
        if (tracks.isEmpty()) {
            Toast.makeText(activity, fa ? "در پیام‌های بارگذاری‌شده این چت موزیکی پیدا نشد." : "No music tracks found in loaded messages.", Toast.LENGTH_SHORT).show();
            return;
        }
        ArrayList<String> labels = new ArrayList<>();
        labels.add(fa ? ("پخش پشت‌سرهم همه (" + tracks.size() + " آهنگ)") : ("Play All (" + tracks.size() + " tracks)"));
        labels.add(fa ? "پخش تصادفی (Shuffle)" : "Shuffle All");
        for (int i = 0; i < Math.min(tracks.size(), 40); i++) {
            MessageObject m = tracks.get(i);
            String title = m.getMusicTitle();
            String author = m.getMusicAuthor();
            labels.add((i + 1) + ". " + (TextUtils.isEmpty(title) ? "Audio" : title) + (TextUtils.isEmpty(author) ? "" : (" — " + author)));
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "پلیر موزیک کانال" : "Channel Music Player");
        b.setItems(labels.toArray(new CharSequence[0]), (d, which) -> {
            ArrayList<MessageObject> playList = new ArrayList<>(tracks);
            if (which == 1) {
                Collections.shuffle(playList);
                MediaController.getInstance().setPlaylist(playList, playList.get(0), 0);
            } else if (which == 0) {
                MediaController.getInstance().setPlaylist(playList, playList.get(0), 0);
            } else {
                int idx = which - 2;
                if (idx >= 0 && idx < playList.size()) {
                    MediaController.getInstance().setPlaylist(playList, playList.get(idx), 0);
                }
            }
        });
        b.setNegativeButton(SaragramStrings.get("close"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #34 Smart Photo Pre-Send Compressor
    // -------------------------------------------------------------------------

    public static File compressImageToQuality(Context context, File srcImage, int qualityPercent) {
        if (context == null || srcImage == null || !srcImage.exists()) return srcImage;
        try {
            Bitmap bmp = BitmapFactory.decodeFile(srcImage.getAbsolutePath());
            if (bmp == null) return srcImage;
            int maxDim = qualityPercent <= 55 ? 1080 : 1600;
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            if (w > maxDim || h > maxDim) {
                float scale = Math.min((float) maxDim / w, (float) maxDim / h);
                Bitmap scaled = Bitmap.createScaledBitmap(bmp, Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)), true);
                if (scaled != bmp) {
                    bmp.recycle();
                    bmp = scaled;
                }
            }
            File out = new File(context.getCacheDir(), "sg_cmp_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, Math.max(30, Math.min(95, qualityPercent)), fos);
            }
            bmp.recycle();
            return out.exists() && out.length() > 0 ? out : srcImage;
        } catch (Throwable ignore) {
            return srcImage;
        }
    }

    public static void showMediaCompressorSettingsDialog(Activity activity, Runnable onChanged) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        final int[] qualities = new int[]{45, 60, 72, 85};
        CharSequence[] labels = new CharSequence[]{
                fa ? "فشرده‌سازی زیاد (کیفیت ۴۵٪ - کمترین حجم)" : "High Compression (45%)",
                fa ? "متعادل (کیفیت ۶۰٪)" : "Balanced (60%)",
                fa ? "کیفیت خوب (کیفیت ۷۲٪)" : "Good Quality (72%)",
                fa ? "کیفیت بالا (کیفیت ۸۵٪)" : "High Quality (85%)"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "تنظیم کیفیت فشرده‌ساز هوشمند عکس" : "Smart Photo Compression Target");
        b.setItems(labels, (d, w) -> {
            SaragramConfig.setMediaCompressQuality(qualities[w]);
            SaragramConfig.setSmartMediaCompressorEnabled(true);
            if (onChanged != null) onChanged.run();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #35 1-Tap Photo to 512x512 WebP Sticker Maker
    // -------------------------------------------------------------------------

    public static void convertPhotoToWebpSticker(Activity activity, File photoFile) {
        if (activity == null || photoFile == null || !photoFile.exists()) {
            if (activity != null) {
                boolean fa = SaragramStrings.isPersian();
                Toast.makeText(activity, fa ? "ابتدا عکس را دانلود کنید." : "Please download the photo first.", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        Utilities.globalQueue.postRunnable(() -> {
            File tmp = null;
            boolean ok = false;
            try {
                Bitmap src = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
                if (src != null) {
                    int w = src.getWidth();
                    int h = src.getHeight();
                    float scale = 512f / Math.max(w, h);
                    int nw = Math.max(1, Math.round(w * scale));
                    int nh = Math.max(1, Math.round(h * scale));
                    Bitmap scaled = Bitmap.createScaledBitmap(src, nw, nh, true);
                    if (scaled != src) src.recycle();
                    String fname = "Saragram_Sticker_" + System.currentTimeMillis() + ".webp";
                    tmp = new File(activity.getCacheDir(), fname);
                    try (FileOutputStream fos = new FileOutputStream(tmp)) {
                        Bitmap.CompressFormat fmt = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                                ? Bitmap.CompressFormat.WEBP_LOSSY
                                : Bitmap.CompressFormat.WEBP;
                        scaled.compress(fmt, 90, fos);
                    }
                    scaled.recycle();
                    ok = SaragramMediaSaver.saveFileToSaragramDownloads(activity, tmp, fname, "image/webp", "Saragram");
                }
            } catch (Throwable ignore) {
            } finally {
                if (tmp != null) try { tmp.delete(); } catch (Throwable ignore) {}
            }
            final boolean finalOk = ok;
            AndroidUtilities.runOnUIThread(() -> {
                String msg = finalOk
                        ? (fa ? "استیکر ۵۱۲×۵۱۲ WebP ساخته شد و در Downloads/Saragram ذخیره گردید." : "512x512 WebP sticker saved to Downloads/Saragram.")
                        : (fa ? "تبدیل عکس به استیکر ناموفق بود." : "Failed to convert photo to sticker.");
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                SaragramAccessibility.announce(msg);
            });
        });
    }

    // -------------------------------------------------------------------------
    // #36 Voice <-> Round Video Converter Helper
    // -------------------------------------------------------------------------

    public static void convertRoundVideoToVoice(Activity activity, MessageObject msg) {
        if (activity == null || msg == null || msg.messageOwner == null) return;
        File f = FileLoader.getInstance(msg.currentAccount).getPathToMessage(msg.messageOwner);
        if (f == null || !f.exists()) {
            boolean fa = SaragramStrings.isPersian();
            Toast.makeText(activity, fa ? "ابتدا ویدیومسیج را دانلود کنید." : "Download the round video first.", Toast.LENGTH_SHORT).show();
            return;
        }
        extractAudioFromVideo(activity, f, "Saragram_Voice_" + msg.getId());
    }

    // -------------------------------------------------------------------------
    // #37 Manual Microphone Source Selector
    // -------------------------------------------------------------------------

    public static int resolveMicAudioSource(int defaultSource) {
        int mode = SaragramConfig.getVoiceMicSourceMode();
        switch (mode) {
            case 1: return MediaRecorder.AudioSource.MIC;
            case 2: return MediaRecorder.AudioSource.VOICE_RECOGNITION;
            case 3: return MediaRecorder.AudioSource.VOICE_COMMUNICATION;
            case 4: return MediaRecorder.AudioSource.CAMCORDER;
            default: return defaultSource;
        }
    }

    public static String getMicSourceLabel(int mode) {
        boolean fa = SaragramStrings.isPersian();
        switch (mode) {
            case 1: return fa ? "میکروفون خام (MIC)" : "Raw Mic (MIC)";
            case 2: return fa ? "تشخیص صدا (VOICE_RECOGNITION)" : "Voice Recognition";
            case 3: return fa ? "مکالمه با حذف اکو (VOICE_COMMUNICATION)" : "Voice Communication";
            case 4: return fa ? "دوربین/فاصله دور (CAMCORDER)" : "Camcorder Mic";
            default: return fa ? "پیش‌فرض خودکار" : "Auto Default";
        }
    }

    public static void showMicSourcePickerDialog(Activity activity, Runnable onChanged) {
        if (activity == null) return;
        CharSequence[] items = new CharSequence[]{
                getMicSourceLabel(0),
                getMicSourceLabel(1),
                getMicSourceLabel(2),
                getMicSourceLabel(3),
                getMicSourceLabel(4)
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(SaragramStrings.isPersian() ? "انتخاب منبع میکروفون ضبط" : "Select Recording Microphone Source");
        b.setItems(items, (d, w) -> {
            SaragramConfig.setVoiceMicSourceMode(w);
            if (onChanged != null) onChanged.run();
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #38 Quiet Voice Auto-Gain Booster (LoudnessEnhancer up to +18 dB)
    // -------------------------------------------------------------------------

    public static void applyVoiceAutoGain(int audioSessionId, boolean isVoiceMessage) {
        if (!SaragramConfig.isVoiceAutoGainBoostEnabled() || !isVoiceMessage || audioSessionId <= 0) {
            releaseVoiceAutoGain();
            return;
        }
        try {
            if (activeVoiceGainEnhancer != null && activeVoiceGainSessionId != audioSessionId) {
                releaseVoiceAutoGain();
            }
            if (activeVoiceGainEnhancer == null) {
                activeVoiceGainEnhancer = new LoudnessEnhancer(audioSessionId);
                activeVoiceGainSessionId = audioSessionId;
            }
            // +1500 mB = +15 dB clean boost for quiet voices without harsh clipping
            activeVoiceGainEnhancer.setTargetGain(1500);
            activeVoiceGainEnhancer.setEnabled(true);
        } catch (Throwable ignore) {
            releaseVoiceAutoGain();
        }
    }

    public static void releaseVoiceAutoGain() {
        if (activeVoiceGainEnhancer != null) {
            try {
                activeVoiceGainEnhancer.setEnabled(false);
            } catch (Throwable ignore) {
            }
            try {
                activeVoiceGainEnhancer.release();
            } catch (Throwable ignore) {
            }
            activeVoiceGainEnhancer = null;
            activeVoiceGainSessionId = 0;
        }
    }

    // -------------------------------------------------------------------------
    // #39 Scheduled Night / Wi-Fi-Only Download Queue
    // -------------------------------------------------------------------------

    public static boolean isWifiConnected() {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return false;
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                android.net.Network net = cm.getActiveNetwork();
                if (net == null) return false;
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            }
        } catch (Throwable ignore) {
        }
        return false;
    }

    public static boolean isNightWindowNow() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 2 && hour < 7;
    }

    public static void enqueueDownload(String title, long dialogId, int messageId) {
        synchronized (downloadQueue) {
            downloadQueue.add(new QueuedDownload(title, dialogId, messageId));
        }
    }

    public static void showDownloadQueueDialog(Activity activity) {
        if (activity == null) return;
        boolean fa = SaragramStrings.isPersian();
        boolean wifi = isWifiConnected();
        boolean night = isNightWindowNow();
        int count;
        StringBuilder sb = new StringBuilder();
        synchronized (downloadQueue) {
            count = downloadQueue.size();
            for (int i = 0; i < count; i++) {
                sb.append(i + 1).append(". ").append(downloadQueue.get(i).title).append("\n");
            }
        }
        String status = (fa ? "وضعیت وای‌فای: " : "Wi-Fi: ") + (wifi ? (fa ? "متصل" : "Connected") : (fa ? "قطع" : "Disconnected"))
                + "\n" + (fa ? "ساعت شبانه (۲ تا ۷ بامداد): " : "Night window (02:00-07:00): ") + (night ? (fa ? "فعال" : "Active") : (fa ? "خارج از بازه" : "Outside window"))
                + "\n" + (fa ? "تعداد فایل در صف: " : "Queued files: ") + count;
        if (count > 0) {
            status += "\n\n" + sb.toString().trim();
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "صف دانلود شبانه / وای‌فای" : "Night / Wi-Fi Download Queue");
        b.setMessage(status);
        if (count > 0) {
            b.setNeutralButton(fa ? "پاک کردن صف" : "Clear Queue", (d, w) -> {
                synchronized (downloadQueue) {
                    downloadQueue.clear();
                }
            });
        }
        b.setPositiveButton(SaragramStrings.get("ok"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #40 Pre-Send MP3 ID3v2 Tag Editor
    // -------------------------------------------------------------------------

    public static void showMp3TagEditorDialog(Activity activity, File mp3File) {
        if (activity == null || mp3File == null || !mp3File.exists()) {
            if (activity != null) {
                boolean fa = SaragramStrings.isPersian();
                Toast.makeText(activity, fa ? "ابتدا فایل MP3 را دانلود کنید." : "Please download the MP3 file first.", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = SaragramUi.createDialogContainer(activity);
        EditText titleEt = SaragramUi.createTextInput(activity, fa ? "نام آهنگ (Title)..." : "Track Title...", InputType.TYPE_CLASS_TEXT, false);
        EditText artistEt = SaragramUi.createTextInput(activity, fa ? "نام خواننده (Artist)..." : "Artist Name...", InputType.TYPE_CLASS_TEXT, false);
        EditText albumEt = SaragramUi.createTextInput(activity, fa ? "نام آلبوم / کانال (Album)..." : "Album / Channel...", InputType.TYPE_CLASS_TEXT, false);
        box.addView(titleEt);
        box.addView(artistEt);
        box.addView(albumEt);

        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "ویرایش تگ‌های MP3 (ID3v2)" : "Edit MP3 ID3v2 Tags");
        b.setView(box);
        b.setPositiveButton(fa ? "اعمال و ذخیره در Saragram" : "Apply & Save", (d, w) -> {
            String t = titleEt.getText() != null ? titleEt.getText().toString().trim() : "";
            String a = artistEt.getText() != null ? artistEt.getText().toString().trim() : "";
            String al = albumEt.getText() != null ? albumEt.getText().toString().trim() : "";
            Utilities.globalQueue.postRunnable(() -> {
                boolean ok = writeId3v2TaggedCopyToDownloads(activity, mp3File, t, a, al);
                AndroidUtilities.runOnUIThread(() -> {
                    String msg = ok
                            ? (fa ? "فایل MP3 با تگ جدید در Downloads/Saragram ذخیره شد." : "Tagged MP3 saved to Downloads/Saragram.")
                            : (fa ? "خطا در ویرایش تگ فایل MP3." : "Failed to write ID3v2 tags.");
                    Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
                    SaragramAccessibility.announce(msg);
                });
            });
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    private static boolean writeId3v2TaggedCopyToDownloads(Context context, File src, String title, String artist, String album) {
        File tmp = null;
        try {
            ByteArrayOutputStream frames = new ByteArrayOutputStream();
            appendId3TextFrame(frames, "TIT2", title);
            appendId3TextFrame(frames, "TPE1", artist);
            appendId3TextFrame(frames, "TALB", album);
            byte[] frameBytes = frames.toByteArray();

            byte[] srcBytes;
            try (FileInputStream fis = new FileInputStream(src);
                 ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[16384];
                int r;
                while ((r = fis.read(buf)) != -1) {
                    bos.write(buf, 0, r);
                }
                srcBytes = bos.toByteArray();
            }
            int audioOffset = 0;
            if (srcBytes.length >= 10 && srcBytes[0] == 'I' && srcBytes[1] == 'D' && srcBytes[2] == '3') {
                int oldSize = ((srcBytes[6] & 0x7F) << 21) | ((srcBytes[7] & 0x7F) << 14) | ((srcBytes[8] & 0x7F) << 7) | (srcBytes[9] & 0x7F);
                audioOffset = Math.min(srcBytes.length, 10 + oldSize);
            }
            int sz = frameBytes.length;
            byte[] header = new byte[]{
                    'I', 'D', '3', 3, 0, 0,
                    (byte) ((sz >> 21) & 0x7F),
                    (byte) ((sz >> 14) & 0x7F),
                    (byte) ((sz >> 7) & 0x7F),
                    (byte) (sz & 0x7F)
            };
            String safeTitle = TextUtils.isEmpty(title) ? ("Tagged_" + System.currentTimeMillis()) : title.replaceAll("[^a-zA-Z0-9._-]", "_");
            if (!safeTitle.toLowerCase(Locale.US).endsWith(".mp3")) safeTitle += ".mp3";
            tmp = new File(context.getCacheDir(), safeTitle);
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(header);
                fos.write(frameBytes);
                fos.write(srcBytes, audioOffset, srcBytes.length - audioOffset);
            }
            return SaragramMediaSaver.saveFileToSaragramDownloads(context, tmp, safeTitle, "audio/mpeg", "Saragram");
        } catch (Throwable ignore) {
            return false;
        } finally {
            if (tmp != null) try { tmp.delete(); } catch (Throwable ignore) {}
        }
    }

    private static void appendId3TextFrame(ByteArrayOutputStream out, String id, String value) throws Exception {
        if (TextUtils.isEmpty(value)) return;
        byte[] payload = value.getBytes(StandardCharsets.UTF_8);
        int frameLen = payload.length + 1;
        out.write(id.getBytes(StandardCharsets.US_ASCII));
        out.write((frameLen >> 24) & 0xFF);
        out.write((frameLen >> 16) & 0xFF);
        out.write((frameLen >> 8) & 0xFF);
        out.write(frameLen & 0xFF);
        out.write(0);
        out.write(0);
        out.write(3); // UTF-8 encoding byte
        out.write(payload);
    }
}
