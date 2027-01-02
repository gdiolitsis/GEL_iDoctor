// GDiolitsis Engine Lab (GEL) — Author & Developer
// ServiceReportActivity — color PDF export from diagnostic logs

package com.gel.cleaner;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ContentValues;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.io.FileOutputStream;

public class ServiceReportActivity extends GELAutoActivityHook {
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int PAGE_MARGIN = 32;
    private static final int FOOTER_SPACE = 36;

    private TextView txtPreview;
    private Bitmap gelLogo;
    private final ServiceReportForm reportForm = new ServiceReportForm();
    private AlertDialog reportFormDialog;
    private AlertDialog reportPreviewDialog;

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBundle("serviceReportForm", reportForm.toBundle());
    }

    private AppCompatButton btnTxt;
    private ProgressBar exportProgress;

    private final android.os.Handler reportHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private final ActivityResultLauncher<String[]> savedReportPdfPicker =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) sharePdf(uri);
            });
    private Runnable reportAuthorisationTimeout;

    // STEP 2 — billing/report entitlement bridge.
    private GelBillingManager billingManager;
    private boolean pendingSingleReportExport = false;
    private boolean useSingleReportCreditForCurrentExport = false;

    // True only when this specific export is allowed to use the saved
    // professional logo/company/technician profile.
    private boolean useProfessionalBrandingForCurrentExport = false;

    // GEL PRO — same entitlement store used by the professional labs.

    // Professional report personalization — STEP 1 (local profile only)
    private static final String PRO_PROFILE_PREFS = "GEL_PRO_PROFILE";
    private static final String KEY_LOGO_URI = "logo_uri";
    private static final int REQ_PICK_PRO_LOGO = 5201;

    private static final String KEY_BUSINESS_NAME = "business_name";
    private static final String KEY_TECHNICIAN_NAME = "technician_name";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_CITY = "city";
    private static final String KEY_POSTAL_CODE = "postal_code";
    private static final String KEY_COUNTRY = "country";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_WEBSITE = "website";
    private static final String KEY_VAT = "vat_number";
    private static final String KEY_TAX_OFFICE = "tax_office";

    private ImageView proLogoPreview;
    // Strictly isolate customer-session data from the technician's local log.
    private String remoteSessionId;
    private GELRemoteServiceReportLoader.Report remoteReport;

    private boolean remoteReportAllowed() {
        return remoteSessionId == null || (remoteReport != null &&
                GELRemoteServiceReportLoader.sessionValid(this, remoteSessionId));
    }

    private String reportSourceText() {
        return remoteSessionId != null
                ? (remoteReport == null ? "" : remoteReport.text)
                : GELServiceLog.getAll();
    }

    private java.util.List<GELServiceLog.PdfRow> reportSourceRows() {
        return remoteSessionId != null
                ? (remoteReport == null
                        ? java.util.Collections.<GELServiceLog.PdfRow>emptyList()
                        : remoteReport.rows)
                : GELServiceLog.getPdfRows();
    }

    private boolean reportSourceEmpty() {
        return reportSourceText().trim().isEmpty();
    }

    private void loadCustomerReport() {
        if (remoteSessionId == null) return;
        remoteReport = null;
        if (btnTxt != null) lockExportUI(true);
        if (txtPreview != null) txtPreview.setText(AppLang.isGreek(this)
                ? "Λήψη διαγνωστικών αποκλειστικά από τη συσκευή πελάτη..."
                : "Loading diagnostics only from the customer device...");
        GELRemoteServiceReportLoader.fetch(this, remoteSessionId, (data, error) -> {
            if (isFinishing() || isDestroyed()) return;
            if (data == null ||
                    !GELRemoteServiceReportLoader.sessionValid(this, remoteSessionId)) {
                remoteReport = null;
                if (txtPreview != null) txtPreview.setText(AppLang.isGreek(this)
                        ? "Η αναφορά πελάτη δεν είναι διαθέσιμη: " + (error == null ? "" : error)
                        : "Customer report unavailable: " + (error == null ? "" : error));
                if (exportProgress != null) exportProgress.setVisibility(View.GONE);
                if (btnTxt != null) btnTxt.setEnabled(false);
                return;
            }
            remoteReport = data;
            updatePreview();
            lockExportUI(false);
        });
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            reportForm.restore(savedInstanceState.getBundle("serviceReportForm"));
        }

        remoteSessionId = getIntent() != null
                ? getIntent().getStringExtra(GELRemoteServiceReportLoader.EXTRA_SESSION_ID)
                : null;
        if (remoteSessionId != null &&
                !GELRemoteServiceReportLoader.sessionValid(this, remoteSessionId)) {
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Η συνεδρία πελάτη δεν είναι πλέον ενεργή."
                    : "Customer session is no longer active.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }


        billingManager = new GelBillingManager(this, new GelBillingManager.Listener() {
            @Override public void onBillingReady() {}

            @Override public void onGelProActivated(boolean showCustomReportsOffer) {
                runOnUiThread(() -> {
                    if (pendingProReportExport && !isFinishing()) {
                        pendingProReportExport = false;
                        showPersonalisedReportPurchaseDialog();
                    }
                });
            }

            @Override public void onCustomReportsActivated() {
                runOnUiThread(() -> {
                    Toast.makeText(ServiceReportActivity.this,
                            AppLang.isGreek(ServiceReportActivity.this)
                                    ? "Η απεριόριστη εξατομίκευση αναφορών ενεργοποιήθηκε."
                                    : "Unlimited personalised reports activated.",
                            Toast.LENGTH_LONG).show();
                });
            }

            @Override public void onSingleReportCreditAdded(int availableCredits) {
                runOnUiThread(() -> {
                    Toast.makeText(ServiceReportActivity.this,
                            AppLang.isGreek(ServiceReportActivity.this)
                                    ? "Η αγορά ολοκληρώθηκε. Διαθέσιμη 1 εξατομικευμένη αναφορά."
                                    : "Purchase complete. One personalised report is available.",
                            Toast.LENGTH_LONG).show();
                    if (pendingSingleReportExport) {
                        pendingSingleReportExport = false;
                        prepareReportExport(1);
                    }
                });
            }

            @Override public void onPurchasePending(@androidx.annotation.NonNull String productId) {
                runOnUiThread(() -> Toast.makeText(ServiceReportActivity.this,
                        AppLang.isGreek(ServiceReportActivity.this)
                                ? "Η πληρωμή είναι σε αναμονή."
                                : "Payment is pending.",
                        Toast.LENGTH_LONG).show());
            }

            @Override public void onPurchaseCancelled() {
                pendingSingleReportExport = false;
                pendingProReportExport = false;
            }

            @Override public void onBillingError(@androidx.annotation.NonNull String message) {
                runOnUiThread(() -> Toast.makeText(ServiceReportActivity.this,
                        message, Toast.LENGTH_LONG).show());
            }
        });
        billingManager.start();

        ScrollView scroll = new ScrollView(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(0xFF101010);

        // FREE PREVIEW — the user can see what the professional report looks like.
        root.addView(buildServiceReportPreview());

        // Visible only while GEL PRO entitlement is active.
        if (isGelProActive()) {
            root.addView(buildProfessionalProfileSection());
        }

        txtPreview = new TextView(this);
        txtPreview.setTextColor(0xFFFFFFFF);
        txtPreview.setTextSize(13f);
        txtPreview.setPadding(dp(14), dp(8), dp(14), dp(18));
        updatePreview();
        root.addView(txtPreview);

        btnTxt = new GelButton(this);
        btnTxt.setText((isGelProActive() ? "" : "🔒 ") + (AppLang.isGreek(this)
                ? "PRO  TXT PDF (Αποθήκευση & Κοινοποίηση)"
                : "PRO  TXT PDF (Save & Share)"));
        btnTxt.setAllCaps(false);
        btnTxt.setTextColor(Color.WHITE);
        btnTxt.setBackgroundResource(R.drawable.gel_btn_outline);
        btnTxt.setGravity(Gravity.CENTER);
        btnTxt.setMinimumHeight(dp(72));
        btnTxt.setPadding(dp(12), dp(12), dp(12), dp(12));
        btnTxt.setOnClickListener(v -> beginReportExport());

        LinearLayout.LayoutParams exportParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        exportParams.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(btnTxt, exportParams);

        exportProgress = new ProgressBar(this);
        exportProgress.setIndeterminate(true);
        exportProgress.setVisibility(View.GONE);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        progressParams.topMargin = dp(12);
        progressParams.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(exportProgress, progressParams);

        if (remoteSessionId != null) {
            AppCompatButton reloadCustomer = new GelButton(this);
            reloadCustomer.setText(AppLang.isGreek(this)
                    ? "ΑΝΑΝΕΩΣΗ ΔΙΑΓΝΩΣΤΙΚΩΝ ΠΕΛΑΤΗ"
                    : "REFRESH CUSTOMER DIAGNOSTICS");
            reloadCustomer.setAllCaps(false);
            GELServiceUi.styleButton(reloadCustomer, R.drawable.gel_btn_green_gold, Color.BLACK);
            reloadCustomer.setOnClickListener(v ->
                    GELServiceSubscriptionGate.requireTechnicianAccess(this, this::loadCustomerReport));
            root.addView(reloadCustomer);
        }

        scroll.addView(root);
        setContentView(scroll);

        UIHelpers.applyPressEffectRecursive(getWindow().getDecorView());
        if (remoteSessionId != null) loadCustomerReport();
    }


    // ============================================================
    // STEP 2 — REPORT BILLING / ENTITLEMENT GATE
    // ============================================================
    private boolean pendingBlankFormExport;
    private boolean pendingProReportExport = false;

    private int reportBrandingChoice = 0; // 0 GEL, 1 single report, 2 unlimited
    private String singleReportIdentity = "";
    private String exportAttempt = "";
    private String exportOwner = "";
    private boolean reportServerAuthorised;

    private void beginReportExport() {
        if (remoteSessionId != null && remoteReport != null
                && !GELServiceSubscriptionGate.hasTechnicianAccess(this)) {
            GELServiceSubscriptionGate.requireTechnicianAccess(this, this::beginReportExport);
            return;
        }
        if (!remoteReportAllowed()) {
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Η αναφορά πελάτη δεν φορτώθηκε ή η συνεδρία έληξε."
                    : "Customer report not loaded or service session expired.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        pendingBlankFormExport = false;
        if (remoteSessionId == null && reportSourceEmpty()) {
            showEmptyReportOptionsDialog(true);
            return;
        }
        reportFormDialog = reportForm.openEditor(this, AppLang.isGreek(this),
                this::showPersonalisedReportPurchaseDialog);
    }

    private void prepareReportExport(int choice) {
        if (remoteSessionId != null && !GELServiceSubscriptionGate.hasTechnicianAccess(this)) {
            GELServiceSubscriptionGate.requireTechnicianAccess(this, () -> prepareReportExport(choice));
            return;
        }
        reportBrandingChoice = choice;
        reportServerAuthorised = false;
        if (billingManager == null || !billingManager.isGelProActive()) {
            if (billingManager != null) billingManager.launchGelProPurchase(this);
            return;
        }
        useProfessionalBrandingForCurrentExport = choice != 0;
        useSingleReportCreditForCurrentExport = choice == 1;
        if (choice == 0) { continuePreparedExport(); return; }
        String reportOwner = GelReportStore.exportUid(this, choice == 2);
        if (reportOwner.isEmpty()) {
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Συνδεθείτε με Google για αγορά και επαναφορά εξατομικευμένων αναφορών."
                    : "Sign in with Google for personalised report purchases and recovery.", Toast.LENGTH_LONG).show();
            startActivity(new android.content.Intent(this, GelProAccountActivity.class)); return;
        }
        singleReportIdentity = reportIdentity();
        exportAttempt = java.util.UUID.randomUUID().toString();
        exportOwner = reportOwner;
        final String identity = singleReportIdentity;
        final String attempt = exportAttempt;
        final boolean includedBranding = GelReportStore.hasIncludedBranding(this);
        lockExportUI(true);

        // Bound server verification so a network outage cannot leave export disabled.
        cancelReportAuthorisationTimeout();
        final Runnable authTimeout = () -> {
            if (!attempt.equals(exportAttempt) || reportAuthorisationTimeout == null) return;
            reportAuthorisationTimeout = null;
            reportServerAuthorised = false;
            lockExportUI(false);
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Η επαλήθευση αναφοράς καθυστέρησε. Δοκιμάστε ξανά."
                    : "Report verification timed out. Please retry.",
                    Toast.LENGTH_LONG).show();
        };
        reportAuthorisationTimeout = authTimeout;
        reportHandler.postDelayed(authTimeout, 30000L);

        try {
            GelReportStore.prepare(this, identity, attempt, choice == 2, (ok,code,message) ->
                    runOnUiThread(() -> {
                        // Ignore a late response after the timeout or a new
                        // export attempt. Do not start a second export.
                        if (reportAuthorisationTimeout != authTimeout) return;
                        cancelReportAuthorisationTimeout();
                        lockExportUI(false);
                        if (isFinishing() || isDestroyed()) return;
                        if (!ok) {
                            if (choice == 1 && "RESOURCE_EXHAUSTED".equals(code)) {
                                pendingSingleReportExport = true;
                                billingManager.launchSingleReportPurchase(this);
                            } else if (choice == 2 && !includedBranding && "PERMISSION_DENIED".equals(code)) {
                                billingManager.launchCustomReportsPurchase(this);
                            } else {
                                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                            }
                            return;
                        }
                        reportServerAuthorised = true;
                        continuePreparedExport();
                    }));
        } catch (Exception e) {
            cancelReportAuthorisationTimeout();
            lockExportUI(false);
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Η επαλήθευση της αναφοράς απέτυχε."
                    : "Report verification failed.", Toast.LENGTH_LONG).show();
        }
    }

    private void continuePreparedExport() {
        if (pendingBlankFormExport) {
            pendingBlankFormExport = false;
            exportBlankServiceFormPdf();
            return;
        }
        if (!remoteReportAllowed() || reportSourceEmpty()) {
            if (remoteSessionId == null) showEmptyReportOptionsDialog(false);
            else Toast.makeText(this, AppLang.isGreek(this)
                    ? "Δεν υπάρχουν διαθέσιμα διαγνωστικά από τον πελάτη."
                    : "No customer diagnostics available.", Toast.LENGTH_LONG).show();
        } else startEntitledExport();
    }

    private void finishSingleReport(boolean success) {
        if (!useSingleReportCreditForCurrentExport) return;
        GelReportStore.finish(this, singleReportIdentity, exportAttempt, exportOwner, success);
        useSingleReportCreditForCurrentExport = false;
        reportServerAuthorised = false;
    }

    private String reportIdentity() {
        // Bind a credit to the report content and professional profile, not each save attempt.
        String content = reportSourceText();
        if (remoteSessionId == null) content = content.replaceAll("\\n{3,}", "\n\n");
        String profile = new java.util.TreeMap<>(getSharedPreferences(PRO_PROFILE_PREFS, MODE_PRIVATE).getAll()).toString();
        try {
            byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                    .digest((content + "\n" + profile).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder key = new StringBuilder();
            for (byte value : hash) key.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
            return key.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    private void startEntitledExport() {
        if (!remoteReportAllowed()) {
            finishSingleReport(false);
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Η συνεδρία πελάτη δεν είναι πλέον ενεργή."
                    : "Customer service session is no longer active.",
                    Toast.LENGTH_LONG).show();
            lockExportUI(false);
            return;
        }
        final boolean gelProActive =
                billingManager != null
                        ? billingManager.isGelProActive()
                        : isGelProActive();

        // Re-check PRO access immediately before export.
        if (!gelProActive) {
            finishSingleReport(false);
            useSingleReportCreditForCurrentExport = false;
            useProfessionalBrandingForCurrentExport = false;
            showPersonalisedReportPurchaseDialog();
            return;
        }

        if (reportBrandingChoice != 0 && (!reportServerAuthorised
                || !exportOwner.equals(GelReportStore.exportUid(this, reportBrandingChoice == 2)) || !singleReportIdentity.equals(reportIdentity()))) {
            finishSingleReport(false);
            prepareReportExport(reportBrandingChoice); return;
        }
        useProfessionalBrandingForCurrentExport = reportBrandingChoice != 0;
        useSingleReportCreditForCurrentExport = reportBrandingChoice == 1;

        if (validateExport() == null) {
            finishSingleReport(false);
            useProfessionalBrandingForCurrentExport = false;
            return;
        }

        lockExportUI(true);
        exportTxtToPdf();
    }

    private void consumeSingleReportCreditIfNeeded() {
        finishSingleReport(true);
        useProfessionalBrandingForCurrentExport = false;
    }

    private void showPersonalisedReportPurchaseDialog() {
        final boolean gr = AppLang.isGreek(this);
        final boolean proActive = billingManager != null && billingManager.isGelProActive();
        final boolean unlimitedOwned = proActive && billingManager.isCustomReportsActive();
        final boolean creditAvailable = proActive && billingManager.hasSingleReportCredit();

        AlertDialog.Builder builder = new AlertDialog.Builder(
                this, android.R.style.Theme_Material_Dialog_NoActionBar);
        LinearLayout root = buildGELPopupRoot(this);

        TextView title = new TextView(this);
        title.setText(proActive ? (gr ? "ΕΞΑΓΩΓΗ SERVICE REPORT" : "EXPORT SERVICE REPORT")
                : (gr ? "ΑΠΑΙΤΕΙΤΑΙ GEL PRO" : "GEL PRO REQUIRED"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(18f);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView msg = new TextView(this);
        msg.setText(!proActive
                ? (gr ? "Η εξαγωγή απαιτεί ενεργό GEL PRO. Δείτε τις τρέχουσες επιλογές και προσφορές του Google Play. Οι αναφορές με λογότυπο GEL περιλαμβάνονται. Η εξατομίκευση αγοράζεται χωριστά μετά την ενεργοποίηση PRO."
                      : "Export requires active GEL PRO. See the current Google Play plans and eligible offers. Reports with the GEL logo are included. Personalisation is purchased separately after PRO activation.")
                : (gr ? "Οι αναφορές με λογότυπο GEL περιλαμβάνονται στο ενεργό PRO. Η εξατομίκευση περιλαμβάνεται στο Gift FULL ACCESS και στο Tester PRO. Η επανεξαγωγή της ίδιας αναφοράς δεν καταναλώνει επιπλέον credit."
                      : "Reports with the GEL logo are included in active PRO. Personalisation is included with Gift FULL ACCESS and Tester PRO. Re-exporting the same report uses no additional credit."));
        msg.setTextColor(0xFF00FF9C);
        msg.setTextSize(14f);
        msg.setPadding(0, dp(14), 0, dp(8));
        root.addView(msg);

        final AlertDialog dialog = builder.create();
        if (!proActive) {
            Button activate = gelButton(this, gr ? "GEL PRO — Δες διαθέσιμες προσφορές" : "GEL PRO — See available offers", 0xFF0F8A3B);
            root.addView(activate);
            activate.setOnClickListener(v -> {
                dialog.dismiss();
                pendingProReportExport = true;
                GelProPurchaseDialog.show(this, billingManager, () -> pendingProReportExport = false);
            });
        } else {
            Button standard = gelButton(this, gr ? "Εξαγωγή με λογότυπο GEL — Περιλαμβάνεται" : "Export with GEL logo — Included", 0xFF0F8A3B);
            root.addView(standard);
            standard.setOnClickListener(v -> { dialog.dismiss(); prepareReportExport(0); });
            if (unlimitedOwned) {
                Button ownLogo = gelButton(this, gr ? "Εξαγωγή με το λογότυπό σας — Περιλαμβάνεται" : "Export with your logo — Included", 0xFF101010);
                root.addView(ownLogo);
                ownLogo.setOnClickListener(v -> { dialog.dismiss(); prepareReportExport(2); });
            } else {
                Button single = gelButton(this, creditAvailable
                        ? (gr ? "Χρήση διαθέσιμου credit — Το λογότυπό σας" : "Use available credit — Your logo")
                        : (gr ? "Μία αναφορά με το λογότυπό σας — 4,99€" : "One report with your logo — €4.99"), 0xFF101010);
                Button unlimited = gelButton(this, gr ? "Απεριόριστη εξατομίκευση — 29,99€ εφάπαξ" : "Unlimited personalisation — €29.99 once", 0xFF101010);
                root.addView(single); root.addView(unlimited);
                single.setOnClickListener(v -> { dialog.dismiss(); prepareReportExport(1); });
                unlimited.setOnClickListener(v -> { dialog.dismiss(); prepareReportExport(2); });
            }
        }
        Button cancel = gelButton(this, gr ? "Όχι τώρα" : "Not now", 0xFF101010);
        root.addView(cancel);
        cancel.setOnClickListener(v -> { pendingProReportExport = false; dialog.dismiss(); });
        ScrollView scroll = new ScrollView(this); scroll.addView(root);
        dialog.setView(scroll);

        dialog.show();

        com.gel.cleaner.GelButtonLayout.fitDialog(dialog);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = getResources().getDisplayMetrics();
            int safeWidth = Math.min(dm.widthPixels - dp(20), dp(560));
            dialog.getWindow().setLayout(
                    Math.max(dp(280), safeWidth),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    // ============================================================
    // EMPTY REPORT FLOW
    // ============================================================
    private void showEmptyReportOptionsDialog(boolean needsBlankFormSetup) {

        final boolean gr = AppLang.isGreek(this);

        AlertDialog.Builder builder =
                new AlertDialog.Builder(
                        this,
                        android.R.style.Theme_Material_Dialog_NoActionBar
                );

        LinearLayout root = buildGELPopupRoot(this);

        TextView title = new TextView(this);
        title.setText(gr
                ? "ΔΕΝ ΥΠΑΡΧΟΥΝ ΑΠΟΤΕΛΕΣΜΑΤΑ ΕΡΓΑΣΤΗΡΙΩΝ"
                : "NO LAB RESULTS AVAILABLE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18f);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(12));
        root.addView(title);

        TextView message = new TextView(this);
        message.setText(gr
                ? "Μπορείτε να δημιουργήσετε μια κενή φόρμα για χειρόγραφη συμπλήρωση "
                  + "ή να κοινοποιήσετε ένα αποθηκευμένο PDF."
                : "Create a blank form to fill in by hand, or share a saved PDF.");
        message.setTextColor(0xFF00FF9C);
        message.setTextSize(14f);
        message.setLineSpacing(0f, 1.18f);
        message.setGravity(Gravity.CENTER_HORIZONTAL);
        message.setPadding(dp(4), 0, dp(4), dp(16));
        root.addView(message);

        Button createBlank = gelButton(
                this,
                gr ? "ΔΗΜΙΟΥΡΓΙΑ ΚΕΝΗΣ ΦΟΡΜΑΣ"
                   : "CREATE BLANK FORM",
                0xFF0F8A3B
        );

        Button shareSaved = gelButton(
                this,
                gr ? "ΚΟΙΝΟΠΟΙΗΣΗ ΑΠΟΘΗΚΕΥΜΕΝΟΥ PDF" : "SHARE SAVED PDF",
                0xFF0F8A3B
        );

        Button cancel = gelButton(
                this,
                gr ? "ΑΚΥΡΟ" : "CANCEL",
                0xFF202020
        );

        root.addView(createBlank);
        root.addView(shareSaved);
        root.addView(cancel);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        builder.setView(scroll);
        final AlertDialog dialog = builder.create();

        cancel.setOnClickListener(v -> { finishSingleReport(false); dialog.dismiss(); });
        dialog.setOnCancelListener(d -> finishSingleReport(false));

        createBlank.setOnClickListener(v -> {
            dialog.dismiss();
            if (needsBlankFormSetup) {
                pendingBlankFormExport = true;
                showPersonalisedReportPurchaseDialog();
            } else {
                exportBlankServiceFormPdf();
            }
        });
        shareSaved.setOnClickListener(v -> {
            finishSingleReport(false);
            dialog.dismiss();
            pickSavedReportPdf();
        });

        dialog.show();

        com.gel.cleaner.GelButtonLayout.fitDialog(dialog);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            DisplayMetrics dm = getResources().getDisplayMetrics();
            int safeWidth = Math.min(dm.widthPixels - dp(20), dp(560));

            dialog.getWindow().setLayout(
                    Math.max(dp(280), safeWidth),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    private void exportBlankServiceFormPdf() {

        lockExportUI(true);

        new Thread(() -> {
            try {
                PdfDocument pdf = new PdfDocument();

                Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                textPaint.setTextSize(12f);
                textPaint.setColor(Color.BLACK);

                Paint titlePaint = new Paint(textPaint);
                titlePaint.setTextSize(14f);
                titlePaint.setFakeBoldText(true);

                Paint subtitlePaint = new Paint(textPaint);
                subtitlePaint.setTextSize(11f);

                Paint sectionPaint = new Paint(textPaint);
                sectionPaint.setFakeBoldText(true);

                int x = PAGE_MARGIN;

                // ----------------------------------------------------
                // PAGE 1 — professional header + device intake + notes
                // ----------------------------------------------------
                int pageNum = 1;
                PdfDocument.Page page1 = startPage(pdf, pageNum);
                Canvas c1 = page1.getCanvas();
                c1.drawColor(Color.WHITE);

                // Blank report uses its OWN first-page renderer.
                // Do not call drawReportHeader() here, because that method is
                // also used by normal reports and already contains intake fields.
                int y = drawBlankReportFirstPage(
                        c1,
                        x,
                        40,
                        titlePaint,
                        subtitlePaint,
                        textPaint,
                        sectionPaint
                );

                drawPageFooter(c1, pageNum);
                pdf.finishPage(page1);

                // ----------------------------------------------------
                // PAGE 2 — final manual completion / signatures
                // ----------------------------------------------------
                pageNum = 2;
                PdfDocument.Page page2 = startPage(pdf, pageNum);
                Canvas c2 = page2.getCanvas();
                c2.drawColor(Color.WHITE);

                y = 70;

                c2.drawText(
                        "FINAL SERVICE REPORT / ΤΕΛΙΚΗ ΑΝΑΦΟΡΑ SERVICE",
                        x,
                        y,
                        titlePaint
                );
                y += 36;

                c2.drawText(
                        "Repair Summary / Τι επισκευάστηκε",
                        x,
                        y,
                        sectionPaint
                );
                y += 22;

                for (int i = 0; i < 6; i++) {
                    c2.drawLine(x, y, x + 500, y, textPaint);
                    y += 24;
                }

                y += 14;

                c2.drawText(
                        "Additional Notes / Επιπλέον παρατηρήσεις",
                        x,
                        y,
                        sectionPaint
                );
                y += 22;

                for (int i = 0; i < 5; i++) {
                    c2.drawLine(x, y, x + 500, y, textPaint);
                    y += 24;
                }

                y += 30;

                int rightX = x + 300;

                c2.drawText(
                        "Technician Name / Όνομα τεχνικού:",
                        x,
                        y,
                        textPaint
                );
                c2.drawLine(x, y + 15, x + 250, y + 15, textPaint);

                c2.drawText(
                        "Customer Name / Όνομα πελάτη:",
                        rightX,
                        y,
                        textPaint
                );
                c2.drawLine(
                        rightX,
                        y + 15,
                        rightX + 250,
                        y + 15,
                        textPaint
                );

                y += 42;

                c2.drawText(
                        "Signature / Υπογραφή:",
                        x,
                        y,
                        textPaint
                );
                c2.drawLine(x, y + 15, x + 250, y + 15, textPaint);

                c2.drawText(
                        "Signature / Υπογραφή:",
                        rightX,
                        y,
                        textPaint
                );
                c2.drawLine(
                        rightX,
                        y + 15,
                        rightX + 250,
                        y + 15,
                        textPaint
                );

                y += 55;

                c2.drawText(
                        "Date / Ημερομηνία:",
                        x,
                        y,
                        textPaint
                );
                c2.drawLine(
                        x + 140,
                        y + 15,
                        x + 300,
                        y + 15,
                        textPaint
                );

                drawPageFooter(c2, pageNum);
                pdf.finishPage(page2);

                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                pdf.writeTo(bos);
                pdf.close();

                Uri uri = savePdfToDownloads(
                        "GEL_Blank_Service_Report_V4.pdf",
                        bos.toByteArray()
                );

                if (useSingleReportCreditForCurrentExport && billingManager != null) {
                    finishSingleReport(true);
                }

                runOnUiThread(() -> {
                    presentPdf(uri);

                    String msg = AppLang.isGreek(this)
                            ? "Η κενή φόρμα Service Report δημιουργήθηκε."
                            : "Blank Service Report created.";

                    onExportSuccess(msg);
                });

            } catch (Exception e) {
                finishSingleReport(false);
                runOnUiThread(() -> {
                    Toast.makeText(
                            this,
                            AppLang.isGreek(this)
                                    ? "Σφάλμα κατά τη δημιουργία της κενής φόρμας."
                                    : "Error creating blank Service Report.",
                            Toast.LENGTH_LONG
                    ).show();

                    lockExportUI(false);
                });

                e.printStackTrace();
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePreview();
        if (billingManager != null) billingManager.refreshPurchases();
        if (proLogoPreview != null) refreshProfessionalLogoPreview();
    }

    private void pickSavedReportPdf() {
        try {
            savedReportPdfPicker.launch(new String[]{"application/pdf"});
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Δεν βρέθηκε εφαρμογή επιλογής αρχείων."
                    : "No file picker is available.", Toast.LENGTH_LONG).show();
        }
    }


    // ============================================================
    // PROFESSIONAL REPORT PERSONALIZATION — STEP 1
    // Billing and PDF branding are intentionally NOT added yet.
    // ============================================================
    private View buildProfessionalProfileSection() {

        final boolean gr = AppLang.isGreek(this);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(14), dp(14), dp(14));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF151515);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(2), 0xFFFFD700);
        card.setBackground(bg);

        LinearLayout.LayoutParams cardLp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        cardLp.setMargins(0, 0, 0, dp(18));
        card.setLayoutParams(cardLp);

        TextView title = new TextView(this);
        title.setText("PROFESSIONAL REPORT PERSONALIZATION");
        title.setTextColor(0xFFFFD700);
        title.setTextSize(16f);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(8));
        card.addView(title);

        TextView hint = new TextView(this);
        hint.setText(gr
                ? "Αποθήκευσε το λογότυπο και τα στοιχεία της επιχείρησής σου. "
                  + "Στο επόμενο βήμα θα χρησιμοποιούνται στα personalised PDF reports."
                : "Save your logo and business details. In the next step they will be used "
                  + "in personalised PDF reports.");
        hint.setTextColor(0xFF00FF9C);
        hint.setTextSize(13f);
        hint.setGravity(Gravity.CENTER_HORIZONTAL);
        hint.setLineSpacing(0f, 1.15f);
        hint.setPadding(0, 0, 0, dp(12));
        card.addView(hint);

        proLogoPreview = new ImageView(this);
        proLogoPreview.setAdjustViewBounds(true);
        proLogoPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        proLogoPreview.setBackgroundColor(0xFF0B0B0B);
        proLogoPreview.setPadding(dp(8), dp(8), dp(8), dp(8));

        LinearLayout.LayoutParams logoLp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(120)
                );
        logoLp.setMargins(0, 0, 0, dp(10));
        card.addView(proLogoPreview, logoLp);

        refreshProfessionalLogoPreview();

        Button uploadLogo = gelButton(this, "UPLOAD YOUR LOGO", 0xFF202020);
        uploadLogo.setOnClickListener(v -> openProfessionalLogoPicker());
        card.addView(uploadLogo);

        Button companyDetails = gelButton(
                this,
                gr ? "ΣΤΟΙΧΕΙΑ ΕΤΑΙΡΕΙΑΣ / ΤΕΧΝΙΚΟΥ"
                   : "COMPANY / TECHNICIAN DETAILS",
                0xFF0F8A3B
        );
        companyDetails.setOnClickListener(v -> showProfessionalProfileDialog());
        card.addView(companyDetails);

        TextView status = new TextView(this);
        status.setText(buildProfessionalProfileStatus());
        status.setTextColor(Color.WHITE);
        status.setTextSize(12f);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, dp(10), 0, 0);
        card.addView(status);

        return card;
    }

    private void openProfessionalLogoPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, REQ_PICK_PRO_LOGO);
        } catch (Throwable t) {
            Toast.makeText(
                    this,
                    AppLang.isGreek(this)
                            ? "Δεν ήταν δυνατό να ανοίξει η επιλογή εικόνας."
                            : "Could not open image picker.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode != REQ_PICK_PRO_LOGO || resultCode != RESULT_OK || data == null) return;

        Uri uri = data.getData();
        if (uri == null) return;

        try {
            int flags = data.getFlags()
                    & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            try {
                if ((flags & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0) {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }
            } catch (Throwable ignore) {}

            getSharedPreferences(PRO_PROFILE_PREFS, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_LOGO_URI, uri.toString())
                    .apply();

            refreshProfessionalLogoPreview();

            Toast.makeText(
                    this,
                    AppLang.isGreek(this) ? "Το λογότυπο αποθηκεύτηκε." : "Logo saved.",
                    Toast.LENGTH_SHORT
            ).show();

        } catch (Throwable t) {
            Toast.makeText(
                    this,
                    AppLang.isGreek(this)
                            ? "Αποτυχία αποθήκευσης λογοτύπου."
                            : "Could not save logo.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void refreshProfessionalLogoPreview() {

        if (proLogoPreview == null) return;

        String savedUri = getSharedPreferences(PRO_PROFILE_PREFS, MODE_PRIVATE)
                .getString(KEY_LOGO_URI, null);

        if (savedUri == null || savedUri.trim().isEmpty()) {
            proLogoPreview.setImageResource(R.drawable.gel_logo);
            return;
        }

        try {
            // Keep at least 2x the visible preview resolution, not the full
            // camera-size original. Use the screen width before layout completes.
            int width = proLogoPreview.getWidth();
            if (width <= 0) width = getResources().getDisplayMetrics().widthPixels;
            int height = proLogoPreview.getHeight();
            if (height <= 0) height = dp(120);
            android.graphics.drawable.Drawable preview = ReportBitmapLoader.preview(
                    getContentResolver(), getResources(), Uri.parse(savedUri),
                    Math.max(1, width) * 2, Math.max(1, height) * 2);
            if (preview != null) {
                proLogoPreview.setImageDrawable(preview);
            } else {
                proLogoPreview.setImageResource(R.drawable.gel_logo);
            }
        } catch (Exception t) {
            proLogoPreview.setImageResource(R.drawable.gel_logo);
        }
    }

    private void showProfessionalProfileDialog() {

        final boolean gr = AppLang.isGreek(this);
        final SharedPreferences sp =
                getSharedPreferences(PRO_PROFILE_PREFS, MODE_PRIVATE);

        AlertDialog.Builder builder =
                new AlertDialog.Builder(
                        this,
                        android.R.style.Theme_Material_Dialog_NoActionBar
                );

        LinearLayout root = buildGELPopupRoot(this);

        TextView title = new TextView(this);
        title.setText(gr
                ? "ΣΤΟΙΧΕΙΑ ΕΤΑΙΡΕΙΑΣ / ΤΕΧΝΙΚΟΥ"
                : "COMPANY / TECHNICIAN DETAILS");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18f);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(12));
        root.addView(title);

        ScrollView bodyScroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);

        EditText businessName = profileField(gr ? "Επωνυμία επιχείρησης" : "Business name",
                sp.getString(KEY_BUSINESS_NAME, ""));
        EditText technicianName = profileField(gr ? "Ονοματεπώνυμο τεχνικού / υπευθύνου" : "Technician / responsible person",
                sp.getString(KEY_TECHNICIAN_NAME, ""));
        EditText address = profileField(gr ? "Διεύθυνση" : "Address",
                sp.getString(KEY_ADDRESS, ""));
        EditText city = profileField(gr ? "Πόλη" : "City",
                sp.getString(KEY_CITY, ""));
        EditText postalCode = profileField(gr ? "Τ.Κ." : "Postal code",
                sp.getString(KEY_POSTAL_CODE, ""));
        EditText country = profileField(gr ? "Χώρα" : "Country",
                sp.getString(KEY_COUNTRY, ""));
        EditText phone = profileField(gr ? "Τηλέφωνο" : "Phone",
                sp.getString(KEY_PHONE, ""));
        phone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        EditText email = profileField("Email", sp.getString(KEY_EMAIL, ""));
        email.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText website = profileField("Website", sp.getString(KEY_WEBSITE, ""));
        EditText vat = profileField(gr ? "ΑΦΜ / VAT Number" : "VAT Number / Tax ID",
                sp.getString(KEY_VAT, ""));
        EditText taxOffice = profileField(gr ? "ΔΟΥ / Tax Office" : "Tax Office",
                sp.getString(KEY_TAX_OFFICE, ""));

        body.addView(businessName);
        body.addView(technicianName);
        body.addView(address);
        body.addView(city);
        body.addView(postalCode);
        body.addView(country);
        body.addView(phone);
        body.addView(email);
        body.addView(website);
        body.addView(vat);
        body.addView(taxOffice);

        bodyScroll.addView(body);

        LinearLayout.LayoutParams scrollLp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                );
        root.addView(bodyScroll, scrollLp);

        Button save = gelButton(this, gr ? "ΑΠΟΘΗΚΕΥΣΗ" : "SAVE", 0xFF0F8A3B);
        Button cancel = gelButton(this, gr ? "ΑΚΥΡΟ" : "CANCEL", 0xFF202020);

        root.addView(save);
        root.addView(cancel);

        builder.setView(root);
        final AlertDialog dialog = builder.create();

        cancel.setOnClickListener(v -> dialog.dismiss());

        save.setOnClickListener(v -> {
            sp.edit()
                    .putString(KEY_BUSINESS_NAME, valueOf(businessName))
                    .putString(KEY_TECHNICIAN_NAME, valueOf(technicianName))
                    .putString(KEY_ADDRESS, valueOf(address))
                    .putString(KEY_CITY, valueOf(city))
                    .putString(KEY_POSTAL_CODE, valueOf(postalCode))
                    .putString(KEY_COUNTRY, valueOf(country))
                    .putString(KEY_PHONE, valueOf(phone))
                    .putString(KEY_EMAIL, valueOf(email))
                    .putString(KEY_WEBSITE, valueOf(website))
                    .putString(KEY_VAT, valueOf(vat))
                    .putString(KEY_TAX_OFFICE, valueOf(taxOffice))
                    .apply();

            Toast.makeText(
                    this,
                    gr ? "Τα επαγγελματικά στοιχεία αποθηκεύτηκαν."
                       : "Professional profile saved.",
                    Toast.LENGTH_SHORT
            ).show();

            dialog.dismiss();
            recreate();
        });

        dialog.show();

        com.gel.cleaner.GelButtonLayout.fitDialog(dialog);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            DisplayMetrics dm = getResources().getDisplayMetrics();
            int safeWidth = Math.min(dm.widthPixels - dp(20), dp(560));
            int safeHeight = (int) (dm.heightPixels * 0.92f);

            dialog.getWindow().setLayout(
                    Math.max(dp(280), safeWidth),
                    safeHeight
            );
        }
    }

    private EditText profileField(String hint, String value) {

        EditText field = new EditText(this);
        field.setHint(hint);
        field.setText(value == null ? "" : value);
        field.setTextColor(Color.WHITE);
        field.setHintTextColor(0xFFAAAAAA);
        field.setTextSize(14f);
        field.setSingleLine(true);
        field.setPadding(dp(12), dp(10), dp(12), dp(10));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF0B0B0B);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), 0xFFFFD700);
        field.setBackground(bg);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        lp.setMargins(0, 0, 0, dp(10));
        field.setLayoutParams(lp);

        return field;
    }

    private String valueOf(EditText field) {
        return field == null ? "" : field.getText().toString().trim();
    }

    private String buildProfessionalProfileStatus() {

        SharedPreferences sp = getSharedPreferences(PRO_PROFILE_PREFS, MODE_PRIVATE);

        boolean hasLogo = sp.getString(KEY_LOGO_URI, null) != null;
        boolean hasBusiness = !sp.getString(KEY_BUSINESS_NAME, "").trim().isEmpty();

        if (AppLang.isGreek(this)) {
            if (hasLogo && hasBusiness) return "✓ Το επαγγελματικό προφίλ είναι έτοιμο.";
            if (hasLogo || hasBusiness) return "• Το επαγγελματικό προφίλ είναι μερικώς συμπληρωμένο.";
            return "• Δεν έχουν αποθηκευτεί ακόμα στοιχεία επαγγελματικού προφίλ.";
        }

        if (hasLogo && hasBusiness) return "✓ Professional profile is ready.";
        if (hasLogo || hasBusiness) return "• Professional profile is partially completed.";
        return "• No professional profile details saved yet.";
    }


    // ============================================================
    // PROFESSIONAL PROFILE — STEP 2 PDF BRANDING HELPERS
    // ============================================================
    private SharedPreferences proProfilePrefs() {
        return getSharedPreferences(PRO_PROFILE_PREFS, MODE_PRIVATE);
    }

    private String proValue(String key) {
        return proProfilePrefs().getString(key, "").trim();
    }

    private Bitmap getProfessionalLogoBitmap() {
        String savedUri = proProfilePrefs().getString(KEY_LOGO_URI, null);

        if (savedUri != null && !savedUri.trim().isEmpty()) {
            try {
                Bitmap b = ReportBitmapLoader.reportUri(getContentResolver(), Uri.parse(savedUri));
                if (b != null) return b;
            } catch (Exception ignore) {}
        }

        return getGelLogoBitmap();
    }

    private Bitmap getGelLogoBitmap() {
        if (gelLogo == null) {
            gelLogo = ReportBitmapLoader.reportResource(getResources(), R.drawable.gel_logo);
        }
        return gelLogo;
    }

    private String professionalCompanyName() {
        String business = proValue(KEY_BUSINESS_NAME);
        return business.isEmpty() ? "GDiolitsis Engine Lab (GEL)" : business;
    }

    private int drawWrappedLine(
            Canvas canvas,
            String value,
            int x,
            int y,
            Paint paint,
            int maxWidth
    ) {
        if (canvas == null || paint == null || value == null) return y;

        String remaining = value.trim();
        if (remaining.isEmpty()) return y;

        final int lineHeight =
                Math.max(16, (int) Math.ceil(paint.getFontSpacing()));

        while (!remaining.isEmpty()) {

            int count = paint.breakText(
                    remaining,
                    true,
                    Math.max(80, maxWidth),
                    null
            );

            if (count <= 0) count = Math.min(1, remaining.length());

            // Prefer breaking on a space instead of cutting a word.
            if (count < remaining.length()) {
                int lastSpace = remaining.lastIndexOf(' ', count - 1);
                if (lastSpace > 0) count = lastSpace;
            }

            String line = remaining.substring(0, count).trim();

            if (!line.isEmpty()) {
                canvas.drawText(line, x, y, paint);
                y += lineHeight;
            }

            remaining = remaining.substring(count).trim();
        }

        return y;
    }

    private int drawProfessionalCompanyDetails(
            Canvas c,
            int x,
            int y,
            Paint text,
            int maxWidth
    ) {
        Paint detailPaint = new Paint(text);
        detailPaint.setTextSize(Math.max(9f, text.getTextSize() - 1f));

        String technician = proValue(KEY_TECHNICIAN_NAME);
        if (!technician.isEmpty()) {
            y = drawWrappedLine(c, "Technician / Τεχνικός: " + technician, x, y, detailPaint, maxWidth);
        }

        String address = proValue(KEY_ADDRESS);
        String city = proValue(KEY_CITY);
        String postal = proValue(KEY_POSTAL_CODE);
        String country = proValue(KEY_COUNTRY);

        StringBuilder addr = new StringBuilder();
        if (!address.isEmpty()) addr.append(address);
        if (!city.isEmpty()) {
            if (addr.length() > 0) addr.append(", ");
            addr.append(city);
        }
        if (!postal.isEmpty()) {
            if (addr.length() > 0) addr.append(" ");
            addr.append(postal);
        }
        if (!country.isEmpty()) {
            if (addr.length() > 0) addr.append(", ");
            addr.append(country);
        }
        if (addr.length() > 0) {
            y = drawWrappedLine(c, "Address / Διεύθυνση: " + addr, x, y, detailPaint, maxWidth);
        }

        String phone = proValue(KEY_PHONE);
        if (!phone.isEmpty()) {
            y = drawWrappedLine(c, "Phone / Τηλέφωνο: " + phone, x, y, detailPaint, maxWidth);
        }

        String email = proValue(KEY_EMAIL);
        if (!email.isEmpty()) {
            y = drawWrappedLine(c, "Email: " + email, x, y, detailPaint, maxWidth);
        }

        String website = proValue(KEY_WEBSITE);
        if (!website.isEmpty()) {
            y = drawWrappedLine(c, "Website: " + website, x, y, detailPaint, maxWidth);
        }

        String vat = proValue(KEY_VAT);
        if (!vat.isEmpty()) {
            y = drawWrappedLine(c, "VAT / ΑΦΜ: " + vat, x, y, detailPaint, maxWidth);
        }

        String taxOffice = proValue(KEY_TAX_OFFICE);
        if (!taxOffice.isEmpty()) {
            y = drawWrappedLine(c, "Tax Office / ΔΟΥ: " + taxOffice, x, y, detailPaint, maxWidth);
        }

        return y;
    }

    // ============================================================
    // FREE SERVICE REPORT PREVIEW
    // ============================================================
    private View buildServiceReportPreview() {

        final boolean gr = AppLang.isGreek(this);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(10), dp(14), dp(10), dp(14));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF151515);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(2), 0xFFFFD700);
        card.setBackground(bg);

        LinearLayout.LayoutParams cardLp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
        cardLp.setMargins(0, 0, 0, dp(18));
        card.setLayoutParams(cardLp);

        TextView title = previewText(
                gr ? "ΠΡΟΕΠΙΣΚΟΠΗΣΗ ΕΠΑΓΓΕΛΜΑΤΙΚΗΣ ΑΝΑΦΟΡΑΣ"
                   : "PROFESSIONAL REPORT PREVIEW",
                14f,
                0xFF00FF9C,
                true
        );
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(12));
        card.addView(title);

        ImageView reportPreview = new ImageView(this);
        reportPreview.setImageResource(R.drawable.gel_report_preview);
        reportPreview.setAdjustViewBounds(true);
        reportPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        reportPreview.setContentDescription(
                gr ? "Δείγμα επαγγελματικής αναφοράς GEL Service Report"
                   : "Sample professional GEL Service Report"
        );
        card.addView(reportPreview, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        TextView proNote = previewText(
                gr
                        ? (isGelProActive() ? "" : "🔒 ")
                          + "Αποθήκευση & εξαγωγή PDF — GEL PRO"
                        : (isGelProActive() ? "" : "🔒 ")
                          + "Save & export PDF — GEL PRO",
                14f,
                0xFFFFD700,
                true
        );
        proNote.setGravity(Gravity.CENTER);
        proNote.setPadding(0, dp(16), 0, 0);
        card.addView(proNote);

        return card;
    }

    private TextView previewText(
            String text,
            float size,
            int color,
            boolean bold
    ) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(null, Typeface.BOLD);
        return v;
    }

    // ============================================================
    // GEL PRO — EXPORT ENTITLEMENT
    // ============================================================
    private boolean isGelProActive() {
        return GelProEntitlement.isActive(this);
    }

    private boolean requireGelProExport() {
        if (isGelProActive()) return true;

        showGelProExportDialog();
        return false;
    }

    // ============================================================
    // GEL PRO — EXPORT SERVICE REPORT POPUP
    // Same GEL black/gold language-switch pattern as the locked labs.
    // ============================================================
    private void showGelProExportDialog() {

        final boolean[] popupGreek = { AppLang.isGreek(this) };

        AlertDialog.Builder builder =
                new AlertDialog.Builder(
                        this,
                        android.R.style.Theme_Material_Dialog_NoActionBar
                );
        builder.setCancelable(true);

        LinearLayout root = buildGELPopupRoot(this);

        LinearLayout header =
                buildPopupHeader(
                        this,
                        popupGreek[0]
                                ? "GEL PRO — Επαγγελματική λειτουργία"
                                : "GEL PRO — Professional Feature"
                );

        TextView headerTitle = null;
        if (header.getChildCount() > 0 &&
                header.getChildAt(0) instanceof TextView) {
            headerTitle = (TextView) header.getChildAt(0);
        }
        root.addView(header);

        LinearLayout langRow = new LinearLayout(this);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langRow.setGravity(Gravity.CENTER);
        langRow.setPadding(0, 0, 0, dp(10));

        Button btnEl = gelButton(this, "EL", 0xFF202020);
        Button btnEn = gelButton(this, "EN", 0xFF202020);

        LinearLayout.LayoutParams elLp =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );
        elLp.setMargins(dp(2), 0, dp(4), 0);

        LinearLayout.LayoutParams enLp =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );
        enLp.setMargins(dp(4), 0, dp(2), 0);

        btnEl.setLayoutParams(elLp);
        btnEn.setLayoutParams(enLp);
        langRow.addView(btnEl);
        langRow.addView(btnEn);
        root.addView(langRow);

        ScrollView bodyScroll = new ScrollView(this);
        bodyScroll.setFillViewport(false);
        bodyScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

        LinearLayout.LayoutParams scrollLp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                );
        bodyScroll.setLayoutParams(scrollLp);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);

        TextView feature = new TextView(this);
        feature.setTextColor(Color.WHITE);
        feature.setTextSize(17f);
        feature.setTypeface(null, Typeface.BOLD);
        feature.setGravity(Gravity.CENTER);
        feature.setPadding(0, dp(4), 0, dp(12));
        body.addView(feature);

        TextView msg = new TextView(this);
        msg.setTextColor(0xFF00FF9C);
        msg.setTextSize(15f);
        msg.setGravity(Gravity.CENTER_HORIZONTAL);
        msg.setLineSpacing(0f, 1.15f);
        body.addView(msg);

        bodyScroll.addView(body);
        root.addView(bodyScroll);

        TextView price = new TextView(this);
        price.setTextColor(0xFFFFD700);
        price.setTextSize(17f);
        price.setTypeface(null, Typeface.BOLD);
        price.setGravity(Gravity.CENTER);
        price.setPadding(0, dp(10), 0, dp(8));
        root.addView(price);

        Button notNow =
                gelButton(
                        this,
                        popupGreek[0] ? "Όχι τώρα" : "Not now",
                        0xFF202020
                );
        root.addView(notNow);

        Button pro =
                gelButton(
                        this,
                        "GEL PRO",
                        0xFF0F8A3B
                );
        root.addView(pro);

        final TextView finalHeaderTitle = headerTitle;

        Runnable render = () -> {
            boolean gr = popupGreek[0];

            if (finalHeaderTitle != null) {
                finalHeaderTitle.setText(
                        gr
                                ? "GEL PRO — Επαγγελματική λειτουργία"
                                : "GEL PRO — Professional Feature"
                );
            }

            feature.setText("Export Service Report");

            msg.setText(
                    gr
                            ? "Επαγγελματική αναφορά διάγνωσης για τον πελάτη\n\n" +
                              "Δημιουργήστε ολοκληρωμένη αναφορά service με τα αποτελέσματα των διαγνωστικών ελέγχων GEL.\n\n" +
                              "✓ Επαγγελματική μορφοποίηση αναφοράς\n" +
                              "✓ Στοιχεία συσκευής και διάγνωσης\n" +
                              "✓ Συγκεντρωτικά αποτελέσματα εργαστηρίων\n" +
                              "✓ Βασικά τεχνικά ευρήματα\n" +
                              "✓ Τελική κατάσταση συσκευής\n" +
                              "✓ Ημερομηνία και στοιχεία διάγνωσης\n" +
                              "✓ Diagnostic ID\n" +
                              "✓ Αναφορά κατάλληλη για αποθήκευση, εκτύπωση ή παράδοση στον πελάτη\n\n" +
                              "Προαιρετική εξατομίκευση επαγγελματία\n" +
                              "Λογότυπο, επωνυμία και στοιχεία τεχνικού/καταστήματος.\n" +
                              "Εφάπαξ ενεργοποίηση: 29,99 €\n\n" +
                              "Η εξατομίκευση θα ενεργοποιηθεί σε επόμενο στάδιο."
                            : "Professional diagnostic report for your customer\n\n" +
                              "Create a complete service report using the results of GEL diagnostic tests.\n\n" +
                              "✓ Professional report formatting\n" +
                              "✓ Device and diagnostic information\n" +
                              "✓ Consolidated laboratory results\n" +
                              "✓ Key technical findings\n" +
                              "✓ Final device condition\n" +
                              "✓ Diagnostic date and information\n" +
                              "✓ Diagnostic ID\n" +
                              "✓ Report suitable for saving, printing or delivery to the customer\n\n" +
                              "Optional professional personalization\n" +
                              "Logo, business name and technician/shop details.\n" +
                              "One-time activation: €29.99\n\n" +
                              "Personalization will be enabled in a later stage."
            );

            price.setText(
                    gr
                            ? "Συνδρομή: 4,99 € / μήνα"
                            : "Subscription: €4.99 / month"
            );

            notNow.setText(gr ? "Όχι τώρα" : "Not now");
            pro.setText("GEL PRO");

            btnEl.setAlpha(gr ? 1.0f : 0.55f);
            btnEn.setAlpha(gr ? 0.55f : 1.0f);

            bodyScroll.post(() -> bodyScroll.scrollTo(0, 0));
        };

        btnEl.setOnClickListener(v -> {
            popupGreek[0] = true;
            render.run();
        });

        btnEn.setOnClickListener(v -> {
            popupGreek[0] = false;
            render.run();
        });

        render.run();

        builder.setView(root);
        final AlertDialog dialog = builder.create();

        notNow.setOnClickListener(v -> dialog.dismiss());

        // Temporary until Google Play Billing purchase flow is connected.
        pro.setOnClickListener(v -> { dialog.dismiss(); billingManager.launchGelProPurchase(this); });

        dialog.setOnKeyListener((d, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK &&
                    event.getAction() == KeyEvent.ACTION_UP) {
                d.dismiss();
                return true;
            }
            return false;
        });

        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
            com.gel.cleaner.GelButtonLayout.fitDialog(dialog);

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(
                        new ColorDrawable(Color.TRANSPARENT)
                );

                DisplayMetrics dm = getResources().getDisplayMetrics();

                int safeWidth =
                        Math.min(dm.widthPixels - dp(20), dp(560));

                int safeHeight =
                        (int) (dm.heightPixels * 0.92f);

                dialog.getWindow().setLayout(
                        Math.max(dp(280), safeWidth),
                        safeHeight
                );
            }
        }
    }

    private LinearLayout buildPopupHeader(Context ctx, String titleText) {
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(12));

        TextView title = new TextView(ctx);
        title.setText(titleText);
        title.setTextColor(Color.WHITE);
        title.setTextSize(18f);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.START);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                );
        title.setLayoutParams(lp);
        header.addView(title);
        return header;
    }

    private Button gelButton(Context ctx, String text, int bgColor) {
        Button b = new com.gel.cleaner.GelButton(ctx);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15f);
        b.setTypeface(null, Typeface.BOLD);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(3), 0xFFFFD700);
        b.setBackgroundTintList(null);
        b.setBackground(bg);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );
        lp.setMargins(0, dp(10), 0, 0);
        b.setLayoutParams(lp);
        return b;
    }

    private LinearLayout buildGELPopupRoot(Context ctx) {
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(22), dp(24), dp(18));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF101010);
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(4), 0xFFFFD700);
        root.setBackground(bg);
        return root;
    }

    public int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (value * density + 0.5f);
    }

    private void lockExportUI(boolean lock) {
        if (btnTxt != null) {
            btnTxt.setEnabled(!lock);
            btnTxt.setAlpha(lock ? 0.5f : 1f);
        }

        if (exportProgress != null) {
            exportProgress.setVisibility(lock ? View.VISIBLE : View.GONE);
        }
    }

    // ==========================================================
    // TXT PDF ENGINE
    // ==========================================================
    private void exportTxtToPdf() {

        if (!remoteReportAllowed() || reportSourceEmpty()) {
            finishSingleReport(false);
            runOnUiThread(() -> {
                if (remoteSessionId == null) showEmptyReportOptionsDialog(false);
                else Toast.makeText(this, AppLang.isGreek(this)
                        ? "Δεν υπάρχουν διαθέσιμα διαγνωστικά πελάτη."
                        : "No customer diagnostic data available.",
                        Toast.LENGTH_LONG).show();
                lockExportUI(false);
            });
            return;
        }

        try {
            String identity = reportIdentity();
            String text = reportSourceText();
            String[] lines = text.split("\\n+");
            boolean[] visibleLines = GELServiceReportLinePolicy.visibleMask(lines);
            java.util.List<GELServiceLog.PdfRow> pdfRows = reportSourceRows();
            int rowIndex = 0;

            PdfDocument pdf = new PdfDocument();

            Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setTextSize(12f);
            textPaint.setColor(Color.BLACK);

            Paint emojiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            emojiPaint.setTextSize(12f);

            int marginX = PAGE_MARGIN;
            int lineHeight = 18;
            int pageNum = 1;

            PdfDocument.Page page = startPage(pdf, pageNum);
            Canvas canvas = page.getCanvas();
            canvas.drawColor(Color.WHITE);

            Paint titlePaint = new Paint(textPaint);
            titlePaint.setTextSize(14f);
            titlePaint.setFakeBoldText(true);

            Paint subtitlePaint = new Paint(textPaint);
            subtitlePaint.setTextSize(11f);

            int y = drawReportHeader(
                    canvas,
                    marginX,
                    40,
                    titlePaint,
                    subtitlePaint,
                    textPaint,
                    true
            );

            ReportNotes intakeNotes = new ReportNotes(pdf, page, pageNum, y, textPaint);
            intakeNotes.draw("Notes / Παρατηρήσεις:", reportForm.text(ServiceReportForm.Field.INTAKE_NOTES), 3);
            page = intakeNotes.page;
            pageNum = intakeNotes.number;
            canvas = page.getCanvas();
            y = intakeNotes.y;

            for (int reportLineIndex = 0; reportLineIndex < lines.length; reportLineIndex++) {
                String cleanLine = lines[reportLineIndex] == null
                        ? "" : lines[reportLineIndex].trim();

                // Skip presentation-only dividers, but consume their original
                // PDF row so the subsequent evidence colors stay aligned.
                if (!visibleLines[reportLineIndex]) {
                    if (!cleanLine.isEmpty()) {
                        while (rowIndex < pdfRows.size()
                                && pdfRows.get(rowIndex).text.trim().isEmpty()) rowIndex++;
                        if (rowIndex < pdfRows.size()) rowIndex++;
                    }
                    continue;
                }

                if (cleanLine.isEmpty()) {
                    y += lineHeight / 2;
                    continue;
                }

                if (y > PAGE_HEIGHT - 60) {
                    drawPageFooter(canvas, pageNum);
                    pdf.finishPage(page);
                    page = startPage(pdf, ++pageNum);
                    canvas = page.getCanvas();
                    canvas.drawColor(Color.WHITE);
                    y = drawReportHeader(
                            canvas,
                            marginX,
                            40,
                            titlePaint,
                            subtitlePaint,
                            textPaint,
                            false
                    );
                }

                while (rowIndex < pdfRows.size()
                        && pdfRows.get(rowIndex).text.trim().isEmpty()) rowIndex++;
                GELServiceLog.PdfRow matchedRow = rowIndex < pdfRows.size()
                        ? pdfRows.get(rowIndex++) : null;
                // Never guess a color if this text is not the same stored row.
                if (matchedRow != null
                        && !cleanLine.equals(matchedRow.text.trim())) matchedRow = null;
                String printValue = null;
                Integer printColor = matchedRow == null ? null
                        : pdfValuePrintColor(matchedRow.valueColor);
                if (printColor != null) {
                    if (matchedRow.valueStart >= 0
                            && matchedRow.valueStart < matchedRow.text.length()) {
                        printValue = matchedRow.text.substring(matchedRow.valueStart).trim();
                    } else {
                        int colon = cleanLine.indexOf(':');
                        if (colon >= 0 && colon + 1 < cleanLine.length()) {
                            printValue = cleanLine.substring(colon + 1).trim();
                        }
                    }
                }

                String formatted = formatPdfLine(cleanLine);
                String[] subLines = formatted.split("\\n");

                for (String sub : subLines) {
                    if (sub.trim().isEmpty()) {
                        y += lineHeight / 2;
                        continue;
                    }

                    // Width-measured, LOSSLESS PDF wrapping. Apple source URLs
                    // must not run beyond the page edge or disappear when long.
                    // Keep the source-matched value-color boundary after wrap.
                    int sourceValueAt = printColor != null && printValue != null
                            && !printValue.isEmpty() && sub.endsWith(printValue)
                            ? sub.length() - printValue.length() : -1;
                    java.util.List<GELPdfMeasuredLineWrap.Fragment> fragments =
                            GELPdfMeasuredLineWrap.split(sub,
                                    PAGE_WIDTH - 2f * marginX - 18f,
                                    piece -> textPaint.measureText(piece));
                    for (GELPdfMeasuredLineWrap.Fragment fragment : fragments) {
                        if (y > PAGE_HEIGHT - 60) {
                            drawPageFooter(canvas, pageNum);
                            pdf.finishPage(page);

                            page = startPage(pdf, ++pageNum);
                            canvas = page.getCanvas();
                            canvas.drawColor(Color.WHITE);
                            y = drawReportHeader(
                                    canvas, marginX, 40,
                                    titlePaint, subtitlePaint, textPaint, false);
                        }
                        String coloredSuffix = sourceValueAt >= 0
                                && fragment.end > sourceValueAt
                                ? fragment.text.substring(Math.max(0,
                                        sourceValueAt - fragment.start))
                                : null;
                        drawLineWithColoredEmoji(canvas, fragment.text, marginX,
                                y, textPaint, emojiPaint, coloredSuffix,
                                coloredSuffix == null ? null : printColor);
                        y += lineHeight;
                    }
                }
            }

            ReportNotes serviceNotes = new ReportNotes(pdf, page, pageNum, y + 22, textPaint);
            serviceNotes.draw("Repair Summary / Τι επισκευάστηκε",
                    reportForm.text(ServiceReportForm.Field.REPAIR), 4);
            serviceNotes.draw("Additional Notes / Επιπλέον παρατηρήσεις",
                    reportForm.text(ServiceReportForm.Field.NOTES), 3);
            page = serviceNotes.page;
            pageNum = serviceNotes.number;
            canvas = page.getCanvas();
            y = serviceNotes.y;

            if (y > PAGE_HEIGHT - 160) {
                drawPageFooter(canvas, pageNum);
                pdf.finishPage(page);

                page = startPage(pdf, ++pageNum);
                canvas = page.getCanvas();
                canvas.drawColor(Color.WHITE);

                y = drawReportHeader(
                        canvas,
                        marginX,
                        40,
                        titlePaint,
                        subtitlePaint,
                        textPaint,
                        false
                );
            }

            y += 40;

            int rightX = PAGE_WIDTH / 2 + 12;

            canvas.drawText("Technician Name / Όνομα τεχνικού:", marginX, y, textPaint);
            drawReportEntry(canvas, reportForm.text(ServiceReportForm.Field.TECHNICIAN),
                    marginX, y + 16, rightX - 22, textPaint);

            y += 30;

            canvas.drawText("Signature / Υπογραφή:", marginX, y, textPaint);
            drawReportSignature(canvas, reportForm.technicianSignature,
                    marginX, y, rightX - 22, textPaint);

            int yRight = y - 30;

            canvas.drawText("Customer Name / Όνομα πελάτη:", rightX, yRight, textPaint);
            drawReportEntry(canvas, reportForm.text(ServiceReportForm.Field.CUSTOMER),
                    rightX, yRight + 16, PAGE_WIDTH - PAGE_MARGIN, textPaint);

            yRight += 30;

            canvas.drawText("Signature / Υπογραφή:", rightX, yRight, textPaint);
            drawReportSignature(canvas, reportForm.customerSignature,
                    rightX, yRight, PAGE_WIDTH - PAGE_MARGIN, textPaint);

            y += 50;

            canvas.drawText("Date / Ημερομηνία:", marginX, y, textPaint);
            drawReportEntry(canvas, reportForm.text(ServiceReportForm.Field.DATE),
                    marginX + 140, y, PAGE_WIDTH - PAGE_MARGIN, textPaint);

            drawPageFooter(canvas, pageNum);
            pdf.finishPage(page);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try {
                pdf.writeTo(bos);
            } finally {
                pdf.close();
            }
            showReportPdfPreview(bos.toByteArray(), identity);
        } catch (Exception e) {
            reportExportFailed(e);
        }
    }

    private int drawIntakeChecklist(Canvas canvas, int x, int y, Paint text, ServiceReportForm form) {
        Paint heading = new Paint(text);
        heading.setFakeBoldText(true);
        canvas.drawText("Device intake condition / Κατάσταση παραλαβής συσκευής", x, y, heading);
        y += 18;

        Paint boxes = new Paint(text);
        boxes.setStyle(Paint.Style.STROKE);
        boxes.setStrokeWidth(1.5f);
        for (int item = 0; item < ServiceReportForm.intakeCount(); item++) {
            int status = form == null ? ServiceReportForm.UNCHECKED : form.intakeStatus(item);
            drawIntakeBox(canvas, x, y, status == ServiceReportForm.OK, boxes);
            canvas.drawText(" OK", x + 14, y, text);
            drawIntakeBox(canvas, x + 80, y, status == ServiceReportForm.DAMAGED, boxes);
            canvas.drawText(" DAMAGED", x + 94, y, text);
            drawFittedEntry(canvas, "— " + ServiceReportForm.intakePdfLabel(item),
                    x + 170, y, PAGE_WIDTH - PAGE_MARGIN, text);
            y += 16;
        }
        return y + 24;
    }

    private static void drawIntakeBox(Canvas canvas, int x, int y, boolean checked, Paint paint) {
        canvas.drawRect(x, y - 9, x + 10, y + 1, paint);
        if (checked) {
            canvas.drawLine(x + 2, y - 4, x + 4, y - 1, paint);
            canvas.drawLine(x + 4, y - 1, x + 8, y - 7, paint);
        }
    }

    private static void drawFittedEntry(Canvas canvas, String value, int x, int y, int end, Paint text) {
        Paint fit = new Paint(text);
        float width = fit.measureText(value);
        if (width > end - x) fit.setTextScaleX((end - x) / width);
        canvas.drawText(value, x, y, fit);
    }

    private static void drawReportEntry(Canvas canvas, String value, int x, int y, int end, Paint text) {
        if (!value.isEmpty()) drawFittedEntry(canvas, value, x + 2, y, end - 2, text);
        canvas.drawLine(x, y + 4, end, y + 4, text);
    }

    private static void drawReportSignature(Canvas canvas, Bitmap signature, int x, int y, int end, Paint text) {
        if (signature != null) {
            canvas.drawBitmap(signature, null, new RectF(x, y + 3, x + 136, y + 37),
                    new Paint(Paint.FILTER_BITMAP_FLAG));
        }
        canvas.drawLine(x, y + 38, end, y + 38, text);
    }

    /** Paginates optional text without losing long notes or their line breaks. */
    private final class ReportNotes {
        private final PdfDocument pdf;
        private final Paint text;
        private final Paint heading;
        private PdfDocument.Page page;
        private int number;
        private int y;

        ReportNotes(PdfDocument pdf, PdfDocument.Page page, int number, int y, Paint text) {
            this.pdf = pdf;
            this.page = page;
            this.number = number;
            this.y = y;
            this.text = text;
            heading = new Paint(text);
            heading.setFakeBoldText(true);
        }

        void draw(String title, String value, int blankLines) {
            ensureRoom(22);
            page.getCanvas().drawText(title, PAGE_MARGIN, y, heading);
            y += 20;
            if (value.isEmpty()) {
                for (int line = 0; line < blankLines; line++) {
                    ensureRoom(0);
                    page.getCanvas().drawLine(PAGE_MARGIN, y, PAGE_MARGIN + 450, y, text);
                    y += 20;
                }
            } else {
                for (String line : value.split("\\R", -1)) {
                    java.util.List<GELPdfMeasuredLineWrap.Fragment> fragments =
                            GELPdfMeasuredLineWrap.split(line, PAGE_WIDTH - 2f * PAGE_MARGIN, text::measureText);
                    if (fragments.isEmpty()) y += 18;
                    for (GELPdfMeasuredLineWrap.Fragment fragment : fragments) {
                        ensureRoom(0);
                        page.getCanvas().drawText(fragment.text, PAGE_MARGIN, y, text);
                        y += 18;
                    }
                }
            }
            y += 10;
        }

        private void ensureRoom(int extra) {
            if (y + extra <= PAGE_HEIGHT - 60) return;
            drawPageFooter(page.getCanvas(), number);
            pdf.finishPage(page);
            page = startPage(pdf, ++number);
            page.getCanvas().drawColor(Color.WHITE);
            y = 40;
        }
    }

    private void showReportPdfPreview(byte[] data, String identity) throws Exception {
        boolean gr = AppLang.isGreek(this);
        File file = File.createTempFile("service-report-preview-", ".pdf", getCacheDir());
        PdfRenderer renderer;
        try {
            try (FileOutputStream stream = new FileOutputStream(file)) {
                stream.write(data);
            }
            ParcelFileDescriptor fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            try {
                renderer = new PdfRenderer(fd);
            } catch (Exception e) {
                fd.close();
                throw e;
            }
        } finally {
            // The renderer owns the open descriptor and can read the unlinked file.
            file.delete();
        }

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout navigation = new LinearLayout(this);
        navigation.setGravity(Gravity.CENTER);
        Button previous = new Button(this);
        previous.setText(gr ? "Προηγ." : "Previous");
        TextView pageNumber = new TextView(this);
        pageNumber.setGravity(Gravity.CENTER);
        Button next = new Button(this);
        next.setText(gr ? "Επόμ." : "Next");
        navigation.addView(previous);
        navigation.addView(pageNumber);
        navigation.addView(next);
        content.addView(navigation);
        ScrollView scroll = new ScrollView(this);
        ImageView image = new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setContentDescription(gr ? "Σελίδα αναφοράς PDF" : "PDF report page");
        scroll.addView(image, new ScrollView.LayoutParams(-1, -2));
        content.addView(scroll, new LinearLayout.LayoutParams(-1,
                Math.min(dp(540), getResources().getDisplayMetrics().heightPixels / 2)));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(gr ? "Προεπισκόπηση PDF" : "PDF preview")
                .setView(content)
                .setNegativeButton(gr ? "Επεξεργασία" : "Edit", null)
                .setPositiveButton(gr ? "Αποθήκευση" : "Save", null)
                .create();
        reportPreviewDialog = dialog;
        int[] index = {0};
        boolean[] saved = {false};
        Runnable render = () -> {
            try {
                PdfRenderer.Page page = renderer.openPage(index[0]);
                try {
                    int width = 900;
                    int height = Math.round(width * (float) page.getHeight() / page.getWidth());
                    Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                    bitmap.eraseColor(Color.WHITE);
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                    image.setImageBitmap(bitmap);
                    scroll.scrollTo(0, 0);
                    pageNumber.setText(String.format(java.util.Locale.getDefault(), "%d / %d",
                            index[0] + 1, renderer.getPageCount()));
                    previous.setEnabled(index[0] > 0);
                    next.setEnabled(index[0] + 1 < renderer.getPageCount());
                } finally {
                    page.close();
                }
            } catch (RuntimeException e) {
                dialog.dismiss();
                reportExportFailed(e);
            }
        };
        previous.setOnClickListener(v -> { index[0]--; render.run(); });
        next.setOnClickListener(v -> { index[0]++; render.run(); });
        dialog.setOnDismissListener(ignored -> {
            reportPreviewDialog = null;
            renderer.close();
            file.delete();
            if (!saved[0]) {
                finishSingleReport(false);
                lockExportUI(false);
            }
        });
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v -> {
            dialog.dismiss();
            beginReportExport();
        });
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!reportStillSaveable(identity)) {
                dialog.dismiss();
                Toast.makeText(this, gr ? "Τα στοιχεία ή η πρόσβαση άλλαξαν. Ανοίξτε ξανά την προεπισκόπηση."
                        : "Report data or access changed. Open the preview again.", Toast.LENGTH_LONG).show();
                return;
            }
            Uri uri;
            try {
                String pdfName = remoteSessionId == null ? "GEL_Service_Report.pdf"
                        : "GEL_Customer_Service_Report_" + remoteSessionId.replaceAll("[^A-Za-z0-9_-]", "") + ".pdf";
                uri = savePdfToDownloads(pdfName, data);
            } catch (Exception e) {
                dialog.dismiss();
                reportExportFailed(e);
                return;
            }
            saved[0] = true;
            consumeSingleReportCreditIfNeeded();
            dialog.dismiss();
            presentPdf(uri);
            onExportSuccess(gr ? "Το PDF αποθηκεύτηκε στα Downloads." : "PDF saved to Downloads.");
            if (remoteSessionId == null) GELServiceLog.clear();
        });
        render.run();
    }

    private boolean reportStillSaveable(String identity) {
        return remoteReportAllowed() && !reportSourceEmpty() && reportIdentity().equals(identity)
                && billingManager != null && billingManager.isGelProActive()
                && (remoteSessionId == null || GELServiceSubscriptionGate.hasTechnicianAccess(this))
                && (reportBrandingChoice == 0 || (reportServerAuthorised
                    && exportOwner.equals(GelReportStore.exportUid(this, reportBrandingChoice == 2))));
    }

    private void reportExportFailed(Exception e) {
        finishSingleReport(false);
        lockExportUI(false);
        Toast.makeText(this, AppLang.isGreek(this)
                ? "Η εξαγωγή PDF απέτυχε. Δοκιμάστε ξανά."
                : "PDF export failed. Please retry.", Toast.LENGTH_LONG).show();
        android.util.Log.e("ServiceReport", "PDF export failed", e);
    }

