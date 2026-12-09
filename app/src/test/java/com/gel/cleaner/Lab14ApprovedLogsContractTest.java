package com.gel.cleaner;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.Test;
import static org.junit.Assert.*;

/** Source-level contracts for the user-approved Lab 14A report policy. */
public final class Lab14ApprovedLogsContractTest {
    private static String source(String name) throws Exception {
        Path p = Paths.get("app/src/main/java/com/gel/cleaner/" + name);
        if (!Files.isRegularFile(p))
            p = Paths.get("src/main/java/com/gel/cleaner/" + name);
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    @Test public void noInferredBatterySwellingInLiveStress() throws Exception {
        String s = source("ManualTestsActivity.java");
        assertFalse(s.contains("detectSwellingSmart("));
        assertFalse(s.contains("swellingScore"));
        assertFalse(s.contains(".putBoolean(\"lab14_stress_proxy_flag\""));
        assertTrue(s.contains(".remove(\"lab14_stress_proxy_flag\")"));
    }

    @Test public void incompleteRecoveryIsNeutralAndExplained() throws Exception {
        String s = source("ManualTestsActivity.java");
        assertTrue(s.contains("Μη αξιολογήσιμη μέτρηση"));
        assertTrue(s.contains("Αγνόησε το αποτέλεσμα της συγκεκριμένης μέτρησης"));
        assertFalse(s.contains("Απαιτούνται 3 έγκυρες εκτελέσεις"));
    }

    @Test public void androidEmergencyStopsStressInBothPhases() throws Exception {
        String s = source("ManualTestsActivity.java");
        assertTrue(s.contains("THERMAL_STATUS_EMERGENCY"));
        assertTrue(s.contains("lab14AbortOnEmergencyThermalStatus()"));
        assertTrue(s.contains("if (lab14AbortOnEmergencyThermalStatus()) return;"));
        assertTrue(s.contains("if (lab14AbortOnEmergencyThermalStatus()) {"));
        assertTrue(s.contains("stopAllStressSafe();"));
        assertTrue(s.contains("lab14_last_android_thermal_abort_elapsed"));
    }

    @Test public void recentLab14EmergencyCanAffectLab27WithoutSeverePenalty() throws Exception {
        String activity = source("ManualTestsActivity.java");
        String drivers = source("Lab27GradeDrivers.java");
        assertTrue(activity.contains("recentLab14ThermalAbort"));
        assertTrue(activity.contains("lab27EffectiveThermalStatus"));
        assertTrue(activity.contains("nowElapsedForThermal - lab14AbortElapsed"));
        assertTrue(drivers.contains("osThermalStatus >= 4"));
        assertFalse(drivers.contains("osThermalStatus >= Lab16ThermalCorrelation.OS_SEVERE"));
    }

    @Test public void largeNoncriticalThermalRiseMayBeGreen() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(
                true, "Normal", true, false,
                false, false, false, false, 9.0f, 35.0f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("δεν έφτασε σε κρίσιμα επίπεδα"));
    }
}
