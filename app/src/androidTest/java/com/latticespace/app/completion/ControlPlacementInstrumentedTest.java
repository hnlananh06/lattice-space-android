package com.latticespace.app.completion;

import android.content.pm.ActivityInfo;
import android.os.SystemClock;
import android.graphics.Rect;
import android.view.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.tabs.TabLayout;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.ui.explore.PlaceExplorerSheet;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.function.Predicate;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ControlPlacementInstrumentedTest {
 private void await(ActivityScenario<MainActivity> s,Predicate<MainActivity> condition,String message){long end=SystemClock.uptimeMillis()+20000;boolean[] ok={false};while(SystemClock.uptimeMillis()<end){s.onActivity(a->ok[0]=condition.test(a));if(ok[0])return;SystemClock.sleep(50);}fail(message);}
 @Test public void landscapeControlsReturnToRightAboveLoweredSheet() {
  try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){
   await(s,a->a.getEventViewModel().getState().getValue().getLoadStatus()==LoadStatus.READY,"READY");
   s.onActivity(a->a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE));
   await(s,a->a.getResources().getConfiguration().orientation==2,"Landscape");
   s.onActivity(a->{a.getEventViewModel().dispatch(new ShowLegend());TabLayout tabs=a.findViewById(R.id.legend_tabs);tabs.selectTab(tabs.getTabAt(1));});
   await(s,a->{PlaceExplorerSheet sheet=a.findViewById(R.id.place_explorer);return sheet.getHeight()>0&&BottomSheetBehavior.from(sheet).getState()==BottomSheetBehavior.STATE_COLLAPSED;},"Legend measured");
   s.onActivity(a->BottomSheetBehavior.from((PlaceExplorerSheet)a.findViewById(R.id.place_explorer)).setState(BottomSheetBehavior.STATE_EXPANDED));
   await(s,a->a.getEventViewModel().getState().getValue().getSheet().getHeight()==SheetHeight.EXPANDED,"Expanded callback");
   s.onActivity(a->BottomSheetBehavior.from((PlaceExplorerSheet)a.findViewById(R.id.place_explorer)).setState(BottomSheetBehavior.STATE_COLLAPSED));
   await(s,a->a.getEventViewModel().getState().getValue().getSheet().getHeight()==SheetHeight.COLLAPSED,"Collapsed callback");
   // Allow final layout/position callbacks after the settled state publication.
   androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
   s.onActivity(a->{ViewGroup controls=a.findViewById(R.id.map_controls);View sheet=a.findViewById(R.id.place_explorer);float d=a.getResources().getDisplayMetrics().density;Rect last=new Rect(),sheetBounds=new Rect();a.findViewById(R.id.control_reset).getGlobalVisibleRect(last);sheet.getGlobalVisibleRect(sheetBounds);assertEquals("group returns to device right inset",a.getWindow().getDecorView().getWidth()-a.getMapSafeInsets().right-16*d,last.right,2);assertTrue("buttons stay above sheet",last.bottom<=sheetBounds.top-11*d);float y=controls.getChildAt(0).getY();for(int i=0;i<controls.getChildCount();i++)assertEquals("compact horizontal row",y,controls.getChildAt(i).getY(),1);});
  }
 }
}
