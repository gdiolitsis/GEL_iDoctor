package com.gel.cleaner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class GelLogColorFormatterInstrumentedTest {
    @Test
    public void preservesLiteralVerdictAndNativeGreenSpan() {
        Spanned text = (Spanned) GelLogColorFormatter.render(
                "Έξοδος ηχείου: <font color='#39FF14'>Ανιχνεύθηκε ακουστικό σήμα</font><br>");
        assertTrue(text.toString().contains("Ανιχνεύθηκε ακουστικό σήμα"));
        ForegroundColorSpan[] colors = text.getSpans(0, text.length(), ForegroundColorSpan.class);
        assertEquals(1, colors.length);
        assertEquals(Color.rgb(0x39, 0xFF, 0x14), colors[0].getForegroundColor());
        assertEquals(text.toString().indexOf("Ανιχνεύθηκε"), text.getSpanStart(colors[0]));
    }

    @Test
    public void preservesDistinctRedAndYellowOnSameLine() {
        Spanned text = (Spanned) GelLogColorFormatter.render(
                "Αποτέλεσμα: <font color='#FF5555'>Δεν ανιχνεύθηκε ήχος</font>; " +
                "<font color='#FFD700'>Επανάλαβε το τεστ</font><br>");
        ForegroundColorSpan[] colors = text.getSpans(0, text.length(), ForegroundColorSpan.class);
        assertEquals(2, colors.length);
        assertEquals(Color.rgb(0xFF, 0x55, 0x55), colors[0].getForegroundColor());
        assertEquals(Color.rgb(0xFF, 0xD7, 0x00), colors[1].getForegroundColor());
    }

    @Test
    public void plainLogIsStillReadable() {
        CharSequence text = GelLogColorFormatter.render("Το Lab 1 ολοκληρώθηκε.<br>");
        assertTrue(text.toString().contains("Το Lab 1 ολοκληρώθηκε."));
    }
}
