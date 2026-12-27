package com.gel.cleaner;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.Test;
import static org.junit.Assert.*;

public final class FieldResponseContractTest {
    private static String source(String name) throws Exception {
        Path path = Paths.get("app/src/main/java/com/gel/cleaner", name);
        if (!Files.isRegularFile(path)) path = Paths.get("src/main/java/com/gel/cleaner", name);
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    @Test public void proximityHasIndependentReportAndManualConfirmation() throws Exception {
        String proximity = source("ProximityCheckActivity.java");
        assertTrue(proximity.contains("SENSOR DOES NOT RESPOND"));
        assertTrue(proximity.contains("Intent.ACTION_DIAL"));
        assertFalse(proximity.contains("Intent.ACTION_CALL"));
        assertTrue(proximity.contains("confirmCallResult(true)"));
        assertTrue(proximity.contains("confirmCallResult(false)"));
        assertTrue(proximity.contains("Lab7CheckEvidence.NO_RESPONSE"));
        assertTrue(proximity.contains("Lab7CheckEvidence.NOT_AVAILABLE"));
        assertTrue(proximity.contains("stopAutomatic()"));
        String rotation = source("RotationCheckActivity.java");
        assertTrue(rotation.contains("SENSOR DOES NOT RESPOND"));
        assertTrue(rotation.contains("Lab7CheckEvidence.NO_RESPONSE"));
        assertTrue(rotation.contains("RESULT_FIRST_USER"));
    }

    @Test public void measuredSuccessStaysOnItsOwnScreenUntilExplicitAction() throws Exception {
        String rotation = source("RotationCheckActivity.java");
        String rotationCallback = rotation.substring(rotation.indexOf("public void onSensorChanged"),
                rotation.indexOf("public void onAccuracyChanged"));
        assertTrue(rotationCallback.contains("showSuccess();"));
        assertFalse(rotationCallback.contains("finishWith("));
        assertTrue(rotation.contains("if (measured) finishWith(RESULT_OK)"));
        assertTrue(rotation.contains("rotation_measured"));
        assertTrue(rotation.contains("1/2: Rotation check"));
        String proximity = source("ProximityCheckActivity.java");
        String proximityCallback = proximity.substring(proximity.indexOf("public void onSensorChanged"),
                proximity.indexOf("public void onAccuracyChanged"));
        assertTrue(proximityCallback.contains("showOutcome(RESULT_OK);"));
        assertFalse(proximityCallback.contains("finishWith("));
        assertTrue(proximity.contains("if (pendingResult != Lab7CheckEvidence.PENDING) finishWith(pendingResult)"));
        assertTrue(proximity.contains("proximity_pending_result"));
        assertTrue(proximity.contains("2/2: Proximity sensor"));
        assertTrue(proximity.contains("OPTIONAL CALL TEST\", 0xFFFFD700"));
        assertTrue(proximity.contains("stopAutomatic();"));
        assertFalse(Lab7CheckEvidence.proximityVerified(Lab7CheckEvidence.PENDING));
    }

    @Test public void responseIsReportedWithoutFalseCertificationSuccess() throws Exception {
        String manual = source("ManualTestsActivity.java");
        assertTrue(manual.contains("remove(\"lab27_required_wall_7\")"));
        assertTrue(manual.contains("Lab7CheckEvidence.proximityVerified(resultCode) && lab7RotationVerified"));
        assertTrue(manual.contains("User report — not an automatic sensor measurement."));
        assertTrue(manual.contains("No response reported in the test — not proof of a fault"));
        assertTrue(manual.contains("User reported failure during a real call — recheck required"));
        assertTrue(manual.contains("TouchGridTestActivity.RESULT_NO_RESPONSE"));
        assertTrue(manual.contains("PinchZoomTestActivity.RESULT_NO_RESPONSE"));
        assertTrue(manual.contains("EssentialHardwareChecksActivity.USER_NO_RESPONSE"));
        assertFalse(Lab9CertificationEvidence.GRADED.contains("lab9_live_nfc"));
    }

    @Test public void similarEventDrivenChecksExposeDistinctReportFromSkip() throws Exception {
        assertTrue(source("TouchGridTestActivity.java").contains("TOUCH DOES NOT RESPOND"));
        assertTrue(source("PinchZoomTestActivity.java").contains("DOES NOT RESPOND"));
        String lab9 = source("EssentialHardwareChecksActivity.java");
        assertTrue(lab9.contains("NFC DOES NOT RESPOND"));
        assertTrue(lab9.contains("REPORT FAILURE AFTER RETEST"));
    }
}
