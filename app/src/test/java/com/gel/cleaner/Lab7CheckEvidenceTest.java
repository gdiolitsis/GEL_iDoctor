package com.gel.cleaner;

import static org.junit.Assert.*;
import org.junit.Test;

public final class Lab7CheckEvidenceTest {
    private static long ms(long time) { return time * 1_000_000L; }

    @Test public void binaryAndNonStandardRangesWork() {
        for (float range : new float[]{1f, 5f, 10f, 100f}) {
            Lab7CheckEvidence.ProximitySequence sequence = new Lab7CheckEvidence.ProximitySequence();
            assertFalse(sequence.observe(range, range, ms(100)));
            assertFalse(sequence.observe(0, range, ms(350)));
            assertTrue(sequence.observe(range, range, ms(600)));
        }
    }

    @Test public void noEventsAndConstantFarOrNearNeverPass() {
        Lab7CheckEvidence.ProximitySequence sequence = new Lab7CheckEvidence.ProximitySequence();
        assertFalse(sequence.hasReading());
        for (int i = 1; i < 10; i++) assertFalse(sequence.observe(5, 5, ms(i * 500)));
        assertTrue(sequence.hasReading());
        Lab7CheckEvidence.ProximitySequence near = new Lab7CheckEvidence.ProximitySequence();
        for (int i = 1; i < 10; i++) assertFalse(near.observe(0, 5, ms(i * 500)));
    }

    @Test public void rejectsInvalidReadingsAndOutOfOrderEvents() {
        Lab7CheckEvidence.ProximitySequence sequence = new Lab7CheckEvidence.ProximitySequence();
        assertFalse(sequence.observe(Float.NaN, 5, ms(10)));
        assertFalse(sequence.observe(0, 0, ms(20)));
        assertFalse(sequence.observe(-1, 5, ms(30)));
        assertFalse(sequence.hasReading());
        assertFalse(sequence.observe(5, 5, ms(500)));
        assertFalse(sequence.observe(0, 5, ms(400)));
        assertFalse(sequence.observe(5, 5, ms(700)));
        assertFalse(sequence.observe(0, 5, ms(900)));
        assertTrue(sequence.observe(5, 5, ms(1150)));
    }

    @Test public void quickOnChangeTransitionsCanRearmWithoutNewRepeatedSamples() {
        Lab7CheckEvidence.ProximitySequence sequence = new Lab7CheckEvidence.ProximitySequence();
        assertFalse(sequence.observe(5, 5, ms(0)));
        assertFalse(sequence.observe(0, 5, ms(30)));
        assertFalse(sequence.observe(5, 5, ms(80)));
        assertFalse(sequence.observe(0, 5, ms(300)));
        assertFalse(sequence.observe(5, 5, ms(330)));
        assertFalse(sequence.observe(0, 5, ms(550)));
        assertTrue(sequence.observe(5, 5, ms(800)));
    }

    @Test public void onlyMeasuredOrExplicitManualSuccessVerifiesProximity() {
        assertTrue(Lab7CheckEvidence.proximityVerified(-1));
        assertTrue(Lab7CheckEvidence.proximityVerified(Lab7CheckEvidence.MANUAL_CONFIRMED));
        assertFalse(Lab7CheckEvidence.proximityVerified(0));
        assertFalse(Lab7CheckEvidence.proximityVerified(1));
        assertFalse(Lab7CheckEvidence.proximityVerified(Lab7CheckEvidence.NO_RESPONSE));
        assertFalse(Lab7CheckEvidence.proximityVerified(Lab7CheckEvidence.MANUAL_FAILED));
        assertFalse(Lab7CheckEvidence.proximityVerified(Lab7CheckEvidence.NOT_AVAILABLE));
    }
}
