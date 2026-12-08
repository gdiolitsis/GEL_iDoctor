package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

/**
 * Source-level regression contract for older Android devices whose charge counter
 * is not exposed. A missing measurement must not silently skip the test or create
 * a successful diagnosis.
 */
public final class Lab14AStartupFailureContractTest {
    private static String startup() throws Exception {
        Path path = Paths.get("app/src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        if (!Files.isRegularFile(path)) {
            path = Paths.get("src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        }
        String source = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        int start = source.indexOf("private void lab14BatteryHealthStressTest_REAL()");
        int end = source.indexOf("private String lab14DisplayStressClass(", start);
        assertTrue("Lab14A start method not found", start >= 0 && end > start);
        return source.substring(start, end);
    }

    @Test public void missingSnapshotDisplaysExplicitFailureBeforeStress() throws Exception {
        String s = startup();
        int guard = s.indexOf("if (start == null)");
        assertTrue(guard >= 0);
        String failure = s.substring(guard, s.indexOf("if (start.chargeNowMah <= 0)", guard));
        assertTrue(failure.contains("Το 14Α δεν ξεκίνησε"));
        assertTrue(failure.contains("new AlertDialog.Builder(this)"));
        assertTrue(failure.contains("return;"));
        assertTrue(guard < s.indexOf("startCpuBurnLimitedThreads(startThreads)"));
    }

    @Test public void unavailableCounterFailsVisibleWithoutEstimatedReplacement() throws Exception {
        String s = startup();
        int guard = s.indexOf("if (start.chargeNowMah <= 0)");
        assertTrue(guard >= 0);
        String failure = s.substring(guard, s.indexOf("if (Float.isNaN(start.batteryTempC))", guard));
        assertTrue(failure.contains("δεν παρέχει έγκυρη τιμή"));
        assertTrue(failure.contains("no result was saved"));
        assertTrue(failure.contains("new AlertDialog.Builder(this)"));
        assertTrue(failure.contains("return;"));
        assertTrue(guard < s.indexOf("startMah = start.chargeNowMah"));
    }

    @Test public void unexpectedStartupExceptionHasStackTraceAndUserFeedback() throws Exception {
        String s = startup();
        assertTrue(s.contains("android.util.Log.e(\"GEL_LAB14A\""));
        assertTrue(s.contains("t.getClass().getSimpleName()"));
        assertTrue(s.contains("Η δοκιμή διακόπηκε λόγω εσωτερικού σφάλματος"));
        assertTrue(s.contains("lab14Running = false"));
        assertTrue(s.contains("lab14StopAllStress()"));
    }
    @Test public void advisoryContinueHandlesMissingCpuThermalSensorWithoutUnboxing() throws Exception {
        Path path = Paths.get("app/src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        if (!Files.isRegularFile(path)) {
            path = Paths.get("src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        }
        String source = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        int start = source.indexOf("private void showLab14PreTestAdvisory(");
        int end = source.indexOf("private void applyMaxBrightnessAndKeepOn(", start);
        assertTrue("Lab14A advisory method not found", start >= 0 && end > start);
        String advisory = source.substring(start, end);
        assertFalse("Nullable CPU reading must not be auto-unboxed",
                advisory.contains("float cpu = readCpuTempSafe();"));
        assertTrue("CPU reading must use nullable Float",
                advisory.contains("Float cpuReading = readCpuTempSafe();"));
        assertTrue("Unavailable CPU sensor must become NaN",
                advisory.contains("cpuReading != null ? cpuReading : Float.NaN"));
        assertTrue("Missing CPU reading must not block the valid temperature gate",
                advisory.contains("(Float.isNaN(cpu) || cpu < 60f)"));
    }

    @Test public void startupTraceMarksAllMajorStagesWithoutRemovingSafetyGates() throws Exception {
        Path path = Paths.get("app/src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        if (!Files.isRegularFile(path)) {
            path = Paths.get("src/main/java/com/gel/cleaner/ManualTestsActivity.java");
        }
        String source = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        assertTrue(source.contains("ENTRY: initiating condition-check dialog"));
        assertTrue(source.contains("CONDITIONS_ACCEPTED: preparing advisory dialog"));
        assertTrue(source.contains("ADVISORY_ACCEPTED: entering full stress startup"));
        assertTrue(source.contains("ADVISORY_RECHECK: percent="));
        assertTrue(source.contains("START_BLOCKED: charging at start"));
        assertTrue(source.contains("INITIALIZATION_READY: stress UI and worker startup follows"));
        assertTrue(source.contains("STRESS_UI_STARTED: Lab14A session initialized"));
        assertTrue(source.contains("percent >= 30 && percent <= 90"));
        assertTrue(source.contains("!charging;"));
        assertTrue(source.contains("new AlertDialog.Builder(this)"));
    }

}
