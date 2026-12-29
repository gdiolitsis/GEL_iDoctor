package com.gel.cleaner;

import android.content.ContentResolver;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;

import java.io.IOException;
import java.io.InputStream;

/** Decode only the resolution needed for report branding; never modify the source. */
final class ReportBitmapLoader {
    // The existing PDF logo occupies 58 x 58 points. Retain up to 4x
    // resolution in each axis before the existing filtered rendering step.
    static final int PDF_LOGO_PIXELS = 232;

    private ReportBitmapLoader() {}

    static int sampleSize(int width, int height, int requestedWidth, int requestedHeight) {
        if (width <= 0 || height <= 0 || requestedWidth <= 0 || requestedHeight <= 0) return 1;
        int minWidth = Math.min(width, requestedWidth);
        int minHeight = Math.min(height, requestedHeight);
        int sample = 1;
        while (sample <= Integer.MAX_VALUE / 2
                && width / (sample * 2) >= minWidth
                && height / (sample * 2) >= minHeight) {
            sample *= 2;
        }
        return sample;
    }

    /** FIT_CENTER: sample proportionally, retaining all pixels needed by the displayed image. */
    static int fitSampleSize(int width, int height, int boxWidth, int boxHeight) {
        if (width <= 0 || height <= 0 || boxWidth <= 0 || boxHeight <= 0) return 1;
        double scale = Math.min(1d, Math.min((double) boxWidth / width, (double) boxHeight / height));
        int requestedWidth = Math.max(1, (int) Math.ceil(width * scale));
        int requestedHeight = Math.max(1, (int) Math.ceil(height * scale));
        return sampleSize(width, height, requestedWidth, requestedHeight);
    }

    /**
     * The bundled mark has fine gold lettering. Subsampling before the final
     * filter changed the rendered PDF on the device quality gate. Keep the
     * original decode and exact original 58x58 filtering, but retain only the
     * tiny final bitmap, allocated lazily on the first PDF export.
     */
    static Bitmap reportResource(Resources resources, int resourceId) {
        Bitmap original = BitmapFactory.decodeResource(resources, resourceId);
        if (original == null) return null;
        Bitmap result = null;
        try {
            result = Bitmap.createScaledBitmap(original, 58, 58, true);
            return result;
        } finally {
            if (result != original) original.recycle();
        }
    }

    static Bitmap reportUri(ContentResolver resolver, Uri uri) throws IOException {
        return decodeUri(resolver, uri, PDF_LOGO_PIXELS, PDF_LOGO_PIXELS, false);
    }

    private static Bitmap decodeUri(ContentResolver resolver, Uri uri,
                                    int width, int height, boolean fit) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = resolver.openInputStream(uri)) {
            if (input == null) return null;
            BitmapFactory.decodeStream(input, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = fit
                ? fitSampleSize(bounds.outWidth, bounds.outHeight, width, height)
                : sampleSize(bounds.outWidth, bounds.outHeight, width, height);
        // A content provider stream is not necessarily seekable. Reopen it.
        try (InputStream input = resolver.openInputStream(uri)) {
            return input == null ? null : BitmapFactory.decodeStream(input, null, options);
        }
    }

    static Drawable preview(ContentResolver resolver, Resources resources, Uri uri,
                            int width, int height) throws IOException {
        if (Build.VERSION.SDK_INT >= 28) {
            // Preserve the framework's URI preview orientation and drawable behavior.
            return ImageDecoder.decodeDrawable(ImageDecoder.createSource(resolver, uri),
                    (decoder, info, source) -> decoder.setTargetSampleSize(
                            fitSampleSize(info.getSize().getWidth(), info.getSize().getHeight(),
                                    width, height)));
        }
        Bitmap bitmap = decodeUri(resolver, uri, width, height, true);
        return bitmap == null ? null : new BitmapDrawable(resources, bitmap);
    }
}
