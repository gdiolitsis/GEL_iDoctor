package com.gel.cleaner;

import android.app.AlertDialog;
import android.content.Intent;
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

/** LAB 7 — proximity; automatic evidence and optional user-observed call test. */
public class ProximityCheckActivity extends GELAutoActivityHook implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor proximity;
    private Lab7CheckEvidence.ProximitySequence sequence;
    private TextView status, instructions;
    private Button noResponse;
    private Button callTest;
    private Button callWorks;
    private Button callFails;
    private Button retry;
    private boolean greek;
    private boolean registered;
    private boolean manualMode;
    private boolean decisionOpen;
    private AlertDialog activeDecision;
    private int pendingResult = Lab7CheckEvidence.PENDING;
    private Button complete, retryOutcome, cancel;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        greek = AppLang.isGreek(this);
        manualMode = state != null && state.getBoolean("manual_proximity_mode");
        if (state != null) pendingResult = state.getInt("proximity_pending_result", Lab7CheckEvidence.PENDING);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) proximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFF101010);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));
        scroll.addView(root);
        TextView title = label(root, greek ? "LAB 7 — 2/2: Αισθητήρας εγγύτητας"
                : "LAB 7 — 2/2: Proximity sensor", 20);
        title.setTypeface(null, Typeface.BOLD);
        instructions = label(root, greek
                ? "Κράτησε τη συσκευή όρθια. Άφησε ελεύθερη την περιοχή του ακουστικού, "
                  + "κάλυψέ την για 1 δευτερόλεπτο και απομάκρυνε το χέρι.\n\n"
                  + "Αν δεν καταγραφεί αλλαγή, πλησίασε τη συσκευή στο αυτί όπως σε κλήση "
                  + "και απομάκρυνέ την ξανά. Ορισμένοι εικονικοί αισθητήρες "
                  + "αποκρίνονται διαφορετικά από τους φυσικούς."
                : "Hold the phone upright. Leave the earpiece area uncovered, cover it "
                  + "for one second, then uncover it.\n\n"
                  + "If there is no change, bring the phone to your ear as during a call "
                  + "and move it away again. Some virtual sensors respond differently "
                  + "from physical sensors.", 16);
        status = label(root, "", 16);
        noResponse = button(root, greek ? "Ο ΑΙΣΘΗΤΗΡΑΣ ΕΓΓΥΤΗΤΑΣ ΔΕΝ ΑΠΟΚΡΙΝΕΤΑΙ"
                : "SENSOR DOES NOT RESPOND", 0xFFFFD700, this::reportNoResponse);
        callTest = button(root, greek ? "ΠΡΟΑΙΡΕΤΙΚΗ ΔΟΚΙΜΗ ΜΕ ΚΛΗΣΗ"
                : "OPTIONAL CALL TEST", 0xFFFFD700, this::beginCallTest);
        callWorks = button(root, greek ? "Η ΟΘΟΝΗ ΣΒΗΝΕΙ ΚΑΙ ΑΝΑΒΕΙ ΣΩΣΤΑ"
                : "SCREEN TURNS OFF AND ON CORRECTLY", 0xFFFFD700,
                () -> confirmCallResult(true));
        callFails = button(root, greek ? "ΔΕΝ ΛΕΙΤΟΥΡΓΕΙ ΣΤΗΝ ΚΛΗΣΗ"
                : "DOES NOT WORK DURING CALL", 0xFFFFD700,
                () -> confirmCallResult(false));
        retry = button(root, greek ? "ΕΠΙΣΤΡΟΦΗ ΣΤΗΝ ΑΥΤΟΜΑΤΗ ΔΟΚΙΜΗ"
                : "RETURN TO AUTOMATIC TEST", 0xFFFFD700, () -> {
                    manualMode = false;
                    startAutomatic();
                });
        complete = button(root, greek ? "ΟΛΟΚΛΗΡΩΣΗ LAB 7" : "FINISH LAB 7", 0xFF39FF14,
                () -> { if (pendingResult != Lab7CheckEvidence.PENDING) finishWith(pendingResult); });
        retryOutcome = button(root, greek ? "ΕΠΑΝΕΛΕΓΧΟΣ ΕΓΓΥΤΗΤΑΣ" : "RETEST PROXIMITY",
                0xFFFFD700, () -> {
                    pendingResult = Lab7CheckEvidence.PENDING;
                    manualMode = false;
                    startAutomatic();
                });
        cancel = button(root, greek ? "ΔΙΑΚΟΠΗ ΤΕΣΤ" : "CANCEL TEST", 0xFFE60000,
                () -> finishWith(RESULT_CANCELED));
        setContentView(scroll);
        updateActions();
    }

    @Override protected void onResume() {
        super.onResume();
        if (pendingResult != Lab7CheckEvidence.PENDING) showOutcome(pendingResult);
        else if (manualMode) showManualInstructions();
        else startAutomatic();
    }

    @Override protected void onPause() {
        stopAutomatic();
        super.onPause();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("manual_proximity_mode", manualMode);
        state.putInt("proximity_pending_result", pendingResult);
        super.onSaveInstanceState(state);
    }

    private void startAutomatic() {
        stopAutomatic();
        status.setTextColor(Color.WHITE);
        sequence = new Lab7CheckEvidence.ProximitySequence();
        if (sensorManager != null && proximity != null) {
            try {
                registered = sensorManager.registerListener(this, proximity, SensorManager.SENSOR_DELAY_UI);
            } catch (RuntimeException unavailable) {
                registered = false;
            }
        }
        status.setText(!registered
                ? (greek ? "Δεν είναι διαθέσιμη αυτόματη μέτρηση μέσω Android. Δοκίμασε με κλήση."
                         : "Automatic Android measurement is unavailable. Try the call test.")
                : (greek ? "Αναμονή ένδειξης αισθητήρα…" : "Waiting for a sensor reading…"));
        updateActions();
    }

    private void stopAutomatic() {
        registered = false;
        if (sensorManager != null) sensorManager.unregisterListener(this);
    }

    @Override public void onSensorChanged(SensorEvent event) {
        if (!registered || manualMode || decisionOpen || pendingResult != Lab7CheckEvidence.PENDING || isFinishing() || event == null || event.sensor != proximity
                || event.values == null || event.values.length == 0) return;
        if (sequence.observe(event.values[0], proximity.getMaximumRange(), event.timestamp)) {
            showOutcome(RESULT_OK);
            return;
        }
        if (!sequence.hasReading()) return;
        switch (sequence.stage()) {
            case 1: status.setText(greek ? "ΜΑΚΡΙΑ — πλησίασε το χέρι ή το αυτί."
                    : "FAR — bring your hand or ear close."); break;
            case 2: status.setText(greek ? "ΚΟΝΤΑ — περίμενε και απομάκρυνε τη συσκευή."
                    : "NEAR — hold briefly and move away."); break;
            default: status.setText(greek ? "Άφησε ελεύθερο τον αισθητήρα και επανάλαβε αργά."
                    : "Uncover the sensor and repeat slowly.");
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private void reportNoResponse() {
        // Reporting is independent of whether the sensor API delivered any event.
        decisionOpen = true;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(greek ? "Καταγραφή μη απόκρισης" : "Record no response")
                .setMessage(greek
                        ? "Δεν καταγράφηκε απόκριση στη δοκιμή; Αυτό δεν αποδεικνύει βλάβη. "
                          + "Μπορείς πρώτα να δοκιμάσεις με πραγματική κλήση."
                        : "No response during the test? This does not prove a fault. "
                          + "You can try a real phone call first.")
                .setPositiveButton(greek ? "ΚΑΤΑΓΡΑΦΗ" : "RECORD", (d, w) ->
                        showOutcome(!registered ? Lab7CheckEvidence.NOT_AVAILABLE
                                : Lab7CheckEvidence.NO_RESPONSE))
                .setNeutralButton(greek ? "ΔΟΚΙΜΗ ΚΛΗΣΗΣ" : "CALL TEST", (d, w) -> beginCallTest())
                .setNegativeButton(greek ? "ΕΠΑΝΕΛΕΓΧΟΣ" : "RETRY", (d, w) -> startAutomatic())
                .create();
        activeDecision = dialog;
        dialog.setOnDismissListener(d -> {
            if (activeDecision == dialog) {
                activeDecision = null;
                decisionOpen = false;
                if (!isFinishing() && !isDestroyed() && !manualMode && pendingResult == Lab7CheckEvidence.PENDING) startAutomatic();
            }
        });
        dialog.show();
    }

    private void beginCallTest() {
        decisionOpen = true;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(greek ? "Χειροκίνητη επιβεβαίωση" : "Manual confirmation")
                .setMessage(greek
                        ? "Πραγματοποίησε κανονική κλήση σε γνωστό αριθμό, χωρίς ανοικτή ακρόαση "
                          + "ή Bluetooth. Πλησίασε το κινητό στο αυτί (η οθόνη πρέπει να σβήσει), "
                          + "απομάκρυνέ το (πρέπει να ανάψει), τερμάτισε την κλήση "
                          + "και επέστρεψε εδώ. Το iDoctor δεν ξεκινά κλήσεις."
                        : "Make a normal call to a known number without speakerphone or Bluetooth. "
                          + "Bring the phone to your ear (screen should turn off), move it away "
                          + "(screen should turn on), end the call and return here. "
                          + "iDoctor does not place calls.")
                .setPositiveButton(greek ? "ΑΝΟΙΓΜΑ ΤΗΛΕΦΩΝΟΥ" : "OPEN PHONE", (d, w) -> {
                    manualMode = true;
                    stopAutomatic();
                    showManualInstructions();
                    try {
                        startActivity(new Intent(Intent.ACTION_DIAL));
                    } catch (RuntimeException unavailable) {
                        status.setText(greek ? "Άνοιξε την εφαρμογή τηλεφώνου χειροκίνητα ή επίστρεψε στη δοκιμή."
                                : "Open your phone app manually or return to automatic testing.");
                    }
                })
                .setNegativeButton(greek ? "ΑΚΥΡΩΣΗ" : "CANCEL", null).create();
        activeDecision = dialog;
        dialog.setOnDismissListener(d -> {
            if (activeDecision == dialog) {
                activeDecision = null;
                decisionOpen = false;
                if (!isFinishing() && !isDestroyed() && !manualMode && pendingResult == Lab7CheckEvidence.PENDING) startAutomatic();
            }
        });
        dialog.show();
    }

    private void showManualInstructions() {
        status.setText(greek
                ? "Μετά από πραγματική κλήση, δήλωσε αν η οθόνη έσβησε στο αυτί και άναψε ξανά. "
                  + "Αν δεν πραγματοποιήθηκε κλήση, επίστρεψε στην αυτόματη δοκιμή."
                : "After an actual call, report whether the screen switched off at your ear "
                  + "and back on away from it. If no call was made, return to automatic testing.");
        updateActions();
    }

    private void confirmCallResult(boolean success) {
        new AlertDialog.Builder(this)
                .setMessage(greek
                        ? "Επιβεβαιώνεις ότι πραγματοποίησες κλήση χωρίς ανοικτή ακρόαση ή Bluetooth "
                          + "και έλεγξες και τις δύο καταστάσεις της οθόνης;"
                        : "Confirm that you made a call without speakerphone or Bluetooth "
                          + "and checked both screen states.")
                .setPositiveButton(greek ? "ΕΠΙΒΕΒΑΙΩΝΩ" : "CONFIRM", (d, w) ->
                        showOutcome(success ? Lab7CheckEvidence.MANUAL_CONFIRMED
                                : Lab7CheckEvidence.MANUAL_FAILED))
                .setNegativeButton(greek ? "ΑΚΥΡΩΣΗ" : "CANCEL", null).show();
    }

    private void showOutcome(int result) {
        pendingResult = result;
        stopAutomatic();
        boolean verified = Lab7CheckEvidence.proximityVerified(result);
        status.setTextColor(verified ? 0xFF39FF14 : 0xFFFFD700);
        if (result == RESULT_OK) {
            status.setText(greek
                    ? "ΕΠΙΤΥΧΙΑ — Ο αισθητήρας εγγύτητας ανταποκρίθηκε. Καταγράφηκε ΜΑΚΡΙΑ → ΚΟΝΤΑ → ΜΑΚΡΙΑ. Δεν ελέγχθηκε η οθόνη σε πραγματική κλήση."
                    : "PASS — Proximity sensor responded. FAR → NEAR → FAR measured. In-call screen behavior was not tested.");
        } else if (result == Lab7CheckEvidence.MANUAL_CONFIRMED) {
            status.setText(greek ? "ΕΠΙΤΥΧΙΑ — Επιβεβαιώθηκε από τον χρήστη σε πραγματική κλήση."
                    : "PASS — User-confirmed behavior during a real call.");
        } else if (result == Lab7CheckEvidence.MANUAL_FAILED) {
            status.setText(greek ? "Απαιτείται επανέλεγχος — δηλώθηκε μη λειτουργία σε κλήση."
                    : "Recheck required — user reported failure during a call.");
        } else {
            status.setText(result == Lab7CheckEvidence.NOT_AVAILABLE
                    ? (greek ? "Δεν είναι διαθέσιμη αυτόματη μέτρηση μέσω Android." : "Automatic Android measurement unavailable.")
                    : (greek ? "Δεν καταγράφηκε απόκριση εγγύτητας — δεν αποδεικνύεται βλάβη." : "No proximity response recorded — not proof of a fault."));
        }
        // Keep the result visible. Only an explicit user action returns to labs.
        updateActions();
    }

    private void updateActions() {
        boolean done = pendingResult != Lab7CheckEvidence.PENDING;
        instructions.setVisibility(done || manualMode ? View.GONE : View.VISIBLE);
        noResponse.setVisibility(!done && !manualMode ? View.VISIBLE : View.GONE);
        callTest.setVisibility(!done && !manualMode ? View.VISIBLE : View.GONE);
        callWorks.setVisibility(!done && manualMode ? View.VISIBLE : View.GONE);
        callFails.setVisibility(!done && manualMode ? View.VISIBLE : View.GONE);
        retry.setVisibility(!done && manualMode ? View.VISIBLE : View.GONE);
        complete.setVisibility(done ? View.VISIBLE : View.GONE);
        retryOutcome.setVisibility(done ? View.VISIBLE : View.GONE);
        cancel.setVisibility(done ? View.GONE : View.VISIBLE);
        if (done) {
            boolean verified = Lab7CheckEvidence.proximityVerified(pendingResult);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(verified ? 0xFF39FF14 : 0xFFFFD700);
            bg.setCornerRadius(dp(14));
            bg.setStroke(dp(2), 0xFFFFD700);
            complete.setBackground(bg);
        }
    }

    private void finishWith(int result) {
        if (isFinishing()) return;
        stopAutomatic();
        setResult(result);
        finish();
    }

    private TextView label(LinearLayout root, String text, int sp) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(sp);
        v.setTextColor(Color.WHITE);
        v.setGravity(Gravity.CENTER);
        v.setPadding(0, dp(8), 0, dp(12));
        root.addView(v);
        return v;
    }

    private Button button(LinearLayout root, String text, int color, Runnable action) {
        Button b = new GelButton(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(color == 0xFFE60000 ? Color.WHITE : Color.BLACK);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(2), 0xFFFFD700);
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8);
        root.addView(b, lp);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    public int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
