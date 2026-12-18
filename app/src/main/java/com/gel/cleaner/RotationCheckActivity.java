package com.gel.cleaner;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * ============================================================
 * LAB 7 — Rotation Check
 * FINAL — PURE TEST ONLY (NO LOGS • NO TTS • NO POPUPS)
 * ============================================================
 */
public class RotationCheckActivity extends GELAutoActivityHook
        implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private boolean registered;
    private TextView status;

    // A sudden jolt is not a sustained portrait-to-landscape posture change.
    // Prefer the gravity sensor where Android exposes it; accelerometer is a fallback.
    private boolean portraitConfirmed = false;
    private int portraitSamples = 0;
    private int landscapeSamples = 0;
    private static final int STABLE_SAMPLES = 3;
    private static final float MIN_AXIS_GRAVITY = 6.5f;
    private static final float MAX_FACE_UP_GRAVITY = 6.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
            if (accelerometer == null) {
                accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            }
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFF101010);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        scroll.addView(root);
        final boolean gr = AppLang.isGreek(this);
        TextView info = new TextView(this);
        info.setText(gr
                ? "Κράτησε τη συσκευή όρθια και μετά γύρισέ την αργά στο πλάι.\n"
                  + "Η οθόνη είναι σκόπιμα κλειδωμένη σε κατακόρυφη προβολή (portrait) και δεν θα περιστραφεί. "
                  + "Μετράμε την κίνηση από τον αισθητήρα, όχι το auto-rotate του Android. "
                  + "Ένα απότομο τίναγμα δεν αρκεί."
                : "Hold the device upright, then slowly turn it sideways.\n"
                  + "This test screen is intentionally locked to portrait and will not rotate. "
                  + "Physical movement is measured by the sensor, not Android auto-rotate. "
                  + "A sudden jolt is not enough.");
        info.setTextSize(18f);
        info.setTextColor(Color.WHITE);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, dp(12), 0, dp(12));
        root.addView(info);

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(15f);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(8), 0, dp(12));
        root.addView(status);

        addButton(root, gr ? "Ο ΑΙΣΘΗΤΗΡΑΣ ΔΕΝ ΑΠΟΚΡΙΝΕΤΑΙ" : "SENSOR DOES NOT RESPOND",
                0xFFFFD700, () -> new AlertDialog.Builder(this)
                        .setMessage(gr ? "Καταγραφή μη απόκρισης και συνέχεια στην εγγύτητα; "
                                + "Δεν αποδεικνύεται βλάβη αισθητήρα."
                                : "Record no response and continue to proximity? "
                                + "This does not prove a sensor fault.")
                        .setPositiveButton(gr ? "ΚΑΤΑΓΡΑΦΗ" : "RECORD", (d, w) ->
                                finishWith(registered ? Lab7CheckEvidence.NO_RESPONSE
                                        : Lab7CheckEvidence.NOT_AVAILABLE))
                        .setNegativeButton(gr ? "ΕΠΑΝΕΛΕΓΧΟΣ" : "RETRY", null).show());
        // A deliberate skip remains distinct from a reported non-response.
        addButton(root, gr ? "ΠΑΡΑΛΕΙΨΗ — ΣΥΝΕΧΕΙΑ ΜΕ ΕΓΓΥΤΗΤΑ"
                : "SKIP — CONTINUE WITH PROXIMITY", 0xFFFFD700,
                () -> finishWith(RESULT_FIRST_USER));
        addButton(root, gr ? "ΤΕΛΟΣ ΤΕΣΤ" : "END TEST", 0xFFE60000,
                () -> finishWith(RESULT_CANCELED));
        setContentView(scroll);
    }

    private void addButton(LinearLayout root, String text, int color, Runnable action) {
        Button b = new GelButton(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(color == 0xFFE60000 ? Color.WHITE : Color.BLACK);
        b.setTextSize(15f);
        b.setTypeface(null, Typeface.BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(3), 0xFFFFD700);
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8);
        root.addView(b, lp);
        b.setOnClickListener(v -> action.run());
    }

    private void finishWith(int result) {
        if (isFinishing()) return;
        setResult(result);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        portraitConfirmed = false;
        portraitSamples = 0;
        landscapeSamples = 0;
        registered = false;
        if (sensorManager != null && accelerometer != null) {
            try {
                registered = sensorManager.registerListener(
                        this, accelerometer, SensorManager.SENSOR_DELAY_UI);
            } catch (RuntimeException unavailable) {
                registered = false;
            }
        }
        status.setText(registered
                ? (AppLang.isGreek(this) ? "Αναμονή αλλαγής στάσης…" : "Waiting for posture change…")
                : (AppLang.isGreek(this) ? "Δεν είναι διαθέσιμη αυτόματη μέτρηση μέσω Android."
                                         : "Automatic Android measurement is unavailable."));
    }

    @Override
    protected void onPause() {
        registered = false;
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!registered || event == null || event.values == null || event.values.length < 3
                || event.sensor != accelerometer || isFinishing()) return;
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) return;

        boolean upright = Math.abs(z) < MAX_FACE_UP_GRAVITY;
        boolean portrait = upright && Math.abs(y) > MIN_AXIS_GRAVITY
                && Math.abs(y) > 1.35f * Math.abs(x);
        boolean landscape = upright && Math.abs(x) > MIN_AXIS_GRAVITY
                && Math.abs(x) > 1.35f * Math.abs(y);

        if (!portraitConfirmed) {
            portraitSamples = portrait ? portraitSamples + 1 : 0;
            if (portraitSamples >= STABLE_SAMPLES) {
                portraitConfirmed = true;
                landscapeSamples = 0;
            }
            return;
        }
        landscapeSamples = landscape ? landscapeSamples + 1 : 0;
        if (landscapeSamples >= STABLE_SAMPLES) {
            finishWith(RESULT_OK);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // not used
    }

    public int dp(int v) {
        float d = getResources().getDisplayMetrics().density;
        return (int) (v * d + 0.5f);
    }
}
