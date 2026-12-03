package com.gel.cleaner;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

/** Optional technician entries for this report, kept separate from diagnostic evidence. */
final class ServiceReportForm {
    enum Field {
        DEVICE("Customer device (brand/model)", "Συσκευή πελάτη (μάρκα και μοντέλο)", false),
        INTAKE_NOTES("Intake notes", "Παρατηρήσεις παραλαβής", true),
        REPAIR("Repair Summary", "Τι επισκευάστηκε", true),
        NOTES("Additional Notes", "Επιπλέον παρατηρήσεις", true),
        TECHNICIAN("Technician Name", "Όνομα τεχνικού", false),
        CUSTOMER("Customer Name", "Όνομα πελάτη", false),
        DATE("Date", "Ημερομηνία", false);

        final String english;
        final String greek;
        final boolean multiline;

        Field(String english, String greek, boolean multiline) {
            this.english = english;
            this.greek = greek;
            this.multiline = multiline;
        }

        String label(boolean gr) {
            return gr ? greek : english;
        }

        String pdfLabel() {
            return english + " / " + greek;
        }
    }

    private static final String[][] INTAKE_LABELS = {
            {"Screen (cracked/scratched)", "Οθόνη (σπασμένη/γρατζουνισμένη)"},
            {"Back cover", "Πίσω καπάκι"},
            {"Frame", "Πλαίσιο"},
            {"Camera lens", "Φακός κάμερας"},
            {"Charging port", "Θύρα φόρτισης"},
            {"Buttons", "Κουμπιά"},
            {"Speaker / Microphone", "Ηχείο / Μικρόφωνο"},
            {"Water signs", "Ενδείξεις υγρασίας"},
            {"Battery condition", "Κατάσταση μπαταρίας"}
    };

    static final int UNCHECKED = 0;
    static final int OK = 1;
    static final int DAMAGED = 2;

    private final String[] values = new String[Field.values().length];
    private final int[] intake = new int[INTAKE_LABELS.length];
    private Runnable captureEditor;
    Bitmap technicianSignature;
    Bitmap customerSignature;

    String text(Field field) {
        String value = values[field.ordinal()];
        return value == null ? "" : value;
    }

    int intakeStatus(int item) {
        return intake[item];
    }

    static int intakeCount() {
        return INTAKE_LABELS.length;
    }

    static String intakePdfLabel(int item) {
        return INTAKE_LABELS[item][0] + " / " + INTAKE_LABELS[item][1];
    }

    Bundle toBundle() {
        if (captureEditor != null) captureEditor.run();
        Bundle state = new Bundle();
        state.putStringArray("fields", values.clone());
        state.putIntArray("intake", intake.clone());
        saveSignature(state, "technicianSignature", technicianSignature);
        saveSignature(state, "customerSignature", customerSignature);
        return state;
    }

    private static void saveSignature(Bundle state, String key, Bitmap signature) {
        if (signature == null) return;
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        signature.compress(Bitmap.CompressFormat.PNG, 100, bytes);
        state.putByteArray(key, bytes.toByteArray());
    }

    private static Bitmap readSignature(Bundle state, String key) {
        byte[] bytes = state.getByteArray(key);
        return bytes == null ? null : android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    void restore(Bundle state) {
        if (state == null) return;
        String[] savedValues = state.getStringArray("fields");
        int[] savedIntake = state.getIntArray("intake");
        if (savedValues != null && savedValues.length == values.length) {
            System.arraycopy(savedValues, 0, values, 0, values.length);
        }
        if (savedIntake != null && savedIntake.length == intake.length) {
            System.arraycopy(savedIntake, 0, intake, 0, intake.length);
        }
        technicianSignature = readSignature(state, "technicianSignature");
        customerSignature = readSignature(state, "customerSignature");
    }

    AlertDialog openEditor(Context context, boolean gr, Runnable onContinue) {
        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setBackgroundColor(Color.WHITE);
        form.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 12));
        form.setFocusableInTouchMode(true);
        form.setDescendantFocusability(LinearLayout.FOCUS_BEFORE_DESCENDANTS);

        EditText[] entries = new EditText[values.length];
        RadioGroup[] choices = new RadioGroup[intake.length];
        addField(form, entries, Field.DEVICE, gr);
        addLabel(form, gr ? "Κατάσταση παραλαβής συσκευής" : "Device intake condition");
        String[] options = {gr ? "Κενό" : "Blank", "OK", gr ? "Ζημιά" : "Damaged"};
        for (int item = 0; item < intake.length; item++) {
            addLabel(form, INTAKE_LABELS[item][gr ? 1 : 0]);
            RadioGroup group = new RadioGroup(context);
            group.setOrientation(RadioGroup.HORIZONTAL);
            for (int status = 0; status < options.length; status++) {
                RadioButton button = new RadioButton(context);
                button.setId(View.generateViewId());
                button.setText(options[status]);
                group.addView(button);
                if (intake[item] == status) group.check(button.getId());
            }
            choices[item] = group;
            form.addView(group);
        }

        addField(form, entries, Field.INTAKE_NOTES, gr);
        addField(form, entries, Field.REPAIR, gr);
        addField(form, entries, Field.NOTES, gr);
        addField(form, entries, Field.TECHNICIAN, gr);
        addField(form, entries, Field.CUSTOMER, gr);
        addField(form, entries, Field.DATE, gr);

