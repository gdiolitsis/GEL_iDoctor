package com.gel.cleaner;

import org.junit.Test;
import static org.junit.Assert.*;

/** Regression: conditional lay-language battery guidance must not overstate stress evidence. */
public final class Lab14HumanVerdictTest {
    private static Lab14HumanVerdict.Decision goodWeak() {
        return Lab14HumanVerdict.evaluate(true, "Weak", true, false,
                false, false, false, false, 3.0f, 40.0f);
    }

    @Test public void weakWithNormalThermalAndNoOtherFlagsCanContinueConditionally() {
        Lab14HumanVerdict.Decision d = goodWeak();
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("φυσιολογικής φθοράς"));
        assertTrue(d.message.contains("Μπορείς να συνεχίσεις"));
        assertFalse(d.message.contains("διόγκωση"));
        assertTrue(d.message.contains("Αν η αυτονομία της δεν σε εξυπηρετεί"));
        assertTrue(d.message.contains("σημάδια φυσιολογικής φθοράς"));
    }

    @Test public void severeSagNeverGetsGreenReassurance() {
        assertEquals(Lab14HumanVerdict.Tone.CAUTION,
                Lab14HumanVerdict.evaluate(true, "Critical", true, false,
                        false, false, false, false, 3f, 40f).tone);
    }

    @Test public void actualElectricalConcernFlagsTakePriorityOverWeakClass() {
        for (int i = 0; i < 3; i++) {
            Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(true, "Weak",
                    true, false, i == 0, false, i == 1, i == 2, 3f, 40f);
            assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
            assertFalse(d.message.contains("Μπορείς να συνεχίσεις"));
        }
    }

    @Test public void legacySwellingProxyCannotAlterLab14aResult() {
        Lab14HumanVerdict.Decision baseline = Lab14HumanVerdict.evaluate(true,
                "Normal", true, false, false, false, false, false, 3f, 40f);
        Lab14HumanVerdict.Decision oldFlag = Lab14HumanVerdict.evaluate(true,
                "Normal", true, false, false, true, false, false, 3f, 40f);
        assertEquals(baseline.tone, oldFlag.tone);
        assertEquals(baseline.message, oldFlag.message);
        assertFalse(oldFlag.message.contains("διόγκωση"));
        assertFalse(oldFlag.message.contains("φούσκωμα"));
    }

    @Test public void elevatedTemperaturePreventsReassurance() {
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE,
                Lab14HumanVerdict.evaluate(true, "Weak", true, false,
                        false, false, false, false, 7f, 42f).tone);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION,
                Lab14HumanVerdict.evaluate(true, "Normal", true, false,
                        false, false, false, false, 3f, 46f).tone);
    }

    @Test public void largeRiseAtNormalAbsoluteTemperatureIsNotCalledOverheating() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(
                true, "Normal", true, false, false, false, false, false, 9f, 35f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("αυξήθηκε αισθητά"));
        assertTrue(d.message.contains("δεν έφτασε σε κρίσιμα επίπεδα"));
        assertFalse(d.message.contains("τεχνική εκτίμηση πριν"));
    }

    @Test public void highPeakTemperatureIsSeparateFromRise() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(
                true, "Normal", true, false, false, false, false, false, 2f, 46f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("Η θερμοκρασία της μπαταρίας σου αυξήθηκε"));
        assertTrue(d.message.contains("Άφησε τη συσκευή να κρυώσει"));
        assertTrue(d.message.contains("Αν η αυξημένη θερμοκρασία παραμένει"));
        assertFalse(d.message.contains("μεγάλη άνοδος"));
    }

    @Test public void trulyHighAbsoluteTemperatureRetainsStrongPrecaution() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(
                true, "Normal", true, false, false, false, false, false, 3f, 52f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("Άφησε τη συσκευή να κρυώσει"));
        assertFalse(d.message.contains("διόγκωση"));
    }

    @Test public void severeVoltageSagAloneRequestsRetestBeforeConditionalReferral() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(
                true, "Critical", true, false, false, false, false, false, 9f, 35f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("Επανάλαβε σε συγκρίσιμες συνθήκες"));
        assertTrue(d.message.contains("αν το εύρημα επιμένει ή εμφανίζονται συμπτώματα"));
        assertFalse(d.message.contains("τεχνική εκτίμηση πριν"));
    }

    @Test public void englishReportDoesNotConflateRiseWithHighPeak() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(
                false, "Normal", true, false, false, false, false, false, 9f, 35f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("rose noticeably"));
        assertTrue(d.message.contains("did not reach critical levels"));
    }

    @Test public void unknownThermalOrIncompleteEvidenceIsNeutral() {
        assertEquals(Lab14HumanVerdict.Tone.NEUTRAL,
                Lab14HumanVerdict.evaluate(true, "Weak", true, false,
                        false, false, false, false, Float.NaN, Float.NaN).tone);
        assertEquals(Lab14HumanVerdict.Tone.NEUTRAL,
                Lab14HumanVerdict.evaluate(true, "Weak", false, false,
                        false, false, false, false, 3f, 39f).tone);
        assertEquals(Lab14HumanVerdict.Tone.NEUTRAL,
                Lab14HumanVerdict.evaluate(true, "Unknown", true, false,
                        false, false, false, false, 3f, 39f).tone);
        assertEquals(Lab14HumanVerdict.Tone.NEUTRAL,
                Lab14HumanVerdict.evaluate(true, "Normal", true, true,
                        false, false, false, false, 3f, 39f).tone);
    }

    @Test public void normalAndEnglishVerdictsRemainConditional() {
        Lab14HumanVerdict.Decision normal = Lab14HumanVerdict.evaluate(true, "Normal",
                true, false, false, false, false, false, 2f, 38f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, normal.tone);
        assertFalse(normal.message.contains("διόγκωση"));
        Lab14HumanVerdict.Decision en = Lab14HumanVerdict.evaluate(false, "Weak",
                true, false, false, false, false, false, 3f, 40f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, en.tone);
        assertTrue(en.message.contains("You can continue normal use"));
        assertFalse(en.message.contains("safe without conditions"));
    }
}
