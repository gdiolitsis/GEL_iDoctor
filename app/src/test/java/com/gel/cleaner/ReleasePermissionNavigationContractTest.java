package com.gel.cleaner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

/** Release lint repairs preserve explicit evidence gates and navigation routes. */
public final class ReleasePermissionNavigationContractTest {
    private static String src(String path) throws Exception {
        Path p = Paths.get("src/main", path);
        if (!Files.isRegularFile(p)) p = Paths.get("app/src/main", path);
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }
    private static String java(String name) throws Exception {
        return src("java/com/gel/cleaner/" + name + ".java");
    }
    @Test public void api26And27NeverCallApi28SignalOrApi29Downloads() throws Exception {
        String peripherals = java("DeviceInfoPeripheralsActivity");
        assertEquals(2, peripherals.split("tm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P", -1).length - 1);
        assertTrue(java("iDoctorEngine").contains("if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {\n                    SignalStrength ss"));
        String report = java("ServiceReportActivity");
        assertTrue(report.contains("if (android.os.Build.VERSION.SDK_INT < 29)\n        return saveLegacyPdfToDownloads"));
        assertTrue(report.contains("checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)"));
        assertTrue(report.contains("resolver.delete(uri, null, null)"));
    }
    @Test public void permissionDenialCannotClaimValidCaptureOrCompleteHistory() throws Exception {
        String manual = java("ManualTestsActivity");
        assertTrue(manual.contains("if (r == null || !r.audioRecordStarted)"));
        assertTrue(manual.contains("NOT MEASURED — acoustic capture unavailable"));
        assertTrue(manual.contains("lab13ConnectionEvidenceUnavailable = true;"));
        assertTrue(manual.contains("Monitoring stopped without a stability verdict."));
        assertTrue(manual.contains("capturedBytes = 0L; // No valid confirmation if access is revoked."));
        assertTrue(manual.contains("No microphone evidence. Preserve the speaker-only fallback"));
        assertTrue(manual.contains("if (!allowed) throw new SecurityException"));
        assertTrue(manual.contains("Permission may be revoked; leave coverage incomplete."));
        assertTrue(java("MicDiagnosticEngine").contains("errorResult(micType, \"Microphone permission unavailable\")"));
        assertTrue(java("OptimizerMiniScheduler").contains("android.Manifest.permission.POST_NOTIFICATIONS"));
    }
    @Test public void backGesturesUseExistingCompletionPathsAndRestartIsExplicit() throws Exception {
        assertTrue(java("DisplayProTestActivity").contains("handleOnBackPressed() { safeCancel(); }"));
        assertTrue(java("EssentialHardwareChecksActivity").contains("handleOnBackPressed() { finishWithResults(); }"));
        String manual = java("ManualTestsActivity");
        assertTrue(manual.contains("handleDiagnosticBack();"));
        assertTrue(manual.contains("getOnBackPressedDispatcher().onBackPressed()"));
        String main = java("MainActivity");
        assertFalse(main.contains("Intent i = getIntent();"));
        assertTrue(main.contains("new Intent(MainActivity.this, MainActivity.class)"));
    }
    @Test public void connectivityReferencesBelongToPeripheralsLayout() throws Exception {
        assertTrue(src("res/layout/activity_device_info_peripherals.xml").contains("@+id/txtConnectivityContent"));
        assertFalse(src("res/layout/activity_device_info_internal.xml").contains("@+id/txtConnectivityContent"));
        String internal = java("DeviceInfoInternalActivity");
        assertFalse(internal.contains("findViewById(R.id.txtConnectivityContent)"));
        assertFalse(internal.contains("findViewById(R.id.iconConnectivityToggle)"));
    }
}
