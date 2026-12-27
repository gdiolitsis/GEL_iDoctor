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
import android.view.View;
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
    private TextView status, instructions;
    private Button noResponse, skip, continueButton, retryButton, cancelButton;
    private boolean measured;
    private boolean decisionOpen;
    private boolean greek;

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
        greek = gr;
        measured = savedInstanceState != null && savedInstanceState.getBoolean("rotation_measured");
        TextView title = new TextView(this);
        title.setText(gr ? "LAB 7 — 1/2: Έλεγχος περιστροφής" : "LAB 7 — 1/2: Rotation check");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20f);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        instructions = new TextView(this);
        TextView info = instructions;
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

        noResponse = addButton(root, gr ? "Ο ΑΙΣΘΗΤΗΡΑΣ ΠΕΡΙΣΤΡΟΦΗΣ ΔΕΝ ΑΠΟΚΡΙΝΕΤΑΙ" : "ROTATION SENSOR DOES NOT RESPOND",
                0xFFFFD700, () -> {
                    decisionOpen = true;
                    AlertDialog dialog = new AlertDialog.Builder(this)
                        .setMessage(gr ? "Καταγραφή μη απόκρισης περιστροφής και συνέχεια στην εγγύτητα; Δεν αποδεικνύεται βλάβη αισθητήρα."
                                : "Record rotation non-response and continue to proximity? This does not prove a sensor fault.")
                        .setPositiveButton(gr ? "ΚΑΤΑΓΡΑΦΗ" : "RECORD", (d, w) ->
                                finishWith(registered ? Lab7CheckEvidence.NO_RESPONSE : Lab7CheckEvidence.NOT_AVAILABLE))
                        .setNegativeButton(gr ? "ΕΠΑΝΕΛΕΓΧΟΣ" : "RETRY", null).create();
                    dialog.setOnDismissListener(d -> {
                        decisionOpen = false;
                        if (!isFinishing() && !isDestroyed() && !measured) startMeasurement();
                    });
                    dialog.show();
                });
        skip = addButton(root, gr ? "ΠΑΡΑΛΕΙΨΗ ΠΕΡΙΣΤΡΟΦΗΣ — ΣΥΝΕΧΕΙΑ ΜΕ ΕΓΓΥΤΗΤΑ"
                : "SKIP ROTATION — CONTINUE WITH PROXIMITY", 0xFFFFD700,
                () -> finishWith(RESULT_FIRST_USER));
        continueButton = addButton(root, gr ? "ΣΥΝΕΧΕΙΑ ΣΤΟΝ ΕΛΕΓΧΟ ΕΓΓΥΤΗΤΑΣ"
                : "CONTINUE TO PROXIMITY TEST", 0xFF39FF14, () -> {
                    if (measured) finishWith(RESULT_OK);
                });
        retryButton = addButton(root, gr ? "ΕΠΑΝΕΛΕΓΧΟΣ ΠΕΡΙΣΤΡΟΦΗΣ"
                : "RETEST ROTATION", 0xFFFFD700, () -> {
                    measured = false;
                    startMeasurement();
                });
        cancelButton = addButton(root, gr ? "ΔΙΑΚΟΠΗ ΤΕΣΤ" : "CANCEL TEST", 0xFFE60000,
                () -> finishWith(RESULT_CANCELED));
        updateActions();
        setContentView(scroll);
    }

    private Button addButton(LinearLayout root, String text, int color, Runnable action) {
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
        return b;
    }

    private void finishWith(int result) {
        if (isFinishing()) return;
        setResult(result);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (measured) showSuccess();
        else startMeasurement();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("rotation_measured", measured);
        super.onSaveInstanceState(state);
    }

    private void updateActions() {
        instructions.setVisibility(measured ? View.GONE : View.VISIBLE);
        noResponse.setVisibility(measured ? View.GONE : View.VISIBLE);
        skip.setVisibility(measured ? View.GONE : View.VISIBLE);
        continueButton.setVisibility(measured ? View.VISIBLE : View.GONE);
        retryButton.setVisibility(measured ? View.VISIBLE : View.GONE);
        cancelButton.setVisibility(measured ? View.GONE : View.VISIBLE);
    }

    private void showSuccess() {
        measured = true;
        registered = false;
        if (sensorManager != null) sensorManager.unregisterListener(this);
        status.setTextColor(0xFF39FF14);
        status.setText(greek
                ? "ΕΠΙΤΥΧΙΑ — Ο αισθητήρας περιστροφής ανταποκρίθηκε. Καταγράφηκε σταθερή αλλαγή από όρθια σε πλαγιαστή θέση.\n\nΠάτησε ΣΥΝΕΧΕΙΑ για τον ανεξάρτητο έλεγχο εγγύτητας."
                : "PASS — Rotation sensor responded. A stable upright-to-sideways posture change was measured.\n\nTap CONTINUE for the independent proximity test.");
        updateActions();
    }

    private void startMeasurement() {
        if (sensorManager != null) sensorManager.unregisterListener(this);
        status.setTextColor(Color.WHITE);
        updateActions();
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
        if (!registered || measured || decisionOpen || event == null || event.values == null || event.values.length < 3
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
            showSuccess();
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
