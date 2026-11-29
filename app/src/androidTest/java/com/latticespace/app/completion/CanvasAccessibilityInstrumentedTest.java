package com.latticespace.app.completion;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.accessibility.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.ui.map.SpatialMapView;
import com.latticespace.app.application.state.LoadStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class CanvasAccessibilityInstrumentedTest {
 @Test public void visiblePlacesExposeNamedVirtualNodesAndClickOnlyFocuses(){try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){boolean[] ready={false};long end=SystemClock.uptimeMillis()+20000;while(SystemClock.uptimeMillis()<end){s.onActivity(a->ready[0]=a.getEventViewModel().getState().getValue().getLoadStatus()==LoadStatus.READY&&a.getEventViewModel().getState().getValue().getViewportCommand()==null);if(ready[0])break;SystemClock.sleep(50);}assertTrue(ready[0]);s.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);AccessibilityNodeProvider provider=map.getAccessibilityNodeProvider();assertNotNull("Canvas places need virtual accessibility nodes",provider);AccessibilityNodeInfo root=provider.createAccessibilityNodeInfo(-1);assertTrue(root.getChildCount()>0);AccessibilityNodeInfo node=provider.createAccessibilityNodeInfo(1);assertNotNull(node.getContentDescription());Rect bounds=new Rect();node.getBoundsInParent(bounds);assertFalse(bounds.isEmpty());assertTrue(provider.performAction(1,AccessibilityNodeInfo.ACTION_CLICK,null));assertNotNull(a.getEventViewModel().getState().getValue().getSheet().getFocusedPlaceId());assertTrue(a.getEventViewModel().getState().getValue().getVisitor().getSelectedIds().isEmpty());});}}
}
