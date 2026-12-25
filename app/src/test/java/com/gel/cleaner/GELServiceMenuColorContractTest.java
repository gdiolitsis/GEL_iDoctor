package com.gel.cleaner;

import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import static org.junit.Assert.*;

public final class GELServiceMenuColorContractTest {
    private static String read(String relative) throws Exception {
        Path p = Paths.get("app/src/main", relative);
        if (!Files.isRegularFile(p)) p = Paths.get("src/main", relative);
        return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
    }

    private static String call(String menu, String card) {
        String anchor = "View " + card + " = makeBlockButton(";
        int start = menu.indexOf(anchor);
        assertTrue("missing " + card, start >= 0);
        int end = menu.indexOf(");", start);
        assertTrue("unterminated " + card, end > start);
        return menu.substring(start, end).replaceAll("\\s+", "");
    }

    @Test public void onlyManualAndReportCardsUseAccentBackgrounds() throws Exception {
        String menu = read("java/com/gel/cleaner/DiagnosisMenuActivity.java");
        assertTrue(call(menu, "manualBtn").endsWith("R.drawable.gel_btn_service_manual_selector,0xFF000000,0xFF202020"));
        assertTrue(call(menu, "reportBtn").endsWith("R.drawable.gel_btn_service_report_selector,0xFFFFFFFF,0xFFFFFFFF"));
        for (String card : new String[]{"repairBtn", "connectTechnicianBtn", "iphoneBtn"}) {
            assertFalse(call(menu, card).contains("R.drawable."));
        }
        String compact = menu.replaceAll("\\s+", "");
        assertTrue(compact.contains("returnmakeBlockButton(title,subtitle,R.drawable.gel_btn_outline_selector,0xFFFFFFFF,0xFFAAAAAA);"));
        assertTrue(compact.contains("card.setBackgroundResource(backdrop);"));
        assertTrue(compact.contains("t.setTextColor(titleColor);"));
        assertTrue(compact.contains("s.setTextColor(subtitleColor);"));
    }

    @Test public void accentSelectorsKeepOriginalShapeAndPressedState() throws Exception {
        String original = read("res/drawable/gel_btn_outline_selector.xml");
        String green = read("res/drawable/gel_btn_service_manual_selector.xml");
        String red = read("res/drawable/gel_btn_service_report_selector.xml");
        assertEquals(original.replace("@color/gel_bg_pressed", "#00D96C").replace("@color/gel_bg\"", "#00FF7F\""), green);
        assertEquals(original.replace("@color/gel_bg_pressed", "#990000").replace("@color/gel_bg\"", "#B00000\""), red);
    }
}
