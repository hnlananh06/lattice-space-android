package com.latticespace.app.completion;
import android.content.pm.ActivityInfo;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.google.android.material.tabs.TabLayout;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.ui.explore.PlaceExplorerSheet;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import java.util.function.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class RecreationContentInstrumentedTest {
 private void await(ActivityScenario<MainActivity> s,Predicate<MainActivity> p){long end=SystemClock.uptimeMillis()+20000;boolean[] b={false};while(SystemClock.uptimeMillis()<end){s.onActivity(a->b[0]=p.test(a));if(b[0])return;SystemClock.sleep(50);}fail("condition did not settle");}
 @Test public void spaceLegendHasMeasuredVisibleContentAfterLandscapeToPortrait(){try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){await(s,a->a.getEventViewModel().getState().getValue().getLoadStatus()==LoadStatus.READY);s.onActivity(a->a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));await(s,a->a.getResources().getConfiguration().orientation==2);s.onActivity(a->{a.getEventViewModel().dispatch(new ShowLegend());((TabLayout)a.findViewById(R.id.legend_tabs)).selectTab(((TabLayout)a.findViewById(R.id.legend_tabs)).getTabAt(1));});await(s,a->a.findViewById(R.id.legend_entries).getHeight()>0);s.onActivity(a->a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));await(s,a->a.getResources().getConfiguration().orientation==1);androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();s.onActivity(a->{LinearLayout entries=a.findViewById(R.id.legend_entries);assertEquals(1,((TabLayout)a.findViewById(R.id.legend_tabs)).getSelectedTabPosition());assertTrue(entries.getChildCount()>0);assertTrue("entries measured after rotation",entries.getHeight()>0);assertTrue("legend scroll retains visible height",a.findViewById(R.id.legend_scroll).getHeight()>0);assertTrue("first row measured",entries.getChildAt(0).getHeight()>0);});android.graphics.Bitmap screenshot=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();assertNotNull(screenshot);try(java.io.FileOutputStream out=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext().openFileOutput("verified-legend-portrait.png",0)){screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}catch(java.io.IOException e){throw new AssertionError(e);}finally{screenshot.recycle();}}}
 @Test public void recreationDoesNotOpenSearchWithoutExplicitInput(){try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){await(s,a->a.getEventViewModel().getState().getValue().getLoadStatus()==LoadStatus.READY);s.recreate();await(s,a->a.getEventViewModel().getState().getValue().getLoadStatus()==LoadStatus.READY);s.onActivity(a->assertFalse(((PlaceExplorerSheet)a.findViewById(R.id.place_explorer)).isSearchRequested()));}}
}
