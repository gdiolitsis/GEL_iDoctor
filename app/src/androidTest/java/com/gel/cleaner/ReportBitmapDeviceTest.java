package com.gel.cleaner;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ReportBitmapDeviceTest {
    private static final String TAG = "ReportBitmapQA";
    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test public void importedLogoMemoryAndRenderedPdf() throws Exception {
        File png = File.createTempFile("report-logo-", ".png", context.getCacheDir());
        Bitmap fixture = Bitmap.createBitmap(2048, 2048, Bitmap.Config.ARGB_8888);
        try {
            Canvas c = new Canvas(fixture);
            Paint p = new Paint();
            p.setColor(Color.rgb(218, 172, 65));
            c.drawRect(128, 128, 1920, 1920, p);
            p.setColor(Color.rgb(21, 35, 25));
            c.drawRect(384, 384, 1664, 1664, p);
            p.setColor(Color.argb(128, 60, 170, 90));
            c.drawRect(512, 640, 1536, 1408, p);
            try (FileOutputStream stream = new FileOutputStream(png)) {
                assertTrue(fixture.compress(Bitmap.CompressFormat.PNG, 100, stream));
            }
        } finally { fixture.recycle(); }
        try {
            byte[] originalHash = hash(png);
            Uri uri = Uri.fromFile(png);
            Bitmap before = BitmapFactory.decodeFile(png.getAbsolutePath());
            Bitmap after = ReportBitmapLoader.reportUri(context.getContentResolver(), uri);
            assertNotNull(before);
            assertNotNull(after);
            try {
                long oldBytes = before.getAllocationByteCount();
                long newBytes = after.getAllocationByteCount();
                Log.i(TAG, "PDF_BITMAP_BYTES before=" + oldBytes + " after=" + newBytes
                    + " dimensions=" + after.getWidth() + "x" + after.getHeight());
                assertTrue(after.getWidth() >= 232 && after.getHeight() >= 232);
                assertTrue("Expected at least 75% reduction of allocated bitmap bytes",
                    newBytes <= oldBytes / 4);
                comparePdf(before, after, "imported");
                Drawable preview = ReportBitmapLoader.preview(context.getContentResolver(),
                    context.getResources(), uri, 480, 480);
                assertTrue(preview instanceof BitmapDrawable);
                Bitmap previewBitmap = ((BitmapDrawable) preview).getBitmap();
                assertTrue(previewBitmap.getWidth() >= 480 && previewBitmap.getHeight() >= 480);
                Log.i(TAG, "PREVIEW_BITMAP_BYTES before=" + oldBytes
                    + " after=" + previewBitmap.getAllocationByteCount());
                assertTrue(previewBitmap.getAllocationByteCount() < oldBytes);
                Bitmap readable = previewBitmap.copy(Bitmap.Config.ARGB_8888, false);
                assertNotNull(readable);
                Bitmap beforeView = Bitmap.createScaledBitmap(before, 240, 240, true);
                Bitmap afterView = Bitmap.createScaledBitmap(readable, 240, 240, true);
                try { comparePixels(beforeView, afterView, "preview"); }
                finally { beforeView.recycle(); afterView.recycle(); readable.recycle(); }
                assertArrayEquals("Original PNG must remain byte-identical", originalHash, hash(png));
            } finally { before.recycle(); after.recycle(); }
        } finally { png.delete(); }
    }

    @Test public void bundledGelLogoRenderedPdf() throws Exception {
        Bitmap before = BitmapFactory.decodeResource(context.getResources(), R.drawable.gel_logo);
        Bitmap after = ReportBitmapLoader.reportResource(context.getResources(), R.drawable.gel_logo);
        assertNotNull(before);
        assertNotNull(after);
        try {
            Log.i(TAG, "BUNDLED_BITMAP_BYTES before=" + before.getAllocationByteCount()
                + " after=" + after.getAllocationByteCount());
            comparePdf(before, after, "bundled");
        } finally { before.recycle(); after.recycle(); }
    }

    private byte[] hash(File file) throws Exception {
        return MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file.toPath()));
    }

    private void comparePdf(Bitmap before, Bitmap after, String label) throws Exception {
        Bitmap a = renderPdf(before);
        Bitmap b = renderPdf(after);
        try { comparePixels(a, b, label + "_pdf"); }
        finally { a.recycle(); b.recycle(); }
    }

    // Same 58-point filtered logo scaling as ServiceReportActivity, isolated
    // from billing and account state; render actual PDF at 4x for comparison.
    private Bitmap renderPdf(Bitmap source) throws Exception {
        File file = File.createTempFile("report-render-", ".pdf", context.getCacheDir());
        Bitmap scaled = Bitmap.createScaledBitmap(source, 58, 58, true);
        PdfDocument doc = new PdfDocument();
        try {
            PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(64, 64, 1).create());
            page.getCanvas().drawColor(Color.WHITE);
            page.getCanvas().drawBitmap(scaled, 3, 3, null);
            doc.finishPage(page);
            try (FileOutputStream out = new FileOutputStream(file)) { doc.writeTo(out); }
        } finally {
            doc.close();
            if (scaled != source) scaled.recycle();
        }
        try (ParcelFileDescriptor fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
             PdfRenderer renderer = new PdfRenderer(fd);
             PdfRenderer.Page page = renderer.openPage(0)) {
            Bitmap result = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888);
            result.eraseColor(Color.WHITE);
            page.render(result, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            return result;
        } finally { file.delete(); }
    }

    private void comparePixels(Bitmap a, Bitmap b, String label) {
        assertEquals(a.getWidth(), b.getWidth());
        assertEquals(a.getHeight(), b.getHeight());
        long sum = 0;
        int strong = 0;
        int count = a.getWidth() * a.getHeight();
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                int p = a.getPixel(x, y), q = b.getPixel(x, y);
                int r = Math.abs(Color.red(p) - Color.red(q));
                int g = Math.abs(Color.green(p) - Color.green(q));
                int bl = Math.abs(Color.blue(p) - Color.blue(q));
                int al = Math.abs(Color.alpha(p) - Color.alpha(q));
                sum += r + g + bl + al;
                if (Math.max(Math.max(r, g), Math.max(bl, al)) > 32) strong++;
            }
        }
        double mae = sum / (4.0 * count);
        double changed = strong / (double) count;
        Log.i(TAG, label + " pixel_MAE=" + mae + " strong_change_fraction=" + changed);
        assertTrue(label + " mean error exceeds 3/255: " + mae, mae <= 3.0);
        assertTrue(label + " strong pixel differences exceed 5%: " + changed, changed <= .05);
    }
}
