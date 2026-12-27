package com.gel.cleaner;

/** Independent outcomes; never turn cancellation or absent API data into a PASS. */
final class Lab7CheckEvidence {
    // Activity.RESULT_FIRST_USER is 1 (already used for deliberate rotation skip).
    static final int PENDING = Integer.MIN_VALUE;
    static final int NO_RESPONSE = 2;
    static final int MANUAL_CONFIRMED = 3;
    static final int MANUAL_FAILED = 4;
    static final int NOT_AVAILABLE = 5;

    private Lab7CheckEvidence() {}

    static boolean proximityVerified(int result) {
        return result == -1 || result == MANUAL_CONFIRMED; // Activity.RESULT_OK
    }

    /** Require an observed FAR -> NEAR -> FAR sequence, including binary sensors.
     * Use sensor timestamps, not callback arrival times (batching can delay callbacks).
     * Rapid transitions reset/re-arm the sequence instead of swallowing the only
     * on-change event forever. No new events means no automatic success.
     */
    static final class ProximitySequence {
        private static final long MIN_TRANSITION_NS = 120_000_000L;
        private int stage;
        private long changedNs;
        private long lastNs = -1;
        private boolean received;

        boolean hasReading() { return received; }
        int stage() { return stage; }

        boolean observe(float value, float maxRange, long timestampNs) {
            if (!Float.isFinite(value) || !Float.isFinite(maxRange)
                    || maxRange <= 0f || value < 0f || timestampNs < 0
                    || timestampNs <= lastNs) return false;
            lastNs = timestampNs;
            received = true;
            boolean near = value < maxRange - Math.min(0.1f, maxRange * 0.05f);
            if (stage == 0) {
                if (!near) { stage = 1; changedNs = timestampNs; }
            } else if (stage == 1 && near) {
                if (timestampNs - changedNs >= MIN_TRANSITION_NS) {
                    stage = 2;
                    changedNs = timestampNs;
                } else {
                    stage = 0; // wait for another FAR before a new attempt
                }
            } else if (stage == 2 && !near) {
                if (timestampNs - changedNs >= MIN_TRANSITION_NS) {
                    stage = 3;
                    return true;
                }
                stage = 1;
                changedNs = timestampNs;
            }
            return false;
        }
    }
}
