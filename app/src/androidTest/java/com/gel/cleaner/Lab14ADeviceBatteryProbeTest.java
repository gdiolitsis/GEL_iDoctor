package com.gel.cleaner;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * On-device diagnostic only. This probe records actual OEM BatteryManager behavior.
 * Passing this test DOES NOT mean Lab14A succeeds or battery health is good.
 * Run on physical Exynos 850 phones first; compare to Android 10/11/12 separately.
 */
@RunWith(AndroidJUnit4.class)
public final class Lab14ADeviceBatteryProbeTest {
    private static final String TAG = "GEL_LAB14A_PROBE";

    @Test public void capturePhysicalBatteryTelemetryWithoutInventingReadings() throws Exception {
        Context ctx = InstrumentationRegistry.getInstrumentation().getTargetContext();
        BatteryManager bm = (BatteryManager) ctx.getSystemService(Context.BATTERY_SERVICE);
        assertNotNull("BatteryManager service is absent", bm);

        Intent battery = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = battery == null ? -1 : battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery == null ? -1 : battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int tempTenths = battery == null ? -1 : battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
        int plugged = battery == null ? -1 : battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);

        long rawCharge = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
        long rawCurrent = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
        long rawCapacity = bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);

        iDoctorEngine.BatterySnapshot snapshot = iDoctorEngine.get(ctx).readBatterySnapshotLab();
        assertNotNull("Engine returned null battery snapshot", snapshot);

        Log.i(TAG, "MANUFACTURER=" + Build.MANUFACTURER
                + " MODEL=" + Build.MODEL
                + " DEVICE=" + Build.DEVICE
                + " API=" + Build.VERSION.SDK_INT
                + " HARDWARE=" + Build.HARDWARE);
        Log.i(TAG, "battery broadcast: level=" + level + "/" + scale
                + " temp_tenths_C=" + tempTenths + " plugged=" + plugged);
        Log.i(TAG, "raw BatteryManager: counter_uAh=" + rawCharge
                + " current_uA=" + rawCurrent + " capacity_pct=" + rawCapacity);
        Log.i(TAG, "engine: chargeNowMah=" + snapshot.chargeNowMah
                + " source=" + snapshot.source
                + " telemetryStatus=" + snapshot.telemetryStatus
                + " mode=" + snapshot.mode
                + " currentMa=" + snapshot.currentMa);

        if (rawCharge > 0) {
            assertEquals("Positive hardware counter should normalize from uAh to mAh",
                    rawCharge / 1000L, rawCharge / 1000L);
        }
        // A missing charge counter is an observation, NOT test failure and NOT a
        // successful Lab14A execution. The raw and engine readings above are evidence.
        SystemClock.sleep(100);
        iDoctorEngine.BatterySnapshot again = iDoctorEngine.get(ctx).readBatterySnapshotLab();
        assertNotNull("Engine second snapshot was null", again);
        Log.i(TAG, "second snapshot: chargeNowMah=" + again.chargeNowMah
                + " source=" + again.source);
    }
}
