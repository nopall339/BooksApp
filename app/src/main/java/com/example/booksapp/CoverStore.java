package com.example.booksapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Menyalin gambar cover pilihan user ke penyimpanan aplikasi (diperkecil supaya hemat ruang). */
public final class CoverStore {

    private static final int MAX_SIZE = 1024;

    private CoverStore() { }

    /** Mengembalikan path file cover yang disimpan, atau null kalau gagal. */
    public static String saveFromUri(Context context, Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                BitmapFactory.decodeStream(in, null, bounds);
            }

            int sample = 1;
            int longest = Math.max(bounds.outWidth, bounds.outHeight);
            while (longest / sample > MAX_SIZE) sample *= 2;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bmp;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) return null;
                bmp = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bmp == null) return null;

            int degrees = 0;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    ExifInterface exif = new ExifInterface(in);
                    int o = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL);
                    if (o == ExifInterface.ORIENTATION_ROTATE_90) degrees = 90;
                    else if (o == ExifInterface.ORIENTATION_ROTATE_180) degrees = 180;
                    else if (o == ExifInterface.ORIENTATION_ROTATE_270) degrees = 270;
                }
            } catch (Exception ignored) {
                // tanpa info rotasi: pakai gambar apa adanya
            }
            if (degrees != 0) {
                Matrix m = new Matrix();
                m.postRotate(degrees);
                Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                if (rotated != bmp) bmp.recycle();
                bmp = rotated;
            }

            File dir = new File(context.getFilesDir(), "covers");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File out = new File(dir, "cover_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            }
            bmp.recycle();
            return out.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public static void delete(String path) {
        if (path == null || path.isEmpty()) return;
        File f = new File(path);
        if (f.exists()) //noinspection ResultOfMethodCallIgnored
            f.delete();
    }
}