        SignaturePad technician = addSignature(form,
                gr ? "Υπογραφή τεχνικού (προαιρετική)" : "Technician signature (optional)",
                technicianSignature, gr);
        SignaturePad customer = addSignature(form,
                gr ? "Υπογραφή πελάτη (προαιρετική)" : "Customer signature (optional)",
                customerSignature, gr);
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.addView(form);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(gr ? "Συμπλήρωση αναφοράς service" : "Complete service report")
                .setView(scroll)
                .setNegativeButton(gr ? "Πίσω" : "Back", null)
                .setPositiveButton(gr ? "Συνέχεια" : "Continue", null)
                .create();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.show();
        form.requestFocus();
        captureEditor = () -> {
            for (Field field : Field.values()) {
                values[field.ordinal()] = entries[field.ordinal()].getText().toString().trim();
            }
            for (int item = 0; item < intake.length; item++) {
                RadioGroup group = choices[item];
                intake[item] = group.indexOfChild(group.findViewById(group.getCheckedRadioButtonId()));
            }
            technicianSignature = technician.signature();
            customerSignature = customer.signature();
        };
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            captureEditor.run();
            dialog.dismiss();
            onContinue.run();
        });
        dialog.setOnDismissListener(ignored -> {
            captureEditor.run();
            captureEditor = null;
        });
        return dialog;
    }

    private void addField(LinearLayout form, EditText[] entries, Field field, boolean gr) {
        TextView label = addLabel(form, field.label(gr));
        EditText entry = new EditText(form.getContext());
        entry.setId(View.generateViewId());
        label.setLabelFor(entry.getId());
        entry.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | (field.multiline ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        entry.setSingleLine(!field.multiline);
        if (field.multiline) {
            entry.setMinLines(2);
            entry.setMaxLines(6);
        }
        entry.setFilters(new InputFilter[]{new InputFilter.LengthFilter(field.multiline ? 1500 : 120)});
        entry.setTextColor(Color.BLACK);
        entry.setText(text(field));
        entries[field.ordinal()] = entry;
        form.addView(entry, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private static TextView addLabel(LinearLayout form, String title) {
        TextView label = new TextView(form.getContext());
        label.setText(title);
        label.setPadding(0, dp(form.getContext(), 12), 0, 0);
        form.addView(label);
        return label;
    }

    private static SignaturePad addSignature(LinearLayout form, String title, Bitmap old, boolean gr) {
        addLabel(form, title);
        SignaturePad pad = new SignaturePad(form.getContext(), old);
        pad.setContentDescription(title);
        form.addView(pad, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(form.getContext(), 94)));
        android.widget.Button clear = new android.widget.Button(form.getContext());
        clear.setText(gr ? "Καθαρισμός υπογραφής" : "Clear signature");
        clear.setOnClickListener(v -> pad.clear());
        form.addView(clear);
        return pad;
    }

    private static int dp(Context context, int value) {
        return Math.round(context.getResources().getDisplayMetrics().density * value);
    }

    private static final class SignaturePad extends View {
        private final Bitmap ink = Bitmap.createBitmap(480, 120, Bitmap.Config.ARGB_8888);
        private final Canvas strokes = new Canvas(ink);
        private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private boolean marked;
        private float lastX;
        private float lastY;

        SignaturePad(Context context, Bitmap old) {
            super(context);
            setBackgroundColor(Color.WHITE);
            pen.setColor(Color.BLACK);
            pen.setStrokeWidth(3.2f);
            pen.setStrokeCap(Paint.Cap.ROUND);
            if (old != null) {
                strokes.drawBitmap(old, null, new RectF(0, 0, ink.getWidth(), ink.getHeight()), pen);
                marked = true;
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawBitmap(ink, null, new RectF(0, 0, getWidth(), getHeight()), pen);
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            float x = Math.max(0, Math.min(ink.getWidth() - 1, event.getX() * ink.getWidth() / getWidth()));
            float y = Math.max(0, Math.min(ink.getHeight() - 1, event.getY() * ink.getHeight() / getHeight()));
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    getParent().requestDisallowInterceptTouchEvent(true);
                    strokes.drawPoint(x, y, pen);
                    marked = true;
                    break;
                case MotionEvent.ACTION_MOVE:
                    strokes.drawLine(lastX, lastY, x, y, pen);
                    break;
                case MotionEvent.ACTION_UP:
                    strokes.drawLine(lastX, lastY, x, y, pen);
                    // Resize after the stroke so the pad does not move while drawing.
                    InputMethodManager keyboard = getContext().getSystemService(InputMethodManager.class);
                    if (keyboard != null) keyboard.hideSoftInputFromWindow(getWindowToken(), 0);
                    break;
                case MotionEvent.ACTION_CANCEL:
                    return true;
                default:
                    return true;
            }
            lastX = x;
            lastY = y;
            invalidate();
            return true;
        }

        void clear() {
            strokes.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR);
            marked = false;
            invalidate();
        }

        Bitmap signature() {
            return marked ? ink : null;
        }
    }
}
