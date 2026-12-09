package com.gel.cleaner;

import org.junit.Test;
import static org.junit.Assert.*;

/** Illustrative sag-and-recovery combinations approved during Lab 14A review. */
public final class Lab14SagRecoveryVerdictTest {
    private static Lab14HumanVerdict.Decision assess(
            String stressClass, float sagVolts, float recoveryVolts) {
        return Lab14HumanVerdict.evaluate(true, stressClass, true, false,
                false, false, false, false, 3f, 40f,
                sagVolts, recoveryVolts);
    }

    @Test public void smallSagWithGoodRecoveryIsGreen() {
        Lab14HumanVerdict.Decision d = assess("Normal", 0.080f, 0.070f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("ανέκαμψε πολύ καλά"));
    }

    @Test public void largeSagWithGoodRecoveryIsGreenNotReplacementAdvice() {
        Lab14HumanVerdict.Decision d = assess("Critical", 0.450f, 0.430f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("ανέκαμψε πολύ καλά"));
        assertFalse(d.message.contains("αντικατάσταση"));
        assertFalse(d.message.contains("κίνδυνο"));
    }

    @Test public void largeSagWithPartialRecoveryIsYellow() {
        Lab14HumanVerdict.Decision d = assess("Critical", 0.450f, 0.230f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("δεν επανήλθε κοντά"));
        assertTrue(d.message.contains("Αν παρατηρείς"));
    }

    @Test public void largeSagWithoutMeaningfulRecoveryIsYellow() {
        Lab14HumanVerdict.Decision d = assess("Critical", 0.480f, 0.030f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
    }

    @Test public void missingRecoveryIsNeutralNotBatteryFailure() {
        Lab14HumanVerdict.Decision d = assess("Critical", 0.450f, Float.NaN);
        assertEquals(Lab14HumanVerdict.Tone.NEUTRAL, d.tone);
        assertTrue(d.message.contains("Αγνόησε αυτό το αποτέλεσμα"));
    }

    @Test public void confirmedIndependentElectricalConcernStillTakesPrecedence() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(
                true, "Critical", true, false, true, false, false, false,
                3f, 40f, 0.450f, 0.430f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
    }
}
