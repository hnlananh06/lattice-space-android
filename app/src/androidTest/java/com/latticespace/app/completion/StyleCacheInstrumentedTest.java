package com.latticespace.app.completion;
import android.graphics.Rect;
import android.os.SystemClock;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.ui.map.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.domain.model.spatial.Place;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class StyleCacheInstrumentedTest {
 private RenderPolicy.Style[] styles(MapRenderer r){try{java.lang.reflect.Field f=MapRenderer.class.getDeclaredField("styles");f.setAccessible(true);return (RenderPolicy.Style[])f.get(r);}catch(Exception e){throw new AssertionError(e);}}
 @Test public void panReusesSemanticStylesButSelectionAndFocusInvalidateThem(){try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)){long end=SystemClock.uptimeMillis()+20000;boolean[] ready={false};while(SystemClock.uptimeMillis()<end){s.onActivity(a->ready[0]=a.getEventViewModel().getState().getValue().getLoadStatus()==LoadStatus.READY);if(ready[0])break;SystemClock.sleep(50);}assertTrue(ready[0]);s.onActivity(a->{EventUiState state=a.getEventViewModel().getState().getValue();MapRenderer renderer=new MapRenderer(a);MapTransform t=new MapTransform(5,0,0);renderer.prepare(state,t,1080,1920,new Rect(0,0,1080,1920),2);RenderPolicy.Style[] first=styles(renderer);renderer.prepare(state,new MapTransform(5,20,30),1080,1920,new Rect(0,0,1080,1920),2);assertSame("pan must not allocate/recompute semantic styles",first,styles(renderer));Place p=state.getEventData().getFloorPlan().getPlacesById().values().stream().filter(x->x.getRegistrationConfig()!=null&&x.getRegistrationConfig().isRegistrationOpen()&&x.getRegistrationConfig().getInitialAvailableSlots()>0).findFirst().get();StateReducer reducer=new StateReducer();EventUiState changed=reducer.reduce(state,new AddSelection(p.getId()),0);changed=reducer.reduce(changed,new TapPlace(p.getId()),0);renderer.prepare(changed,t,1080,1920,new Rect(0,0,1080,1920),2);assertNotSame(first,styles(renderer));int index=new java.util.ArrayList<>(state.getEventData().getFloorPlan().getPlacesById().keySet()).indexOf(p.getId());assertTrue(styles(renderer)[index].focus);assertEquals(MapVisualState.SELECTED,styles(renderer)[index].visual);});}}
}
