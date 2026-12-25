package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

/** Lab 14A: color only the measured/observed value, without changing calculations. */
public final class Lab14AIndirectResponseValueColorContractTest {
    private static String source() throws Exception {
        Path file = Paths.get("app/src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        if (!Files.isRegularFile(file))
            file = Paths.get("src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    private static String region(String source, String begin, String end) {
        int start = source.indexOf(begin);
        int stop = source.indexOf(end, start + begin.length());
        assertTrue("Lab 14A region missing", start >= 0 && stop > start);
        return source.substring(start, stop);
    }

    @Test public void assessedSagIsNotDuplicatedInEarlyProgress() throws Exception {
        String part = region(source(), "// FAST STRESS: The sag is reported once",
                "// PARTIAL / FULL MODE DECISION");
        assertFalse(part.contains("Έμμεση απόκριση τάσης"));
        assertFalse(part.contains("Πτώση τάσης υπό φορτίο"));
        assertFalse(part.contains("logLabelOkValue("));
        assertTrue(part.contains("lab14LogStressResult()"));
    }

    @Test public void independentElectricalWarningIsEvidenceGatedAndYellow() throws Exception {
        String part = region(source(),
                "// BATTERY BEHAVIOUR — retain only independent abnormal evidence.",
                "// PARTIAL / FULL MODE DECISION");
        assertTrue(part.contains("if (res.batteryBehaviourWarning && hasSag && validDrain && !lab14_systemLimited[0])"));
        assertTrue(part.contains("logLabelWarnValue(gr ? \"Πρόσθετη ηλεκτρική ένδειξη\""));
        assertTrue(part.contains("Καταγράφηκε ασυνήθιστη συμπεριφορά"));
        assertFalse(part.contains("logLabelOkValue("));
        assertFalse(part.contains("logLabelValue("));
    }

    @Test public void voltageBehaviorSummaryKeepsPositiveAndWarningColors() throws Exception {
        String part = region(source(),
                "private void lab14LogVoltageBehaviorSummary(",
                "// LAB 15 - Charging System Diagnostic (SMART)");
        assertTrue(part.contains("logLabelOkValue(gr ? \"Συμπεριφορά\""));
        assertTrue(part.contains("logLabelWarnValue(gr ? \"Συμπεριφορά\""));
        assertTrue(part.contains("Πρώιμη πτώση με μερική σταθεροποίηση / ανάκαμψη"));
    }
}