private void cancelReportAuthorisationTimeout() {
    if (reportAuthorisationTimeout != null) {
        reportHandler.removeCallbacks(reportAuthorisationTimeout);
        reportAuthorisationTimeout = null;
    }
}

/**
 * Map recorded diagnostic colors to a high-contrast palette on white paper.
 */
private static Integer pdfValuePrintColor(String screenColor) {
    if ("#39FF14".equalsIgnoreCase(screenColor)) return 0xFF0B7729;
    if ("#FFD700".equalsIgnoreCase(screenColor)
            || "#FFD966".equalsIgnoreCase(screenColor)) return 0xFF855700;
    if ("#FF5555".equalsIgnoreCase(screenColor)) return 0xFFAA1630;
    if ("#87CEFA".equalsIgnoreCase(screenColor)) return 0xFF176293;
    return null;
}

    private void onExportSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        lockExportUI(false);
        updatePreview();
        finish();
    }

    private File getOutputFile(String name) {

    File outDir = new File(getExternalFilesDir(null), "GEL_Reports");

    if (!outDir.exists()) {
        outDir.mkdirs();
    }

    return new File(outDir, name);
}

    private PdfDocument.Page startPage(PdfDocument pdf, int num) {
        return pdf.startPage(
                new PdfDocument.PageInfo.Builder(
                        PAGE_WIDTH, PAGE_HEIGHT, num
                ).create()
        );
    }

    private void drawLineWithColoredEmoji(
            Canvas canvas,
            String line,
            int x,
            int y,
            Paint textPaint,
            Paint emojiPaint,
            String valueText,
            Integer valueColor
    ) {
        String emoji = null;
        String rest = line;

        if (line.startsWith("ℹ")) {
            emoji = "ℹ";
            emojiPaint.setColor(0xFF1E90FF);
        } else if (line.startsWith("✔")) {
            emoji = "✔";
            emojiPaint.setColor(0xFF00AA00);
        } else if (line.startsWith("⚠")) {
            emoji = "⚠";
            emojiPaint.setColor(0xFFFFA500);
        } else if (line.startsWith("✖")) {
            emoji = "✖";
            emojiPaint.setColor(0xFFCC0000);
        }

        int dx = x;

        if (emoji != null) {
            canvas.drawText(emoji, dx, y, emojiPaint);
            dx += 18;
            rest = line.substring(1).trim();
        }

        // Source-matched value only; keep the label and original emoji neutral.
        // Any unexpected formatting leaves the old plain rendering unchanged.
        if (valueColor != null && valueText != null && !valueText.isEmpty()
                && rest.endsWith(valueText)) {
            String label = rest.substring(0, rest.length() - valueText.length());
            canvas.drawText(label, dx, y, textPaint);
            Paint valuePaint = new Paint(textPaint);
            valuePaint.setColor(valueColor);
            canvas.drawText(valueText, dx + textPaint.measureText(label), y, valuePaint);
        } else {
            canvas.drawText(rest, dx, y, textPaint);
        }
    }

    private void updatePreview() {
        if (txtPreview == null) return;

        String data = reportSourceText();

        if (data == null || data.trim().isEmpty()) {
            txtPreview.setText("No logs available.");
            return;
        }

        if (remoteReport != null) {
            String[] lines = data.split("\\n");
            boolean[] visible = GELServiceReportLinePolicy.visibleMask(lines);
            android.text.SpannableStringBuilder preview = new android.text.SpannableStringBuilder();
            for (int i = 0; i < remoteReport.rows.size(); i++) {
                if (visible[i]) {
                    GELServiceLog.PdfRow row = remoteReport.rows.get(i);
                    GELServiceUi.appendDiagnosticRow(preview, row);
                }
            }
            txtPreview.setText(preview);
        } else {
            txtPreview.setText(GELServiceReportLinePolicy.cleanPreview(data));
        }
    }


    private int drawBlankReportFirstPage(
            Canvas c,
            int x,
            int startY,
            Paint title,
            Paint subtitle,
            Paint text,
            Paint sectionTitle
    ) {
        int y = startY;

        // Page-1 identity.
        // Render the professional branding authorized for this export.
        if (useProfessionalBrandingForCurrentExport) {
            Bitmap professionalLogo = getProfessionalLogoBitmap();
            if (professionalLogo != null) {
                Bitmap scaled = Bitmap.createScaledBitmap(professionalLogo, 58, 58, true);
                c.drawBitmap(scaled, x, y, null);
            }

            y += 76;

            c.drawText(professionalCompanyName(), x, y, title);
            y += 20;

            c.drawText("GEL Service Report / Αναφορά Service", x, y, subtitle);
            y += 20;

            y = drawProfessionalCompanyDetails(
                    c,
                    x,
                    y,
                    text,
                    Math.max(240, c.getWidth() - (x * 2))
            );

            y += 8;

        } else {
            if (getGelLogoBitmap() != null) {
                Bitmap scaled = Bitmap.createScaledBitmap(gelLogo, 58, 58, true);
                c.drawBitmap(scaled, x, y, null);
            }

            y += 76;

            c.drawText("GDiolitsis Engine Lab (GEL)", x, y, title);
            y += 20;

            c.drawText("GEL Service Report / Αναφορά Service", x, y, subtitle);
            y += 28;
        }

        String dateLine = "Date / Ημερομηνία: " +
                java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        String deviceLine = (remoteSessionId == null
                    ? "Host / Συσκευή GEL: " : "Technician host / Συσκευή τεχνικού: ") +
                android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL;

        String osLine = "Host Android / Android GEL: " +
                android.os.Build.VERSION.RELEASE +
                " (API " + android.os.Build.VERSION.SDK_INT + ")";

        c.drawText(dateLine, x, y, text);
        y += 16;

        c.drawText(deviceLine, x, y, text);
        y += 16;

        c.drawText(osLine, x, y, text);
        y += 22;

        c.drawText("Customer device (brand/model) / Συσκευή πελάτη (μάρκα και μοντέλο):",
                x, y, text);
        y += 16;
        c.drawLine(x, y, PAGE_WIDTH - PAGE_MARGIN, y, text);
        y += 22;

        y = drawIntakeChecklist(c, x, y, text, null);

        c.drawText("Notes / Παρατηρήσεις:", x, y, sectionTitle);
        y += 20;

        for (int i = 0; i < 4; i++) {
            c.drawLine(x, y, x + 500, y, text);
            y += 22;
        }

        return y;
    }

    private int drawReportHeader(
            Canvas c,
            int x,
            int startY,
            Paint title,
            Paint subtitle,
            Paint text,
            boolean isFirstPage
    ) {
        int y = startY;

        if (isFirstPage) {
            // Full identity appears ONLY on page 1.
            // Professional user branding is used only when separately entitled.
            if (useProfessionalBrandingForCurrentExport) {
                Bitmap professionalLogo = getProfessionalLogoBitmap();
                if (professionalLogo != null) {
                    Bitmap scaled = Bitmap.createScaledBitmap(professionalLogo, 58, 58, true);
                    c.drawBitmap(scaled, x, y, null);
                }

                y += 76;

                c.drawText(professionalCompanyName(), x, y, title);
                y += 20;

                c.drawText("GEL Service Report / Αναφορά Service", x, y, subtitle);
                y += 20;

                y = drawProfessionalCompanyDetails(
                        c,
                        x,
                        y,
                        text,
                        Math.max(240, c.getWidth() - (x * 2))
                );

                y += 8;

            } else {
                if (getGelLogoBitmap() != null) {
                    Bitmap scaled = Bitmap.createScaledBitmap(gelLogo, 58, 58, true);
                    c.drawBitmap(scaled, x, y, null);
                }

                y += 76;

                c.drawText("GDiolitsis Engine Lab (GEL)", x, y, title);
                y += 20;

                c.drawText("GEL Service Report / Αναφορά Service", x, y, subtitle);
                y += 28;
            }

            String dateLine = "Date / Ημερομηνία: " +
                    java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

            String deviceLine = (remoteSessionId == null
                    ? "Host / Συσκευή GEL: " : "Technician host / Συσκευή τεχνικού: ") +
                android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL;

            String osLine = "Host Android / Android GEL: " +
                    android.os.Build.VERSION.RELEASE +
                    " (API " + android.os.Build.VERSION.SDK_INT + ")";

            c.drawText(dateLine, x, y, text);
            y += 16;

            c.drawText(deviceLine, x, y, text);
            y += 16;

            c.drawText(osLine, x, y, text);
            y += 22;

            c.drawText(ServiceReportForm.Field.DEVICE.pdfLabel() + ":", x, y, text);
            y += 16;
            drawReportEntry(c, reportForm.text(ServiceReportForm.Field.DEVICE),
                    x, y, PAGE_WIDTH - PAGE_MARGIN, text);
            y += 24;

            return drawIntakeChecklist(c, x, y, text, reportForm);

        }

        return y;
    }

    private void drawPageFooter(Canvas canvas, int pageNum) {
        Paint footerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerPaint.setTextSize(10f);
        footerPaint.setColor(Color.DKGRAY);
        footerPaint.setTextAlign(Paint.Align.CENTER);

        canvas.drawText(
                "GEL Service Report — Page " + pageNum,
                PAGE_WIDTH / 2f,
                PAGE_HEIGHT - 20,
                footerPaint
        );
    }

    private String formatPdfLine(String line) {
        if (line == null) return "";

        line = line.trim();

        if (line.startsWith("i ")) {
            return "\n" + line + "\n";
        }

        if (line.startsWith("✔") || line.startsWith("⚠") || line.startsWith("✖")) {
            return "\n" + line;
        }

        if (line.contains(":")) {
            String[] parts = line.split(":", 2);
            String label = parts[0].trim();
            String value = parts.length > 1 ? parts[1].trim() : "";
            return padRight(label, 28) + ": " + value;
        }

        return line;
    }

    private String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    private String validateExport() {
        if (!remoteReportAllowed()) {
            Toast.makeText(this, AppLang.isGreek(this)
                    ? "Η αναφορά πελάτη δεν εκδίδεται μετά τη λήξη της συνεδρίας."
                    : "Customer report cannot be exported after service expiry.",
                    Toast.LENGTH_LONG).show();
            return null;
        }
        String report = reportSourceText();

        if (report == null
                || report.trim().isEmpty()
                || report.contains("No logs available")) {

            if (exportProgress != null) {
                exportProgress.setVisibility(View.GONE);
            }

            showEmptyReportOptionsDialog(false);
            return null;
        }

        return report;
    }
    
    private Uri savePdfToDownloads(String fileName, byte[] data) throws Exception {

    if (android.os.Build.VERSION.SDK_INT < 29)
        return saveLegacyPdfToDownloads(fileName, data);

    ContentValues values = new ContentValues();
    values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
    values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
    values.put(MediaStore.Downloads.IS_PENDING, 1);

    ContentResolver resolver = getContentResolver();

    Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

    if (uri == null) {
        throw new Exception("MediaStore insert failed");
    }

    try {
        try (OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) throw new java.io.IOException("Could not open PDF download");
            out.write(data);
        }
        values.clear();
        values.put(MediaStore.Downloads.IS_PENDING, 0);
        if (resolver.update(uri, values, null, null) != 1) {
            throw new java.io.IOException("Could not publish PDF download");
        }
    } catch (Exception e) {
        try {
            resolver.delete(uri, null, null);
        } catch (RuntimeException cleanupFailure) {
            e.addSuppressed(cleanupFailure);
        }
        throw e;
    }

    // 🔥 FORCE VISIBILITY (για όλες τις συσκευές)
    try {
        MediaScannerConnection.scanFile(
                this,
                new String[]{fileName},
                new String[]{"application/pdf"},
                null
        );
    } catch (Throwable ignore) {}

    return uri;
}

