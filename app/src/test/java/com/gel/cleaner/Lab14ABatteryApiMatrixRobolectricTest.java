package com.gel.cleaner;

import android.content.Context;
import android.os.Build;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Simulated Android API 29/30/31 smoke checks only.
 * Robolectric is NOT a Samsung hardware emulator and cannot validate Exynos 850.
 */
@RunWith(RobolectricTestRunner.class)
public final class Lab14ABatteryApiMatrixRobolectricTest {
    private static void verifyReadDoesNotInventCapacity(int sdk) {
        assertEquals(sdk, Build.VERSION.SDK_INT);
        Context ctx = RuntimeEnvironment.getApplication();
        iDoctorEngine engine = new iDoctorEngine(ctx);
        assertFalse("Robolectric SDK is still a host JVM", AndroidCommand.isAndroidRuntime());
        assertFalse("Host root binaries are not Android root evidence", engine.isDeviceRooted());
        assertEquals("Host properties are not Android properties", "", engine.getProp("ro.secure"));
        assertEquals("Host Linux sysfs must never supply simulated hardware readings", "",
                engine.readSysTextRootAware("/sys/class/dmi/id/product_name"));
        assertEquals("Missing sysfs does not invoke host su", "",
                engine.readSysTextRootAware("/sys/class/power_supply/idoctor-missing/charge_now"));
        iDoctorEngine.BatterySnapshot snapshot = engine.readBatterySnapshotLab();
        assertNotNull("Battery snapshot should always be an object", snapshot);

        // Absence of a hardware counter must remain represented as unavailable.
        // This is a safe simulated environment check, not a physical sensor test.
        if (snapshot.chargeNowMah <= 0) {
            assertFalse("Unavailable charge counter must not be FULL_ACCESS",
                    "FULL_ACCESS".equals(snapshot.mode));
        }
        // Never translate Android battery percentage into a measured mAh delta.
        assertFalse("Estimated percentage is not a hardware charge measurement",
                snapshot.chargeNowMah > 0 && "Derived from capacity".equals(snapshot.reason));
    }

    @Test @Config(sdk = 29)
    public void android10BatterySnapshotSmoke() {
        verifyReadDoesNotInventCapacity(29);
    }

    @Test @Config(sdk = 30)
    public void android11BatterySnapshotSmoke() {
        verifyReadDoesNotInventCapacity(30);
    }

    @Test @Config(sdk = 31)
    public void android12BatterySnapshotSmoke() {
        verifyReadDoesNotInventCapacity(31);
    }
}
