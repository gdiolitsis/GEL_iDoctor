package com.gel.cleaner;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

/** Always available to a user, including before sign-in or purchase. */
final class GelPrivacyPolicyLink {
    static final String URL = "https://gel-idoctor.web.app/privacy";

    private GelPrivacyPolicyLink() {}

    static Intent createIntent() {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(URL));
    }

    static void open(Activity activity) {
        try {
            activity.startActivity(createIntent());
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            boolean greek = AppLang.isGreek(activity);
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle(greek ? "Πολιτική απορρήτου" : "Privacy policy")
                    .setMessage((greek
                            ? "Δεν ήταν δυνατό να ανοίξει ο σύνδεσμος. Η διεύθυνση είναι:"
                            : "The link could not be opened. The address is:") + "\n\n" + URL)
                    .setPositiveButton(android.R.string.ok, null)
                    .create();
            dialog.show();
            TextView message = dialog.findViewById(android.R.id.message);
            if (message != null) message.setTextIsSelectable(true);
            GelButtonLayout.fitDialog(dialog);
        }
    }
}