/** Legacy external MediaStore index; no API 29 Downloads collection on API 26–28. */
private Uri saveLegacyPdfToDownloads(String fileName, byte[] data) throws Exception {
    if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != android.content.pm.PackageManager.PERMISSION_GRANTED)
        throw new SecurityException("Storage permission unavailable");
    File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
    if (!directory.exists() && !directory.mkdirs())
        throw new java.io.IOException("Downloads unavailable");
    File file = new File(directory, fileName);
    int suffix = 1;
    while (file.exists() && suffix <= 1000)
        file = new File(directory, fileName.replaceFirst("[.]pdf$", "") + "_" + suffix++ + ".pdf");
    if (file.exists()) throw new java.io.IOException("No available download filename");
    ContentValues values = new ContentValues();
    values.put(MediaStore.MediaColumns.DATA, file.getAbsolutePath());
    values.put(MediaStore.MediaColumns.DISPLAY_NAME, file.getName());
    values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
    ContentResolver resolver = getContentResolver();
    Uri uri = resolver.insert(MediaStore.Files.getContentUri("external"), values);
    if (uri == null) throw new java.io.IOException("MediaStore insert failed");
    try (OutputStream out = resolver.openOutputStream(uri)) {
        if (out == null) throw new java.io.IOException("Could not open PDF download");
        out.write(data);
    } catch (Exception failure) {
        try { resolver.delete(uri, null, null); }
        catch (RuntimeException cleanupFailure) { failure.addSuppressed(cleanupFailure); }
        throw failure;
    }
    return uri;
}

