package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.Assert.*;

/** Regression guard for the v6 report-form contrast and Android IME defects. */
public final class ServiceReportFormKeyboardContractTest {
    private static String source() throws Exception {
        Path path = Paths.get("src/main/java/com/gel/cleaner/ServiceReportForm.java");
        if (!Files.exists(path)) {
            path = Paths.get("app/src/main/java/com/gel/cleaner/ServiceReportForm.java");
        }
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    @Test public void visibleTextOnPaperAndReadableIntakeChoices() throws Exception {
        String text = source();
        assertTrue(text.contains("private static final int PAPER = Color.WHITE;"));
        assertTrue(text.contains("entry.setTextColor(INK)"));
        assertTrue(text.contains("entry.setBackground(fieldBackground("));
        assertTrue(text.contains("label.setTextColor(INK)"));
        assertTrue(text.contains("button.setTextColor(INK)"));
        assertTrue(text.contains("button.setButtonTintList("));
    }

    @Test public void keyboardResizeAndFocusedFieldsStayVisible() throws Exception {
        String text = source();
        assertTrue(text.contains("SOFT_INPUT_ADJUST_RESIZE"));
        assertTrue(text.contains("WindowInsets.Type.ime()"));
        assertTrue(text.contains("scroll.addOnLayoutChangeListener("));
        assertTrue(text.contains("entry.setOnFocusChangeListener("));
        assertTrue(text.contains("keepFocusedFieldVisible(scroll, context)"));
        assertTrue(text.contains("addField(form, entries, Field.TECHNICIAN, gr)"));
        assertTrue(text.contains("addField(form, entries, Field.CUSTOMER, gr)"));
        assertTrue(text.contains("addSignature(form,"));
    }
}
