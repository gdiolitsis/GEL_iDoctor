package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.Assert.*;

/** Guards the single PDF export and the saved report picker. */
public final class ServiceReportExportContractTest {
    private static String source() throws Exception {
        Path p = Paths.get("app/src/main/java/com/gel/cleaner/ServiceReportActivity.java");
        if (!Files.isRegularFile(p))
            p = Paths.get("src/main/java/com/gel/cleaner/ServiceReportActivity.java");
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    @Test public void singleCenteredExportSavesAndSharesTheGeneratedPdf() throws Exception {
        String t = source();
        assertTrue(t.contains("root.addView(btnTxt, exportParams)"));
        assertTrue(t.contains("exportParams.gravity = Gravity.CENTER_HORIZONTAL"));
        assertTrue(t.contains("btnTxt.setOnClickListener(v -> beginReportExport())"));
        assertFalse(t.contains("btnHtml"));
        assertFalse(t.contains("exportHtmlPdf"));
        assertTrue(t.contains("showReportPdfPreview(bos.toByteArray(), identity);"));
        int saveButton = t.indexOf("dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener",
                t.indexOf("private void showReportPdfPreview("));
        int save = t.indexOf("uri = savePdfToDownloads(pdfName, data);", saveButton);
        int credit = t.indexOf("consumeSingleReportCreditIfNeeded();", save);
        assertTrue(saveButton >= 0 && save > saveButton && credit > save);
        assertTrue(t.contains("presentPdf(uri);"));
        assertTrue(t.contains("new ActivityResultContracts.OpenDocument()"));
        assertTrue(t.contains("if (uri != null) sharePdf(uri);"));
    }

    @Test public void emptyLocalReportOffersFileSharingBeforeReportPurchase() throws Exception {
        String t = source();
        int start = t.indexOf("private void beginReportExport()");
        int emptyOptions = t.indexOf("showEmptyReportOptionsDialog(true);", start);
        int purchase = t.indexOf("showPersonalisedReportPurchaseDialog();", start);
        assertTrue(start >= 0 && emptyOptions > start && emptyOptions < purchase);
        int dialog = t.indexOf("private void showEmptyReportOptionsDialog(boolean needsBlankFormSetup)");
        int share = t.indexOf("shareSaved.setOnClickListener", dialog);
        int release = t.indexOf("finishSingleReport(false);", share);
        int pick = t.indexOf("pickSavedReportPdf();", share);
        assertTrue(dialog >= 0 && share > dialog && release > share && pick > release);
    }
}
