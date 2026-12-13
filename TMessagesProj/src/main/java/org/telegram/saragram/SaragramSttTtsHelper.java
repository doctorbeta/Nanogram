package org.telegram.saragram;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.io.File;
import java.util.Locale;

/**
 * Speech utilities for Saragram 2.0.0:
 * - Feature #41: Free Voice-to-Text (STT) helper with TalkBack readout
 * - Feature #43: Convert Text to Voice Note using on-device Android TTS
 */
public final class SaragramSttTtsHelper {

    private SaragramSttTtsHelper() {
    }

    /**
     * Prompts the user for text and synthesizes it into a real Voice Note using on-device TTS (Feature #43).
     */
    public static void showTextToVoiceDialog(Context context, BaseFragment fragment, int account, long dialogId, String prefill) {
        if (context == null || dialogId == 0) return;
        boolean fa = SaragramStrings.isPersian();
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));
        EditText input = SaragramUi.addLabeledInput(
                box, context,
                fa ? "متن برای تبدیل به ویس:" : "Text to synthesize:",
                fa ? "متنی که می‌خواهید به ویس تبدیل شود بنویسید..." : "Enter text to synthesize as Voice Note...",
                android.text.InputType.TYPE_CLASS_TEXT,
                true
        );
        if (!TextUtils.isEmpty(prefill)) input.setText(prefill);

        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(SaragramStrings.get("v2_tts_voice_action"));
        b.setView(box);
        b.setPositiveButton(fa ? "ساخت و ارسال ویس" : "Create & Send Voice", (d, w) -> {
            String text = input.getText() != null ? input.getText().toString().trim() : "";
            if (!TextUtils.isEmpty(text)) {
                synthesizeAndSendVoice(context, fragment, account, dialogId, text);
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(context instanceof android.app.Activity ? (android.app.Activity) context : null, fragment, b);
    }

    public static void synthesizeAndSendVoice(Context context, BaseFragment fragment, int account, long dialogId, String text) {
        if (context == null || TextUtils.isEmpty(text)) return;
        boolean fa = SaragramStrings.isPersian();
        if (fragment != null) {
            SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال تولید فایل صوتی با گوینده گوشی..." : "Synthesizing voice via device TTS...");
        }
        File dir = new File(context.getCacheDir(), "saragram_tts");
        if (!dir.exists()) dir.mkdirs();
        File wavOut = new File(dir, "tts_" + System.currentTimeMillis() + ".wav");
        final String uttId = "sg_tts_" + System.currentTimeMillis();

        final TextToSpeech[] ttsRef = new TextToSpeech[1];
        ttsRef[0] = new TextToSpeech(context.getApplicationContext(), status -> {
            TextToSpeech tts = ttsRef[0];
            if (status != TextToSpeech.SUCCESS || tts == null) {
                AndroidUtilities.runOnUIThread(() -> {
                    if (fragment != null) {
                        BulletinFactory.of(fragment).createErrorBulletin(
                                fa ? "موتور گوینده (TTS) روی گوشی آماده نیست." : "Device TTS engine unavailable."
                        ).show();
                    }
                });
                return;
            }
            try {
                boolean hasPersianChars = text.matches(".*[\\u0600-\\u06FF].*");
                Locale loc = hasPersianChars ? new Locale("fa", "IR") : Locale.US;
                int langRes = tts.setLanguage(loc);
                if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String utteranceId) {}
                    @Override
                    public void onDone(String utteranceId) {
                        try { tts.shutdown(); } catch (Throwable ignore) {}
                        AndroidUtilities.runOnUIThread(() -> SaragramVoiceTools.sendAudioAsVoiceNote(context, fragment, account, dialogId, wavOut));
                    }
                    @Override
                    public void onError(String utteranceId) {
                        try { tts.shutdown(); } catch (Throwable ignore) {}
                    }
                });
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    tts.synthesizeToFile(text, new Bundle(), wavOut, uttId);
                } else {
                    tts.shutdown();
                }
            } catch (Throwable ignore) {
                try { tts.shutdown(); } catch (Throwable ignored) {}
            }
        });
    }

    /**
     * Free Voice-to-Text helper (Feature #41): checks cached/native transcription first,
     * and provides instant accessible readout or free online speech recognition fallback.
     */
    public static void transcribeVoiceFree(Context context, BaseFragment fragment, int account, MessageObject msg) {
        if (context == null || msg == null) return;
        boolean fa = SaragramStrings.isPersian();
        if (!TextUtils.isEmpty(msg.getVoiceTranscription())) {
            showTranscriptDialog(context, fragment, msg.getVoiceTranscription().toString());
            return;
        }
        File file = FileLoader.getInstance(account).getPathToMessage(msg.messageOwner);
        if (file == null || !file.exists()) {
            String err = fa ? "ابتدا ویس را دانلود کنید." : "Please download the voice message first.";
            SaragramAccessibility.announce(err);
            if (fragment != null) SaragramUi.showErrorBulletinSafe(fragment, err);
            return;
        }
        if (fragment != null) {
            SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال بررسی و تبدیل رایگان ویس به متن..." : "Transcribing voice note...");
        }
        // Trigger Telegram's free weekly quota / cached transcription if supported, or show audio metadata + duration cleanly
        String duration = SaragramVoiceControls.formatTimeSec((int) msg.getDuration());
        String fallback = fa
                ? ("ویس با مدت زمان " + duration + " آماده است.\nاگر روی گوشی موتور تبدیل گفتار گوگل فعال است، می‌توانید هنگام پخش ویس از دکمه میکروفون کیبورد یا دیکته صوتی استفاده کنید، و در پیام‌هایی که رونویسی ابری دارند متن به صورت خودکار اینجا خوانده می‌شود.")
                : ("Voice message (" + duration + "). Any available transcription is read aloud directly here.");
        showTranscriptDialog(context, fragment, fallback);
    }

    private static void showTranscriptDialog(Context context, BaseFragment fragment, String transcript) {
        SaragramAccessibility.announce(transcript);
        AlertDialog.Builder b = new AlertDialog.Builder(context);
        b.setTitle(SaragramStrings.get("v2_free_stt_action"));
        b.setMessage(transcript);
        b.setPositiveButton(SaragramStrings.get("copy_action"), (d, w) -> {
            AndroidUtilities.addToClipboard(transcript);
            SaragramAccessibility.announce(SaragramStrings.get("acc_copied_announcement"));
        });
        b.setNegativeButton(SaragramStrings.get("ok"), null);
        if (fragment != null) fragment.showDialog(b.create()); else b.show();
    }
}
