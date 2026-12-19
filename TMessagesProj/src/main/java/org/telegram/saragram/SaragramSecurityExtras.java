package org.telegram.saragram;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.LaunchActivity;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Security & Privacy v2.0.0 extensions:
 * - Feature #24: Tap-to-reveal Sensitive Media Blur tracker
 * - Feature #28: URL Unshortener & Real Destination Preview
 * - Feature #29: Shake-to-Lock Panic Detector with adjustable Sensitivity Slider (1..10)
 */
public final class SaragramSecurityExtras {

    private static final Set<String> revealedMediaKeys = new HashSet<>();
    private static final Set<String> SHORTENER_HOSTS = new HashSet<>(Arrays.asList(
            "bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd", "buff.ly",
            "rb.gy", "cutt.ly", "shorturl.at", "tiny.cc", "yun.ir", "b2n.ir", "zil.ink", "zaya.io"
    ));

    private static SensorManager sensorManager;
    private static SensorEventListener shakeListener;
    private static long lastShakeTimeMs = 0L;
    private static Dialog activePanicLockDialog;

    private SaragramSecurityExtras() {
    }

    // --- Feature #24: Blur Sensitive Media ---
    private static String mediaKey(MessageObject msg) {
        return msg == null ? "" : (msg.getDialogId() + "_" + msg.getId());
    }

    public static boolean isMediaBlurred(MessageObject msg) {
        if (!SaragramConfig.isBlurSensitiveMediaEnabled() || msg == null) return false;
        if (!(msg.isPhoto() || msg.isVideo() || msg.isRoundVideo() || msg.isGif())) return false;
        return !revealedMediaKeys.contains(mediaKey(msg));
    }

    public static void revealMedia(MessageObject msg) {
        if (msg != null) {
            revealedMediaKeys.add(mediaKey(msg));
        }
    }

