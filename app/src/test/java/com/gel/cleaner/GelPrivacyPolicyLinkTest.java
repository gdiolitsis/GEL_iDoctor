package com.gel.cleaner;

import android.content.Intent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {30, 35})
public final class GelPrivacyPolicyLinkTest {
    @Test public void opensPublicHttpsPolicyWithoutAccountOrIdentifier() {
        Intent intent = GelPrivacyPolicyLink.createIntent();
        assertEquals(Intent.ACTION_VIEW, intent.getAction());
        assertNotNull(intent.getData());
        assertEquals("https", intent.getData().getScheme());
        assertEquals("gel-idoctor.web.app", intent.getData().getHost());
        assertEquals("/privacy", intent.getData().getPath());
        assertNull(intent.getData().getQuery());
        assertNull(intent.getData().getFragment());
        assertNull(intent.getExtras());
    }
}
