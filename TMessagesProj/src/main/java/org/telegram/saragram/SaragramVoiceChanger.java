package org.telegram.saragram;

import android.content.Context;

import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/**
 * Real-time mono 16-bit PCM voice changer hooked into Telegram's voice recording pipeline.
 * Supports both AudioRecorderV2 (48 kHz) and legacy AudioRecord (16/48 kHz) with zero added latency.
 */
public final class SaragramVoiceChanger {

    public static final int MODE_NORMAL = 0;
    public static final int MODE_ROBOT = 1;
    public static final int MODE_DEEP = 2;
    public static final int MODE_HIGH = 3;
    public static final int MODE_ECHO = 4;
    public static final int MODE_RADIO = 5;
    public static final int MODE_STADIUM = 6;
    public static final int MODE_ALIEN = 7;
    public static final int MODE_WHISPER = 8;

    private static final int RING_SIZE = 8192;
    private static final int RING_MASK = RING_SIZE - 1;
    private static final int ECHO_SIZE = 32768;
    private static final int ECHO_MASK = ECHO_SIZE - 1;

    private static final Object LOCK = new Object();

    // Streaming OLA pitch-shifter state
    private static final float[] pitchRing = new float[RING_SIZE];
    private static int pitchWritePos = 0;
    private static float pitchPhase = 0f;

    // Robot ring-modulator & metallic comb state
    private static double robotPhase = 0.0;
    private static final float[] combBuf = new float[1024];
    private static int combPos = 0;

    // Echo delay buffer state
    private static final float[] echoBuf = new float[ECHO_SIZE];
    private static int echoPos = 0;

    // Radio biquad bandpass filter state (Direct Form II Transposed)
    private static float bpX1 = 0f, bpX2 = 0f, bpY1 = 0f, bpY2 = 0f;

    private SaragramVoiceChanger() {
    }

    public static void reset() {
        synchronized (LOCK) {
            Arrays.fill(pitchRing, 0f);
            pitchWritePos = 0;
            pitchPhase = 0f;
            robotPhase = 0.0;
            Arrays.fill(combBuf, 0f);
            combPos = 0;
            Arrays.fill(echoBuf, 0f);
            echoPos = 0;
            bpX1 = bpX2 = bpY1 = bpY2 = 0f;
        }
    }

    public static String getModeLabel(int mode) {
        switch (mode) {
            case MODE_ROBOT:
                return SaragramStrings.get("vc_robot");
            case MODE_DEEP:
                return SaragramStrings.get("vc_deep");
            case MODE_HIGH:
                return SaragramStrings.get("vc_high");
            case MODE_ECHO:
                return SaragramStrings.get("vc_echo");
            case MODE_RADIO:
                return SaragramStrings.get("vc_radio");
            case MODE_STADIUM:
                return SaragramStrings.isPersian() ? "استادیوم / سالن بزرگ" : "Stadium Reverb";
            case MODE_ALIEN:
                return SaragramStrings.isPersian() ? "فضایی (Alien)" : "Alien";
            case MODE_WHISPER:
                return SaragramStrings.isPersian() ? "زمزمه (Whisper)" : "Whisper";
            default:
                return SaragramStrings.get("vc_normal");
        }
    }

    public static String getMenuTitle() {
        int mode = SaragramConfig.getVoiceChangerMode();
        if (mode == MODE_NORMAL) {
            return SaragramStrings.get("voice_changer");
        }
        return SaragramStrings.get("voice_changer") + " (" + getModeLabel(mode) + ")";
    }

    public static void showPickerDialog(Context context, BaseFragment fragment, Runnable onChanged) {
        if (context == null) {
            return;
        }
        int current = SaragramConfig.getVoiceChangerMode();
        CharSequence[] items = new CharSequence[]{
                formatChoice(MODE_NORMAL, current),
                formatChoice(MODE_ROBOT, current),
                formatChoice(MODE_DEEP, current),
                formatChoice(MODE_HIGH, current),
                formatChoice(MODE_ECHO, current),
                formatChoice(MODE_RADIO, current),
                formatChoice(MODE_STADIUM, current),
                formatChoice(MODE_ALIEN, current),
                formatChoice(MODE_WHISPER, current)
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("voice_changer"));
        builder.setItems(items, (dialog, which) -> {
            SaragramConfig.setVoiceChangerMode(which);
            reset();
            String msg = SaragramStrings.format("vc_selected_fmt", getModeLabel(which));
            if (fragment != null) {
                SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, msg);
            }
            SaragramAccessibility.announce(msg);
            if (onChanged != null) {
                onChanged.run();
            }
        });
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static String formatChoice(int mode, int current) {
        String label = getModeLabel(mode);
        return mode == current ? label + " ✓" : label;
    }

    public static void processPcm(ByteBuffer buffer, int byteCount, int sampleRate) {
        processPcm(buffer, byteCount, sampleRate, 1);
    }

