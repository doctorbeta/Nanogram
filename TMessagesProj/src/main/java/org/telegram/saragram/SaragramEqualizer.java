package org.telegram.saragram;

import android.content.Context;
import android.media.audiofx.Equalizer;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;

/**
 * Real 5-band Android AudioEffect Equalizer attached to voice/music/video playback sessions.
 */
public final class SaragramEqualizer {

    // 5 standard bands in millibels (-1200 to +1200 mB, i.e. -12dB to +12dB): 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz
    private static final int[] PRESET_VOICE = new int[]{-300, -100, 450, 600, 200};
    private static final int[] PRESET_BASS = new int[]{700, 450, 0, 100, 200};
    private static final int[] PRESET_MUSIC = new int[]{350, 150, 100, 350, 450};
    private static final int[] PRESET_TREBLE = new int[]{-100, 0, 200, 550, 750};
    private static final String[] BAND_LABELS = new String[]{"60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz"};

    private static Equalizer equalizer;
    private static int attachedSessionId = 0;

    private SaragramEqualizer() {
    }

    public static synchronized void attach(int audioSessionId) {
        int preset = SaragramConfig.getEqualizerPreset();
        if (preset == SaragramConfig.EQ_OFF || audioSessionId <= 0) {
            release();
            return;
        }
        if (equalizer != null && attachedSessionId == audioSessionId) {
            applyPresetToEngine(equalizer, preset);
            return;
        }
        release();
        try {
            equalizer = new Equalizer(0, audioSessionId);
            applyPresetToEngine(equalizer, preset);
            equalizer.setEnabled(true);
            attachedSessionId = audioSessionId;
        } catch (Throwable ignore) {
            equalizer = null;
            attachedSessionId = 0;
        }
    }

    public static synchronized void reapplyActive() {
        int preset = SaragramConfig.getEqualizerPreset();
        if (preset == SaragramConfig.EQ_OFF) {
            release();
            return;
        }
        if (equalizer != null) {
            applyPresetToEngine(equalizer, preset);
        }
    }

    public static synchronized void release() {
        if (equalizer != null) {
            try {
                equalizer.setEnabled(false);
            } catch (Throwable ignore) {
            }
            try {
                equalizer.release();
            } catch (Throwable ignore) {
            }
            equalizer = null;
        }
        attachedSessionId = 0;
    }

    private static void applyPresetToEngine(Equalizer eq, int preset) {
        try {
            short numBands = eq.getNumberOfBands();
            if (numBands <= 0) {
                return;
            }
            short[] range = eq.getBandLevelRange();
            int minMb = range != null && range.length >= 2 ? range[0] : -1200;
            int maxMb = range != null && range.length >= 2 ? range[1] : 1200;
            int[] gains = resolveGainsMb(preset);
            for (short b = 0; b < numBands; b++) {
                int idx = Math.min(gains.length - 1, (b * gains.length) / numBands);
                int clamped = Math.max(minMb, Math.min(maxMb, gains[idx]));
                eq.setBandLevel(b, (short) clamped);
            }
            eq.setEnabled(true);
        } catch (Throwable ignore) {
        }
    }

    private static int[] resolveGainsMb(int preset) {
        switch (preset) {
            case SaragramConfig.EQ_VOICE_CLARITY:
                return PRESET_VOICE;
            case SaragramConfig.EQ_BASS:
                return PRESET_BASS;
            case SaragramConfig.EQ_MUSIC:
                return PRESET_MUSIC;
            case SaragramConfig.EQ_TREBLE:
                return PRESET_TREBLE;
            case SaragramConfig.EQ_CUSTOM:
                return parseCustomBands();
            default:
                return new int[]{0, 0, 0, 0, 0};
        }
    }

    private static int[] parseCustomBands() {
        int[] out = new int[]{0, 0, 0, 0, 0};
        String raw = SaragramConfig.getEqualizerCustomBands();
        if (raw == null || raw.isEmpty()) {
            return out;
        }
        String[] parts = raw.split(",");
        for (int i = 0; i < Math.min(5, parts.length); i++) {
            try {
                out[i] = Math.max(-1200, Math.min(1200, Integer.parseInt(parts[i].trim())));
            } catch (NumberFormatException ignore) {
            }
        }
        return out;
    }

    public static String getCurrentLabel() {
        switch (SaragramConfig.getEqualizerPreset()) {
            case SaragramConfig.EQ_VOICE_CLARITY:
                return SaragramStrings.get("eq_voice");
            case SaragramConfig.EQ_BASS:
                return SaragramStrings.get("eq_bass");
            case SaragramConfig.EQ_MUSIC:
                return SaragramStrings.get("eq_music");
            case SaragramConfig.EQ_TREBLE:
                return SaragramStrings.get("eq_treble");
            case SaragramConfig.EQ_CUSTOM:
                return SaragramStrings.get("eq_custom");
            default:
                return SaragramStrings.get("eq_off");
        }
    }

    public static void showEqualizerDialog(Context context, BaseFragment fragment, Runnable onUpdated) {
        if (context == null) {
            return;
        }
        String[] items = new String[]{
                SaragramStrings.get("eq_off"),
                SaragramStrings.get("eq_voice"),
                SaragramStrings.get("eq_bass"),
                SaragramStrings.get("eq_music"),
                SaragramStrings.get("eq_treble"),
                SaragramStrings.get("eq_custom")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("equalizer_title"));
        builder.setItems(items, (d, which) -> {
            SaragramConfig.setEqualizerPreset(which);
            reapplyActive();
            if (which == SaragramConfig.EQ_CUSTOM) {
                showCustomSlidersDialog(context, fragment, onUpdated);
                return;
            }
            if (fragment != null) {
                SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("eq_applied"));
            }
            if (onUpdated != null) {
                onUpdated.run();
            }
        });
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static void showCustomSlidersDialog(Context context, BaseFragment fragment, Runnable onUpdated) {
        int[] bands = parseCustomBands();
        ScrollView scroll = new ScrollView(context);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        box.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            TextView tv = new TextView(context);
            tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
            tv.setTextSize(14);
            int initDb = bands[idx] / 100;
            tv.setText(BAND_LABELS[idx] + ": " + (initDb > 0 ? "+" : "") + initDb + " dB");
            box.addView(tv);

            SeekBar sb = new SeekBar(context);
            sb.setMax(24); // -12dB to +12dB
            sb.setProgress(initDb + 12);
            sb.setContentDescription(BAND_LABELS[idx]);
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    int db = progress - 12;
                    bands[idx] = db * 100;
                    tv.setText(BAND_LABELS[idx] + ": " + (db > 0 ? "+" : "") + db + " dB");
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });
            box.addView(sb);
        }
        scroll.addView(box);

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("eq_custom_edit"));
        builder.setView(scroll);
        builder.setPositiveButton(SaragramStrings.get("save"), (d, w) -> {
            String csv = bands[0] + "," + bands[1] + "," + bands[2] + "," + bands[3] + "," + bands[4];
            SaragramConfig.setEqualizerCustomBands(csv);
            SaragramConfig.setEqualizerPreset(SaragramConfig.EQ_CUSTOM);
            reapplyActive();
            if (fragment != null) {
                SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, SaragramStrings.get("eq_applied"));
            }
            if (onUpdated != null) {
                onUpdated.run();
            }
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }
}
