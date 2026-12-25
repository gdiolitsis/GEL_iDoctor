// GDiolitsis Engine Lab (GEL) — Author & Developer
// DiagnosisMenuActivity.java — Service Lab Menu v3.0
// GEL Universal Scaling + Foldable Ready
// FULL FILE — SAFE REPLACEMENT

package com.gel.cleaner;

import com.gel.cleaner.base.*;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.gel.cleaner.UIHelpers;

public class DiagnosisMenuActivity extends GELAutoActivityHook
        implements GELFoldableCallback {

    private GELFoldableUIManager uiManager;
    private GELFoldableDetector foldDetector;
    private GELFoldableAnimationPack animPack;
    private DualPaneManager dualPane;

    // ============================================================
    // PREFS — PLATFORM MODE
    // ============================================================
    private static final String PREFS = "gel_prefs";
    private static final String KEY_PLATFORM = "platform_mode"; // "android" | "apple"

    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LocaleHelper.apply(base));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ============================================================
        // INIT FOLDABLE ENGINE
        // ============================================================
        uiManager    = new GELFoldableUIManager(this);
        animPack     = new GELFoldableAnimationPack(this);
        dualPane     = new DualPaneManager(this);
        foldDetector = new GELFoldableDetector(this, this);

        // ============================================================
        // ROOT
        // ============================================================
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(16);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF101010);

        // ============================================================
        // TITLE
        // ============================================================
        TextView title = new TextView(this);
        title.setText(getString(R.string.gel_service_lab));
        title.setTextSize(sp(22f));
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setPadding(0, 0, 0, dp(8));
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText(getString(R.string.gel_service_lab_sub));
        sub.setTextSize(sp(14f));
        sub.setTextColor(0xFFCCCCCC);
        sub.setGravity(Gravity.CENTER_HORIZONTAL);
        sub.setPadding(0, 0, 0, dp(16));
        root.addView(sub);

        // ============================================================
        // PLATFORM MODE
        // ============================================================
        boolean isAppleMode = isAppleMode();

        // ============================================================
        // ANDROID — MANUAL TESTS
        // (ΔΕΝ εμφανίζεται σε Apple mode)
        // ============================================================
        if (!isAppleMode) {

            root.addView(sectionLabel(getString(R.string.manual_tests)));

            View manualBtn = makeBlockButton(
                    getString(R.string.manual_tests_title),
                    getString(R.string.manual_tests_desc),
                    R.drawable.gel_btn_service_manual_selector,
                    0xFF000000,
                    0xFF202020
            );

            manualBtn.setOnClickListener(v ->
                    startActivity(new Intent(
                            this,
                            ManualTestsActivity.class
                    ))
            );

            root.addView(manualBtn);

            // ========================================================
            // TECHNICIAN SERVICE — REMOTE DEVICE DIAGNOSTICS & SUPPORT
            // Android customer-device remote service session
            //
            // Technician/customer pairing and read-only diagnostics are restored.
            // Screen sharing and remote commands remain disabled.
            // ========================================================
            final boolean showRemoteAssistUi = true;

            if (showRemoteAssistUi) {
                final boolean gr = AppLang.isGreek(this);

                root.addView(sectionLabel(
                    gr
                            ? "ΤΕΧΝΙΚΟΙ — SERVICE ΣΥΣΚΕΥΗΣ"
                            : "TECHNICIAN — DEVICE SERVICE"
            ));

            View repairBtn = makeBlockButton(
                    gr
                            ? "Σύνδεση με Πελάτη — Διαγνωστικά"
                            : "Connect to Customer — Diagnostics",
                    gr
                            ? "Σύνδεση QR / Service Code • Αποτελέσματα μόνο για ανάγνωση • 8 ώρες"
                            : "Pair via QR / Service Code • Read-only results • 8 hours"
            );

            repairBtn.setOnClickListener(v ->
                GELServiceSubscriptionGate.requireTechnicianAccess(this,
                        () -> startActivity(new Intent(this, RepairDeviceActivity.class)))
            );

            root.addView(repairBtn);

            // ========================================================
            // CUSTOMER DEVICE — CONNECT TO TECHNICIAN
            // Connect this device to an active technician session
            // ========================================================
            View connectTechnicianBtn = makeBlockButton(
                    gr
                            ? "Σύνδεση με Τεχνικό"
                            : "Connect to Technician",
                    gr
                            ? "Δωρεάν αποδοχή πρόσκλησης τεχνικού με QR / Service Code · έως 8 ώρες"
                            : "Join technician's invitation for free using QR / Service Code · up to 8 hours"
            );

            // The customer can JOIN, never create, a technician-owned session.
            // The paid-only gate remains on the technician CREATE path.
            connectTechnicianBtn.setOnClickListener(v ->
                    startActivity(new Intent(this, ConnectToTechnicianActivity.class))
            );

                root.addView(connectTechnicianBtn);
            }
        }

        // ============================================================
        // iPHONE DIAGNOSIS (LABS)
        // (Εμφανίζεται ΜΟΝΟ σε Apple mode)
        // ============================================================
        if (isAppleMode) {

            root.addView(sectionLabel(getString(R.string.auto_diagnosis)));

            View iphoneBtn = makeBlockButton(
                    getString(R.string.gel_phone_diag_title),
                    getString(R.string.gel_phone_diag_desc)
            );

            iphoneBtn.setOnClickListener(v ->
                    startActivity(new Intent(
                            this,
                            IPhoneLabsActivity.class
                    ))
            );

            root.addView(iphoneBtn);
        }

        // ============================================================
        // SERVICE REPORT
        // (Εμφανίζεται ΠΑΝΤΑ — αλλά σε Apple mode αφορά iPhone)
        // ============================================================
        root.addView(sectionLabel(getString(R.string.service_report)));

        View reportBtn = makeBlockButton(
                getString(R.string.export_report_title),
                getString(R.string.export_report_desc),
                R.drawable.gel_btn_service_report_selector,
                0xFFFFFFFF,
                0xFFFFFFFF
        );

        reportBtn.setOnClickListener(v ->
                startActivity(new Intent(
                        this,
                        ServiceReportActivity.class
                ))
        );

        root.addView(reportBtn);

        // ============================================================
        // FINALIZE
        // ============================================================
        scroll.addView(root);
        setContentView(scroll);

        UIHelpers.applyPressEffectRecursive(
                getWindow().getDecorView()
        );
    }

    // ============================================================
    // PLATFORM CHECK
    // ============================================================
    private boolean isAppleMode() {

        SharedPreferences prefs =
                getSharedPreferences(PREFS, MODE_PRIVATE);

        return "apple".equals(
                prefs.getString(KEY_PLATFORM, "android")
        );
    }

    // ============================================================
    // LIFECYCLE
    // ============================================================
    @Override
    protected void onResume() {
        super.onResume();
        foldDetector.start();
    }

    @Override
    protected void onPause() {
        foldDetector.stop();
        super.onPause();
    }

    // ============================================================
    // FOLDABLE CALLBACKS
    // ============================================================
    @Override
    public void onPostureChanged(@NonNull Posture posture) {
        animPack.onPostureChanged(posture);
    }

    @Override
    public void onScreenChanged(boolean isInner) {
        uiManager.applyUI(isInner);

        try {
            DualPaneManager.prepareIfSupported(this);
        } catch (Throwable ignore) {
        }
    }

    // ============================================================
    // UI HELPERS
    // ============================================================
    private TextView sectionLabel(String txt) {

        TextView tv = new TextView(this);

        tv.setText(txt);
        tv.setTextSize(sp(16f));
        tv.setTextColor(0xFFEEEEEE);
        tv.setGravity(Gravity.CENTER_HORIZONTAL);
        tv.setPadding(0, dp(12), 0, dp(6));

        return tv;
    }

    private View makeBlockButton(String title, String subtitle) {
        return makeBlockButton(title, subtitle, R.drawable.gel_btn_outline_selector,
                0xFFFFFFFF, 0xFFAAAAAA);
    }

    private View makeBlockButton(String title, String subtitle, int backdrop,
                                 int titleColor, int subtitleColor) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(12)
        );

        card.setGravity(Gravity.CENTER_HORIZONTAL);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        lp.setMargins(
                0,
                dp(6),
                0,
                dp(6)
        );

        card.setLayoutParams(lp);

        card.setBackgroundResource(backdrop);

        card.setClickable(true);
        card.setFocusable(true);

        TextView t = new TextView(this);

        t.setText(title);
        t.setTextSize(sp(16f));
        t.setTextColor(titleColor);
        t.setGravity(Gravity.CENTER_HORIZONTAL);
        t.setPadding(
                0,
                0,
                0,
                dp(4)
        );

        card.addView(t);

        TextView s = new TextView(this);

        s.setText(subtitle);
        s.setTextSize(sp(13f));
        s.setTextColor(subtitleColor);
        s.setGravity(Gravity.CENTER_HORIZONTAL);

        card.addView(s);

        return card;
    }
}
