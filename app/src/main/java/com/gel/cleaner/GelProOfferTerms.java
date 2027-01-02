package com.gel.cleaner;

import java.util.List;
import java.util.Objects;

/** Exact contract of the Play Console's GEL PRO subscription plans. No eligibility is inferred locally. */
final class GelProOfferTerms {
    static final String PRODUCT = "gel_pro_monthly";
    static final String MONTHLY = "monthly";
    static final String PREPAID = "prepaid-monthly";
    static final String WELCOME = "welcome-30-days";
    enum Kind { WELCOME, MONTHLY, PREPAID }

    static final class Phase {
        final String period, price, currency;
        final long micros;
        final int mode, cycles;
        Phase(String period, String price, String currency, long micros, int mode, int cycles) {
            this.period = period; this.price = price; this.currency = currency;
            this.micros = micros; this.mode = mode; this.cycles = cycles;
        }
    }

    static final class Quote {
        final Kind kind;
        final String price, currency;
        final long micros;
        Quote(Kind kind, Phase paid) {
            this.kind = kind; this.price = paid.price; this.currency = paid.currency; this.micros = paid.micros;
        }
        boolean sameAs(Quote other) {
            return other != null && kind == other.kind && micros == other.micros
                    && Objects.equals(price, other.price) && Objects.equals(currency, other.currency);
        }
    }

    // Play Billing RecurrenceMode: 1 infinite, 2 finite, 3 non-recurring.
    private static boolean monthlyPaid(Phase phase, int mode) {
        return phase != null && "P1M".equals(phase.period) && phase.micros > 0
                && phase.mode == mode && phase.cycles == 0
                && phase.price != null && !phase.price.trim().isEmpty()
                && phase.currency != null && phase.currency.matches("[A-Z]{3}");
    }

    /** Only returned, eligible, exact offers and their actual pricing phases may be displayed. */
    static Quote quote(String productId, String basePlan, String offerId, String token, List<Phase> phases) {
        if (!PRODUCT.equals(productId) || token == null || token.trim().isEmpty() || phases == null) return null;
        if (MONTHLY.equals(basePlan) && WELCOME.equals(offerId) && phases.size() == 2) {
            Phase first = phases.get(0), paid = phases.get(1);
            if (first != null && "P30D".equals(first.period) && first.micros == 0
                    && ((first.mode == 2 && first.cycles == 1) || (first.mode == 3 && first.cycles == 0))
                    && monthlyPaid(paid, 1) && Objects.equals(first.currency, paid.currency)) {
                return new Quote(Kind.WELCOME, paid);
            }
            return null;
        }
        if (offerId != null || phases.size() != 1) return null;
        Phase phase = phases.get(0);
        if (MONTHLY.equals(basePlan) && monthlyPaid(phase, 1)) return new Quote(Kind.MONTHLY, phase);
        if (PREPAID.equals(basePlan) && monthlyPaid(phase, 3)) return new Quote(Kind.PREPAID, phase);
        return null;
    }
}
