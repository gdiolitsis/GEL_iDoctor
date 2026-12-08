package com.gel.cleaner;

import org.junit.Test;
import static org.junit.Assert.*;

/** Regression matrix: every user-facing Lab14A outcome must be clear and honest. */
public final class Lab14HumanVerdictTest {
    private static Lab14HumanVerdict.Decision verdict(String category, float rise, float peak) {
        return Lab14HumanVerdict.evaluate(true, category, true, false,
                false, false, false, false, rise, peak);
    }
    private static Lab14HumanVerdict.Decision withFlag(int flag) {
        return Lab14HumanVerdict.evaluate(true, "Normal", true, false,
                flag == 0, flag == 1, flag == 2, flag == 3, 3f, 38f);
    }

    @Test public void normalWearIsYellowAndDoesNotTriggerRepeatOrReplacement() {
        Lab14HumanVerdict.Decision d = verdict("Weak", 3f, 40f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("σημάδια φυσιολογικής φθοράς"));
        assertTrue(d.message.contains("δεν χρειάζεται ούτε να την αλλάξεις ούτε να επαναλάβεις το τεστ"));
        assertTrue(d.message.contains("Το τεστ δεν μετρά ακριβές ποσοστό υγείας"));
    }

    @Test public void normalGoodExcellentAllReceivePositiveButNotAbsoluteSafetyClaim() {
        for (String category : new String[] {"Normal", "Good", "Excellent"}) {
            Lab14HumanVerdict.Decision d = verdict(category, 2f, 37f);
            assertEquals(category, Lab14HumanVerdict.Tone.POSITIVE, d.tone);
            assertTrue(d.message.contains("Μπορείς να συνεχίσεις"));
            assertTrue(d.message.contains("δεν μετρά ακριβές ποσοστό υγείας"));
            assertFalse(d.message.contains("άψογα"));
        }
    }

    @Test public void criticalVoltageSagDoesNotRequireRetestOrReplacement() {
        Lab14HumanVerdict.Decision d = verdict("Critical", 2f, 39f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("Ακόμη κι αν η ίδια ένδειξη εμφανιστεί ξανά"));
        assertTrue(d.message.contains("Μην καταπονείς ξανά"));
        assertTrue(d.message.contains("δεν σημαίνει αντικατάσταση"));
    }

    @Test public void distinctElectricalFlagsGiveDistinctHonestAdvice() {
        Lab14HumanVerdict.Decision drop = withFlag(0);
        Lab14HumanVerdict.Decision proxy = withFlag(1);
        Lab14HumanVerdict.Decision gauge = withFlag(2);
        Lab14HumanVerdict.Decision electrical = withFlag(3);
        for (Lab14HumanVerdict.Decision d : new Lab14HumanVerdict.Decision[] {drop, proxy, gauge, electrical}) {
            assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
            assertFalse(d.message.contains("ξανακάνεις το τεστ"));
        }
        assertTrue(proxy.message.contains("ΔΕΝ σημαίνει ότι διαπιστώθηκε διόγκωση"));
        assertTrue(gauge.message.contains("ένδειξη φόρτισης"));
        assertTrue(drop.message.contains("ηλεκτρική αστάθεια"));
        assertEquals(drop.message, electrical.message);
    }

    @Test public void higherPriorityPhysicalProxyOverridesWeakReassurance() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(true,
                "Weak", true, false, false, true, false, false, 3f, 38f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("ΔΕΝ σημαίνει ότι διαπιστώθηκε διόγκωση"));
        assertFalse(d.message.contains("χωρίς πρόσθετες ανησυχητικές"));
    }

    @Test public void highPeakIsNotConfusedWithRise() {
        Lab14HumanVerdict.Decision d = verdict("Normal", 2f, 46f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("αρκετή θερμοκρασία"));
        assertTrue(d.message.contains("Άφησε τη συσκευή να κρυώσει"));
        assertFalse(d.message.contains("ανέβηκε αισθητά"));
    }

    @Test public void severePeakRequiresCoolingEvenWhenRunIsIncomplete() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(true,
                "Unknown", false, true, false, false, false, false, 2f, 52f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("ζεστάθηκε πολύ"));
        assertTrue(d.message.contains("Σταμάτησε την καταπόνηση"));
    }

    @Test public void largeRiseAloneIsNotDeclaredFault() {
        Lab14HumanVerdict.Decision d = verdict("Normal", 9f, 35f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("χωρίς όμως να φτάσει σε υψηλή απόλυτη θερμοκρασία"));
        assertTrue(d.message.contains("Δεν χρειάζεται να ξανακάνεις καταπόνηση"));
        assertTrue(d.message.contains("δεν σημαίνει ότι υπάρχει βλάβη ή ότι χρειάζεται αντικατάσταση"));
    }

    @Test public void missingThermalEvidenceIsNeutral() {
        for (float rise : new float[] {Float.NaN, -3f, 21f}) {
            Lab14HumanVerdict.Decision d = verdict("Weak", rise, 36f);
            assertEquals(Lab14HumanVerdict.Tone.NEUTRAL, d.tone);
            assertTrue(d.message.contains("ηλεκτρικές μετρήσεις"));
            assertTrue(d.message.contains("Η επανάληψη είναι προαιρετική"));
        }
    }

    @Test public void invalidRunUnknownClassAndSystemLimiterAreNeutral() {
        Lab14HumanVerdict.Decision unknown = verdict("Unknown", 3f, 38f);
        Lab14HumanVerdict.Decision incomplete = Lab14HumanVerdict.evaluate(true,
                "Weak", false, false, false, false, false, false, 3f, 38f);
        Lab14HumanVerdict.Decision limited = Lab14HumanVerdict.evaluate(true,
                "Good", true, true, false, false, false, false, 3f, 38f);
        for(Lab14HumanVerdict.Decision d : new Lab14HumanVerdict.Decision[] {unknown, incomplete, limited}) {
            assertEquals(Lab14HumanVerdict.Tone.NEUTRAL, d.tone);
            assertFalse(d.message.contains("πρέπει να αλλάξεις μπαταρία"));
        }
        assertTrue(limited.message.contains("μείωσε αυτόματα την καταπόνηση"));
        assertTrue(unknown.message.contains("Δεν συγκεντρώθηκαν αρκετές"));
    }

    @Test public void englishAllMajorBranchesNeverClaimMeasuredHealth() {
        for (String cl : new String[] {"Normal", "Weak", "Critical", "Unknown"}) {
            Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(false, cl,
                    true, false, false, false, false, false, 3f, 38f);
            assertFalse(d.message.isEmpty());
            assertFalse(d.message.contains("100% healthy"));
            assertFalse(d.message.contains("must replace"));
        }
        Lab14HumanVerdict.Decision hot = Lab14HumanVerdict.evaluate(false,
                "Normal", true, false, false, false, false, false, 3f, 52f);
        assertTrue(hot.message.contains("very hot"));
    }
}
