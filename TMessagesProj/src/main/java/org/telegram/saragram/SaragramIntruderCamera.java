package org.telegram.saragram;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.MediaStore;
import android.util.Size;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import org.telegram.messenger.ApplicationLoader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Silent front-camera Camera2 capture for the opt-in Intruder Trap (Feature #32).
 * Captures a single JPEG frame after the configured failed PIN count and saves it directly
 * to the device Gallery under Pictures/Saragram/Intruder.
 */
public final class SaragramIntruderCamera {

    public interface Callback {
        void onCaptured(String savedFileName);
    }

    private static final AtomicBoolean CAPTURING = new AtomicBoolean(false);

    private SaragramIntruderCamera() {
    }

    public static boolean hasCameraPermission(Context context) {
        Context ctx = context != null ? context : ApplicationLoader.applicationContext;
        if (ctx == null) return false;
        return ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    public static void captureSilentSelfieIfEnabled(Context context, Callback callback) {
        if (!SaragramConfig.isIntruderLogEnabled() || !SaragramConfig.isIntruderSelfieEnabled()) {
            return;
        }
        final Context appCtx = context != null ? context.getApplicationContext() : ApplicationLoader.applicationContext;
        if (appCtx == null || !hasCameraPermission(appCtx)) {
            return;
        }
        if (!CAPTURING.compareAndSet(false, true)) {
            return;
        }

        HandlerThread thread = null;
        try {
            final CameraManager manager = (CameraManager) appCtx.getSystemService(Context.CAMERA_SERVICE);
            if (manager == null) {
                CAPTURING.set(false);
                return;
            }
            String frontId = null;
            int sensorOrientation = 270;
            Size bestSize = new Size(640, 480);

            for (String id : manager.getCameraIdList()) {
                CameraCharacteristics chars = manager.getCameraCharacteristics(id);
                Integer facing = chars.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT) {
                    frontId = id;
                    Integer ori = chars.get(CameraCharacteristics.SENSOR_ORIENTATION);
                    if (ori != null) sensorOrientation = ori;
                    StreamConfigurationMap map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                    if (map != null) {
                        Size[] sizes = map.getOutputSizes(ImageFormat.JPEG);
                        if (sizes != null && sizes.length > 0) {
                            bestSize = pickReasonableSize(sizes);
                        }
                    }
                    break;
                }
            }
            if (frontId == null) {
                CAPTURING.set(false);
                return;
            }

            thread = new HandlerThread("SaragramIntruderCam");
            thread.start();
            final HandlerThread finalThread = thread;
            final Handler handler = new Handler(finalThread.getLooper());
            final int finalOrientation = sensorOrientation;
            final ImageReader reader = ImageReader.newInstance(bestSize.getWidth(), bestSize.getHeight(), ImageFormat.JPEG, 2);

            final CameraDevice[] deviceHolder = new CameraDevice[1];
            final CameraCaptureSession[] sessionHolder = new CameraCaptureSession[1];
            final AtomicBoolean finished = new AtomicBoolean(false);

            final Runnable cleanup = () -> {
                if (!finished.compareAndSet(false, true)) return;
                try { if (sessionHolder[0] != null) sessionHolder[0].close(); } catch (Throwable ignore) {}
                try { if (deviceHolder[0] != null) deviceHolder[0].close(); } catch (Throwable ignore) {}
                try { reader.close(); } catch (Throwable ignore) {}
                try { finalThread.quitSafely(); } catch (Throwable ignore) {}
                CAPTURING.set(false);
            };

            // Hard safety timeout so camera hardware is never held longer than 8 seconds
            handler.postDelayed(cleanup, 8000L);

            reader.setOnImageAvailableListener(r -> {
                Image img = null;
                try {
                    img = r.acquireLatestImage();
                    if (img != null && img.getPlanes() != null && img.getPlanes().length > 0) {
                        ByteBuffer buf = img.getPlanes()[0].getBuffer();
                        byte[] bytes = new byte[buf.remaining()];
                        buf.get(bytes);
                        String savedName = saveJpegToGallery(appCtx, bytes);
                        if (savedName != null && callback != null) {
                            callback.onCaptured(savedName);
                        }
                    }
                } catch (Throwable ignore) {
                } finally {
                    if (img != null) {
                        try { img.close(); } catch (Throwable ignore) {}
                    }
                    cleanup.run();
                }
            }, handler);

            manager.openCamera(frontId, new CameraDevice.StateCallback() {
                @Override
                public void onOpened(@NonNull CameraDevice camera) {
                    deviceHolder[0] = camera;
                    try {
                        camera.createCaptureSession(Collections.singletonList(reader.getSurface()), new CameraCaptureSession.StateCallback() {
                            @Override
                            public void onConfigured(@NonNull CameraCaptureSession session) {
                                sessionHolder[0] = session;
                                try {
                                    CaptureRequest.Builder req = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
                                    req.addTarget(reader.getSurface());
                                    req.set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO);
                                    req.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON);
                                    req.set(CaptureRequest.CONTROL_AWB_MODE, CaptureRequest.CONTROL_AWB_MODE_AUTO);
                                    req.set(CaptureRequest.JPEG_ORIENTATION, finalOrientation);
                                    req.set(CaptureRequest.JPEG_QUALITY, (byte) 88);
                                    session.capture(req.build(), null, handler);
                                } catch (Throwable ignore) {
                                    cleanup.run();
                                }
                            }

                            @Override
                            public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                                cleanup.run();
                            }
                        }, handler);
                    } catch (Throwable ignore) {
                        cleanup.run();
                    }
                }

                @Override
                public void onDisconnected(@NonNull CameraDevice camera) {
                    cleanup.run();
                }

                @Override
                public void onError(@NonNull CameraDevice camera, int error) {
                    cleanup.run();
                }
            }, handler);
        } catch (CameraAccessException | SecurityException | RuntimeException e) {
            if (thread != null) {
                try { thread.quitSafely(); } catch (Throwable ignore) {}
            }
            CAPTURING.set(false);
        }
    }

    private static Size pickReasonableSize(Size[] sizes) {
        Size best = sizes[0];
        int bestDiff = Integer.MAX_VALUE;
        for (Size s : sizes) {
            int maxDim = Math.max(s.getWidth(), s.getHeight());
            if (maxDim >= 640 && maxDim <= 1440) {
                int diff = Math.abs(maxDim - 960);
                if (diff < bestDiff) {
                    bestDiff = diff;
                    best = s;
                }
            }
        }
        return best;
    }

    private static String saveJpegToGallery(Context context, byte[] jpegBytes) {
        if (context == null || jpegBytes == null || jpegBytes.length < 256) {
            return null;
        }
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String fileName = "Saragram_Intruder_" + ts + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Saragram/Intruder");
                values.put(MediaStore.Images.Media.IS_PENDING, 1);
                Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return null;
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) return null;
                    out.write(jpegBytes);
                    out.flush();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.Images.Media.IS_PENDING, 0);
                resolver.update(uri, done, null, null);
                return fileName;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Saragram/Intruder");
                if (!dir.exists()) dir.mkdirs();
                File outFile = new File(dir, fileName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    fos.write(jpegBytes);
                    fos.flush();
                }
                MediaScannerConnection.scanFile(context, new String[]{outFile.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
                return fileName;
            }
        } catch (Throwable ignore) {
            return null;
        }
    }
}
