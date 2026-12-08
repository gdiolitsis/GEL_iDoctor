package com.gel.cleaner;

import androidx.appcompat.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Runs the ACTUAL Lab14A stress startup path briefly on a physical Test Lab device.
 * This is strictly a DEBUG-only startup smoke test, not a battery health measurement.
 * Test Lab devices may be charged/USB-powered. Do not evaluate battery-health results
 * from this test; stop immediately after observing the progress UI.
 */
@RunWith(AndroidJUnit4.class)
public final class Lab14AStartupOnlyPhysicalTest {
    private static final String TAG = "GEL_LAB14A_START_QA";

    private static Object field(ManualTestsActivity a, String name) throws Exception {
        Field f = ManualTestsActivity.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(a);
    }

    private static void invoke(ManualTestsActivity a, String name) throws Exception {
        Method m = ManualTestsActivity.class.getDeclaredMethod(name);
        m.setAccessible(true);
        try {
            m.invoke(a);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            throw new AssertionError("Production Lab14A method " + name
                    + " threw " + cause, cause);
        }
    }

    @Test
    public void actualStressStartupShowsRunningDialogAndDoesNotReturnHome()
            throws Exception {
        assertTrue("Never exercise a release build", (ApplicationProvider.getApplicationContext().getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0);
        Context ctx = ApplicationProvider.getApplicationContext();
        Intent launch = new Intent(ctx, ManualTestsActivity.class);
        launch.putExtra("gel.qa.lab14a.startup_only", true);

        Log.i(TAG, "START_TEST model=" + Build.MODEL + " hardware=" + Build.HARDWARE
                + " androidApi=" + Build.VERSION.SDK_INT);
        try (ActivityScenario<ManualTestsActivity> scenario = ActivityScenario.launch(launch)) {
            try {
                scenario.onActivity(activity -> {
                    try {
                        invoke(activity, "lab14BatteryHealthStressTest_REAL");
                    } catch (Exception e) {
                        throw new AssertionError("Lab14A startup crashed", e);
                    }
                });

                // Observe actual startup for a short interval only; we are not
                // trying to complete the multi-minute battery stress test.
                SystemClock.sleep(1200);
                scenario.onActivity(activity -> {
                    try {
                        boolean running = (Boolean) field(activity, "lab14Running");
                        AlertDialog dialog = (AlertDialog) field(activity, "lab14Dialog");
                        boolean visible = dialog != null && dialog.isShowing();
                        Log.i(TAG, "STARTUP_OBSERVATION running=" + running
                                + " progressDialogVisible=" + visible
                                + " activityFinishing=" + activity.isFinishing());
                        assertFalse("Lab14A returned to home / activity finishing",
                                activity.isFinishing());
                        assertTrue("Lab14A did not start stress worker", running);
                        assertTrue("Lab14A progress UI did not open", visible);
                        Log.i(TAG, "STARTUP_SMOKE_PASS=true (NO battery verdict)");
                    } catch (Exception e) {
                        throw new AssertionError("Cannot observe actual Lab14A state", e);
                    }
                });
            } finally {
                // Release physical-device CPU/GPU/memory stress immediately,
                // regardless of test assertion outcome.
                scenario.onActivity(activity -> {
                    try {
                        invoke(activity, "lab14StopAllStress");
                        invoke(activity, "lab14CleanupUI");
                        Log.i(TAG, "CLEANUP_COMPLETE");
                    } catch (Exception e) {
                        Log.e(TAG, "Cleanup failed", e);
                    }
                });
            }
        }
    }
}
