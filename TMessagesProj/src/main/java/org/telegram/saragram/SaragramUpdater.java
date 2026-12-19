package org.telegram.saragram;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;

import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.BuildConfig;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SaragramUpdater {

    public static final String REPO_URL = "https://github.com/mohamadmehdihashembeigi/Saragram";
    public static final String CHANNEL_URL = "https://t.me/avanet_team";
    private static final String LATEST_RELEASE_API = "https://api.github.com/repos/mohamadmehdihashembeigi/Saragram/releases/latest";
    private static final long AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L;
    private static final int MAX_REDIRECTS = 5;

    private static final AtomicBoolean checkInFlight = new AtomicBoolean(false);
    private static final AtomicBoolean downloadInFlight = new AtomicBoolean(false);

    private SaragramUpdater() {
    }

    public static final class ReleaseInfo {
        public final String tagName;
        public final String releaseNotes;
        public final String apkName;
        public final String apkDownloadUrl;
        public final long apkSizeBytes;

        public ReleaseInfo(String tagName, String releaseNotes, String apkName, String apkDownloadUrl, long apkSizeBytes) {
            this.tagName = tagName;
            this.releaseNotes = releaseNotes;
            this.apkName = apkName;
            this.apkDownloadUrl = apkDownloadUrl;
            this.apkSizeBytes = apkSizeBytes;
        }
    }

    public static void checkForUpdates(Activity activity, boolean manual) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (!manual) {
            if (!SaragramConfig.isAutoCheckUpdatesEnabled()) {
                return;
            }
            long elapsed = System.currentTimeMillis() - SaragramConfig.getLastUpdateCheckTime();
            if (elapsed >= 0 && elapsed < AUTO_CHECK_INTERVAL_MS) {
                return;
            }
        }
        if (!checkInFlight.compareAndSet(false, true)) {
            return;
        }

        final AlertDialog[] checkingDialog = new AlertDialog[1];
        if (manual) {
            AndroidUtilities.runOnUIThread(() -> {
                if (activity.isFinishing()) {
                    return;
                }
                AlertDialog progress = new AlertDialog(activity, AlertDialog.ALERT_TYPE_SPINNER);
                progress.setMessage(SaragramStrings.get("update_checking"));
                progress.setCancelable(true);
                try {
                    progress.show();
                    checkingDialog[0] = progress;
                } catch (Exception e) {
                    FileLog.e(e);
                }
            });
        }

        Utilities.globalQueue.postRunnable(() -> {
            ReleaseInfo release = null;
            boolean networkError = false;
            try {
                release = fetchLatestRelease();
                SaragramConfig.setLastUpdateCheckTime(System.currentTimeMillis());
            } catch (Exception e) {
                networkError = true;
                FileLog.e("SaragramUpdater check failed", e);
            } finally {
                checkInFlight.set(false);
            }

            final ReleaseInfo finalRelease = release;
            final boolean finalError = networkError;
            AndroidUtilities.runOnUIThread(() -> {
                dismissSafely(checkingDialog[0]);
                if (activity.isFinishing()) {
                    return;
                }
                if (finalError) {
                    if (manual) {
                        showSimpleDialog(activity, SaragramStrings.get("settings_title"), SaragramStrings.get("update_check_failed"));
                    }
                    return;
                }
                if (finalRelease == null || !isNewerVersion(finalRelease.tagName, BuildConfig.SARAGRAM_VERSION)) {
                    if (manual) {
                        showSimpleDialog(activity, SaragramStrings.get("settings_title"), SaragramStrings.get("update_up_to_date"));
                    }
                    return;
                }
                boolean mandatory = SaragramPanelClient.isForceUpdateRequiredFor(finalRelease.tagName);
                if (!manual && !mandatory && finalRelease.tagName.equalsIgnoreCase(SaragramConfig.getSkippedUpdateTag())) {
                    return;
                }
                showUpdateDialog(activity, finalRelease, manual, mandatory);
            });
        });
    }

    private static ReleaseInfo fetchLatestRelease() throws Exception {
        HttpURLConnection conn = openSafeConnection(LATEST_RELEASE_API, "application/vnd.github+json");
        try {
            int code = conn.getResponseCode();
            if (code == 404) {
                return null;
            }
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("GitHub API HTTP " + code);
            }
            String body = readStreamUtf8(conn.getInputStream());
            JSONObject json = new JSONObject(body);
            if (json.optBoolean("draft", false)) {
                return null;
            }
            String tag = json.optString("tag_name", "").trim();
            if (TextUtils.isEmpty(tag)) {
                return null;
            }
            String notes = json.optString("body", "").trim();
            JSONArray assets = json.optJSONArray("assets");
            if (assets == null || assets.length() == 0) {
                return null;
            }

            JSONObject bestAsset = selectBestApkAsset(assets);
            if (bestAsset == null) {
                return null;
            }
            String apkName = bestAsset.optString("name", "Saragram.apk");
            String url = bestAsset.optString("browser_download_url", "");
            long size = bestAsset.optLong("size", 0L);
            if (!isTrustedDownloadUrl(url)) {
                return null;
            }
            return new ReleaseInfo(tag, notes, apkName, url, size);
        } finally {
            conn.disconnect();
        }
    }

    private static JSONObject selectBestApkAsset(JSONArray assets) {
        String[] supportedAbis = Build.SUPPORTED_ABIS;
        if (supportedAbis != null) {
            for (String rawAbi : supportedAbis) {
                if (TextUtils.isEmpty(rawAbi)) {
                    continue;
                }
                String abi = rawAbi.toLowerCase(Locale.US);
                String dashSuffix = "-" + abi + ".apk";
                String underSuffix = "_" + abi + ".apk";
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject asset = assets.optJSONObject(i);
                    if (asset == null) {
                        continue;
                    }
                    String name = asset.optString("name", "").toLowerCase(Locale.US);
                    String url = asset.optString("browser_download_url", "");
                    if (!name.endsWith(".apk") || !isTrustedDownloadUrl(url)) {
                        continue;
                    }
                    if (name.endsWith(dashSuffix) || name.endsWith(underSuffix)) {
                        return asset;
                    }
                }
            }
        }

        JSONObject universalMatch = null;
        JSONObject fallbackApk = null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.optJSONObject(i);
            if (asset == null) {
                continue;
            }
            String name = asset.optString("name", "").toLowerCase(Locale.US);
            String url = asset.optString("browser_download_url", "");
            if (!name.endsWith(".apk") || !isTrustedDownloadUrl(url)) {
                continue;
            }
            if (fallbackApk == null) {
                fallbackApk = asset;
            }
            if (name.contains("universal") || (!name.contains("arm64") && !name.contains("armeabi") && !name.contains("x86"))) {
                universalMatch = asset;
            }
        }
        return universalMatch != null ? universalMatch : fallbackApk;
    }

    public static boolean isNewerVersion(String remoteTag, String localVersion) {
        int[] remote = parseVersionParts(remoteTag);
        int[] local = parseVersionParts(localVersion);
        int len = Math.max(remote.length, local.length);
        for (int i = 0; i < len; i++) {
            int r = i < remote.length ? remote[i] : 0;
            int l = i < local.length ? local[i] : 0;
            if (r != l) {
                return r > l;
            }
        }
        return false;
    }

    private static int[] parseVersionParts(String version) {
        if (TextUtils.isEmpty(version)) {
            return new int[]{0, 0, 0};
        }
        String clean = version.trim();
        if (clean.startsWith("v") || clean.startsWith("V")) {
            clean = clean.substring(1);
        }
        int dash = clean.indexOf('-');
        if (dash >= 0) {
            clean = clean.substring(0, dash);
        }
        String[] parts = clean.split("\\.");
        int[] nums = new int[Math.max(3, parts.length)];
        for (int i = 0; i < parts.length; i++) {
            try {
                nums[i] = Integer.parseInt(parts[i].replaceAll("[^0-9]", ""));
            } catch (Exception ignore) {
                nums[i] = 0;
            }
        }
        return nums;
    }

    public static void showMandatoryUpdateDialog(Activity activity, String version, String notes, String fallbackUrl, Runnable onDismiss) {
        if (activity == null || activity.isFinishing()) {
            if (onDismiss != null) onDismiss.run();
            return;
        }
        String tag = TextUtils.isEmpty(version) ? "" : (version.startsWith("v") ? version : "v" + version);
        String body = TextUtils.isEmpty(notes) ? SaragramStrings.get("update_no_notes") : notes;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(SaragramStrings.format("update_available_title_fmt", tag));
        builder.setView(SaragramChangelogHelper.buildStructuredListViewFromText(activity, body));
        builder.setPositiveButton(SaragramStrings.get("update_download_install"), (d, w) -> {
            if (onDismiss != null) onDismiss.run();
            checkForUpdates(activity, true);
        });
        if (!TextUtils.isEmpty(fallbackUrl)) {
            builder.setNeutralButton(SaragramStrings.isPersian() ? "دانلود از مرورگر" : "Download in browser", (d, w) -> {
                if (onDismiss != null) onDismiss.run();
                org.telegram.messenger.browser.Browser.openUrl(activity, fallbackUrl);
            });
        }
        try {
            AlertDialog dialog = builder.create();
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.setOnDismissListener(d -> {
                if (onDismiss != null) onDismiss.run();
            });
            dialog.show();
        } catch (Exception e) {
            if (onDismiss != null) onDismiss.run();
            FileLog.e(e);
        }
    }

    private static void showUpdateDialog(Activity activity, ReleaseInfo info, boolean manual, boolean mandatory) {
        StringBuilder msg = new StringBuilder();
        if (info.apkSizeBytes > 0) {
            msg.append(SaragramStrings.format("update_size_fmt", AndroidUtilities.formatFileSize(info.apkSizeBytes)));
            msg.append("\n\n");
        }
        if (!TextUtils.isEmpty(info.releaseNotes)) {
            String notes = info.releaseNotes;
            if (notes.length() > 2400) {
                notes = notes.substring(0, 2400);
            }
            msg.append(notes);
        } else {
            msg.append(SaragramStrings.get("update_no_notes"));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(SaragramStrings.format("update_available_title_fmt", info.tagName));
        builder.setView(SaragramChangelogHelper.buildStructuredListViewFromText(activity, msg.toString()));
        builder.setPositiveButton(SaragramStrings.get("update_download_install"), (d, w) -> startDownloadAndInstall(activity, info));
        if (!mandatory) {
            builder.setNegativeButton(SaragramStrings.get("update_later"), null);
            if (!manual) {
                builder.setNeutralButton(SaragramStrings.get("update_skip"), (d, w) -> SaragramConfig.setSkippedUpdateTag(info.tagName));
            }
        }
        try {
            AlertDialog dialog = builder.create();
            if (mandatory) {
                dialog.setCancelable(false);
                dialog.setCanceledOnTouchOutside(false);
            }
            dialog.show();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private static void startDownloadAndInstall(Activity activity, ReleaseInfo info) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (ApplicationLoader.applicationLoaderInstance != null
                && !ApplicationLoader.applicationLoaderInstance.checkApkInstallPermissions(activity)) {
            return;
        }
        if (!downloadInFlight.compareAndSet(false, true)) {
            return;
        }

        final AtomicBoolean cancelled = new AtomicBoolean(false);
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(SaragramStrings.get("update_downloading_title"));
        builder.setMessage(SaragramStrings.format("update_downloading_unknown_fmt", AndroidUtilities.formatFileSize(0)));
        builder.setNegativeButton(SaragramStrings.get("cancel"), (d, w) -> cancelled.set(true));
        final AlertDialog progressDialog = builder.create();
        progressDialog.setCancelable(false);
        try {
            progressDialog.show();
        } catch (Exception e) {
            FileLog.e(e);
        }

        Utilities.globalQueue.postRunnable(() -> {
            File targetFile = null;
            boolean success = false;
            try {
                // Uses <files-dir>/cache/ which is explicitly exposed in res/xml/provider_paths.xml.
                File updatesDir = new File(new File(activity.getFilesDir(), "cache"), "saragram_updates");
                if (!updatesDir.exists() && !updatesDir.mkdirs()) {
                    throw new IllegalStateException("Cannot create updates directory");
                }
                cleanupOldApks(updatesDir);

                String safeName = info.apkName.replaceAll("[^a-zA-Z0-9._-]", "_");
                if (!safeName.endsWith(".apk")) {
                    safeName = "Saragram-update.apk";
                }
                File tempFile = new File(updatesDir, safeName + ".part");
                targetFile = new File(updatesDir, safeName);

                HttpURLConnection conn = openSafeConnection(info.apkDownloadUrl, "application/octet-stream");
                try {
                    int code = conn.getResponseCode();
                    if (code < 200 || code >= 300) {
                        throw new IllegalStateException("APK download HTTP " + code);
                    }
                    long totalBytes = conn.getContentLengthLong();
                    if (totalBytes <= 0) {
                        totalBytes = info.apkSizeBytes;
                    }
                    long downloaded = 0L;
                    long lastUiUpdate = 0L;
                    byte[] buffer = new byte[16384];
                    try (InputStream in = new BufferedInputStream(conn.getInputStream());
                         FileOutputStream out = new FileOutputStream(tempFile)) {
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            if (cancelled.get()) {
                                break;
                            }
                            out.write(buffer, 0, read);
                            downloaded += read;
                            long now = System.currentTimeMillis();
                            if (now - lastUiUpdate >= 350) {
                                lastUiUpdate = now;
                                final long dl = downloaded;
                                final long tot = totalBytes;
                                AndroidUtilities.runOnUIThread(() -> {
                                    if (!activity.isFinishing() && progressDialog.isShowing()) {
                                        if (tot > 0) {
                                            int pct = (int) Math.min(100, (dl * 100L) / tot);
                                            progressDialog.setMessage(SaragramStrings.format(
                                                    "update_downloading_progress_fmt",
                                                    pct,
                                                    AndroidUtilities.formatFileSize(dl),
                                                    AndroidUtilities.formatFileSize(tot)
                                            ));
                                        } else {
                                            progressDialog.setMessage(SaragramStrings.format(
                                                    "update_downloading_unknown_fmt",
                                                    AndroidUtilities.formatFileSize(dl)
                                            ));
                                        }
                                    }
                                });
                            }
                        }
                        out.flush();
                    }
                    if (!cancelled.get()) {
                        if (targetFile.exists()) {
                            targetFile.delete();
                        }
                        if (!tempFile.renameTo(targetFile)) {
                            throw new IllegalStateException("Failed to rename downloaded APK");
                        }
                        success = true;
                    } else {
                        tempFile.delete();
                    }
                } finally {
                    conn.disconnect();
                }
            } catch (Exception e) {
                FileLog.e("SaragramUpdater download failed", e);
            } finally {
                downloadInFlight.set(false);
            }

            final boolean finalSuccess = success;
            final File finalApk = targetFile;
            AndroidUtilities.runOnUIThread(() -> {
                dismissSafely(progressDialog);
                if (activity.isFinishing() || cancelled.get()) {
                    return;
                }
                if (!finalSuccess || finalApk == null || !finalApk.exists()) {
                    showSimpleDialog(activity, SaragramStrings.get("settings_title"), SaragramStrings.get("update_download_failed"));
                    return;
                }
                launchApkInstaller(activity, finalApk);
            });
        });
    }

    private static void launchApkInstaller(Activity activity, File apkFile) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            Uri uri;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                uri = FileProvider.getUriForFile(activity, ApplicationLoader.getApplicationId() + ".provider", apkFile);
            } else {
                uri = Uri.fromFile(apkFile);
            }
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            activity.startActivity(intent);
        } catch (Exception e) {
            FileLog.e("SaragramUpdater install launch failed", e);
            showSimpleDialog(activity, SaragramStrings.get("settings_title"), SaragramStrings.get("update_install_error"));
        }
    }

    private static HttpURLConnection openSafeConnection(String rawUrl, String accept) throws Exception {
        String currentUrl = rawUrl;
        for (int redirect = 0; redirect <= MAX_REDIRECTS; redirect++) {
            if (!isTrustedDownloadUrl(currentUrl)) {
                throw new SecurityException("Untrusted update host: " + currentUrl);
            }
            URL url = new URL(currentUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Accept", accept);
            conn.setRequestProperty("User-Agent", "Saragram/" + BuildConfig.SARAGRAM_VERSION);

            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307
                    || code == 308) {
                String location = conn.getHeaderField("Location");
                conn.disconnect();
                if (TextUtils.isEmpty(location)) {
                    throw new IllegalStateException("Redirect without Location header");
                }
                currentUrl = new URL(url, location).toString();
                continue;
            }
            return conn;
        }
        throw new IllegalStateException("Too many redirects");
    }

    private static boolean isTrustedDownloadUrl(String rawUrl) {
        if (TextUtils.isEmpty(rawUrl)) {
            return false;
        }
        try {
            URL url = new URL(rawUrl);
            if (!"https".equalsIgnoreCase(url.getProtocol())) {
                return false;
            }
            String host = url.getHost();
            if (TextUtils.isEmpty(host)) {
                return false;
            }
            String lower = host.toLowerCase(Locale.US);
            return lower.equals("api.github.com")
                    || lower.equals("github.com")
                    || lower.endsWith(".githubusercontent.com");
        } catch (Exception e) {
            return false;
        }
    }

    private static void cleanupOldApks(File dir) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isFile()) {
                f.delete();
            }
        }
    }

    private static String readStreamUtf8(InputStream input) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int len;
        while ((len = input.read(buf)) != -1) {
            out.write(buf, 0, len);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void showSimpleDialog(Activity activity, String title, String message) {
        try {
            new AlertDialog.Builder(activity)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(SaragramStrings.get("ok"), null)
                    .show();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private static void dismissSafely(AlertDialog dialog) {
        if (dialog != null) {
            try {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Exception ignore) {
            }
        }
    }
}
