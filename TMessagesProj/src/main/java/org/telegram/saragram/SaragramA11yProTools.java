package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityManager;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_keyboard;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Saragram 2.1.0 TalkBack & Blind Accessibility Pro Suite (Features #21-#30, all strictly opt-in / default OFF).
 */
public final class SaragramA11yProTools {

    private static final String PREFS = "saragram_a11y_pro";

    public static final int HAPTIC_RECORD_START = 1;
    public static final int HAPTIC_RECORD_LOCK = 2;
    public static final int HAPTIC_MSG_SENT = 3;
    public static final int HAPTIC_ERROR = 4;
    public static final int HAPTIC_VIP_MSG = 5;

    private static final ConcurrentHashMap<String, Integer> LAST_PROGRESS_STEP = new ConcurrentHashMap<>();

    private SaragramA11yProTools() {
    }

    private static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        return ctx == null ? null : ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // --- Feature #21: Clean-Mic Zero-TalkBack Recording Guard ---

    public static void onBeforeVoiceRecordingStart() {
        if (SaragramConfig.isCleanMicRecordingGuard()) {
            try {
                Context ctx = ApplicationLoader.applicationContext;
                if (ctx != null) {
                    AccessibilityManager am = (AccessibilityManager) ctx.getSystemService(Context.ACCESSIBILITY_SERVICE);
                    if (am != null && am.isEnabled()) {
                        am.interrupt();
                    }
                }
            } catch (Throwable ignore) {
            }
            vibratePattern(HAPTIC_RECORD_START);
        }
    }

    // --- Feature #22: Unread Audio Catch-Up ---

    public static void startUnreadAudioCatchUp(Activity activity, BaseFragment fragment, List<MessageObject> messages, int unreadCount) {
        if (!SaragramUi.isActivityUsable(activity) || messages == null || messages.isEmpty()) return;
        boolean fa = SaragramStrings.isPersian();
        int take = unreadCount > 0 ? Math.min(unreadCount, Math.min(25, messages.size())) : Math.min(10, messages.size());
        StringBuilder sb = new StringBuilder();
        for (int i = take - 1; i >= 0; i--) {
            MessageObject m = messages.get(i);
            if (m == null) continue;
            CharSequence txt = !TextUtils.isEmpty(m.messageText) ? m.messageText : m.caption;
            if (TextUtils.isEmpty(txt)) continue;
            sb.append(txt.toString().trim()).append(".\n");
        }
        if (sb.length() == 0) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "متن خوانده‌نشده‌ای برای خوانش یافت نشد." : "No unread text messages found.");
            return;
        }
        SaragramAccessibility.announce(sb.toString());
        SaragramUi.showBulletinSafe(fragment, R.raw.info, fa
                ? ("خوانش صوتی " + take + " پیام جدید شروع شد.")
                : ("Reading " + take + " unread messages aloud."));
    }

    // --- Feature #23: Concise Smart Media Meta Reader ---

    public static String formatConciseMediaMeta(MessageObject msg) {
        if (msg == null || !SaragramConfig.isConciseMediaMetaEnabled()) return "";
        boolean fa = SaragramStrings.isPersian();
        String kind;
        if (msg.isVoice()) kind = fa ? "ویس" : "Voice";
        else if (msg.isMusic()) kind = fa ? "موزیک" : "Music";
        else if (msg.isRoundVideo()) kind = fa ? "ویدیومسیج" : "Video note";
        else if (msg.isVideo()) kind = fa ? "ویدیو" : "Video";
        else if (msg.isGif()) kind = fa ? "گیف" : "GIF";
        else if (msg.isPhoto()) kind = fa ? "عکس" : "Photo";
        else kind = fa ? "فایل" : "File";

        StringBuilder sb = new StringBuilder(kind);
        double dur = msg.getDuration();
        if (dur > 0) {
            long s = Math.round(dur);
            if (s >= 60) {
                sb.append("، ").append(s / 60).append(fa ? " دقیقه" : "m");
                if (s % 60 > 0) sb.append(" و ").append(s % 60).append(fa ? " ثانیه" : "s");
            } else {
                sb.append("، ").append(s).append(fa ? " ثانیه" : "s");
            }
        }
        if (msg.getSize() > 0) {
            sb.append("، ").append(AndroidUtilities.formatFileSize(msg.getSize()));
        }
        return sb.toString();
    }

    // --- Feature #24: Quick Element Jump Bar for TalkBack ---

    public static void showQuickElementJumpDialog(Activity activity, BaseFragment fragment, List<MessageObject> messages, SaragramChatProTools.JumpCallback onJump) {
        if (!SaragramUi.isActivityUsable(activity) || messages == null || messages.isEmpty()) return;
        boolean fa = SaragramStrings.isPersian();
        int lastVoice = 0, lastLink = 0, lastFile = 0, lastMedia = 0;
        for (MessageObject m : messages) {
            if (m == null) continue;
            if (lastVoice == 0 && (m.isVoice() || m.isMusic())) lastVoice = m.getId();
            if (lastFile == 0 && m.isDocument() && !m.isVoice() && !m.isMusic()) lastFile = m.getId();
            if (lastMedia == 0 && (m.isPhoto() || m.isVideo() || m.isGif())) lastMedia = m.getId();
            if (lastLink == 0 && m.messageText != null) {
                String t = m.messageText.toString();
                if (t.contains("http://") || t.contains("https://") || t.contains("t.me/")) lastLink = m.getId();
            }
        }
        List<CharSequence> labels = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();
        if (lastVoice != 0) { labels.add(fa ? "پرش به آخرین ویس / صوت" : "Jump to last Voice/Audio"); ids.add(lastVoice); }
        if (lastLink != 0) { labels.add(fa ? "پرش به آخرین لینک" : "Jump to last Link"); ids.add(lastLink); }
        if (lastFile != 0) { labels.add(fa ? "پرش به آخرین فایل / سند" : "Jump to last File"); ids.add(lastFile); }
        if (lastMedia != 0) { labels.add(fa ? "پرش به آخرین عکس / ویدیو" : "Jump to last Photo/Video"); ids.add(lastMedia); }
        if (ids.isEmpty()) {
            SaragramUi.showErrorBulletinSafe(fragment, fa ? "عنصری برای پرش سریع در پیام‌های فعلی یافت نشد." : "No jump targets in loaded messages.");
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "پرش سریع عناصر چت" : "Quick Element Jump");
        b.setItems(labels.toArray(new CharSequence[0]), (d, which) -> {
            if (onJump != null && which >= 0 && which < ids.size()) onJump.onJump(ids.get(which));
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        SaragramUi.showDialogSafe(activity, fragment, b);
    }

    // --- Feature #25: Persian Dictation Editing Commands ---

    public static String applyPersianDictationCommands(String text) {
        if (TextUtils.isEmpty(text) || !SaragramConfig.isPersianDictationCommandsEnabled()) {
            return text;
        }
        String out = text;
        out = out.replace(" خط بعدی ", "\n").replace("خط بعدی", "\n");
        out = out.replace(" سر خط ", "\n").replace("سر خط", "\n");
        out = out.replace(" ویرگول ", "، ").replace("ویرگول", "،");
        out = out.replace(" علامت سوال", "؟").replace("علامت سوال", "؟");
        out = out.replace(" علامت تعجب", "!").replace("علامت تعجب", "!");
        out = out.replace(" نقطه پایان", ".").replace(" نقطه سر خط", ".\n");
        if (out.endsWith("پاک کن کلمه آخر")) {
            out = out.substring(0, out.length() - "پاک کن کلمه آخر".length()).trim();
            int sp = out.lastIndexOf(' ');
            out = sp > 0 ? out.substring(0, sp) : "";
        }
        return out.trim();
    }

    // --- Feature #26: Accessible Numbered Bot Inline Keyboard Summary ---

    public static String describeNumberedInlineButtons(MessageObject msg) {
        if (msg == null || msg.messageOwner == null || !SaragramConfig.isBotKeyboardA11yEnabled()) return "";
        if (!(msg.messageOwner.reply_markup instanceof TLRPC.TL_replyInlineMarkup)) return "";
        TLRPC.TL_replyInlineMarkup markup = (TLRPC.TL_replyInlineMarkup) msg.messageOwner.reply_markup;
        if (markup.rows == null || markup.rows.isEmpty()) return "";
        boolean fa = SaragramStrings.isPersian();
        StringBuilder sb = new StringBuilder();
        int idx = 1;
        for (TL_keyboard.KeyboardInlineButtonRow row : markup.rows) {
            if (row == null || row.buttons == null) continue;
            for (TL_keyboard.KeyboardInlineButton btn : row.buttons) {
                if (btn == null || TextUtils.isEmpty(btn.text)) continue;
                if (sb.length() > 0) sb.append("، ");
                sb.append(idx).append(". ").append(btn.text);
                idx++;
            }
        }
        if (sb.length() == 0) return "";
        return (fa ? "دکمه‌ها: " : "Buttons: ") + sb;
    }

    // --- Feature #27: Per-Chat TTS Speed & Pitch ---

    public static void setChatTtsProfile(long dialogId, float speed, float pitch) {
        SharedPreferences p = getPrefs();
        if (p == null || dialogId == 0) return;
        p.edit()
                .putFloat("tts_spd_" + dialogId, Math.max(0.5f, Math.min(2.5f, speed)))
                .putFloat("tts_pit_" + dialogId, Math.max(0.5f, Math.min(2.0f, pitch)))
                .apply();
    }

    public static float getChatTtsSpeed(long dialogId) {
        SharedPreferences p = getPrefs();
        return (p == null || !SaragramConfig.isPerChatTtsProfileEnabled()) ? 1.0f : p.getFloat("tts_spd_" + dialogId, 1.0f);
    }

    public static float getChatTtsPitch(long dialogId) {
        SharedPreferences p = getPrefs();
        return (p == null || !SaragramConfig.isPerChatTtsProfileEnabled()) ? 1.0f : p.getFloat("tts_pit_" + dialogId, 1.0f);
    }

    // --- Feature #28: Accessible Milestone Transfer Progress Announcer (25/50/75/100%) ---

    public static void onTransferProgress(String fileKey, int percent) {
        if (!SaragramConfig.isAccessibleTransferAnnouncerEnabled() || TextUtils.isEmpty(fileKey)) return;
        int bucket = percent >= 100 ? 100 : (percent / 25) * 25;
        if (bucket <= 0) return;
        Integer prev = LAST_PROGRESS_STEP.get(fileKey);
        if (prev != null && prev >= bucket) return;
        LAST_PROGRESS_STEP.put(fileKey, bucket);
        boolean fa = SaragramStrings.isPersian();
        String msg = bucket >= 100
                ? (fa ? "انتقال فایل کامل شد" : "File transfer complete")
                : (fa ? ("انتقال فایل " + bucket + " درصد") : ("Transfer " + bucket + " percent"));
        SaragramAccessibility.announce(msg);
        if (bucket >= 100) LAST_PROGRESS_STEP.remove(fileKey);
    }

    // --- Feature #29: Distinct Haptic Patterns ---

    public static void vibratePattern(int eventType) {
        if (!SaragramConfig.isSmartHapticPatternsEnabled()) return;
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return;
            Vibrator vib = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            if (vib == null || !vib.hasVibrator()) return;
            long[] pattern;
            switch (eventType) {
                case HAPTIC_RECORD_START: pattern = new long[]{0, 22}; break;
                case HAPTIC_RECORD_LOCK: pattern = new long[]{0, 25, 40, 35}; break;
                case HAPTIC_MSG_SENT: pattern = new long[]{0, 15}; break;
                case HAPTIC_ERROR: pattern = new long[]{0, 45, 50, 45, 50, 45}; break;
                case HAPTIC_VIP_MSG: pattern = new long[]{0, 30, 60, 60}; break;
                default: pattern = new long[]{0, 20}; break;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(pattern, -1));
            } else {
                vib.vibrate(pattern, -1);
            }
        } catch (Throwable ignore) {
        }
    }
}
