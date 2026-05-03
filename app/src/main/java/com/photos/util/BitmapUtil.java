package com.photos.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BitmapUtil {

    private static final ExecutorService executor = Executors.newFixedThreadPool(3);
    private static LruCache<String, Bitmap> cache;

    static {
        int maxKb = (int) (Runtime.getRuntime().maxMemory() / 1024 / 8);
        cache = new LruCache<String, Bitmap>(maxKb) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount() / 1024;
            }
        };
    }

    /** Copies the picked image into app-private storage and returns the absolute path. */
    public static String copyToAppStorage(Context context, Uri uri) {
        File dir = new File(context.getFilesDir(), "photos");
        if (!dir.exists()) dir.mkdirs();

        String ext = ".jpg";
        String mime = context.getContentResolver().getType(uri);
        if (mime != null && mime.contains("png")) ext = ".png";

        File dest = new File(dir, UUID.randomUUID().toString() + ext);
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(dest)) {
            if (in == null) return null;
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return dest.getAbsolutePath();
        } catch (IOException e) {
            return null;
        }
    }

    /** Loads a thumbnail asynchronously. Uses LruCache to avoid repeated disk reads. */
    public static void loadThumbnail(String filePath, int targetPx, ImageView target) {
        Bitmap cached = cache.get(filePath);
        if (cached != null) {
            target.setImageBitmap(cached);
            return;
        }
        target.setTag(filePath);
        executor.execute(() -> {
            Bitmap bmp = decodeSampled(filePath, targetPx, targetPx);
            if (bmp != null) cache.put(filePath, bmp);
            target.post(() -> {
                if (filePath.equals(target.getTag())) {
                    target.setImageBitmap(bmp);
                }
            });
        });
    }

    /** Loads a full-size image asynchronously (mild downsampling for memory safety). */
    public static void loadFullSize(String filePath, ImageView target) {
        target.setTag(filePath);
        executor.execute(() -> {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            Bitmap bmp = BitmapFactory.decodeFile(filePath, opts);
            target.post(() -> {
                if (filePath.equals(target.getTag())) {
                    target.setImageBitmap(bmp);
                }
            });
        });
    }

    private static Bitmap decodeSampled(String path, int reqW, int reqH) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, opts);

        opts.inSampleSize = computeSampleSize(opts, reqW, reqH);
        opts.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(path, opts);
    }

    private static int computeSampleSize(BitmapFactory.Options opts, int reqW, int reqH) {
        int h = opts.outHeight, w = opts.outWidth;
        int inSampleSize = 1;
        if (h > reqH || w > reqW) {
            int halfH = h / 2, halfW = w / 2;
            while (halfH / inSampleSize >= reqH && halfW / inSampleSize >= reqW) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }
}
