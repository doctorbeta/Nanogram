package org.telegram.saragram;

import android.content.Context;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

public final class SaragramSleepTimer {

    private static volatile long endTimeMs = 0L;
    private static volatile boolean stopAfterCurrentTrack = false;
    private static Runnable pendingStopRunnable;

    private SaragramSleepTimer() {
    }

    public static boolean isActive() {
        return stopAfterCurrentTrack || (endTimeMs > System.currentTimeMillis());
    }

    public static boolean consumeEndOfTrack() {
        if (stopAfterCurrentTrack) {
            stopAfterCurrentTrack = false;
            return true;
        }
        return false;
    }

    public static String getStatusLabel() {
        if (stopAfterCurrentTrack) {
            return SaragramStrings.get("sleep_end_track");
        }
        long rem = endTimeMs - System.currentTimeMillis();
        if (rem > 0L) {
            int mins = Math.max(1, (int) ((rem + 59999L) / 60000L));
            return SaragramStrings.format("sleep_remaining_fmt", mins);
        }
        return SaragramStrings.get("sleep_off");
    }

    public static void cancel() {
        endTimeMs = 0L;
        stopAfterCurrentTrack = false;
        if (pendingStopRunnable != null) {
            AndroidUtilities.cancelRunOnUIThread(pendingStopRunnable);
            pendingStopRunnable = null;
        }
    }

    public static void setMinutes(int minutes) {
        cancel();
        if (minutes <= 0) {
            return;
        }
        long delayMs = minutes * 60_000L;
        endTimeMs = System.currentTimeMillis() + delayMs;
        pendingStopRunnable = () -> {
            endTimeMs = 0L;
            pendingStopRunnable = null;
            try {
                MessageObject playing = MediaController.getInstance().getPlayingMessageObject();
                if (playing != null && !MediaController.getInstance().isMessagePaused()) {
                    MediaController.getInstance().pauseMessage(playing);
                }
            } catch (Throwable ignore) {
            }
            SaragramAccessibility.announce(SaragramStrings.get("sleep_triggered"));
        };
        AndroidUtilities.runOnUIThread(pendingStopRunnable, delayMs);
    }

    public static void setEndOfTrack() {
        cancel();
        stopAfterCurrentTrack = true;
    }

    public static void showPickerDialog(Context context, BaseFragment fragment, Runnable onChanged) {
        if (context == null) {
            return;
        }
        CharSequence[] items = new CharSequence[]{
                SaragramStrings.get("sleep_off"),
                SaragramStrings.get("sleep_15m"),
                SaragramStrings.get("sleep_30m"),
                SaragramStrings.get("sleep_60m"),
                SaragramStrings.get("sleep_end_track")
        };
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("sleep_timer_title"));
        builder.setItems(items, (d, which) -> {
            switch (which) {
                case 0:
                    cancel();
                    break;
                case 1:
                    setMinutes(15);
                    break;
                case 2:
                    setMinutes(30);
                    break;
                case 3:
                    setMinutes(60);
                    break;
                case 4:
                    setEndOfTrack();
                    break;
                default:
                    break;
            }
            String status = getStatusLabel();
            String msg = SaragramStrings.format("sleep_set_fmt", status);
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
}
