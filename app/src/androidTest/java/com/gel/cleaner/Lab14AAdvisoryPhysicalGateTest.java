package com.gel.cleaner;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

/**
 * On-device, non-stress test of the actual second Lab14A advisory popup.
 *
 * Only runs the rejection path when Test Lab's battery is >90% or charging.
 * It MUST NOT launch the stress test, alter OS battery state, bypass
 * temperature guards, modify PRO entitlement, or claim Lab14A success.
 */
@RunWith(AndroidJUnit4.class)
public final class Lab14AAdvisoryPhysicalGateTest {
    private static final String TAG = "GEL_LAB14A_ADVISORY_QA";

    @Test
    public void actualAdvisoryContinueRejectsInvalidPhysicalBatteryConditions()
            throws Exception {
        AtomicBoolean stressCallbackInvoked = new AtomicBoolean(false);
        AtomicBoolean invalidPhysicalConditions = new AtomicBoolean(false);
        try (ActivityScenario<ManualTestsActivity> scenario =
                     ActivityScenario.launch(ManualTestsActivity.class)) {
            scenario.onActivity(activity -> {
                Intent battery = activity.registerReceiver(null,
                        new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                assertNotNull("No battery broadcast available", battery);
                int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                int plugged = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
                int percent = (scale > 0) ? (int) Math.round(100.0 * level / scale) : -1;
                Log.i(TAG, "DEVICE=" + android.os.Build.MODEL
                        + " HARDWARE=" + android.os.Build.HARDWARE
                        + " API=" + android.os.Build.VERSION.SDK_INT
                        + " percent=" + percent + " plugged=" + plugged);

                // This test must never run the stress callback. If safe battery
                // conditions are available, deliberately skip with a distinct
                // log and return instead of touching the advisory Continue.
                if (percent >= 30 && percent <= 90 && plugged == 0) {
                    Log.i(TAG, "SKIPPED_VALID_CONDITIONS: this test only exercises rejection");
                    return;
                }

                invalidPhysicalConditions.set(true);
                try {
                    Method show = ManualTestsActivity.class.getDeclaredMethod(
                            "showLab14PreTestAdvisory", Runnable.class);
                    show.setAccessible(true);
                    show.invoke(activity, (Runnable) () ->
                            stressCallbackInvoked.set(true));
                } catch (Exception e) {
                    throw new AssertionError("Could not display production Lab14A advisory", e);
                }

            });

            if (!invalidPhysicalConditions.get()) return;

            // Use accessibility on the real dialog window, not the Activity
            // decor view: AlertDialog has its own separate window.
            UiDevice device = UiDevice.getInstance(
                    InstrumentationRegistry.getInstrumentation());
            UiObject2 continueButton = device.wait(
                    Until.findObject(By.text("Continue anyway")), 5000);
            if (continueButton == null) {
                continueButton = device.wait(
                        Until.findObject(By.text("Συνέχεια παρόλα αυτά")), 1000);
            }
            assertNotNull("Real advisory Continue button not visible", continueButton);
            continueButton.click();
            device.waitForIdle();
            assertFalse("Stress must never start when charge level/plugged is invalid",
                    stressCallbackInvoked.get());
            scenario.onActivity(activity -> assertFalse(
                    "Advisory rejection must not close the activity", activity.isFinishing()));
            Log.i(TAG, "INVALID_CONDITIONS_REJECTED=true");

        }
    }
}
