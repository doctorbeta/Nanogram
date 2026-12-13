package org.telegram.saragram;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.os.Environment;
import android.text.TextUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Voice & Sticker power tools:
 * - Feature #11: Send downloaded audio file as a real Voice Note (with waveform)
 * - Feature #17: Save Sticker as high-resolution transparent PNG
 * - Feature #18: A-B Loop Repeat markers for voice & audio playback
 */
public final class SaragramVoiceTools {

    private static int abLoopMsgId = 0;
    private static long abLoopDialogId = 0;
    private static long abStartMs = -1L;
    private static long abEndMs = -1L;

    private SaragramVoiceTools() {
    }

    /**
     * Converts/wraps a downloaded audio file into a real Telegram Voice Note document and sends it.
     */
    public static void sendAudioAsVoiceNote(Context context, BaseFragment fragment, int account, long dialogId, File sourceFile) {
        if (context == null || dialogId == 0 || sourceFile == null || !sourceFile.exists()) {
            if (fragment != null) {
                BulletinFactory.of(fragment).createErrorBulletin(
                        SaragramStrings.isPersian() ? "ابتدا فایل صوتی را دانلود کنید." : "Please download the audio file first."
                ).show();
            }
            return;
        }
        new Thread(() -> {
            try {
                File dir = new File(context.getCacheDir(), "saragram_voice_send");
                if (!dir.exists()) dir.mkdirs();
                File outFile = new File(dir, "voice_" + System.currentTimeMillis() + ".ogg");
                try (InputStream in = new FileInputStream(sourceFile);
                     OutputStream out = new FileOutputStream(outFile)) {
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                }

                double durationSec = 5.0;
                MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                try {
                    mmr.setDataSource(sourceFile.getAbsolutePath());
                    String durStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    if (!TextUtils.isEmpty(durStr)) {
                        durationSec = Math.max(1.0, Long.parseLong(durStr) / 1000.0);
                    }
                } catch (Throwable ignore) {
                } finally {
                    try { mmr.release(); } catch (Throwable ignore) {}
                }

                TLRPC.TL_document doc = new TLRPC.TL_document();
                doc.id = 0;
                doc.date = (int) (System.currentTimeMillis() / 1000L);
                doc.mime_type = "audio/ogg";
                doc.size = outFile.length();
                TLRPC.TL_documentAttributeAudio attr = new TLRPC.TL_documentAttributeAudio();
                attr.voice = true;
                attr.duration = durationSec;
                try {
                    attr.waveform = MediaController.getWaveform(outFile.getAbsolutePath());
                } catch (Throwable ignore) {
                }
                if (attr.waveform == null || attr.waveform.length == 0) {
                    attr.waveform = new byte[]{12, 34, 68, 92, 54, 77, 45, 88, 60, 32, 48, 70, 40, 20};
                }
                attr.flags |= 4;
                doc.attributes.add(attr);

                AndroidUtilities.runOnUIThread(() -> {
                    SendMessagesHelper.SendMessageParams params = SendMessagesHelper.SendMessageParams.of(
                            doc, null, outFile.getAbsolutePath(), dialogId,
                            null, null, null, null, null, null,
                            !SaragramConfig.isDefaultSilentSendEnabled(), 0, 0, 0, null, null, false
                    );
                    SendMessagesHelper.getInstance(account).sendMessage(params);
                    if (fragment != null) {
                        SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, SaragramStrings.isPersian() ? "فایل صوتی به عنوان ویس ارسال شد." : "Audio sent as Voice Note.");
                    }
                });
            } catch (Throwable e) {
                AndroidUtilities.runOnUIThread(() -> {
                    if (fragment != null) {
                        BulletinFactory.of(fragment).createErrorBulletin(
                                SaragramStrings.isPersian() ? "تبدیل فایل صوتی ناموفق بود." : "Failed to send audio as voice."
                        ).show();
                    }
                });
            }
        }, "SaragramAudioAsVoice").start();
    }

    /**
     * Saves a static/WebP sticker cleanly as a transparent PNG in Downloads/Saragram (Feature #17).
     */
    public static void saveStickerAsPng(Context context, BaseFragment fragment, int account, MessageObject msg) {
        if (context == null || msg == null || msg.messageOwner == null) return;
        boolean fa = SaragramStrings.isPersian();
        File src = FileLoader.getInstance(account).getPathToMessage(msg.messageOwner);
        if (src == null || !src.exists()) {
            if (fragment != null) {
                BulletinFactory.of(fragment).createErrorBulletin(
                        fa ? "ابتدا صبر کنید استیکر بارگذاری شود." : "Wait for the sticker to finish loading."
                ).show();
            }
            return;
        }
        new Thread(() -> {
            try {
                Bitmap bmp = BitmapFactory.decodeFile(src.getAbsolutePath());
                if (bmp == null) {
                    AndroidUtilities.runOnUIThread(() -> {
                        if (fragment != null) {
                            BulletinFactory.of(fragment).createErrorBulletin(
                                    fa ? "این استیکر انیمیشنی است؛ استیکرهای ثابت/WebP به PNG ذخیره می‌شوند." : "Animated sticker cannot be decoded as static PNG."
                            ).show();
                        }
                    });
                    return;
                }
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Saragram");
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, "sticker_" + System.currentTimeMillis() + ".png");
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
                }
                bmp.recycle();
                AndroidUtilities.addMediaToGallery(out.getAbsolutePath());
                AndroidUtilities.runOnUIThread(() -> {
                    String okMsg = fa ? ("استیکر در Downloads/Saragram ذخیره شد.") : ("Saved sticker PNG to Downloads/Saragram.");
                    SaragramAccessibility.announce(okMsg);
                    if (fragment != null) {
                        SaragramUi.showBulletinSafe(fragment, R.raw.contact_check, okMsg);
                    }
                });
            } catch (Throwable ignore) {
            }
        }, "SaragramStickerPng").start();
    }

    /**
     * A-B Loop control dialog for currently playing voice or music (Feature #18).
     */
    public static void showAbLoopDialog(Context context, BaseFragment fragment, MessageObject msg) {
        if (context == null || msg == null) return;
        boolean fa = SaragramStrings.isPersian();
        MediaController mc = MediaController.getInstance();
        long curMs = mc.isPlayingMessage(msg) ? Math.max(0L, mc.getProgressMs(msg)) : 0L;
        CharSequence[] opts = fa ? new CharSequence[]{
                "ثبت نقطه شروع A در زمان فعلی (" + SaragramVoiceControls.formatTimeSec((int) (curMs / 1000L)) + ")",
                "ثبت نقطه پایان B و شروع تکرار (" + SaragramVoiceControls.formatTimeSec((int) (curMs / 1000L)) + ")",
                "لغو تکرار A-B"
        } : new CharSequence[]{
                "Set Point A at " + SaragramVoiceControls.formatTimeSec((int) (curMs / 1000L)),
                "Set Point B & Loop at " + SaragramVoiceControls.formatTimeSec((int) (curMs / 1000L)),
                "Clear A-B Loop"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(SaragramStrings.get("v2_voice_ab_loop"));
        b.setItems(opts, (d, which) -> {
            if (which == 0) {
                abLoopMsgId = msg.getId();
                abLoopDialogId = msg.getDialogId();
                abStartMs = curMs;
                abEndMs = -1L;
                SaragramAccessibility.announce(fa ? "نقطه شروع A ثبت شد" : "Point A set");
            } else if (which == 1) {
                if (abLoopMsgId != msg.getId() || abStartMs < 0) {
                    abStartMs = 0L;
                    abLoopMsgId = msg.getId();
                    abLoopDialogId = msg.getDialogId();
                }
                abEndMs = Math.max(abStartMs + 1000L, curMs);
                SaragramAccessibility.announce(fa ? "تکرار A تا B فعال شد" : "A-B loop active");
                startAbLoopTicker();
            } else {
                clearAbLoop();
                SaragramAccessibility.announce(fa ? "تکرار A-B خاموش شد" : "A-B loop cleared");
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) fragment.showDialog(b.create()); else b.show();
    }

    public static void clearAbLoop() {
        abLoopMsgId = 0;
        abLoopDialogId = 0;
        abStartMs = -1L;
        abEndMs = -1L;
    }

    private static void startAbLoopTicker() {
        AndroidUtilities.runOnUIThread(new Runnable() {
            @Override
            public void run() {
                if (abEndMs <= abStartMs || abLoopMsgId == 0) return;
                MediaController mc = MediaController.getInstance();
                MessageObject playing = mc.getPlayingMessageObject();
                if (playing == null || playing.getId() != abLoopMsgId || playing.getDialogId() != abLoopDialogId) {
                    clearAbLoop();
                    return;
                }
                if (!mc.isMessagePaused()) {
                    long pos = mc.getProgressMs(playing);
                    if (pos >= abEndMs) {
                        mc.seekToProgressMs(playing, abStartMs);
                    }
                }
                AndroidUtilities.runOnUIThread(this, 350);
            }
        }, 350);
    }
}
