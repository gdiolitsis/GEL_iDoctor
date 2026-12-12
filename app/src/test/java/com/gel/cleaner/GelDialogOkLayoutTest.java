package com.gel.cleaner;

import static org.junit.Assert.*;
import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.LinearLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class GelDialogOkLayoutTest {
    @Test public void okButtonRecoversFromZeroHeightAndShowsTextAtLargeFonts() {
        for (float scale : new float[]{1f, 1.5f, 2f}) {
            Configuration config = new Configuration(RuntimeEnvironment.getApplication()
                    .getResources().getConfiguration());
            config.fontScale = scale;
            Context context = RuntimeEnvironment.getApplication().createConfigurationContext(config);
            LinearLayout parent = new LinearLayout(context);
            parent.setOrientation(LinearLayout.VERTICAL);
            GelButton ok = new GelButton(context);
            ok.setText("OK");
            ok.setTextSize(22f);
            ok.setGravity(Gravity.CENTER);
            parent.addView(ok, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0));
            GelButtonLayout.fit(parent);
            assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, ok.getLayoutParams().height);
            int width = Math.round(220f * context.getResources().getDisplayMetrics().density);
            parent.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
            parent.layout(0, 0, parent.getMeasuredWidth(), parent.getMeasuredHeight());
            assertTrue(ok.getMeasuredHeight() >= Math.round(64 * context.getResources().getDisplayMetrics().density));
            assertNotNull(ok.getLayout());
            assertTrue(ok.getLayout().getLineBottom(0) + ok.getCompoundPaddingTop()
                    + ok.getCompoundPaddingBottom() <= ok.getMeasuredHeight());
            assertEquals("OK",ok.getText().toString());
        }
    }

    @Test public void nonOkZeroHeightButtonAlsoRecovers() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout parent = new LinearLayout(context);
        parent.setOrientation(LinearLayout.VERTICAL);
        GelButton action = new GelButton(context);
        action.setText("ΕΝΑΡΞΗ ΕΛΕΓΧΟΥ");
        parent.addView(action, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0));
        GelButtonLayout.fit(parent);
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, action.getLayoutParams().height);
        assertTrue(action.getMinimumHeight() >=
                Math.round(48 * context.getResources().getDisplayMetrics().density));
    }

    @Test public void weightedZeroHeightRemainsWeighted() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout parent = new LinearLayout(context);
        parent.setOrientation(LinearLayout.VERTICAL);
        GelButton action = new GelButton(context);
        action.setText("ΣΥΝΕΧΕΙΑ");
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        parent.addView(action, params);
        GelButtonLayout.fit(parent);
        assertEquals(0, action.getLayoutParams().height);
        assertEquals(1f, ((LinearLayout.LayoutParams) action.getLayoutParams()).weight, 0f);
    }

    @Test public void preservesActionAndOtherButtons() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout parent = new LinearLayout(context);
        GelButton other = new GelButton(context);
        other.setText("Άκυρο");
        parent.addView(other, new LinearLayout.LayoutParams(200, 30));
        GelButtonLayout.fit(parent);
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, other.getLayoutParams().height);
        assertEquals("Άκυρο", other.getText().toString());
    }
}
