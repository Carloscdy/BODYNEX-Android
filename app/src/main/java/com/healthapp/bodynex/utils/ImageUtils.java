package com.healthapp.bodynex.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.util.Base64;

import java.io.ByteArrayOutputStream;

public class ImageUtils {

    private static final int MAX_SIZE = 400;   // px on the longest side
    private static final int QUALITY = 70;     // JPEG quality

    /** Scale down, compress to JPEG, return Base64 (no wrapping). */
    public static String toBase64(Bitmap src) {
        Bitmap scaled = scale(src);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, QUALITY, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    public static Bitmap fromBase64(String base64) {
        try {
            byte[] bytes = Base64.decode(base64, Base64.NO_WRAP);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap scale(Bitmap src) {
        int w = src.getWidth(), h = src.getHeight();
        if (w <= MAX_SIZE && h <= MAX_SIZE) return src;
        float ratio = Math.min((float) MAX_SIZE / w, (float) MAX_SIZE / h);
        Matrix m = new Matrix();
        m.postScale(ratio, ratio);
        return Bitmap.createBitmap(src, 0, 0, w, h, m, true);
    }
}
