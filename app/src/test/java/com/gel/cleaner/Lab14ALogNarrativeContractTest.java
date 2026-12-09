package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.Assert.*;

/**
 * Source-level regression contract for *all* Lab 14A result branches.
 * Does not change the validated 14A stress engine, snapshots or sample trace.
 */
public final class Lab14ALogNarrativeContractTest {
    private static String source() throws Exception {
        Path path = Paths.get("src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        if (!Files.exists(path)) {
            path = Paths.get("app/src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        }
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    private static String range(String text, String first, String next) {
        int start = text.indexOf(first);
        assertTrue("Source anchor missing: " + first, start >= 0);
        int end = text.indexOf(next, start + first.length());
        assertTrue("Source end anchor missing: " + next, end > start);
        return text.substring(start, end);
    }

    @Test public void oneHumanConclusionWithoutParallelRecommendations() throws Exception {
        String text = source();
        String finalResult = range(text,
                "private void lab14LogStressResult(",
                "// LAB 14 — LOG SAVE (FINAL — SAFE + STRICT)");
        assertTrue(finalResult.contains("Lab14HumanVerdict.evaluate("));
        assertTrue(finalResult.contains("Συμπέρασμα για τη χρήση"));
        assertFalse(finalResult.contains("String recommendation;"));
        assertFalse(finalResult.contains("String summary;"));
        assertFalse(finalResult.contains("Πειραματική κατηγορία απόκρισης"));
        assertFalse(finalResult.contains("Αυξημένη μεταβολή τάσης"));
        assertFalse(finalResult.contains("Γρήγορη δοκιμή καταπόνησης"));
    }

    @Test public void noDuplicateSagLabelsBeforeResults() throws Exception {
        String text = source();
        String completion = range(text,
                "// FAST STRESS: The sag is reported once",
                "// PARTIAL / FULL MODE DECISION");
        assertFalse(completion.contains("Γρήγορη δοκιμή καταπόνησης"));
        assertFalse(completion.contains("Έμμεση απόκριση τάσης"));
        assertFalse(completion.contains("Διάγνωση"));
    }

    @Test public void reliabilityNeverDemandsThreeRuns() throws Exception {
        String text = source();
        String reliability = range(text, "private void lab14LogReliabilitySummary(",
                "private int getLab14RunCount()");
        assertTrue(reliability.contains("Καταγεγραμμένες έγκυρες εκτελέσεις"));
        assertTrue(reliability.contains("Έγκυρη εκτέλεση"));
        assertFalse(reliability.contains("Απαιτείται 1"));
        assertFalse(reliability.contains("Απαιτούνται 3"));
        assertFalse(reliability.contains("2 more valid runs required"));
        assertFalse(reliability.contains("1 more valid run required"));
        assertFalse(reliability.contains("Εμπιστοσύνη"));
    }

    @Test public void preserveEndpointCounterAndIntermediateSamples() throws Exception {
        String text = source();
        assertTrue(text.contains("iDoctorEngine.BatterySnapshot start = idoctor.readBatterySnapshotLab()"));
        assertTrue(text.contains("final long endMah = snapEnd.chargeNowMah"));
        assertTrue(text.contains("lab14ATrace.addSample("));
        assertTrue(text.contains("lab14ATrace.evaluate(lab14ATraceTotalMs)"));
        assertTrue(text.contains("Φόρτιση 14A (έναρξη / λήξη)"));
        assertTrue(text.contains("Μετρημένη κατανάλωση 14A"));
        assertTrue(text.contains("τα ενδιάμεσα δείγματα ελέγχουν την αξιοπιστία"));
    }

    @Test public void supportNumbersRemainDistinctFromTheVerdict() throws Exception {
        String text = source();
        String voltage = range(text, "private void lab14LogVoltageBehaviorSummary(",
                "// LAB 15 - Charging System Diagnostic");
        assertTrue(voltage.contains("Αρχική πτώση"));
        assertTrue(voltage.contains("Μέγιστη πτώση (μέτρηση)"));
        assertFalse(voltage.contains("logLabelWarnValue(gr ? \"Μέγιστη πτώση\""));
    }
}
