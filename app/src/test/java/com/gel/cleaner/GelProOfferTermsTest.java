package com.gel.cleaner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class GelProOfferTermsTest {
    private static GelProOfferTerms.Phase free(String period, long amount, int cycles) {
        return new GelProOfferTerms.Phase(period, "0,00 €", "EUR", amount, 2, cycles);
    }
    private static GelProOfferTerms.Phase paid(String period, long amount, String price, String currency, int mode) {
        return new GelProOfferTerms.Phase(period, price, currency, amount, mode, 0);
    }
    private static final GelProOfferTerms.Phase PAID = paid("P1M",4990000,"4,99 €","EUR",1);
    private static final GelProOfferTerms.Phase FREE = free("P30D",0,1);
    private static GelProOfferTerms.Quote quote(String base, String offer, GelProOfferTerms.Phase... phases) {
        return GelProOfferTerms.quote("gel_pro_monthly",base,offer,"opaque-token",Arrays.asList(phases));
    }
    @Test public void acceptsOnlyExactWelcomeAndActualRenewal() {
        GelProOfferTerms.Quote q=quote("monthly","welcome-30-days",FREE,PAID);
        assertNotNull(q);
        assertEquals(GelProOfferTerms.Kind.WELCOME,q.kind);
        assertEquals("4,99 €",q.price);
        assertEquals(4990000,q.micros);
    }
    @Test public void rejectsWrongDurationOrNonfreeOrRepeatedTrial() {
        assertNull(quote("monthly","welcome-30-days",free("P7D",0,1),PAID));
        assertNull(quote("monthly","welcome-30-days",free("P30D",1,1),PAID));
        assertNull(quote("monthly","welcome-30-days",free("P30D",0,2),PAID));
    }
    @Test public void rejectsWrongPlanOfferAndProduct() {
        assertNull(quote("prepaid-monthly","welcome-30-days",FREE,PAID));
        assertNull(quote("monthly","other",FREE,PAID));
        assertNull(GelProOfferTerms.quote("another_product","monthly","welcome-30-days","token",Arrays.asList(FREE,PAID)));
        assertNull(GelProOfferTerms.quote("gel_pro_monthly","monthly","welcome-30-days","",Arrays.asList(FREE,PAID)));
    }
    @Test public void rejectsUnknownOrUnexpectedPhases() {
        assertNull(quote("monthly","welcome-30-days",FREE));
        assertNull(quote("monthly","welcome-30-days",FREE,PAID,PAID));
        assertNull(quote("monthly","welcome-30-days",FREE,paid("P1Y",4990000,"4,99 €","EUR",1)));
        assertNull(quote("monthly","welcome-30-days",FREE,paid("P1M",4990000,"4,99 €","EUR",3)));
        assertNull(quote("monthly","welcome-30-days",FREE,paid("P1M",5490000,"$5.49","USD",1)));
    }
    @Test public void handlesNormalAndPrepaidWithoutTrial() {
        assertEquals(GelProOfferTerms.Kind.MONTHLY,quote("monthly",null,PAID).kind);
        assertEquals(GelProOfferTerms.Kind.PREPAID,quote("prepaid-monthly",null,paid("P1M",4990000,"4,99 €","EUR",3)).kind);
        assertNull(quote("monthly",null,FREE,PAID));
        assertNull(quote("prepaid-monthly",null,PAID));
    }
    @Test public void localizedPricesAndNoSilentSubstitutionOnRequery() {
        GelProOfferTerms.Phase usdFree=new GelProOfferTerms.Phase("P30D","$0.00","USD",0,2,1);
        GelProOfferTerms.Quote usa=quote("monthly","welcome-30-days",usdFree,paid("P1M",5490000,"$5.49","USD",1));
        assertNotNull(usa); assertEquals("$5.49",usa.price);
        GelProOfferTerms.Quote eu=quote("monthly","welcome-30-days",FREE,PAID);
        assertTrue(eu.sameAs(quote("monthly","welcome-30-days",FREE,PAID)));
        assertFalse(eu.sameAs(quote("monthly",null,PAID)));
        assertFalse(eu.sameAs(usa)); assertFalse(eu.sameAs(null));
        assertFalse(eu.sameAs(quote("monthly","welcome-30-days",FREE,paid("P1M",5990000,"5,99 €","EUR",1))));
    }
    @Test public void validatesBothRecognizedOneCycleRepresentations() {
        GelProOfferTerms.Phase nonRecurring=new GelProOfferTerms.Phase("P30D","0,00 €","EUR",0,3,0);
        assertNotNull(quote("monthly","welcome-30-days",nonRecurring,PAID));
        assertNull(GelProOfferTerms.quote("gel_pro_monthly","monthly","welcome-30-days","token",Collections.emptyList()));
    }
}
