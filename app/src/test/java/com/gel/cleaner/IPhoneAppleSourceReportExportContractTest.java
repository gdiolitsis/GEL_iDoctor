package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.Assert.*;

/**
 * Provenance-tagged iPhone lab lines must survive the PDF export. This is static wiring QA, not a claim that Android printed a PDF.
 */
public final class IPhoneAppleSourceReportExportContractTest {
    private static String source(String filename) throws Exception {
        Path p = Paths.get("app/src/main/java/com/gel/cleaner/" + filename);
        if (!Files.isRegularFile(p))
            p = Paths.get("src/main/java/com/gel/cleaner/" + filename);
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    @Test public void originalAppleUrlsAndPublishedReportsReachServiceLog() throws Exception {
        String labs = source("IPhoneLabsActivity.java");
        assertTrue(labs.contains("GELServiceLog.iPhoneInfoValue(l, v, \"#87CEFA\")"));
        assertTrue(labs.contains("relatedApple.sourceUrl"));
        assertTrue(labs.contains("caseRecord.sourceUrl"));
        assertTrue(labs.contains("IPhonePanicRepairEvidenceReview.assessExact("));
        assertTrue(labs.contains("getAssets().open(IPhonePanicRepairKnowledgeBase.ASSET)"));
        assertTrue(labs.contains("Intent(this, ServiceReportActivity.class)"));
    }

    @Test public void TXTPrintMeasuresWidthAndReappliesOriginalValueColors() throws Exception {
        String report = source("ServiceReportActivity.java");
        // Both remote and local reports use the same PDF renderer.
        // The local path must still read the original GELServiceLog.
        assertTrue(report.contains("String text = reportSourceText();"));
        assertTrue(report.contains("GELServiceLog.getAll();"));
        assertTrue(report.contains("private String reportSourceText()"));
        assertTrue(report.contains("GELServiceLog.getPdfRows()"));
        assertTrue(report.contains("GELPdfMeasuredLineWrap.split(sub,"));
        assertTrue(report.contains("piece -> textPaint.measureText(piece)"));
        assertTrue(report.contains("sourceValueAt - fragment.start"));
        assertTrue(report.contains("fragment.end > sourceValueAt"));
        assertTrue(report.contains("drawLineWithColoredEmoji(canvas, fragment.text"));
        assertTrue(report.contains("PAGE_WIDTH - 2f * marginX - 18f"));
        assertTrue(report.contains("pdfValuePrintColor(matchedRow.valueColor)"));
    }

}