    public static void processPcm(ByteBuffer buffer, int byteCount, int sampleRate, int channels) {
        int mode = SaragramConfig.getVoiceChangerMode();
        if (mode == MODE_NORMAL || buffer == null || byteCount < 2) {
            return;
        }
        if (channels == 2 && byteCount >= 4) {
            int frames = byteCount / 4;
            ByteBuffer mono = ByteBuffer.allocate(frames * 2).order(ByteOrder.LITTLE_ENDIAN);
            ByteOrder prev = buffer.order();
            buffer.order(ByteOrder.LITTLE_ENDIAN);
            for (int i = 0; i < frames; i++) {
                int l = buffer.getShort(i * 4);
                int r = buffer.getShort(i * 4 + 2);
                mono.putShort(i * 2, (short) ((l + r) >> 1));
            }
            processPcm(mono, frames * 2, sampleRate, 1);
            for (int i = 0; i < frames; i++) {
                short s = mono.getShort(i * 2);
                buffer.putShort(i * 4, s);
                buffer.putShort(i * 4 + 2, s);
            }
            buffer.order(prev);
            return;
        }
        if (sampleRate <= 0) {
            sampleRate = 48_000;
        }
        int sampleCount = byteCount / 2;
        int prevPos = buffer.position();
        int prevLimit = buffer.limit();
        ByteOrder prevOrder = buffer.order();

        synchronized (LOCK) {
            try {
                buffer.order(ByteOrder.LITTLE_ENDIAN);
                switch (mode) {
                    case MODE_ROBOT:
                        applyRobot(buffer, sampleCount, sampleRate);
                        break;
                    case MODE_DEEP:
                        applyPitchShift(buffer, sampleCount, sampleRate, 0.74f, 0.036f);
                        break;
                    case MODE_HIGH:
                        applyPitchShift(buffer, sampleCount, sampleRate, 1.38f, 0.028f);
                        break;
                    case MODE_ECHO:
                        applyEcho(buffer, sampleCount, sampleRate);
                        break;
                    case MODE_RADIO:
                        applyRadio(buffer, sampleCount, sampleRate);
                        break;
                    case MODE_STADIUM:
                        applyStadium(buffer, sampleCount, sampleRate);
                        break;
                    case MODE_ALIEN:
                        applyAlien(buffer, sampleCount, sampleRate);
                        break;
                    case MODE_WHISPER:
                        applyWhisper(buffer, sampleCount, sampleRate);
                        break;
                    default:
                        break;
                }
            } catch (Throwable ignore) {
            } finally {
                buffer.order(prevOrder);
                buffer.position(prevPos);
                buffer.limit(prevLimit);
            }
        }
    }

    private static void applyRobot(ByteBuffer buf, int count, int sr) {
        double phaseStep = 2.0 * Math.PI * 58.0 / sr;
        int combDelay = Math.max(32, Math.min(combBuf.length - 1, (int) (sr * 0.0075f)));
        for (int i = 0; i < count; i++) {
            int offset = i * 2;
            float x = buf.getShort(offset) / 32768f;
            float carrier = (float) Math.sin(robotPhase);
            robotPhase += phaseStep;
            if (robotPhase >= 2.0 * Math.PI) {
                robotPhase -= 2.0 * Math.PI;
            }
            float mod = x * (0.25f + 0.95f * carrier);
            int readIdx = (combPos - combDelay + combBuf.length) % combBuf.length;
            float combOut = mod + 0.45f * combBuf[readIdx];
            combBuf[combPos] = combOut;
            combPos = (combPos + 1) % combBuf.length;
            buf.putShort(offset, floatToPcm16(softClip(combOut * 1.15f)));
        }
    }

    private static void applyPitchShift(ByteBuffer buf, int count, int sr, float pitchFactor, float windowSec) {
        float winLen = Math.max(256f, Math.min(RING_SIZE * 0.45f, sr * windowSec));
        float phaseStep = (1.0f - pitchFactor) / winLen;
        for (int i = 0; i < count; i++) {
            int offset = i * 2;
            float x = buf.getShort(offset) / 32768f;
            pitchRing[pitchWritePos & RING_MASK] = x;
            pitchWritePos++;

            float ph1 = pitchPhase;
            float ph2 = ph1 + 0.5f;
            if (ph2 >= 1.0f) {
                ph2 -= 1.0f;
            }

            float s1 = readRingLinear(pitchWritePos - 4f - ph1 * winLen);
            float s2 = readRingLinear(pitchWritePos - 4f - ph2 * winLen);

            float w1 = 0.5f - 0.5f * (float) Math.cos(2.0 * Math.PI * ph1);
            float w2 = 1.0f - w1;

            float y = s1 * w1 + s2 * w2;
            pitchPhase += phaseStep;
            if (pitchPhase >= 1.0f) {
                pitchPhase -= 1.0f;
            } else if (pitchPhase < 0.0f) {
                pitchPhase += 1.0f;
            }
            buf.putShort(offset, floatToPcm16(softClip(y * 1.12f)));
        }
    }

    private static float readRingLinear(float index) {
        int i0 = (int) Math.floor(index);
        float frac = index - i0;
        float a = pitchRing[i0 & RING_MASK];
        float b = pitchRing[(i0 + 1) & RING_MASK];
        return a + (b - a) * frac;
    }

