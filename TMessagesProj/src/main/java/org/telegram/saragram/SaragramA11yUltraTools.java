package org.telegram.saragram;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.RecognizerIntent;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.TranscribeButton;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Saragram v2.1.1 TalkBack & Accessibility Ultra Tools:
 * - Download completion chime + stepped 220-1760Hz progress pitch beep (#12)
 * - Voice transcription live TalkBack announcements & quick copy
 * - Connection/proxy state speech announcements (#11)
 * - Non-interrupting incoming chat message read queue (#13)
 * - 6-way customizable TalkBack message reading order (#14)
 * - In-chat voice search launcher (#15)
 * - Open-chat peer live status announcements (#16)
 * - Persian itemized reaction readout (#17)
 * - Distinct navigation & edge haptics (#18)
 * - Quick jump to first unread / next pinned message (#19)
 * - Sticker & GIF emoji + pack name auto-describer (#20)
 */
public final class SaragramA11yUltraTools {

    public static final int REQ_IN_CHAT_VOICE_SEARCH = 21115;

    private static final ConcurrentHashMap<String, Integer> lastBeepBucket = new ConcurrentHashMap<>();
    private static final AtomicLong lastToneAtMs = new AtomicLong(0L);
    private static final AtomicLong lastPeerAnnounceMs = new AtomicLong(0L);
    private static final AtomicLong lastConnAnnounceMs = new AtomicLong(0L);
    private static volatile int lastAnnouncedConnState = -999;

    // #13 Incoming message non-interrupting speech queue
    private static final ArrayDeque<String> incomingReadQueue = new ArrayDeque<>();
    private static boolean queueDraining = false;
    private static volatile long activeOpenDialogId = 0L;
    private static final Runnable drainQueueRunnable = SaragramA11yUltraTools::drainNextQueuedAnnouncement;

    private static final Map<String, String> PERSIAN_REACTION_NAMES = new HashMap<>();

    static {
        PERSIAN_REACTION_NAMES.put("\u2764", "قلب");
        PERSIAN_REACTION_NAMES.put("\u2764\ufe0f", "قلب");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc4d", "لایک");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc4e", "دیسلایک");
        PERSIAN_REACTION_NAMES.put("\ud83d\udd25", "آتش");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd70", "عشق");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc4f", "تشویق");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude01", "خنده");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude02", "خنده شدید");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd23", "غش از خنده");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd14", "فکر");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd2f", "شوکه");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude31", "وحشت");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd2c", "عصبانی");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude22", "گریه");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude2d", "گریه شدید");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf89", "جشن");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd29", "چشم ستاره‌ای");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd2e", "حالت تهوع");
        PERSIAN_REACTION_NAMES.put("\ud83d\udca9", "خرابکاری");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude4f", "ممنون و دعا");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc4c", "عالی");
        PERSIAN_REACTION_NAMES.put("\ud83d\udd4a", "کبوتر صلح");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd21", "دلقک");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd71", "خمیازه");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd74", "گیج");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude0d", "چشم قلبی");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc33", "نهنگ");
        PERSIAN_REACTION_NAMES.put("\u2764\u200d\ud83d\udd25", "قلب آتشین");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf1a", "ماه");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf2d", "هات‌داگ");
        PERSIAN_REACTION_NAMES.put("\ud83d\udcaf", "صد در صد");
        PERSIAN_REACTION_NAMES.put("\u26a1", "رعد و برق");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf4c", "موز");
        PERSIAN_REACTION_NAMES.put("\ud83c\udfc6", "جام قهرمانی");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc94", "قلب شکسته");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd28", "شکاک");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude10", "بی‌تفاوت");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf53", "توت‌فرنگی");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf7e", "شادی");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc8b", "بوسه");
        PERSIAN_REACTION_NAMES.put("\ud83d\udd95", "بی‌ادبی");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude08", "شیطنت");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude34", "خواب");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd13", "باهوش");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc7b", "روح");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc68\u200d\ud83d\udcbb", "برنامه‌نویس");
        PERSIAN_REACTION_NAMES.put("\ud83d\udc40", "نگاه کنجکاو");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf83", "کدو");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude48", "خجالت");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude07", "فرشته");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude28", "ترس");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd1d", "توافق");
        PERSIAN_REACTION_NAMES.put("\u270d", "یادداشت");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd17", "آغوش");
        PERSIAN_REACTION_NAMES.put("\ud83e\udee1", "احترام");
        PERSIAN_REACTION_NAMES.put("\ud83e\udd37", "نمی‌دانم");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude21", "خشم");
        PERSIAN_REACTION_NAMES.put("\ud83d\ude0e", "خفن");
        PERSIAN_REACTION_NAMES.put("\ud83c\udf39", "گل رز");
        PERSIAN_REACTION_NAMES.put("\u2b50", "ستاره");
    }

    private SaragramA11yUltraTools() {
    }

    // -------------------------------------------------------------------------
    // Download complete beep + #12 Stepped Progress Pitch Beep (220Hz -> 1760Hz)
    // -------------------------------------------------------------------------

    public static void onFileDownloadProgress(String fileName, long loadedSize, long totalSize) {
        if (!SaragramConfig.isProgressPitchBeepEnabled()) {
            return;
        }
        if (TextUtils.isEmpty(fileName) || totalSize <= 0 || loadedSize <= 0) {
            return;
        }
        // Ignore tiny thumbnails / avatars under 96 KB so normal scrolling stays quiet
        if (totalSize < 96 * 1024L) {
            return;
        }
        int pct = (int) Math.max(0L, Math.min(99L, (loadedSize * 100L) / totalSize));
        int bucket = pct / 5; // 20 clean steps (5%, 10%, ..., 95%)
        Integer prev = lastBeepBucket.get(fileName);
        if (prev != null && bucket <= prev) {
            return;
        }
        lastBeepBucket.put(fileName, bucket);
        if (lastBeepBucket.size() > 64) {
            lastBeepBucket.clear();
        }
        // Logarithmic pitch curve from 220Hz (0%) to 1760Hz (100%), just like NVDA / UnigramUltra
        double freq = 220.0 * Math.pow(2.0, 3.0 * (pct / 100.0));
        playSineToneAsync(freq, 32, 0.22f, 180L);
    }

    public static void onFileDownloadCompleted(String fileName, long fileSizeBytes) {
        if (!TextUtils.isEmpty(fileName)) {
            lastBeepBucket.remove(fileName);
        }
        if (!SaragramConfig.isDownloadCompleteBeepEnabled()) {
            return;
        }
        // Ignore small cached thumbnails / profile avatars (< 64 KB)
        if (fileSizeBytes > 0 && fileSizeBytes < 64 * 1024L) {
            return;
        }
        playCompletionChimeAsync();
    }

    public static void playSineToneAsync(double freqHz, int durationMs, float gain, long minIntervalMs) {
        long now = System.currentTimeMillis();
        long prev = lastToneAtMs.get();
        if (now - prev < minIntervalMs) {
            return;
        }
        if (!lastToneAtMs.compareAndSet(prev, now)) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> playSineToneBlocking(freqHz, durationMs, gain));
    }

    private static void playCompletionChimeAsync() {
        long now = System.currentTimeMillis();
        long prev = lastToneAtMs.get();
        if (now - prev < 500L) {
            return;
        }
        if (!lastToneAtMs.compareAndSet(prev, now)) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            playSineToneBlocking(880.0, 55, 0.28f);
            try {
                Thread.sleep(25L);
            } catch (InterruptedException ignore) {
            }
            playSineToneBlocking(1318.5, 85, 0.28f);
        });
    }

    private static void playSineToneBlocking(double freqHz, int durationMs, float gain) {
        AudioTrack track = null;
        try {
            int sampleRate = 22050;
            int numSamples = Math.max(64, (sampleRate * durationMs) / 1000);
            short[] pcm = new short[numSamples];
            int fadeSamples = Math.min(numSamples / 5, 120);
            double twoPiF = 2.0 * Math.PI * freqHz / sampleRate;
            for (int i = 0; i < numSamples; i++) {
                double env = 1.0;
                if (i < fadeSamples) {
                    env = (double) i / fadeSamples;
                } else if (i > numSamples - fadeSamples) {
                    env = (double) (numSamples - i) / fadeSamples;
                }
                double s = Math.sin(twoPiF * i) * env * gain;
                pcm[i] = (short) (s * Short.MAX_VALUE);
            }
            int byteLen = numSamples * 2;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                AudioFormat fmt = new AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build();
                track = new AudioTrack(attrs, fmt, byteLen, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE);
            } else {
                track = new AudioTrack(AudioManager.STREAM_NOTIFICATION, sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, byteLen, AudioTrack.MODE_STATIC);
            }
            if (track.getState() == AudioTrack.STATE_INITIALIZED) {
                track.write(pcm, 0, numSamples);
                track.play();
                Thread.sleep(durationMs + 20L);
            }
        } catch (Throwable ignore) {
        } finally {
            if (track != null) {
                try {
                    track.stop();
                } catch (Throwable ignore) {
                }
                try {
                    track.release();
                } catch (Throwable ignore) {
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Voice Transcription Full TalkBack Accessibility
    // -------------------------------------------------------------------------

    public static String getTranscribeNodeLabel(MessageObject msg) {
        boolean fa = SaragramStrings.isPersian();
        if (msg == null) {
            return fa ? "تبدیل ویس به متن" : "Transcribe voice to text";
        }
        if (TranscribeButton.isTranscribing(msg)) {
            return fa ? "در حال تبدیل ویس به متن..." : "Transcribing voice...";
        }
        if (msg.isVoiceTranscriptionOpen()) {
            return fa ? "بستن متن تبدیل‌شده ویس" : "Hide voice transcript";
        }
        return fa ? "تبدیل ویس به متن" : "Transcribe voice to text";
    }

    public static void announceTranscribeStart(MessageObject msg) {
        if (!AndroidUtilities.isAccessibilityTouchExplorationEnabled()) {
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        if (msg != null && msg.messageOwner != null && !TextUtils.isEmpty(msg.messageOwner.voiceTranscription) && msg.messageOwner.voiceTranscriptionFinal) {
            SaragramAccessibility.announce((fa ? "متن ویس: " : "Voice transcript: ") + msg.messageOwner.voiceTranscription);
            return;
        }
        SaragramAccessibility.announce(fa ? "در حال تبدیل ویس به متن، لطفاً کمی صبر کنید." : "Transcribing voice message, please wait.");
    }

    public static void announceTranscribeComplete(String text) {
        if (!AndroidUtilities.isAccessibilityTouchExplorationEnabled()) {
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        if (TextUtils.isEmpty(text)) {
            SaragramAccessibility.announce(fa ? "کلمه‌ای در این ویس تشخیص داده نشد." : "No words recognized in this voice message.");
        } else {
            SaragramAccessibility.announce((fa ? "متن ویس آماده شد: " : "Transcript ready: ") + text.trim());
        }
    }

    public static void copyVoiceTranscription(MessageObject msg) {
        if (msg == null) return;
        CharSequence text = msg.getVoiceTranscription();
        if (TextUtils.isEmpty(text) && msg.messageOwner != null) {
            text = msg.messageOwner.voiceTranscription;
        }
        if (TextUtils.isEmpty(text)) return;
        AndroidUtilities.addToClipboard(text);
        boolean fa = SaragramStrings.isPersian();
        SaragramAccessibility.announce(fa ? "متن تبدیل‌شده ویس کپی شد." : "Voice transcript copied.");
    }

    // -------------------------------------------------------------------------
    // #11 Announce Network / Proxy Connection State Changes
    // -------------------------------------------------------------------------

    public static void onConnectionStateChanged(int state, int account) {
        if (!SaragramConfig.isAnnounceConnStateEnabled()) {
            return;
        }
        if (state == lastAnnouncedConnState) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastConnAnnounceMs.get() < 2500L && state != ConnectionsManager.ConnectionStateConnected) {
            return;
        }
        lastAnnouncedConnState = state;
        lastConnAnnounceMs.set(now);
        boolean fa = SaragramStrings.isPersian();
        String msg = null;
        if (state == ConnectionsManager.ConnectionStateConnected) {
            msg = fa ? "اتصال ساراگرام برقرار شد." : "Saragram connected.";
        } else if (state == ConnectionsManager.ConnectionStateWaitingForNetwork) {
            msg = fa ? "اتصال اینترنت قطع است. در انتظار شبکه." : "No internet connection. Waiting for network.";
        } else if (state == ConnectionsManager.ConnectionStateConnectingToProxy) {
            msg = fa ? "در حال اتصال به پروکسی..." : "Connecting to proxy...";
        } else if (state == ConnectionsManager.ConnectionStateConnecting) {
            msg = fa ? "در حال برقراری اتصال..." : "Connecting...";
        } else if (state == ConnectionsManager.ConnectionStateUpdating) {
            msg = fa ? "در حال همگام‌سازی پیام‌ها..." : "Updating messages...";
        }
        if (!TextUtils.isEmpty(msg)) {
            SaragramAccessibility.announce(msg);
        }
    }

    // -------------------------------------------------------------------------
    // #13 Non-Interrupting Incoming Chat Message Read Queue
    // -------------------------------------------------------------------------

    public static void setActiveOpenChatDialog(long dialogId) {
        if (activeOpenDialogId != dialogId) {
            activeOpenDialogId = dialogId;
            clearIncomingReadQueue();
        }
    }

    public static void clearIncomingReadQueue() {
        AndroidUtilities.cancelRunOnUIThread(drainQueueRunnable);
        synchronized (incomingReadQueue) {
            incomingReadQueue.clear();
            queueDraining = false;
        }
    }

    public static void onNewIncomingChatMessage(int account, long dialogId, MessageObject msg) {
        if (!SaragramConfig.isAutoReadIncomingQueueEnabled()) {
            return;
        }
        if (msg == null || msg.isOut() || dialogId == 0L || dialogId != activeOpenDialogId) {
            return;
        }
        if (!AndroidUtilities.isAccessibilityTouchExplorationEnabled()) {
            return;
        }
        String sender = "";
        if (msg.messageOwner != null && msg.messageOwner.from_id != null) {
            long fromUid = MessageObject.getFromChatId(msg.messageOwner);
            if (fromUid > 0) {
                TLRPC.User u = MessagesController.getInstance(account).getUser(fromUid);
                if (u != null) {
                    sender = UserObject.getFirstName(u);
                }
            }
        }
        CharSequence body = SaragramAccessibility.extractCopyableText(msg);
        boolean fa = SaragramStrings.isPersian();
        String spoken;
        if (!TextUtils.isEmpty(body)) {
            String clean = SaragramTalkBackCleaner.cleanForSpeech(body).toString().trim();
            if (clean.length() > 260) {
                clean = clean.substring(0, 260) + "…";
            }
            spoken = TextUtils.isEmpty(sender) ? clean : (sender + ": " + clean);
        } else if (msg.isVoice()) {
            spoken = (TextUtils.isEmpty(sender) ? "" : sender + " ") + (fa ? "پیام صوتی فرستاد" : "sent a voice message");
        } else if (msg.isPhoto()) {
            spoken = (TextUtils.isEmpty(sender) ? "" : sender + " ") + (fa ? "عکس فرستاد" : "sent a photo");
        } else if (msg.isVideo()) {
            spoken = (TextUtils.isEmpty(sender) ? "" : sender + " ") + (fa ? "ویدیو فرستاد" : "sent a video");
        } else if (msg.isSticker()) {
            spoken = (TextUtils.isEmpty(sender) ? "" : sender + " ") + (fa ? "استیکر فرستاد" : "sent a sticker");
        } else {
            spoken = (TextUtils.isEmpty(sender) ? "" : sender + " ") + (fa ? "پیام جدید فرستاد" : "sent a new message");
        }
        synchronized (incomingReadQueue) {
            if (incomingReadQueue.size() >= 12) {
                incomingReadQueue.pollFirst();
            }
            incomingReadQueue.offerLast(spoken);
            if (!queueDraining) {
                queueDraining = true;
                AndroidUtilities.runOnUIThread(drainQueueRunnable, 200L);
            }
        }
    }

    private static void drainNextQueuedAnnouncement() {
        String next;
        synchronized (incomingReadQueue) {
            next = incomingReadQueue.pollFirst();
            if (next == null) {
                queueDraining = false;
                return;
            }
        }
        SaragramAccessibility.announce(next);
        // Estimate reading duration (~65ms/char clamped between 1.6s and 7.5s) so TalkBack finishes before next item
        long delayMs = Math.max(1600L, Math.min(7500L, 1100L + next.length() * 60L));
        AndroidUtilities.runOnUIThread(drainQueueRunnable, delayMs);
    }

    // -------------------------------------------------------------------------
    // #14 6-Way Customizable TalkBack Message Reading Order
    // -------------------------------------------------------------------------

    public static SpannableStringBuilder orderMessageParts(SpannableStringBuilder senderSb,
                                                           SpannableStringBuilder bodySb,
                                                           SpannableStringBuilder timeMetaSb,
                                                           int readOrder) {
        SpannableStringBuilder ordered = new SpannableStringBuilder();
        switch (readOrder) {
            case 1: // Text -> Sender -> Time
                appendPart(ordered, bodySb);
                appendPart(ordered, senderSb);
                appendPart(ordered, timeMetaSb);
                break;
            case 2: // Time -> Sender -> Text
                appendPart(ordered, timeMetaSb);
                appendPart(ordered, senderSb);
                appendPart(ordered, bodySb);
                break;
            case 3: // Text -> Time -> Sender
                appendPart(ordered, bodySb);
                appendPart(ordered, timeMetaSb);
                appendPart(ordered, senderSb);
                break;
            case 4: // Sender -> Time -> Text
                appendPart(ordered, senderSb);
                appendPart(ordered, timeMetaSb);
                appendPart(ordered, bodySb);
                break;
            case 5: // Time -> Text -> Sender
                appendPart(ordered, timeMetaSb);
                appendPart(ordered, bodySb);
                appendPart(ordered, senderSb);
                break;
            case 0:
            default: // Sender -> Text -> Time
                appendPart(ordered, senderSb);
                appendPart(ordered, bodySb);
                appendPart(ordered, timeMetaSb);
                break;
        }
        return ordered;
    }

    private static void appendPart(SpannableStringBuilder dst, SpannableStringBuilder part) {
        if (part == null || part.length() == 0) return;
        if (dst.length() > 0 && dst.charAt(dst.length() - 1) != '\n' && part.charAt(0) != '\n') {
            dst.append("\n");
        }
        dst.append(part);
    }

    public static String getReadOrderLabel(int mode) {
        boolean fa = SaragramStrings.isPersian();
        switch (mode) {
            case 1: return fa ? "متن ← فرستنده ← ساعت" : "Text -> Sender -> Time";
            case 2: return fa ? "ساعت ← فرستنده ← متن" : "Time -> Sender -> Text";
            case 3: return fa ? "متن ← ساعت ← فرستنده" : "Text -> Time -> Sender";
            case 4: return fa ? "فرستنده ← ساعت ← متن" : "Sender -> Time -> Text";
            case 5: return fa ? "ساعت ← متن ← فرستنده" : "Time -> Text -> Sender";
            default: return fa ? "پیش‌فرض (فرستنده ← متن ← ساعت)" : "Default (Sender -> Text -> Time)";
        }
    }

    // -------------------------------------------------------------------------
    // #15 In-Chat Voice Search Launcher
    // -------------------------------------------------------------------------

    public static boolean startInChatVoiceSearch(BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) return false;
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, SaragramStrings.isPersian() ? "fa-IR" : Locale.getDefault().toLanguageTag());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, SaragramStrings.isPersian()
                    ? "عبارت جست‌وجو داخل چت را بگویید..."
                    : "Speak what to search in this chat...");
            fragment.startActivityForResult(intent, REQ_IN_CHAT_VOICE_SEARCH);
            return true;
        } catch (Throwable ignore) {
            SaragramAccessibility.announce(SaragramStrings.isPersian()
                    ? "جست‌وجوی صوتی روی این گوشی نصب نیست."
                    : "Voice recognition is not installed on this device.");
            return false;
        }
    }

    public static String extractVoiceSearchQuery(Intent data) {
        if (data == null) return null;
        ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (results == null || results.isEmpty()) return null;
        String q = results.get(0);
        return TextUtils.isEmpty(q) ? null : q.trim();
    }

    // -------------------------------------------------------------------------
    // #16 Announce Peer Live Status (Typing / Recording / Online) in Open Chat
    // -------------------------------------------------------------------------

    public static void announcePeerLiveStatus(CharSequence statusText) {
        if (!SaragramConfig.isAnnouncePeerLiveStatusEnabled()) {
            return;
        }
        if (TextUtils.isEmpty(statusText) || !AndroidUtilities.isAccessibilityTouchExplorationEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastPeerAnnounceMs.get() < 4500L) {
            return;
        }
        lastPeerAnnounceMs.set(now);
        SaragramAccessibility.announce(statusText);
    }

    // -------------------------------------------------------------------------
    // #17 Persian Itemized Reaction Readout
    // -------------------------------------------------------------------------

    public static boolean appendPersianReactions(SpannableStringBuilder sb, MessageObject msg) {
        if (sb == null || msg == null || msg.messageOwner == null
                || msg.messageOwner.reactions == null || msg.messageOwner.reactions.results == null
                || msg.messageOwner.reactions.results.isEmpty()) {
            return false;
        }
        boolean fa = SaragramStrings.isPersian();
        sb.append("\n");
        sb.append(fa ? "واکنش‌ها: " : "Reactions: ");
        int count = msg.messageOwner.reactions.results.size();
        for (int i = 0; i < count; i++) {
            TLRPC.ReactionCount rc = msg.messageOwner.reactions.results.get(i);
            if (rc == null) continue;
            String label;
            if (rc.reaction instanceof TLRPC.TL_reactionEmoji) {
                String emo = ((TLRPC.TL_reactionEmoji) rc.reaction).emoticon;
                String mapped = fa ? PERSIAN_REACTION_NAMES.get(emo) : null;
                label = !TextUtils.isEmpty(mapped) ? mapped : (emo != null ? emo : "");
            } else if (rc.reaction instanceof TLRPC.TL_reactionPaid) {
                label = fa ? "ستاره" : "Star";
            } else {
                label = fa ? "ایموجی سفارشی" : "custom emoji";
            }
            sb.append(String.valueOf(rc.count)).append(" ").append(label);
            if (i + 1 < count) {
                sb.append(fa ? "، " : ", ");
            }
        }
        sb.append("\n");
        return true;
    }

    // -------------------------------------------------------------------------
    // #18 Smart Distinct Navigation & Edge Haptics
    // -------------------------------------------------------------------------

    public static final int HAPTIC_INCOMING = 0;
    public static final int HAPTIC_OUTGOING = 1;
    public static final int HAPTIC_EDGE = 2;

    public static void performNavHaptic(View view, int kind) {
        if (!SaragramConfig.isSmartNavHapticsEnabled()) {
            return;
        }
        try {
            Context ctx = view != null ? view.getContext() : ApplicationLoader.applicationContext;
            if (ctx != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Vibrator v = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
                if (v != null && v.hasVibrator()) {
                    if (kind == HAPTIC_OUTGOING) {
                        v.vibrate(VibrationEffect.createOneShot(18, 95));
                        return;
                    } else if (kind == HAPTIC_INCOMING) {
                        v.vibrate(VibrationEffect.createOneShot(12, 165));
                        return;
                    } else if (kind == HAPTIC_EDGE) {
                        v.vibrate(VibrationEffect.createWaveform(new long[]{0, 22, 35, 22}, new int[]{0, 190, 0, 190}, -1));
                        return;
                    }
                }
            }
            if (view != null) {
                view.performHapticFeedback(
                        kind == HAPTIC_EDGE ? HapticFeedbackConstants.LONG_PRESS : HapticFeedbackConstants.KEYBOARD_TAP,
                        HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                );
            }
        } catch (Throwable ignore) {
        }
    }

    // -------------------------------------------------------------------------
    // #19 TalkBack Quick Jump to First Unread / Next Pinned Message
    // -------------------------------------------------------------------------

    public interface JumpCallback {
        void onJumpToMessageId(int messageId);
    }

    public static void showQuickJumpUnreadOrPinDialog(Activity activity,
                                                      int unreadMsgId,
                                                      ArrayList<MessageObject> pinnedMessages,
                                                      JumpCallback callback) {
        if (activity == null || callback == null) return;
        boolean fa = SaragramStrings.isPersian();
        ArrayList<String> labels = new ArrayList<>();
        ArrayList<Integer> ids = new ArrayList<>();

        if (unreadMsgId > 0) {
            labels.add(fa ? "پرش به اولین پیام خوانده‌نشده" : "Jump to first unread message");
            ids.add(unreadMsgId);
        }
        if (pinnedMessages != null) {
            int max = Math.min(pinnedMessages.size(), 12);
            for (int i = 0; i < max; i++) {
                MessageObject pm = pinnedMessages.get(i);
                if (pm == null || pm.getId() <= 0) continue;
                CharSequence txt = SaragramAccessibility.extractCopyableText(pm);
                String preview = TextUtils.isEmpty(txt)
                        ? (fa ? "پیام سنجاق‌شده" : "Pinned message")
                        : txt.toString().replace('\n', ' ').trim();
                if (preview.length() > 48) preview = preview.substring(0, 48) + "…";
                labels.add((fa ? "سنجاق #" : "Pin #") + (i + 1) + ": " + preview);
                ids.add(pm.getId());
            }
        }
        if (labels.isEmpty()) {
            SaragramAccessibility.announce(fa ? "پیام خوانده‌نشده یا سنجاق‌شده‌ای در این چت وجود ندارد." : "No unread or pinned messages in this chat.");
            return;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(activity);
        b.setTitle(fa ? "پرش سریع خوانده‌نشده و سنجاق‌ها" : "Quick Jump: Unread & Pinned");
        b.setItems(labels.toArray(new CharSequence[0]), (d, which) -> {
            if (which >= 0 && which < ids.size()) {
                callback.onJumpToMessageId(ids.get(which));
            }
        });
        b.setNegativeButton(SaragramStrings.get("cancel"), null);
        b.show();
    }

    // -------------------------------------------------------------------------
    // #20 Auto Describe Sticker & GIF with Emoji & Pack Name
    // -------------------------------------------------------------------------

    public static String describeStickerOrGif(MessageObject msg) {
        if (!SaragramConfig.isStickerPackDescribeEnabled() || msg == null) {
            return null;
        }
        TLRPC.Document doc = msg.getDocument();
        if (doc == null) {
            return null;
        }
        boolean fa = SaragramStrings.isPersian();
        if (msg.isSticker() || msg.isAnimatedSticker()) {
            String altEmoji = null;
            TLRPC.InputStickerSet inputSet = null;
            if (doc.attributes != null) {
                for (TLRPC.DocumentAttribute attr : doc.attributes) {
                    if (attr instanceof TLRPC.TL_documentAttributeSticker) {
                        altEmoji = attr.alt;
                        inputSet = attr.stickerset;
                        break;
                    }
                }
            }
            String packTitle = null;
            if (inputSet != null && !(inputSet instanceof TLRPC.TL_inputStickerSetEmpty)) {
                try {
                    TLRPC.TL_messages_stickerSet set = MediaDataController.getInstance(msg.currentAccount)
                            .getStickerSet(inputSet, true);
                    if (set != null && set.set != null && !TextUtils.isEmpty(set.set.title)) {
                        packTitle = set.set.title;
                    }
                } catch (Throwable ignore) {
                }
            }
            StringBuilder out = new StringBuilder();
            if (!TextUtils.isEmpty(altEmoji)) {
                String emoName = fa ? PERSIAN_REACTION_NAMES.get(altEmoji) : null;
                out.append(fa ? "ایموجی استیکر: " : "Sticker emoji: ")
                        .append(!TextUtils.isEmpty(emoName) ? (emoName + " " + altEmoji) : altEmoji);
            }
            if (!TextUtils.isEmpty(packTitle)) {
                if (out.length() > 0) out.append(fa ? "، " : ", ");
                out.append(fa ? "بسته: " : "Pack: ").append(packTitle);
            }
            return out.length() > 0 ? out.toString() : null;
        }
        if (msg.isGif()) {
            int dur = (int) Math.round(msg.getDuration());
            StringBuilder out = new StringBuilder();
            out.append(fa ? "انیمیشن گیف" : "GIF animation");
            if (dur > 0) {
                out.append(fa ? "، مدت " : ", duration ").append(LocaleController.formatDuration(dur));
            }
            if (doc.size > 0) {
                out.append(fa ? "، حجم " : ", size ").append(AndroidUtilities.formatFileSize(doc.size));
            }
            return out.toString();
        }
        return null;
    }
}
