package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.Assert.*;

/** Source-level regression protection for v58 iPhone single-log PDF QA. */
public final class IPhonePdfFinalPolishContractTest {
    private static String source(String filename) throws Exception {
        Path p=Paths.get("app/src/main/java/com/gel/cleaner/"+filename);
        if (!Files.isRegularFile(p)) p=Paths.get("src/main/java/com/gel/cleaner/"+filename);
        return new String(Files.readAllBytes(p),StandardCharsets.UTF_8);
    }
    private static String part(String s,String a,String b) {
        int i=s.indexOf(a),j=s.indexOf(b,i+a.length());
        assertTrue("Missing boundaries: "+a,i>=0&&j>i);
        return s.substring(i,j);
    }

    @Test public void unknownBoardIsNeutralButKnownBoardStillPositive() throws Exception {
        String i=source("IPhoneLabsActivity.java");
        String importSection=part(i,"private void openPanicLogPicker()","// LAB 1 — PANIC LOG ANALYZER");
        assertTrue(importSection.contains("\"Unknown\".equalsIgnoreCase(board.trim())"));
        assertTrue(importSection.contains("logLabelValue(\"Board ID:\", safe(board))"));
        assertTrue(importSection.contains("logLabelOkValue(\"Board ID:\", safe(board))"));
        assertTrue(importSection.contains("if (board == null || board.trim().isEmpty()"));
    }

    @Test public void oneRecordCannotBeCalledFullComparison() throws Exception {
        String i=source("IPhoneLabsActivity.java");
        String all=part(i,"private void runAllAppleDiagnostics()","private void disablePanicGuideForever()");
        assertTrue(all.contains("if (comparableLogs >= 2)"));
        assertTrue(all.contains("Η ανάλυση του διαθέσιμου panic log ολοκληρώθηκε."));
        assertTrue(all.contains("Τα συγκριτικά Labs 4–5 δεν εκτελέστηκαν"));
        assertTrue(all.contains("Ο πλήρης έλεγχος ολοκληρώθηκε."));
        assertTrue(all.contains("runFinalServiceRecommendationLab();"));
    }

    @Test public void labsFourAndFiveExplicitlyReportInsufficientSample() throws Exception {
        String i=source("IPhoneLabsActivity.java");
        String combined=part(i,"private void runPanicFrequencyLab()","private void runRecurringDomainLab()");
        assertTrue(combined.contains("Το Lab 4 δεν εκτελέστηκε:"));
        assertTrue(combined.contains("countSupportedPanicBlocks(blocks) <= 1"));
        assertTrue(combined.contains("crashCount.put(type,"));
        assertTrue(combined.contains("domainCount.put(domain,"));
        String recurring=part(i,"private void runRecurringDomainLab()",
                "private void runFinalServiceRecommendationLab()");
        assertTrue(recurring.contains("Το Lab 5 δεν εκτελέστηκε:"));
        assertTrue(i.contains("DEMO finished: no simulated results were stored"));
    }

    @Test public void reportIdentifiesHostInsteadOfClaimingToBeIPhone() throws Exception {
        String s=part(source("ServiceReportActivity.java"),
                "private int drawReportHeader(", "private void drawPageFooter(");
        assertTrue(s.contains("String deviceLine = (remoteSessionId == null"));
        assertTrue(s.contains("\"Host / Συσκευή GEL: \""));
        assertTrue(s.contains("\"Technician host / Συσκευή τεχνικού: \""));
        assertTrue(s.contains("String osLine = \"Host Android / Android GEL: \""));
        assertTrue(s.contains("android.os.Build.MANUFACTURER"));
        assertTrue(s.contains("android.os.Build.MODEL"));
    }

    @Test public void printSignaturesAreCompactAndStayTogether() throws Exception {
        String s=part(source("ServiceReportActivity.java"),
                "private void exportTxtToPdf()", "private void cancelReportAuthorisationTimeout()");
        String signing=part(s, "if (y > PAGE_HEIGHT - 160)", "ByteArrayOutputStream bos");
        int pageBreak=signing.indexOf("page = startPage(pdf, ++pageNum);");
        int technician=signing.indexOf("Technician Name / Όνομα τεχνικού");
        int customer=signing.indexOf("Customer Name / Όνομα πελάτη");
        int date=signing.indexOf("Date / Ημερομηνία");
        int footer=signing.lastIndexOf("drawPageFooter(canvas, pageNum)");
        assertTrue(pageBreak >= 0 && technician > pageBreak && customer > technician
                && date > customer && footer > date);
        assertTrue(signing.indexOf("startPage(", pageBreak + "page = startPage(".length()) < 0);
        assertTrue(signing.contains("int yRight = y - 30;"));
    }
}
