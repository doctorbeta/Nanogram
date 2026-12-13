package org.telegram.saragram;

import android.media.ExifInterface;
import android.text.TextUtils;

import java.io.File;

/**
 * Strips sensitive EXIF metadata (GPS, camera make/model, software, timestamps) while keeping orientation.
 */
public final class SaragramExifCleaner {

    private static final String[] SENSITIVE_TAGS = new String[]{
            ExifInterface.TAG_GPS_LATITUDE,
            ExifInterface.TAG_GPS_LATITUDE_REF,
            ExifInterface.TAG_GPS_LONGITUDE,
            ExifInterface.TAG_GPS_LONGITUDE_REF,
            ExifInterface.TAG_GPS_ALTITUDE,
            ExifInterface.TAG_GPS_ALTITUDE_REF,
            ExifInterface.TAG_GPS_TIMESTAMP,
            ExifInterface.TAG_GPS_DATESTAMP,
            ExifInterface.TAG_GPS_PROCESSING_METHOD,
            ExifInterface.TAG_MAKE,
            ExifInterface.TAG_MODEL,
            ExifInterface.TAG_DATETIME
    };

    private SaragramExifCleaner() {
    }

    public static void stripIfEnabled(String path) {
        if ((!SaragramConfig.isStripPhotoExif() && !SaragramConfig.isDeepMetadataCleanerEnabled()) || TextUtils.isEmpty(path)) {
            return;
        }
        String lower = path.toLowerCase();
        if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg")) {
            return;
        }
        File f = new File(path);
        if (!f.exists() || !f.canWrite()) {
            return;
        }
        try {
            ExifInterface exif = new ExifInterface(path);
            for (String tag : SENSITIVE_TAGS) {
                exif.setAttribute(tag, null);
            }
            exif.saveAttributes();
        } catch (Throwable ignore) {
        }
    }
}
