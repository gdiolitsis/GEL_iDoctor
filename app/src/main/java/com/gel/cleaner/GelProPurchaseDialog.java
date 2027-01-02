package com.gel.cleaner;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Shared entry point: the selected renewal type must match an exact Play base plan. */
public final class GelProPurchaseDialog {
    private GelProPurchaseDialog() {}
    public static void show(Activity activity, GelBillingManager billing) {
        show(activity, billing, null);
    }
    public static void show(Activity activity, GelBillingManager billing, Runnable onCancelled) {
        show(activity, billing, AppLang.isGreek(activity), onCancelled);
    }
    private static void show(Activity activity, GelBillingManager billing, boolean gr, Runnable onCancelled) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        box.setBackgroundColor(Color.rgb(16,16,16));
        TextView message = new TextView(activity);
        message.setTextColor(0xFF00FF9C);
        message.setTextSize(17);
        message.setText(gr
            ? "GEL PRO — Πρόσβαση ενός μήνα\n\nΌλα τα εργαστήρια και απεριόριστες αναφορές με λογότυπο GEL. Η εξατομίκευση αγοράζεται χωριστά και απαιτεί ενεργό PRO.\n\nΗ διάρκεια ακολουθεί τον μήνα του Google Play. Η αυτόματη ανανέωση χρεώνεται κάθε μήνα μέχρι ακύρωσης."
            : "GEL PRO — One-month access\n\nAll labs and unlimited reports with the GEL logo. Personalisation is purchased separately and requires active PRO.\n\nDuration follows the Google Play month. Auto-renewal charges every month until cancelled.");
        box.addView(message);
        ScrollView scroll = new ScrollView(activity); scroll.addView(box);
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_NoActionBar).setView(scroll).create();
        GelButton language = button(activity, box, gr ? "English" : "Ελληνικά");
        language.setOnClickListener(v -> { dialog.dismiss(); show(activity, billing, !gr, onCancelled); });
        GelButton trial = button(activity, box, gr ? "Δωρεάν δοκιμή FULL ACCESS — 1 ώρα" : "Free FULL ACCESS trial — 1 hour");
        trial.setOnClickListener(v -> {
            dialog.dismiss();
            activity.startActivity(new android.content.Intent(activity, GelProAccountActivity.class)
                    .putExtra(GelProAccountActivity.EXTRA_TRIAL, true));
        });
        // Only advertise live, account-eligible Play pricing. The one-hour app trial remains separate.
        TextView status = new TextView(activity);
        status.setTextColor(Color.WHITE);
        status.setText(gr ? "Έλεγχος διαθέσιμων προσφορών Google Play…" : "Checking available Google Play offers…");
        box.addView(status);
        GelButton monthly = button(activity, box, gr ? "Μηνιαία συνδρομή" : "Monthly subscription");
        GelButton prepaid = button(activity, box, gr ? "Προπληρωμένος μήνας" : "Prepaid month");
        monthly.setVisibility(android.view.View.GONE);
        prepaid.setVisibility(android.view.View.GONE);
        GelButton retry = button(activity, box, gr ? "Επανάληψη ελέγχου" : "Retry");
        retry.setVisibility(android.view.View.GONE);
        Runnable load = () -> {
            monthly.setVisibility(android.view.View.GONE);
            prepaid.setVisibility(android.view.View.GONE);
            retry.setVisibility(android.view.View.GONE);
            status.setVisibility(android.view.View.VISIBLE);
            status.setText(gr ? "Έλεγχος διαθέσιμων προσφορών Google Play…" : "Checking available Google Play offers…");
            if (billing == null) {
                status.setText(gr ? "Το Google Play δεν είναι διαθέσιμο." : "Google Play is unavailable.");
                return;
            }
            billing.queryGelProChoices(activity, choices -> {
                if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                GelBillingManager.GelProChoice welcome = GelBillingManager.uniqueChoice(choices, GelProOfferTerms.Kind.WELCOME);
                GelBillingManager.GelProChoice normal = GelBillingManager.uniqueChoice(choices, GelProOfferTerms.Kind.MONTHLY);
                GelBillingManager.GelProChoice oneMonth = GelBillingManager.uniqueChoice(choices, GelProOfferTerms.Kind.PREPAID);
                GelBillingManager.GelProChoice recurring = welcome != null ? welcome : normal;
                if (recurring != null) {
                    String price = recurring.quote.price;
                    monthly.setText(welcome != null
                            ? (gr ? "30 ημέρες δωρεάν · μετά " + price + "/μήνα, αυτόματη ανανέωση"
                                  : "30 days free · then " + price + "/month, auto-renewing")
                            : (gr ? price + "/μήνα · Αυτόματη ανανέωση" : price + "/month · Auto-renewing"));
                    monthly.setOnClickListener(v -> { dialog.dismiss(); billing.launchGelProChoice(activity, recurring.quote); });
                    monthly.setVisibility(android.view.View.VISIBLE);
                }
                if (oneMonth != null) {
                    prepaid.setText(gr ? "1 μήνας — " + oneMonth.quote.price + " · Χωρίς αυτόματη ανανέωση"
                            : "1 month — " + oneMonth.quote.price + " · No auto-renewal");
                    prepaid.setOnClickListener(v -> { dialog.dismiss(); billing.launchGelProChoice(activity, oneMonth.quote); });
                    prepaid.setVisibility(android.view.View.VISIBLE);
                }
                if (welcome != null) {
                    status.setText(gr ? "Ακύρωσε από τις Συνδρομές του Google Play πριν λήξουν οι 30 ημέρες για να μη χρεωθείς. Απαιτείται έγκυρος τρόπος πληρωμής."
                         : "Cancel in Google Play Subscriptions before the 30 days end to avoid charges. A valid payment method is required.");
                } else if (recurring == null && oneMonth == null) {
                    status.setText(gr ? "Δεν βρέθηκαν διαθέσιμες επιλογές συνδρομής. Δοκίμασε ξανά."
                            : "No available subscription options. Please retry.");
                    retry.setVisibility(android.view.View.VISIBLE);
                } else status.setVisibility(android.view.View.GONE);
            });
        };
        retry.setOnClickListener(v -> load.run());
        button(activity, box, gr ? "Όχι τώρα" : "Not now").setOnClickListener(v -> {
            if (onCancelled != null) onCancelled.run();
            dialog.dismiss();
        });
        dialog.setOnCancelListener(d -> { if (onCancelled != null) onCancelled.run(); });
        dialog.show(); GelButtonLayout.fitDialog(dialog); load.run();
    }
    private static GelButton button(Activity activity, LinearLayout box, String label) {
        GelButton button = new GelButton(activity); button.setText(label); button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setTypeface(null, android.graphics.Typeface.BOLD);
        button.setBackgroundTintList(null);
        android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
        background.setColor(0xFF101010);
        background.setCornerRadius(12 * activity.getResources().getDisplayMetrics().density);
        background.setStroke(Math.round(2 * activity.getResources().getDisplayMetrics().density), 0xFFFFD700);
        button.setBackground(background);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        box.addView(button, params); return button;
    }
}