private void presentPdf(Uri uri) {

    if (uri == null) {
        return;
    }

    // During GEL Remote Assist keep the report inside GEL,
    // so the technician continues receiving live video/input.
    if (GELRemoteAssistCustomer.isActive()) {

        Intent viewer =
                new Intent(
                        this,
                        GELPdfViewerActivity.class
                );

        viewer.putExtra(
                GELPdfViewerActivity.EXTRA_PDF_URI,
                uri.toString()
        );

        startActivity(
                viewer
        );

        return;
    }

    // Normal local use keeps the existing Android share flow.
    sharePdf(
            uri
    );
}

private void sharePdf(Uri uri) {

    boolean gr =
            AppLang.isGreek(
                    this
            );

    if (uri == null) {
        return;
    }

    Intent intent =
            new Intent(
                    Intent.ACTION_SEND
            );

    intent.setType(
            "application/pdf"
    );

    intent.putExtra(
            Intent.EXTRA_STREAM,
            uri
    );

    intent.setClipData(ClipData.newRawUri("GEL Service Report", uri));
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

    try {

        startActivity(
                Intent.createChooser(
                        intent,
                        gr
                                ? "Αποστολή αναφοράς μέσω..."
                                : "Send report via..."
                )
        );

    } catch (Throwable t) {

        Toast.makeText(
                this,
                gr
                        ? "Δεν υπάρχει εφαρμογή για κοινοποίηση PDF."
                        : "No app available to share PDF.",
                Toast.LENGTH_SHORT
        ).show();
    }
}

    @Override
    protected void onDestroy() {
        cancelReportAuthorisationTimeout();
        if (reportPreviewDialog != null) {
            finishSingleReport(false);
            reportPreviewDialog.dismiss();
        }
        if (reportFormDialog != null) reportFormDialog.dismiss();
        if (billingManager != null) {
            billingManager.close();
            billingManager = null;
        }
        super.onDestroy();
    }
}
