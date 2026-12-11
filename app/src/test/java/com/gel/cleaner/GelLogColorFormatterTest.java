package com.gel.cleaner;

import static org.junit.Assert.*;

import android.graphics.Color;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class GelLogColorFormatterTest {
    @Test public void makesPositiveEvidenceGreen() {
        Spanned line = (Spanned) GelLogColorFormatter.render(
            "Έξοδος ηχείου: <font color='#39FF14'>Ανιχνεύθηκε ακουστικό σήμα</font><br>");
        assertTrue(line.toString().contains("Ανιχνεύθηκε ακουστικό σήμα"));
        ForegroundColorSpan[] spans = line.getSpans(0, line.length(), ForegroundColorSpan.class);
        assertEquals(1, spans.length);
        assertEquals(Color.rgb(57,255,20), spans[0].getForegroundColor());
        assertEquals(line.toString().indexOf("Ανιχνεύθηκε"), line.getSpanStart(spans[0]));
    }

    @Test public void makesWarningYellowAndErrorRed() {
        Spanned line = (Spanned) GelLogColorFormatter.render(
            "Αποτέλεσμα: <font color='#FF5555'>Δεν ανιχνεύθηκε ήχος</font>; " +
            "<font color='#FFD700'>Επανάλαβε το τεστ</font><br>");
        ForegroundColorSpan[] spans = line.getSpans(0, line.length(), ForegroundColorSpan.class);
        assertEquals(2, spans.length);
        assertEquals(Color.rgb(255,85,85), spans[0].getForegroundColor());
        assertEquals(Color.rgb(255,215,0), spans[1].getForegroundColor());
        assertTrue(line.toString().contains("Επανάλαβε το τεστ"));
    }

    @Test public void keepsPlainTextAndSpecialCharacters() {
        CharSequence line = GelLogColorFormatter.render("Το Lab 1 ολοκληρώθηκε. &amp; OK<br>");
        assertTrue(line.toString().contains("Το Lab 1 ολοκληρώθηκε. & OK"));
    }

    @Test public void usesNativeSpansWhenLabelIsNeutral() {
        Spanned line = (Spanned) GelLogColorFormatter.render(
            "RMS μικροφώνου: <font color='#39FF14'>7269</font><br>");
        ForegroundColorSpan[] spans = line.getSpans(0, line.length(), ForegroundColorSpan.class);
        assertEquals(1, spans.length);
        assertEquals(line.toString().indexOf("7269"),line.getSpanStart(spans[0]));
        assertTrue(line.getSpanStart(spans[0]) > line.toString().indexOf(":"));
    }
}
