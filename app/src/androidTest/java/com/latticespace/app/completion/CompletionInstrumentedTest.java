package com.latticespace.app.completion;

import android.content.pm.ActivityInfo;
import android.os.SystemClock;
import android.view.*;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.ui.map.SpatialMapView;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.navigation.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CompletionInstrumentedTest {
 private EventUiState state(MainActivity a){return a.getEventViewModel().getState().getValue();}
 private void await(ActivityScenario<MainActivity> s,Predicate<MainActivity> condition,String message){long deadline=SystemClock.uptimeMillis()+20000;boolean[] done={false};while(SystemClock.uptimeMillis()<deadline){s.onActivity(a->done[0]=condition.test(a));if(done[0])return;SystemClock.sleep(50);}fail(message);}
 private void ready(ActivityScenario<MainActivity> s){await(s,a->state(a).getLoadStatus()==LoadStatus.READY&&state(a).getViewportCommand()==null,"READY and initial command acknowledgement");}
 private View text(View v,String value){if(v instanceof TextView&&value.contentEquals(((TextView)v).getText()))return v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View found=text(((ViewGroup)v).getChildAt(i),value);if(found!=null)return found;}return null;}
 private void draft(MainActivity a,int count){List<String> ids=new ArrayList<>(state(a).getEventData().getFloorPlan().getPlacesById().keySet());a.getEventViewModel().dispatch(new EditRouteDraft(new RouteDraft(ids.get(0),ids.subList(3,3+count))));a.getEventViewModel().dispatch(new OpenRoutePlanner());}
 @Test public void realCalculateButtonPublishesRouteAndRetainsItAcrossRotation(){try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);s.onActivity(a->{draft(a,3);View add=text(a.findViewById(R.id.context_panels),a.getString(R.string.ui_choose_stop));assertNotNull(add);assertFalse(add.isEnabled());View calculate=text(a.findViewById(R.id.context_panels),a.getString(R.string.ui_calculate));assertTrue(calculate.isEnabled());calculate.performClick();});await(s,a->state(a).getRoute().getStatus()==RouteStatus.SUCCESS&&state(a).getViewportCommand()==null,"real background routing and fit route");AtomicReference<EventUiState> before=new AtomicReference<>();s.onActivity(a->{before.set(state(a));assertEquals(3,state(a).getRoute().getActiveRoute().getLegs().size());assertEquals(SheetContext.ROUTE_OVERVIEW,state(a).getSheet().getContext());assertEquals(1,((SpatialMapView)a.findViewById(R.id.spatial_map)).getGeometryBuildCount());a.getEventViewModel().dispatch(new DismissContext());assertTrue(a.findViewById(R.id.route_mini).isShown());a.findViewById(R.id.route_mini).performClick();assertEquals(SheetContext.ROUTE_OVERVIEW,state(a).getSheet().getContext());a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);});await(s,a->a.getResources().getConfiguration().orientation==2,"landscape recreation");s.onActivity(a->{assertSame(before.get().getEventData(),state(a).getEventData());assertSame(before.get().getRoute().getActiveRoute(),state(a).getRoute().getActiveRoute());assertSame(before.get().getVisitor(),state(a).getVisitor());});}}
 @Test public void zoomResetAndGestureInterruptionAcknowledgeCommands(){try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);s.onActivity(a->a.findViewById(R.id.control_zoom_in).performClick());await(s,a->state(a).getViewportCommand()==null&&Math.abs(state(a).getViewport().getRelativeZoom()-1.25)<1e-5,"animated zoom");s.onActivity(a->{a.findViewById(R.id.control_reset).performClick();SpatialMapView map=a.findViewById(R.id.spatial_map);long now=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,map.getWidth()/2f,map.getHeight()/2f,0);map.onTouchEvent(down);down.recycle();assertNull("fresh DOWN cancels even a command still queued before first animation frame",state(a).getViewportCommand());MotionEvent cancel=MotionEvent.obtain(now,now+1,MotionEvent.ACTION_CANCEL,map.getWidth()/2f,map.getHeight()/2f,0);map.onTouchEvent(cancel);cancel.recycle();});await(s,a->state(a).getViewportCommand()==null,"interrupted command is acknowledged");s.onActivity(a->a.findViewById(R.id.control_reset).performClick());await(s,a->state(a).getViewportCommand()==null&&Math.abs(state(a).getViewport().getRelativeZoom()-1)<1e-5,"reset to fit");}}
 @Test public void locateCompletesWithoutChangingSelectionOrRebuildingGeometry(){try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){ready(s);s.onActivity(a->a.getEventViewModel().dispatch(new Locate("plc_0003")));await(s,a->state(a).getViewportCommand()==null&&"plc_0003".equals(state(a).getSheet().getFocusedPlaceId()),"focus animation completes");s.onActivity(a->{assertTrue(state(a).getVisitor().getSelectedIds().isEmpty());assertTrue(state(a).getViewport().getRelativeZoom()>=1.99);assertEquals(1,((SpatialMapView)a.findViewById(R.id.spatial_map)).getGeometryBuildCount());});}}
}
