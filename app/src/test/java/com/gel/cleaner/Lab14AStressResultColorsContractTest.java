package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.Assert.*;

/** Lab 14A: only values receive severity colors; calculations and evidence stay intact. */
public final class Lab14AStressResultColorsContractTest {
    private static String section() throws Exception {
        Path p = Paths.get("app/src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        if (!Files.isRegularFile(p))
            p = Paths.get("src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        String all = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
        int start = all.indexOf("private void lab14LogStressResult(");
        int end = all.indexOf("private void lab14LogFinalScore(", start);
        assertTrue(start >= 0 && end > start);
        return all.substring(start, end);
    }

    @Test public void availableLowDrainIsGreenWithoutHealthDiagnosis() throws Exception {
        String s = section();
        assertTrue(s.contains("drainRate >= 200 && drainRate <= 6000"));
        assertTrue(s.contains("drainLabel = \"Low\""));
        assertTrue(s.contains("do not interpret it as a battery-health (SoH) verdict"));
        assertTrue(s.contains("logLabelOkValue(\n                    gr ? \"Ρυθμός αποφόρτισης\""));
        assertTrue(s.contains("logLabelWarnValue(\n                 gr ? \"Ρυθμός αποφόρτισης\"")
                || s.contains("logLabelWarnValue(\n                gr ? \"Ρυθμός αποφόρτισης\""));
        assertTrue(s.contains("(res.drainMah * 3600000.0) / res.durationMs"));
    }

    @Test public void recommendationIsNotDuplicatedAndIndependentCautionsRemainYellow() {
        for (String category : new String[] {"Normal", "Weak", "Critical"}) {
            Lab14HumanVerdict.Decision positive = Lab14HumanVerdict.evaluate(true,
                    category, true, false, false, false, false, false, 3f, 38f);
            Lab14HumanVerdict.Decision warning = Lab14HumanVerdict.evaluate(true,
                    category, true, false, false, false, false, true, 3f, 38f);
            assertEquals(Lab14HumanVerdict.Tone.POSITIVE, positive.tone);
            assertEquals(Lab14HumanVerdict.Tone.CAUTION, warning.tone);
        }
    }

    @Test public void singleHumanConclusionMapsAllThreeTonesWithoutParallelSummary() throws Exception {
        String s = section();
        assertFalse(s.contains("logLabelWarnValue(recLabel, recommendation)"));
        assertFalse(s.contains("logLabelOkValue(summaryLabel, summary)"));
        assertTrue(s.contains("ONE HUMAN CONCLUSION PER RUN"));
        assertEquals(Lab14HumanVerdict.Tone.NEUTRAL,
                Lab14HumanVerdict.evaluate(true, "Unknown", true, false,
                        false, false, false, false, 3f, 38f).tone);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION,
                Lab14HumanVerdict.evaluate(true, "Excellent", true, false,
                        false, false, true, false, 3f, 38f).tone);
    }
}