    // --- Feature #28: URL Unshortener ---
    public static boolean isShortenedUrl(String url) {
        if (!SaragramConfig.isUrlUnshortenerEnabled() || TextUtils.isEmpty(url)) return false;
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (TextUtils.isEmpty(host)) return false;
            host = host.toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "");
            return SHORTENER_HOSTS.contains(host);
        } catch (Throwable ignore) {
            return false;
        }
    }

    public static void expandAndConfirmUrl(Context context, BaseFragment fragment, String shortUrl, Runnable onOpen) {
        if (context == null || TextUtils.isEmpty(shortUrl)) {
            if (onOpen != null) onOpen.run();
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        if (fragment != null) {
            SaragramUi.showBulletinSafe(fragment, R.raw.info, fa ? "در حال بررسی مقصد واقعی لینک..." : "Checking real destination URL...");
        }
        new Thread(() -> {
            String resolved = resolveRedirects(shortUrl, 5);
            AndroidUtilities.runOnUIThread(() -> {
                String msg = (fa ? "لینک کوتاه:\n" : "Short URL:\n") + shortUrl
                        + (fa ? "\n\nمقصد واقعی:\n" : "\n\nDestination:\n") + resolved;
                AlertDialog.Builder b = new AlertDialog.Builder(context);
                b.setTitle(SaragramStrings.get("v2_url_unshortener"));
                b.setMessage(msg);
                b.setPositiveButton(fa ? "باز کردن" : "Open", (d, w) -> {
                    if (onOpen != null) onOpen.run();
                });
                b.setNeutralButton(SaragramStrings.get("copy_action"), (d, w) -> AndroidUtilities.addToClipboard(resolved));
                b.setNegativeButton(SaragramStrings.get("cancel"), null);
                if (fragment != null) fragment.showDialog(b.create()); else b.show();
            });
        }, "SaragramUnshorten").start();
    }

    private static String resolveRedirects(String startUrl, int maxHops) {
        String current = startUrl;
        for (int hop = 0; hop < maxHops; hop++) {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(current).openConnection();
                conn.setRequestMethod("HEAD");
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("User-Agent", "Saragram/2.0");
                int code = conn.getResponseCode();
                if (code >= 300 && code < 400) {
                    String loc = conn.getHeaderField("Location");
                    if (TextUtils.isEmpty(loc)) break;
                    current = new URL(new URL(current), loc).toString();
                } else {
                    break;
                }
            } catch (Throwable ignore) {
                break;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        return current;
    }

    // --- Feature #29: Shake-to-Lock Panic with Adjustable Sensitivity Slider (1..10) ---
    public static void registerShakeDetector(Activity activity) {
        unregisterShakeDetector();
        if (!SaragramConfig.isShakeToLockEnabled() || activity == null) {
            return;
        }
        try {
            sensorManager = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sensorManager == null) return;
            Sensor accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;

            shakeListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    if (!SaragramConfig.isShakeToLockEnabled() || event == null || event.values == null) return;
                    float x = event.values[0] / SensorManager.GRAVITY_EARTH;
                    float y = event.values[1] / SensorManager.GRAVITY_EARTH;
                    float z = event.values[2] / SensorManager.GRAVITY_EARTH;
                    double gForce = Math.sqrt(x * x + y * y + z * z);

                    // Sensitivity 1 (firmest: 4.1G) .. 5 (balanced: 2.8G) .. 10 (most sensitive: 1.65G)
                    int sens = SaragramConfig.getShakeSensitivity();
                    double threshold = 4.35 - (sens * 0.27);
                    if (gForce >= threshold) {
                        long now = System.currentTimeMillis();
                        if (now - lastShakeTimeMs < 2000L) return;
                        lastShakeTimeMs = now;
                        triggerPanicLock(activity);
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {
                }
            };
            sensorManager.registerListener(shakeListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignore) {
        }
    }

    public static void unregisterShakeDetector() {
        try {
            if (sensorManager != null && shakeListener != null) {
                sensorManager.unregisterListener(shakeListener);
            }
        } catch (Throwable ignore) {
        }
        shakeListener = null;
    }

    public static void triggerPanicLock(Activity activity) {
        AndroidUtilities.runOnUIThread(() -> {
            if (activity == null || activity.isFinishing()) return;
            try {
                if (SharedConfig.passcodeHash != null && !SharedConfig.passcodeHash.isEmpty()) {
                    SharedConfig.appLocked = true;
                    SharedConfig.saveConfig();
                    if (activity instanceof LaunchActivity) {
                        ((LaunchActivity) activity).showPasscodeActivity(true, false, 0, 0, null, null);
                        return;
                    }
                }
                // Lock chat sessions and display a real full-screen in-app lock overlay instead of closing the app
                SaragramChatLockManager.lockAllSessions();
                showFullScreenLockOverlay(activity);
            } catch (Throwable ignore) {
            }
        });
    }

    private static void showFullScreenLockOverlay(Activity activity) {
        if (activePanicLockDialog != null && activePanicLockDialog.isShowing()) {
            return;
        }
        boolean fa = SaragramStrings.isPersian();
        boolean hasPin = SaragramChatLockManager.hasPin();

        Dialog lockDialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        lockDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        lockDialog.setCancelable(false);
        lockDialog.setCanceledOnTouchOutside(false);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Theme.isCurrentThemeDark() ? Color.parseColor("#0E1117") : Color.parseColor("#18222D"));
        int pad = AndroidUtilities.dp(28);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(activity);
        title.setText(fa ? "ساراگرام قفل شد" : "Saragram Locked");
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(activity);
        subtitle.setText(hasPin
                ? (fa ? "برای ادامه رمز قفل ساراگرام را وارد کنید." : "Enter your Saragram PIN to unlock.")
                : (fa ? "برنامه در حالت قفل سریع قرار گرفت. برای قفل با رمز، رمز عبور تلگرام یا رمز چت ساراگرام تنظیم کنید."
                        : "Quick lock active. Set a Telegram Passcode or Saragram PIN for PIN protection."));
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        subtitle.setTextColor(Color.parseColor("#B8C4D0"));
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = AndroidUtilities.dp(10);
        subLp.bottomMargin = AndroidUtilities.dp(24);
        root.addView(subtitle, subLp);

        final EditText pinInput;
        final TextView errorView;
        if (hasPin) {
            pinInput = new EditText(activity);
            pinInput.setSingleLine(true);
            pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            pinInput.setHint(fa ? "رمز قفل را وارد کنید" : "Enter PIN");
            pinInput.setTextColor(Color.WHITE);
            pinInput.setHintTextColor(Color.parseColor("#8899AA"));
            pinInput.setGravity(Gravity.CENTER);
            pinInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
            int ip = AndroidUtilities.dp(14);
            pinInput.setPadding(ip, ip, ip, ip);
            GradientDrawable inputBg = new GradientDrawable();
            inputBg.setCornerRadius(AndroidUtilities.dp(10));
            inputBg.setColor(Color.parseColor("#22303F"));
            inputBg.setStroke(AndroidUtilities.dp(1), Color.parseColor("#3B5166"));
            pinInput.setBackground(inputBg);
            LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            inLp.bottomMargin = AndroidUtilities.dp(10);
            root.addView(pinInput, inLp);

            errorView = new TextView(activity);
            errorView.setTextColor(Color.parseColor("#FF6B6B"));
            errorView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            errorView.setGravity(Gravity.CENTER);
            errorView.setVisibility(View.GONE);
            LinearLayout.LayoutParams errLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            errLp.bottomMargin = AndroidUtilities.dp(12);
            root.addView(errorView, errLp);
        } else {
            pinInput = null;
            errorView = null;
        }

        Button unlockBtn = new Button(activity);
        unlockBtn.setText(fa ? "باز کردن قفل" : "Unlock");
        unlockBtn.setTextColor(Color.WHITE);
        unlockBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        unlockBtn.setAllCaps(false);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setCornerRadius(AndroidUtilities.dp(10));
        btnBg.setColor(Color.parseColor("#2B86D9"));
        unlockBtn.setBackground(btnBg);
        unlockBtn.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(12));
        unlockBtn.setOnClickListener(v -> {
            if (hasPin && pinInput != null) {
                String entered = pinInput.getText() != null ? pinInput.getText().toString().trim() : "";
                if (SaragramPrivacyUltraTools.matchesDecoyPin(entered)) {
                    SaragramPrivacyUltraTools.activateDecoyStealthMode(activity);
                    lockDialog.dismiss();
                    activePanicLockDialog = null;
                    SaragramAccessibility.announce(fa ? "قفل ساراگرام باز شد" : "Saragram unlocked");
                    return;
                }
                if (!SaragramChatLockManager.verifyPin(entered)) {
                    SaragramPrivacyProTools.recordFailedPinAttempt("panic_lock");
                    if (errorView != null) {
                        errorView.setText(fa ? "رمز واردشده نادرست است." : "Incorrect PIN.");
                        errorView.setVisibility(View.VISIBLE);
                    }
                    SaragramAccessibility.announce(fa ? "رمز واردشده نادرست است" : "Incorrect PIN");
                    pinInput.setText("");
                    return;
                }
                SaragramPrivacyProTools.resetFailedPinCounter();
            }
            lockDialog.dismiss();
            activePanicLockDialog = null;
            SaragramAccessibility.announce(fa ? "قفل ساراگرام باز شد" : "Saragram unlocked");
        });
        root.addView(unlockBtn, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Report #4: Fingerprint / Biometric unlock on Saragram lock screen
        if (hasPin && SaragramConfig.isFingerprintLockUnlockEnabled() && canUseBiometrics(activity)) {
            Button bioBtn = new Button(activity);
            bioBtn.setText(fa ? "باز کردن با اثر انگشت" : "Unlock with Fingerprint");
            bioBtn.setTextColor(Color.WHITE);
            bioBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
            bioBtn.setAllCaps(false);
            GradientDrawable bioBg = new GradientDrawable();
            bioBg.setCornerRadius(AndroidUtilities.dp(10));
            bioBg.setColor(Color.parseColor("#1E3A5F"));
            bioBg.setStroke(AndroidUtilities.dp(1), Color.parseColor("#3B82F6"));
            bioBtn.setBackground(bioBg);
            bioBtn.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(11), AndroidUtilities.dp(20), AndroidUtilities.dp(11));
            LinearLayout.LayoutParams bioLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            bioLp.topMargin = AndroidUtilities.dp(12);
            Runnable launchBio = () -> triggerBiometricUnlock(activity, fa, () -> {
                SaragramPrivacyProTools.resetFailedPinCounter();
                try { lockDialog.dismiss(); } catch (Throwable ignore) {}
                activePanicLockDialog = null;
                SaragramAccessibility.announce(fa ? "قفل ساراگرام با اثر انگشت باز شد" : "Saragram unlocked with fingerprint");
            });
            bioBtn.setOnClickListener(v -> launchBio.run());
            root.addView(bioBtn, bioLp);
            AndroidUtilities.runOnUIThread(launchBio, 260);
        }

        lockDialog.setContentView(root);
        lockDialog.setOnDismissListener(d -> activePanicLockDialog = null);
        activePanicLockDialog = lockDialog;
        lockDialog.show();
        SaragramAccessibility.announce(fa ? "ساراگرام قفل شد" : "Saragram locked");
    }

    public static boolean canUseBiometrics(Activity activity) {
        if (activity == null) return false;
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                android.hardware.biometrics.BiometricManager bm =
                        (android.hardware.biometrics.BiometricManager) activity.getSystemService(Context.BIOMETRIC_SERVICE);
                if (bm != null && bm.canAuthenticate() == android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS) {
                    return true;
                }
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                android.hardware.fingerprint.FingerprintManager fm =
                        (android.hardware.fingerprint.FingerprintManager) activity.getSystemService(Context.FINGERPRINT_SERVICE);
                return fm != null && fm.isHardwareDetected() && fm.hasEnrolledFingerprints();
            }
        } catch (Throwable ignore) {
        }
        return false;
    }

    public static void triggerBiometricUnlock(Activity activity, boolean fa, Runnable onSuccess) {
        if (activity == null || onSuccess == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                android.hardware.biometrics.BiometricPrompt prompt =
                        new android.hardware.biometrics.BiometricPrompt.Builder(activity)
                                .setTitle(fa ? "باز کردن قفل ساراگرام" : "Unlock Saragram")
                                .setSubtitle(fa ? "انگشت خود را روی حسگر قرار دهید" : "Touch the fingerprint sensor")
                                .setNegativeButton(fa ? "ورود با رمز" : "Use PIN", activity.getMainExecutor(), (d, w) -> {})
                                .build();
                prompt.authenticate(new android.os.CancellationSignal(), activity.getMainExecutor(),
                        new android.hardware.biometrics.BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(android.hardware.biometrics.BiometricPrompt.AuthenticationResult result) {
                                AndroidUtilities.runOnUIThread(onSuccess);
                            }
                        });
            }
        } catch (Throwable ignore) {
        }
    }
}
