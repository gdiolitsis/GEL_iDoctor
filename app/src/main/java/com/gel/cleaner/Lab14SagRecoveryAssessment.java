package com.gel.cleaner;

/**
 * Interprets recovery only alongside the actual loaded voltage sag.
 * Near-baseline tolerance is an initial engineering criterion and must
 * be validated on real devices before a production release.
 */
final class Lab14SagRecoveryAssessment {
    static final float NEAR_BASELINE_TOLERANCE_VOLTS = 0.035f;
    private Lab14SagRecoveryAssessment() {}

    static boolean hasSag(float sag) {
        return Float.isFinite(sag) && sag >= 0.015f && sag < 1f;
    }

    static boolean hasRecovery(float recovery) {
        return Float.isFinite(recovery) && recovery >= 0.002f && recovery <= 1f;
    }

    static boolean recoveredNearInitial(float sag, float recovery) {
        return hasSag(sag) && hasRecovery(recovery)
                && Math.abs(sag - recovery) <= NEAR_BASELINE_TOLERANCE_VOLTS;
    }

    static boolean largeSagWithIncompleteRecovery(float sag, float recovery) {
        return hasSag(sag) && hasRecovery(recovery)
                && sag >= 0.080f
                && sag - recovery > NEAR_BASELINE_TOLERANCE_VOLTS;
    }
}
