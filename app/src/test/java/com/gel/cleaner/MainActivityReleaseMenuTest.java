package com.gel.cleaner;

import android.view.Menu;
import android.view.View;
import android.widget.PopupMenu;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Exercise the real options menu builder in both supported app languages. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {30, 35})
public final class MainActivityReleaseMenuTest {
    @Test public void menuContainsOnlyReleaseOptionsInBothLanguages() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).get();
        for (String lang : new String[]{"en", "el"}) {
            LocaleHelper.set(activity, lang);
            Menu menu = new PopupMenu(activity, new View(activity)).getMenu();
            assertTrue(activity.onCreateOptionsMenu(menu));
            assertEquals(4, menu.size());
            assertNull(menu.findItem(1003));
            assertNotNull(menu.findItem(1001));
            assertNotNull(menu.findItem(1002));
            assertEquals("el".equals(lang) ? "Λογαριασμός PRO" : "PRO account",
                    menu.findItem(1004).getTitle().toString());
            assertEquals("el".equals(lang) ? "Πολιτική απορρήτου" : "Privacy policy",
                    menu.findItem(1005).getTitle().toString());
        }
    }
}