    private static void applyEcho(ByteBuffer buf, int count, int sr) {
        int delay1 = Math.min(ECHO_SIZE - 4, Math.max(128, (int) (sr * 0.175f)));
        int delay2 = Math.min(ECHO_SIZE - 4, Math.max(256, (int) (sr * 0.310f)));
        for (int i = 0; i < count; i++) {
            int offset = i * 2;
            float x = buf.getShort(offset) / 32768f;
            float tap1 = echoBuf[(echoPos - delay1) & ECHO_MASK];
            float tap2 = echoBuf[(echoPos - delay2) & ECHO_MASK];
            float wet = x + 0.44f * tap1 + 0.24f * tap2;
            echoBuf[echoPos & ECHO_MASK] = x + 0.42f * tap1;
            echoPos++;
            buf.putShort(offset, floatToPcm16(softClip(wet * 0.88f)));
        }
    }

    private static void applyRadio(ByteBuffer buf, int count, int sr) {
        // 2nd-order bandpass centered at ~1150 Hz (Q = 0.85) with subtle warm saturation.
        double f0 = 1150.0;
        double q = 0.85;
        double w0 = 2.0 * Math.PI * f0 / sr;
        double sinW0 = Math.sin(w0);
        double cosW0 = Math.cos(w0);
        double alpha = sinW0 / (2.0 * q);
        double a0 = 1.0 + alpha;
        float b0 = (float) (alpha / a0);
        float b2 = (float) (-alpha / a0);
        float a1 = (float) ((-2.0 * cosW0) / a0);
        float a2 = (float) ((1.0 - alpha) / a0);

        for (int i = 0; i < count; i++) {
            int offset = i * 2;
            float x = buf.getShort(offset) / 32768f;
            float y = b0 * x + b2 * bpX2 - a1 * bpY1 - a2 * bpY2;
            bpX2 = bpX1;
            bpX1 = x;
            bpY2 = bpY1;
            bpY1 = y;
            float driven = (float) Math.tanh(y * 2.8f) * 0.92f;
            buf.putShort(offset, floatToPcm16(driven));
        }
    }

    private static void applyStadium(ByteBuffer buf, int count, int sr) {
        int d1 = Math.min(ECHO_SIZE - 4, Math.max(256, (int) (sr * 0.145f)));
        int d2 = Math.min(ECHO_SIZE - 4, Math.max(512, (int) (sr * 0.285f)));
        int d3 = Math.min(ECHO_SIZE - 4, Math.max(1024, (int) (sr * 0.440f)));
        for (int i = 0; i < count; i++) {
            int offset = i * 2;
            float x = buf.getShort(offset) / 32768f;
            float t1 = echoBuf[(echoPos - d1) & ECHO_MASK];
            float t2 = echoBuf[(echoPos - d2) & ECHO_MASK];
            float t3 = echoBuf[(echoPos - d3) & ECHO_MASK];
            float wet = x * 0.80f + 0.46f * t1 + 0.34f * t2 + 0.22f * t3;
            echoBuf[echoPos & ECHO_MASK] = x + 0.48f * t1 + 0.20f * t2;
            echoPos++;
            buf.putShort(offset, floatToPcm16(softClip(wet * 0.85f)));
        }
    }

    private static void applyAlien(ByteBuffer buf, int count, int sr) {
        double phaseStep = 2.0 * Math.PI * 195.0 / sr;
        for (int i = 0; i < count; i++) {
            int offset = i * 2;
            float x = buf.getShort(offset) / 32768f;
            float mod = (float) (Math.sin(robotPhase) * 0.72 + Math.sin(robotPhase * 2.3) * 0.28);
            robotPhase += phaseStep;
            if (robotPhase >= 200.0 * Math.PI) robotPhase -= 200.0 * Math.PI;
            buf.putShort(offset, floatToPcm16(softClip(x * (0.2f + 1.15f * mod))));
        }
    }

    private static void applyWhisper(ByteBuffer buf, int count, int sr) {
        // High-pass emphasis with soft breathy amplitude modulation
        float prev = bpX1;
        for (int i = 0; i < count; i++) {
            int offset = i * 2;
            float x = buf.getShort(offset) / 32768f;
            float hp = x - 0.92f * prev;
            prev = x;
            float noise = ((float) Math.random() - 0.5f) * 2f;
            float env = Math.min(1f, Math.abs(hp) * 4.2f);
            float out = (hp * 0.45f) + (noise * env * 0.55f);
            buf.putShort(offset, floatToPcm16(softClip(out * 1.1f)));
        }
        bpX1 = prev;
    }

    private static float softClip(float x) {
        if (x > 1.0f || x < -1.0f) {
            return (float) Math.tanh(x);
        }
        return x;
    }

    private static short floatToPcm16(float sample) {
        float clamped = Math.max(-1.0f, Math.min(1.0f, sample));
        return (short) Math.round(clamped * 32767f);
    }
}
