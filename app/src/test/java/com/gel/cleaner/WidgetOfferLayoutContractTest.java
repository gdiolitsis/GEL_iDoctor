package com.gel.cleaner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

/** The real API30 Greek failure clipped Later below an unscrollable 320x640 card. */
public final class WidgetOfferLayoutContractTest {
    @Test public void footerIsOutsideWeightedScrollableDescription() throws Exception {
        Path p = Paths.get("src/main/java/com/gel/cleaner/MainActivity.java");
        if (!Files.isRegularFile(p)) p = Paths.get("app/src/main/java/com/gel/cleaner/MainActivity.java");
        String source = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
        int start = source.indexOf("private void showWidgetOfferDialog()");
        int end = source.indexOf("// REQUEST PIN WIDGET", start);
        assertTrue(start >= 0 && end > start);
        String offer = source.substring(start,end);
        assertTrue(offer.contains("ScrollView offerScroll"));
        assertTrue(offer.contains("ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f"));
        assertTrue(offer.contains("card.addView(add, buttonLp)"));
        assertTrue(offer.contains("card.addView(later, new LinearLayout.LayoutParams(buttonLp))"));
        assertTrue(offer.contains("add.setMinHeight(dp(56))"));
        assertTrue(offer.contains("later.setMinHeight(dp(56))"));
        assertTrue(offer.contains("getDisplayMetrics().heightPixels * 0.88f"));
        assertFalse(offer.contains("dp(152)"));
        assertTrue(offer.contains("later.setOnClickListener(v -> {\n        saveHidePreference.run();\n        dialog.dismiss();"));
    }
}
