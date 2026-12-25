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

    @Test public void normalWearIsPositiveAndDoesNotRequireReplacement() {
        Lab14HumanVerdict.Decision d = verdict("Weak", 3f, 40f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("σημάδια φυσιολογικής φθοράς"));
        assertTrue(d.message.contains("ανταποκρίθηκε αξιόπιστα"));
        assertTrue(d.message.contains("δεν μετρά πόσες ώρες έχει χάσει"));
    }

    @Test public void normalGoodExcellentAllReceivePositiveButNotAbsoluteSafetyClaim() {
        for (String category : new String[] {"Normal", "Good", "Excellent"}) {
            Lab14HumanVerdict.Decision d = verdict(category, 2f, 37f);
            assertEquals(category, Lab14HumanVerdict.Tone.POSITIVE, d.tone);
            assertTrue(d.message.contains("Δεν χρειάζεται κάποια ενέργεια"));
            assertTrue(d.message.contains("ανταποκρίθηκε άριστα"));
            assertFalse(d.message.contains("άψογα"));
        }
    }

    @Test public void criticalVoltageSagDoesNotRequireRetestOrReplacement() {
        Lab14HumanVerdict.Decision d = verdict("Critical", 2f, 39f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
        assertTrue(d.message.contains("αυξημένη πτώση τάσης"));
        assertTrue(d.message.contains("δεν αποδεικνύει βλάβη"));
        assertTrue(d.message.contains("δεν δικαιολογεί αντικατάσταση μπαταρίας ή νέο τεστ"));
        assertTrue(d.message.contains("Αν η συσκευή λειτουργεί κανονικά"));
        assertFalse(d.message.contains("συζήτησε το ενδεχόμενο αντικατάστασης"));
    }

    @Test public void electricalFlagsAreDistinctAndNoSwellingProxyIsEvaluated() {
        Lab14HumanVerdict.Decision drop = withFlag(0);
        Lab14HumanVerdict.Decision gauge = withFlag(2);
        Lab14HumanVerdict.Decision electrical = withFlag(3);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, drop.tone);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, gauge.tone);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, electrical.tone);
        assertTrue(drop.message.contains("ηλεκτρική αστάθεια"));
        assertTrue(gauge.message.contains("δεν ήταν απόλυτα συνεπής"));
        assertEquals(drop.message, electrical.message);
    }

    @Test public void confirmedRecoveryChangesCriticalMessageButNotTone() {
        Lab14HumanVerdict.Decision recovered = Lab14HumanVerdict.evaluate(true,
                "Critical", true, false, false, true, false, false, 2f, 38f);
        assertEquals(Lab14HumanVerdict.Tone.POSITIVE, recovered.tone);
        assertTrue(recovered.message.contains("επέστρεψε κοντά στην αρχική της τιμή"));
        assertTrue(recovered.message.contains("δεν δικαιολογεί από μόνη της αντικατάσταση μπαταρίας ή νέο τεστ"));
    }

    @Test public void elevatedSagWithoutOtherFlagsDoesNotSuggestReplacementInEitherLanguage() {
        for (boolean greek : new boolean[] {true, false}) {
            for (boolean returned : new boolean[] {true, false}) {
                Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(greek,
                        "Critical", true, false, false, returned, false, false, 0f, 35f);
                assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
                assertFalse(d.message.contains("consider whether replacement"));
                assertFalse(d.message.contains("συζήτησε το ενδεχόμενο"));
                assertTrue(d.message.contains(greek ? "δεν δικαιολογεί" : "does not"));
                assertTrue(d.message.contains(greek
                        ? "Αν δεν σε ικανοποιεί η πεσμένη αυτονομία"
                        : "If battery life has declined and no longer meets your needs"));
            }
        }
        // Independent thermal/electrical flags continue to take precedence.
        Lab14HumanVerdict.Decision hot = Lab14HumanVerdict.evaluate(true,
                "Critical", true, false, false, false, false, false, 0f, 50f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, hot.tone);
        Lab14HumanVerdict.Decision electrical = Lab14HumanVerdict.evaluate(true,
                "Critical", true, false, false, false, false, true, 0f, 35f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, electrical.tone);
    }

    @Test public void highPeakIsNotConfusedWithRise() {
        Lab14HumanVerdict.Decision d = verdict("Normal", 2f, 46f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("ζεστάθηκε περισσότερο"));
        assertTrue(d.message.contains("Άφησε τη συσκευή να κρυώσει"));
        assertFalse(d.message.contains("ανέβηκε αισθητά"));
    }

    @Test public void severePeakRequiresCoolingEvenWhenRunIsIncomplete() {
        Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(true,
                "Unknown", false, true, false, false, false, false, 2f, 52f);
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, d.tone);
        assertTrue(d.message.contains("πολύ υψηλή θερμοκρασία"));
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
        assertTrue(limited.message.contains("Το σύστημα Android περιόρισε την καταπόνηση"));
        assertTrue(unknown.message.contains("Δυστυχώς δεν κατάφερα"));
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
        assertTrue(hot.message.contains("very high temperature"));
    }
    @Test public void criticalSagDoesNotOverrideIndependentThermalEvidence() {
        assertEquals(Lab14HumanVerdict.Tone.CAUTION, verdict("Critical", 9f, 35f).tone);
        assertEquals(Lab14HumanVerdict.Tone.NEUTRAL, verdict("Critical", Float.NaN, 35f).tone);
    }

    @Test public void unconfirmedReturnDoesNotInventRecovery() {
        for (boolean greek : new boolean[] {true, false}) {
            Lab14HumanVerdict.Decision d = Lab14HumanVerdict.evaluate(greek, "Critical",
                    true, false, false, false, false, false, 2f, 38f);
            assertEquals(Lab14HumanVerdict.Tone.POSITIVE, d.tone);
            assertTrue(d.message.contains(greek ? "Δεν επιβεβαιώθηκε επιστροφή" : "was not confirmed"));
            assertFalse(d.message.contains(greek ? "Η τάση ανέκαμψε" : "Voltage recovered"));
        }
    }
}
