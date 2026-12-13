package org.telegram.saragram;

import android.content.Context;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SaragramCacheCleaner {

    public interface SizeCallback {
        void onResult(long bytes);
    }

    private SaragramCacheCleaner() {
    }

    public static void computeCacheSizeAsync(Context context, SizeCallback callback) {
        if (context == null || callback == null) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            long total = 0L;
            for (File dir : getSafeCacheDirs(context)) {
                total += dirSize(dir);
            }
            final long result = total;
            AndroidUtilities.runOnUIThread(() -> callback.onResult(result));
        });
    }

    public static final int CAT_ALL = 0;
    public static final int CAT_IMAGES = 1;
    public static final int CAT_VIDEOS = 2;
    public static final int CAT_AUDIO = 3;
    public static final int CAT_DOCS = 4;
    public static final int CAT_OLDER_7D = 5;

    public static void clearCategoryAsync(Context context, int category, SizeCallback callback) {
        if (context == null || callback == null) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            long freed = 0L;
            long cutoffMs = category == CAT_OLDER_7D ? (System.currentTimeMillis() - 7L * 24L * 3600L * 1000L) : 0L;
            for (File dir : getDirsForCategory(context, category)) {
                freed += deleteContents(dir, cutoffMs);
            }
            final long result = freed;
            AndroidUtilities.runOnUIThread(() -> callback.onResult(result));
        });
    }

    public static void showSelectiveCleanerDialog(Context context, BaseFragment fragment, Runnable onFinished) {
        if (context == null) {
            return;
        }
        CharSequence[] items = new CharSequence[]{
                SaragramStrings.get("cache_cat_images"),
                SaragramStrings.get("cache_cat_videos"),
                SaragramStrings.get("cache_cat_audio"),
                SaragramStrings.get("cache_cat_docs"),
                SaragramStrings.get("cache_cat_older_7d")
        };
        int[] cats = new int[]{CAT_IMAGES, CAT_VIDEOS, CAT_AUDIO, CAT_DOCS, CAT_OLDER_7D};
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(SaragramStrings.get("selective_cache_clean"));
        builder.setItems(items, (d, which) -> {
            clearCategoryAsync(context, cats[which], freed -> {
                String msg = freed > 0
                        ? SaragramStrings.format("cache_clean_done_fmt", AndroidUtilities.formatFileSize(freed))
                        : SaragramStrings.get("cache_already_clean");
                if (fragment != null) {
                    SaragramUi.showBulletinSafe(fragment, org.telegram.messenger.R.raw.contact_check, msg);
                }
                SaragramAccessibility.announce(msg);
                if (onFinished != null) {
                    onFinished.run();
                }
            });
        });
        builder.setNegativeButton(SaragramStrings.get("cancel"), null);
        if (fragment != null) {
            fragment.showDialog(builder.create());
        } else {
            builder.show();
        }
    }

    private static List<File> getDirsForCategory(Context context, int category) {
        if (category == CAT_ALL || category == CAT_OLDER_7D) {
            return getSafeCacheDirs(context);
        }
        List<File> dirs = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int mediaType = FileLoader.MEDIA_DIR_CACHE;
        if (category == CAT_IMAGES) {
            mediaType = FileLoader.MEDIA_DIR_IMAGE;
        } else if (category == CAT_VIDEOS) {
            mediaType = FileLoader.MEDIA_DIR_VIDEO;
        } else if (category == CAT_AUDIO) {
            mediaType = FileLoader.MEDIA_DIR_AUDIO;
        } else if (category == CAT_DOCS) {
            mediaType = FileLoader.MEDIA_DIR_DOCUMENT;
        }
        try {
            addDir(dirs, seen, FileLoader.getDirectory(mediaType));
        } catch (Throwable ignore) {
        }
        return dirs;
    }

    public static void clearCacheAsync(Context context, SizeCallback callback) {
        if (context == null || callback == null) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            long freed = 0L;
            for (File dir : getSafeCacheDirs(context)) {
                freed += deleteContents(dir, 0L);
            }
            final long result = freed;
            AndroidUtilities.runOnUIThread(() -> callback.onResult(result));
        });
    }

    private static List<File> getSafeCacheDirs(Context context) {
        List<File> dirs = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        addDir(dirs, seen, context.getCacheDir());
        addDir(dirs, seen, context.getExternalCacheDir());
        int[] mediaDirs = new int[]{
                FileLoader.MEDIA_DIR_CACHE,
                FileLoader.MEDIA_DIR_IMAGE,
                FileLoader.MEDIA_DIR_VIDEO,
                FileLoader.MEDIA_DIR_AUDIO,
                FileLoader.MEDIA_DIR_DOCUMENT
        };
        for (int type : mediaDirs) {
            try {
                addDir(dirs, seen, FileLoader.getDirectory(type));
            } catch (Throwable ignore) {
            }
        }
        return dirs;
    }

    private static void addDir(List<File> list, Set<String> seen, File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            return;
        }
        try {
            String path = dir.getCanonicalPath();
            if (seen.add(path)) {
                list.add(dir);
            }
        } catch (Exception ignore) {
        }
    }

    private static long dirSize(File file) {
        if (file == null || !file.exists()) {
            return 0L;
        }
        if (file.isFile()) {
            return isProtectedFile(file) ? 0L : file.length();
        }
        long total = 0L;
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                total += dirSize(child);
            }
        }
        return total;
    }

    private static long deleteContents(File dir, long cutoffMs) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            return 0L;
        }
        long freed = 0L;
        File[] children = dir.listFiles();
        if (children == null) {
            return 0L;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                if ("saragram_updates".equals(child.getName())) {
                    continue;
                }
                freed += deleteContents(child, cutoffMs);
                if (cutoffMs <= 0L) {
                    child.delete();
                }
            } else if (!isProtectedFile(child)) {
                if (cutoffMs > 0L && child.lastModified() > cutoffMs) {
                    continue;
                }
                long len = child.length();
                if (child.delete()) {
                    freed += len;
                }
            }
        }
        return freed;
    }

    private static boolean isProtectedFile(File file) {
        String name = file.getName();
        return ".nomedia".equals(name)
                || name.endsWith(".db")
                || name.endsWith(".db-wal")
                || name.endsWith(".db-shm")
                || name.contains("saragram_custom_font");
    }
}
