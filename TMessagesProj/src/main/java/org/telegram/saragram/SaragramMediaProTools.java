package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Environment;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Saragram 2.1.0 Audio, Media & Smart Tools (Features #11-#20, all strictly opt-in / default OFF).
 */
public final class SaragramMediaProTools {

    private static final String PREFS = "saragram_media_pro";
    private static final Map<String, String> IRAN_BANKS = new HashMap<>();

    static {
        IRAN_BANKS.put("603799", "بانک ملی ایران");
        IRAN_BANKS.put("589210", "بانک سپه");
        IRAN_BANKS.put("627648", "بانک توسعه صادرات");
        IRAN_BANKS.put("627961", "بانک صنعت و معدن");
        IRAN_BANKS.put("603770", "بانک کشاورزی");
        IRAN_BANKS.put("628023", "بانک مسکن");
        IRAN_BANKS.put("627760", "پست بانک ایران");
        IRAN_BANKS.put("502908", "بانک توسعه تعاون");
        IRAN_BANKS.put("627412", "بانک اقتصاد نوین");
        IRAN_BANKS.put("622106", "بانک پارسیان");
        IRAN_BANKS.put("502229", "بانک پاسارگاد");
        IRAN_BANKS.put("627488", "بانک کارآفرین");
        IRAN_BANKS.put("621986", "بانک سامان");
        IRAN_BANKS.put("639346", "بانک سینا");
        IRAN_BANKS.put("639607", "بانک سرمایه");
        IRAN_BANKS.put("636214", "بانک آینده");
        IRAN_BANKS.put("502806", "بانک شهر");
        IRAN_BANKS.put("504706", "بانک شهر");
        IRAN_BANKS.put("502938", "بانک دی");
        IRAN_BANKS.put("603769", "بانک صادرات");
        IRAN_BANKS.put("610433", "بانک ملت");
        IRAN_BANKS.put("991975", "بانک ملت");
        IRAN_BANKS.put("627353", "بانک تجارت");
        IRAN_BANKS.put("585983", "بانک تجارت");
        IRAN_BANKS.put("589463", "بانک رفاه کارگران");
        IRAN_BANKS.put("627381", "بانک انصار (سپه)");
        IRAN_BANKS.put("639370", "بانک مهر اقتصاد (سپه)");
        IRAN_BANKS.put("606373", "بانک قرض‌الحسنه مهر ایران");
        IRAN_BANKS.put("504172", "بانک رسالت");
        IRAN_BANKS.put("62198619", "بلوبانک (سامان)");
        IRAN_BANKS.put("505416", "بانک گردشگری");
        IRAN_BANKS.put("636795", "بانک مرکزی");
        IRAN_BANKS.put("505785", "بانک ایران زمین");
        IRAN_BANKS.put("585947", "بانک خاورمیانه");
    }

    private SaragramMediaProTools() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // --- Feature #12: Audio Timestamp Bookmarks inside Long Voices / Podcasts ---

    public static void addAudioTimestampBookmark(BaseFragment fragment, long docId, float progress, double durationSec, String note) {
        if (docId == 0) return;
        SharedPreferences p = getPrefs();
        if (p == null) return;
        try {
            String key = "aud_bm_" + docId;
            JSONArray arr = new JSONArray(p.getString(key, "[]"));
            JSONObject o = new JSONObject();
            o.put("prog", progress);
            o.put("sec", Math.round(progress * Math.max(1.0, durationSec)));
            o.put("note", TextUtils.isEmpty(note) ? formatSec(Math.round(progress * Math.max(1.0, durationSec))) : note);
            arr.put(o);
            p.edit().putString(key, arr.toString()).apply();
            SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, SaragramStrings.isPersian()
                    ? "نشانک زمانی در این ویس ذخیره شد." : "Audio timestamp bookmark saved.");
        } catch (Throwable ignore) {
        }
    }

    public static void showAudioBookmarksDialog(Activity activity, BaseFragment fragment, MessageObject msg) {
        if (!SaragramUi.isActivityUsable(activity) || msg == null || msg.getDocument() == null) return;
        boolean fa = SaragramStrings.isPersian();
        long docId = msg.getDocument().id;
        SharedPreferences p = getPrefs();
        List<JSONObject> items = new ArrayList<>();
        try {
            if (p != null) {
                JSONArray arr = new JSONArray(p.getString("aud_bm_" + docId, "[]"));
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i);
                    if (o != null) items.add(o);
                }
            }
        } catch (Throwable ignore) {
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "نشانک‌های زمانی این ویس/صوت" : "Audio Timestamp Bookmarks");
        if (items.isEmpty()) {
            b.setMessage(fa ? "هنوز نشانک زمانی برای این صوت ثبت نشده است." : "No timestamp bookmarks saved for this audio yet.");
        } else {
            CharSequence[] labels = new CharSequence[items.size()];
            for (int i = 0; i < items.size(); i++) {
                JSONObject o = items.get(i);
                labels[i] = formatSec(o.optLong("sec", 0)) + " — " + o.optString("note", "");
            }
            b.setItems(labels, (d, which) -> {
                if (which >= 0 && which < items.size()) {
                    float prog = (float) items.get(which).optDouble("prog", 0.0);
                    MediaController.getInstance().seekToProgress(msg, prog);
                }
            });
        }
        b.setPositiveButton(fa ? "ثبت زمان فعلی" : "Bookmark Current Time", (d, w) -> {
            addAudioTimestampBookmark(fragment, docId, msg.audioProgress, msg.getDuration(), "");
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    private static String formatSec(long totalSec) {
        long m = totalSec / 60;
        long s = totalSec % 60;
        return String.format(Locale.US, "%d:%02d", m, s);
    }

    // --- Feature #13: Extract Audio Track from Video Message (M4A) ---

    public static void extractAudioFromVideo(Context context, BaseFragment fragment, int account, MessageObject msg) {
        if (context == null || msg == null || msg.messageOwner == null) return;
        boolean fa = SaragramStrings.isPersian();
        File src = FileLoader.getInstance(account).getPathToMessage(msg.messageOwner);
        if (src == null || !src.exists() || src.length() == 0) {
            SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_not_downloaded"));
            return;
        }
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال استخراج صدای ویدیو..." : "Extracting audio from video...");
        Utilities.globalQueue.postRunnable(() -> {
            boolean ok = false;
            String outName = "Saragram_Audio_" + System.currentTimeMillis() + ".m4a";
            MediaExtractor extractor = new MediaExtractor();
            MediaMuxer muxer = null;
            try {
                extractor.setDataSource(src.getAbsolutePath());
                int audioTrack = -1;
                MediaFormat format = null;
                for (int i = 0; i < extractor.getTrackCount(); i++) {
                    MediaFormat f = extractor.getTrackFormat(i);
                    String mime = f.getString(MediaFormat.KEY_MIME);
                    if (mime != null && mime.startsWith("audio/")) {
                        audioTrack = i;
                        format = f;
                        break;
                    }
                }
                if (audioTrack >= 0 && format != null) {
                    File tmpOut = new File(context.getCacheDir(), outName);
                    extractor.selectTrack(audioTrack);
                    muxer = new MediaMuxer(tmpOut.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                    int muxTrack = muxer.addTrack(format);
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
                        muxer.writeSampleData(muxTrack, buf, info);
                        extractor.advance();
                    }
                    try { muxer.stop(); } catch (Throwable ignore) {}
                    try { muxer.release(); } catch (Throwable ignore) {}
                    muxer = null;
                    if (tmpOut.exists() && tmpOut.length() > 128) {
                        ok = SaragramMediaSaver.saveFileToSaragramDownloads(context, tmpOut, outName, "audio/mp4", "Saragram/Audio");
                    }
                    tmpOut.delete();
                }
            } catch (Throwable ignore) {
            } finally {
                try { extractor.release(); } catch (Throwable ignore) {}
                if (muxer != null) {
                    try { muxer.stop(); } catch (Throwable ignore) {}
                    try { muxer.release(); } catch (Throwable ignore) {}
                }
            }
            if (ok) {
                SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa
                        ? ("فایل صوتی در Downloads/Saragram/Audio ذخیره شد: " + outName)
                        : ("Audio extracted to Downloads/Saragram/Audio: " + outName));
            } else {
                SaragramUi.showErrorBulletinSafe(fragment, fa
                        ? "استخراج صدا ناموفق بود (ویدیو فاقد ترک صوتی سازگار است)."
                        : "Audio extraction failed (no compatible audio track).");
            }
        });
    }

    // --- Feature #14: Quick Video to Local GIF & Photo to WebP Sticker ---

    public static void convertMediaToGifOrSticker(Context context, BaseFragment fragment, int account, MessageObject msg) {
        if (context == null || msg == null || msg.messageOwner == null) return;
        boolean fa = SaragramStrings.isPersian();
        if (msg.isVideo() || msg.isGif()) {
            SaragramLocalGifsManager.saveGifMessage(context, fragment, account, msg);
            return;
        }
        if (msg.isPhoto()) {
            File src = FileLoader.getInstance(account).getPathToMessage(msg.messageOwner);
            if (src == null || !src.exists()) {
                SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_not_downloaded"));
                return;
            }
            Utilities.globalQueue.postRunnable(() -> {
                boolean ok = false;
                try {
                    Bitmap bmp = BitmapFactory.decodeFile(src.getAbsolutePath());
                    if (bmp != null) {
                        int max = Math.max(bmp.getWidth(), bmp.getHeight());
                        float sc = 512f / Math.max(1, max);
                        Bitmap scaled = Bitmap.createScaledBitmap(bmp, Math.max(1, Math.round(bmp.getWidth() * sc)), Math.max(1, Math.round(bmp.getHeight() * sc)), true);
                        String stickerName = "sticker_" + System.currentTimeMillis() + ".webp";
                        File tmpDst = new File(context.getCacheDir(), stickerName);
                        try (FileOutputStream fos = new FileOutputStream(tmpDst)) {
                            scaled.compress(Bitmap.CompressFormat.WEBP, 90, fos);
                            fos.flush();
                        }
                        if (scaled != bmp) scaled.recycle();
                        bmp.recycle();
                        if (tmpDst.exists() && tmpDst.length() > 64) {
                            ok = SaragramMediaSaver.saveFileToSaragramDownloads(context, tmpDst, stickerName, "image/webp", "Saragram/Stickers");
                        }
                        tmpDst.delete();
                    }
                } catch (Throwable ignore) {
                }
                if (ok) {
                    SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa
                            ? "استیکر ۵۱۲×۵۱۲ WebP در Downloads/Saragram/Stickers ذخیره شد."
                            : "512x512 WebP sticker saved to Downloads/Saragram/Stickers.");
                } else {
                    SaragramUi.showErrorBulletinSafe(fragment, SaragramStrings.get("save_voice_failed"));
                }
            });
        }
    }

    // --- Feature #15: Reverse Image Search (Google Lens / Yandex) ---

    public static void showReverseImageSearchDialog(Activity activity, BaseFragment fragment) {
        if (!SaragramUi.isActivityUsable(activity)) return;
        boolean fa = SaragramStrings.isPersian();
        CharSequence[] engines = fa
                ? new String[]{"جستجو با Google Lens", "جستجو با Yandex Images", "جستجو با TinEye"}
                : new String[]{"Search with Google Lens", "Search with Yandex Images", "Search with TinEye"};
        String[] urls = new String[]{
                "https://lens.google.com/upload",
                "https://yandex.com/images/",
                "https://tineye.com/"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "جستجوی معکوس تصویر" : "Reverse Image Search");
        b.setItems(engines, (d, which) -> {
            if (which >= 0 && which < urls.length) {
                Browser.openUrl(activity, urls[which]);
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #16: Manual Photo Compression Utility ---

    public static File compressImageToTargetQuality(File src, int qualityPercent, int maxDim) {
        if (src == null || !src.exists()) return src;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(src.getAbsolutePath(), opts);
            int max = Math.max(opts.outWidth, opts.outHeight);
            opts.inSampleSize = max > maxDim ? Math.max(1, max / maxDim) : 1;
            opts.inJustDecodeBounds = false;
            Bitmap bmp = BitmapFactory.decodeFile(src.getAbsolutePath(), opts);
            if (bmp == null) return src;
            File cacheDir = FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE);
            File dst = new File(cacheDir, "sg_comp_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(dst)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, Math.max(25, Math.min(98, qualityPercent)), fos);
                fos.flush();
            }
            bmp.recycle();
            return dst.exists() ? dst : src;
        } catch (Throwable ignore) {
            return src;
        }
    }

    // --- Feature #18: Persian Financial Helper (Bank Name from BIN + Amount to Persian Words) ---

    public static String detectIranianBank(String cardDigits) {
        if (TextUtils.isEmpty(cardDigits)) return "";
        String clean = SaragramStrings.toAsciiDigits(cardDigits).replaceAll("\\D", "");
        if (clean.length() >= 8 && IRAN_BANKS.containsKey(clean.substring(0, 8))) {
            return IRAN_BANKS.get(clean.substring(0, 8));
        }
        if (clean.length() >= 6 && IRAN_BANKS.containsKey(clean.substring(0, 6))) {
            return IRAN_BANKS.get(clean.substring(0, 6));
        }
        return "";
    }

    public static void showPersianFinancialHelperDialog(Activity activity, BaseFragment fragment, String text) {
        if (!SaragramUi.isActivityUsable(activity) || TextUtils.isEmpty(text)) return;
        String ascii = SaragramStrings.toAsciiDigits(text);
        StringBuilder out = new StringBuilder();
        Matcher cardM = Pattern.compile("(?:\\d[ -]?){16}").matcher(ascii);
        while (cardM.find()) {
            String digits = cardM.group().replaceAll("\\D", "");
            if (digits.length() == 16) {
                String bank = detectIranianBank(digits);
                out.append("کارت: ").append(digits);
                if (!TextUtils.isEmpty(bank)) out.append(" — ").append(bank);
                out.append("\n");
            }
        }
        Matcher numM = Pattern.compile("\\b(\\d{4,15})\\b").matcher(ascii.replace(",", "").replace("،", ""));
        int shown = 0;
        while (numM.find() && shown < 5) {
            String raw = numM.group(1);
            if (raw.length() == 16) continue;
            try {
                long val = Long.parseLong(raw);
                if (val > 0 && val <= 999_999_999_999_999L) {
                    out.append(SaragramStrings.toPersianDigits(String.format(Locale.US, "%,d", val)))
                            .append(" = ").append(numberToPersianWords(val)).append(" تومان\n");
                    shown++;
                }
            } catch (Throwable ignore) {
            }
        }
        if (out.length() == 0) {
            SaragramUi.showErrorBulletinSafe(fragment, "شماره کارت یا مبلغ عددی در این پیام پیدا نشد.");
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle("کمک‌یار مالی و بانکی فارسی");
        b.setMessage(out.toString().trim());
        b.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> {
            AndroidUtilities.addToClipboard(out.toString().trim());
            SaragramUi.showCopyBulletinSafe(fragment, SaragramStrings.get("acc_copied_announcement"));
        });
        b.setNegativeButton(SaragramStrings.get("ok"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    public static String numberToPersianWords(long n) {
        if (n == 0) return "صفر";
        if (n < 0) return "منفی " + numberToPersianWords(-n);
        final String[] units = {"", "هزار", "میلیون", "میلیارد", "تریلیون"};
        List<String> parts = new ArrayList<>();
        int idx = 0;
        while (n > 0 && idx < units.length) {
            int chunk = (int) (n % 1000);
            if (chunk > 0) {
                String w = chunkToPersian(chunk);
                if (!units[idx].isEmpty()) w += " " + units[idx];
                parts.add(0, w);
            }
            n /= 1000;
            idx++;
        }
        return TextUtils.join(" و ", parts);
    }

    private static String chunkToPersian(int n) {
        final String[] h = {"", "صد", "دویست", "سیصد", "چهارصد", "پانصد", "ششصد", "هفتصد", "هشتصد", "نهصد"};
        final String[] t = {"", "", "بیست", "سی", "چهل", "پنجاه", "شصت", "هفتاد", "هشتاد", "نود"};
        final String[] o = {"", "یک", "دو", "سه", "چهار", "پنج", "شش", "هفت", "هشت", "نه",
                "ده", "یازده", "دوازده", "سیزده", "چهارده", "پانزده", "شانزده", "هفده", "هجده", "نوزده"};
        List<String> p = new ArrayList<>();
        if (n >= 100) {
            p.add(h[n / 100]);
            n %= 100;
        }
        if (n >= 20) {
            p.add(t[n / 10]);
            if (n % 10 > 0) p.add(o[n % 10]);
        } else if (n > 0) {
            p.add(o[n]);
        }
        return TextUtils.join(" و ", p);
    }

    // --- Feature #19: Channel Music-Only Playlist Mode ---

    public static void startChannelMusicPlaylist(BaseFragment fragment, ArrayList<MessageObject> messages) {
        if (messages == null || messages.isEmpty()) return;
        ArrayList<MessageObject> musicOnly = new ArrayList<>();
        for (int i = messages.size() - 1; i >= 0; i--) {
            MessageObject m = messages.get(i);
            if (m != null && m.isMusic()) {
                musicOnly.add(m);
            }
        }
        boolean fa = SaragramStrings.isPersian();
        if (musicOnly.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "فایل موزیکی در پیام‌های بارگذاری‌شده یافت نشد." : "No music tracks found in loaded messages.");
            return;
        }
        MediaController.getInstance().setPlaylist(musicOnly, musicOnly.get(0), 0, true, null);
        SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, fa
                ? ("پلی‌لیست موزیک با " + musicOnly.size() + " آهنگ شروع شد.")
                : ("Music playlist started (" + musicOnly.size() + " tracks)."));
    }
}
