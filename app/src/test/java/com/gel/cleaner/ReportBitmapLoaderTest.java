package com.gel.cleaner;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ReportBitmapLoaderTest {
    @Test public void oversizedSquareRetainsFourTimesPdfLogoResolution() {
        int sample = ReportBitmapLoader.sampleSize(4096, 4096, 232, 232);
        assertEquals(16, sample);
        assertTrue(4096 / sample >= 232);
    }

    @Test public void smallOriginalIsNeverDownsampled() {
        assertEquals(1, ReportBitmapLoader.sampleSize(160, 160, 232, 232));
        assertEquals(1, ReportBitmapLoader.sampleSize(4000, 100, 232, 232));
    }

    @Test public void landscapeAndPortraitFitWithoutUndersampling() {
        assertEquals(4, ReportBitmapLoader.fitSampleSize(4000, 2000, 900, 600));
        assertEquals(4, ReportBitmapLoader.fitSampleSize(2000, 4000, 600, 900));
        assertEquals(1, ReportBitmapLoader.fitSampleSize(100, 50, 900, 600));
    }

    @Test public void invalidDimensionsDoNotCauseAnInvalidSampleFactor() {
        assertEquals(1, ReportBitmapLoader.sampleSize(-1, 2000, 232, 232));
        assertEquals(1, ReportBitmapLoader.fitSampleSize(100, 200, 0, 100));
    }

    @Test public void powerOfTwoSamplingKeepsBothAxesAboveTarget() {
        int sample = ReportBitmapLoader.sampleSize(3000, 1000, 232, 232);
        assertEquals(4, sample);
        assertTrue(3000 / sample >= 232 && 1000 / sample >= 232);
    }
}
