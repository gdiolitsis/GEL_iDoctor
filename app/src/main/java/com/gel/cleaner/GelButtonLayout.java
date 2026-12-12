package com.gel.cleaner;

import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Also covers buttons inflated by platform/AppCompat dialog templates. */
public final class GelButtonLayout {
    private GelButtonLayout() {}
    public static void fitDialog(Dialog dialog) {
        if (dialog.getWindow() != null) {
            View root = dialog.getWindow().getDecorView();
            fit(root);
            root.post(() -> fit(root));
        }
    }
    public static void fit(View view) {
        if (view instanceof Button && !(view instanceof android.widget.CompoundButton)) {
            TextView button = (TextView) view;
            // Text-only OK actions must retain a visible 64dp touch target.
            // A device's font scale must never make this a border-only strip.
            final float density = view.getResources().getDisplayMetrics().density;
            final boolean isOk = "OK".contentEquals(button.getText().toString().trim());
            final int unit = Math.round(12 * density);
            final int minHeight = Math.round((isOk ? 64 : 48) * density);
            button.setSingleLine(false);
            button.setMaxLines(Integer.MAX_VALUE);
            button.setEllipsize(null);
            button.setHorizontallyScrolling(false);
            button.setIncludeFontPadding(true);
            button.setMinHeight(Math.max(button.getMinHeight(), minHeight));
            button.setMinimumHeight(Math.max(button.getMinimumHeight(), minHeight));
            button.setPadding(button.getPaddingLeft(), Math.max(unit, button.getPaddingTop()),
                    button.getPaddingRight(), Math.max(unit, button.getPaddingBottom()));
            if (isOk) button.setGravity(Gravity.CENTER);
            ViewGroup.LayoutParams lp = button.getLayoutParams();
            // A zero-height, non-weighted LinearLayout button cannot show a label.
            // Preserve weight-based 0dp layouts and constraint match-constraints.
            boolean collapsedUnweighted = lp instanceof LinearLayout.LayoutParams
                    && lp.height == 0
                    && ((LinearLayout.LayoutParams) lp).weight == 0f;
            if (lp != null && (lp.height > 0 || collapsedUnweighted)) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                button.setLayoutParams(lp);
            }
            button.requestLayout();
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) fit(group.getChildAt(i));
        }
    }
}
