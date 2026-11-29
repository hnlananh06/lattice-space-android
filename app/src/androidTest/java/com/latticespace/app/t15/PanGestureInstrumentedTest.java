package com.latticespace.app.ui.map;

import static org.junit.Assert.*;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import androidx.core.graphics.Insets;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.PlaceType;
import com.latticespace.app.domain.model.spatial.Place;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PanGestureInstrumentedTest {
    private void ready(ActivityScenario<MainActivity> scenario)throws Exception{
        CountDownLatch latch=new CountDownLatch(1);AtomicReference<EventUiState> observed=new AtomicReference<>();
        scenario.onActivity(a->a.getEventViewModel().getState().observe(a,s->{observed.set(s);if(s.getLoadStatus()==LoadStatus.READY||s.getLoadStatus()==LoadStatus.ERROR)latch.countDown();}));
        boolean completed=latch.await(30,TimeUnit.SECONDS);EventUiState last=observed.get();
        assertTrue("Dataset readiness timeout; last="+(last==null?"no lifecycle delivery":last.getLoadStatus()+", generation="+last.getLoadGeneration()+", error="+last.getLoadError()),completed);InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        scenario.onActivity(a->assertEquals(LoadStatus.READY,a.getEventViewModel().getState().getValue().getLoadStatus()));
    }
    private EventUiState state(MainActivity a,double zoom){EventUiState.Builder b=a.getEventViewModel().getState().getValue().edit();b.viewport=new MapViewportState(zoom,new WorldPoint(81.75,51.075));b.viewportCommand=null;return b.build();}
    private SpatialMapView map(MainActivity a,boolean portrait,List<MapViewportState> commits){
        SpatialMapView map=new SpatialMapView(a);map.layout(0,0,portrait?1080:1920,portrait?1920:1080);map.submitState(state(a,3));map.setOnViewportCommitted(commits::add);return map;
    }
    private void event(SpatialMapView map,int action,float x,float y){long now=SystemClock.uptimeMillis();MotionEvent event=MotionEvent.obtain(now,now,action,x,y,0);map.onTouchEvent(event);event.recycle();}
    private void drag(SpatialMapView map,float dx,float dy,int end){event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,500+dx,500+dy);event(map,end,500+dx,500+dy);}
    private static Object field(Object o,String name){try{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(Exception e){throw new AssertionError(e);}}
    @Test public void tapAndMotionWithinTouchSlopDoNotPanOrCommit()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,true,commits);MapTransform before=map.getTransformSnapshot();float slop=ViewConfiguration.get(a).getScaledTouchSlop();
            event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,500+slop/2,500);event(map,MotionEvent.ACTION_UP,500+slop/2,500);
            assertSame(before,map.getTransformSnapshot());assertTrue(commits.isEmpty());map.release();
        });}
    }
    @Test public void dragCrossingSlopMovesFullDeltaOnceAndCommitsOnlyOnUp()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{for(boolean portrait:new boolean[]{true,false}){
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,portrait,commits);MapTransform before=map.getTransformSnapshot();
            event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,560,470);assertTrue(commits.isEmpty());
            assertEquals(before.getOffsetX()+60,map.getTransformSnapshot().getOffsetX(),1e-8);assertEquals(before.getOffsetY()-30,map.getTransformSnapshot().getOffsetY(),1e-8);
            event(map,MotionEvent.ACTION_MOVE,590,480);event(map,MotionEvent.ACTION_UP,590,480);assertEquals(1,commits.size());assertEquals(3,commits.get(0).getRelativeZoom(),0);
            assertEquals(before.getOffsetX()+90,map.getTransformSnapshot().getOffsetX(),1e-8);assertEquals(before.getOffsetY()-20,map.getTransformSnapshot().getOffsetY(),1e-8);assertEquals(before.getScale(),map.getTransformSnapshot().getScale(),0);map.release();
        }});}
    }
    @Test public void cancelAndReleaseCommitLastValidPositionExactlyOnce()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,true,commits);drag(map,60,70,MotionEvent.ACTION_CANCEL);assertEquals(1,commits.size());event(map,MotionEvent.ACTION_UP,700,700);assertEquals(1,commits.size());
            event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,570,570);map.release();assertEquals(2,commits.size());map.release();assertEquals(2,commits.size());assertNull(map.getTransformSnapshot());
        });}
    }
    private void twoPointers(SpatialMapView map,int action,float x,float y){
        MotionEvent.PointerProperties[] properties=new MotionEvent.PointerProperties[2];MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[2];
        for(int i=0;i<2;i++){properties[i]=new MotionEvent.PointerProperties();properties[i].id=i;properties[i].toolType=MotionEvent.TOOL_TYPE_FINGER;coords[i]=new MotionEvent.PointerCoords();coords[i].x=x+i*200;coords[i].y=y;coords[i].pressure=1;coords[i].size=1;}
        long now=SystemClock.uptimeMillis();MotionEvent e=MotionEvent.obtain(now,now,action,2,properties,coords,0,0,1,1,0,0,android.view.InputDevice.SOURCE_TOUCHSCREEN,0);map.onTouchEvent(e);e.recycle();
    }
    @Test public void pointerTransitionTransfersPanAndRebasesWithoutJump()throws Exception{
        // T16 transfers ownership at second DOWN; commit at pinch end, then rebase one-finger pan.
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,true,commits);event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,570,550);MapTransform ended=map.getTransformSnapshot();
            twoPointers(map,MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),570,550);assertTrue(commits.isEmpty());
            twoPointers(map,MotionEvent.ACTION_MOVE,620,600);assertSame(ended,map.getTransformSnapshot());
            twoPointers(map,MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),620,600);assertSame(ended,map.getTransformSnapshot());assertEquals(1,commits.size());
            event(map,MotionEvent.ACTION_MOVE,680,640);assertEquals(ended.getOffsetX()+60,map.getTransformSnapshot().getOffsetX(),1e-8);assertEquals(ended.getOffsetY()+40,map.getTransformSnapshot().getOffsetY(),1e-8);assertEquals(1,commits.size());event(map,MotionEvent.ACTION_UP,680,640);assertEquals(2,commits.size());map.release();
        });}
    }
    @Test public void newerViewportOrCommandRejectsStaleGestureCommit()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,true,commits);event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,560,550);
            EventUiState newer=state(a,2);map.submitState(newer);MapTransform latest=map.getTransformSnapshot();event(map,MotionEvent.ACTION_MOVE,900,900);event(map,MotionEvent.ACTION_UP,900,900);assertSame(latest,map.getTransformSnapshot());assertTrue(commits.isEmpty());
            event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,560,550);EventUiState.Builder b=newer.edit();b.viewportCommand=new ViewportCommand(901,ViewportCommand.Kind.FOCUS,"plc_0001",null);map.submitState(b.build());event(map,MotionEvent.ACTION_UP,900,900);assertTrue(commits.isEmpty());map.release();
        });}
    }
    @Test public void safeViewportUsesActualInsetsOnceAndAllFourPanLimitsRetainPadding()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            SpatialMapView actual=a.findViewById(R.id.spatial_map);Rect frame=(Rect)field(actual,"safeViewport");Insets insets=a.getMapSafeInsets();assertEquals(insets.left,frame.left);assertEquals(Math.max(insets.top,((com.latticespace.app.ui.explore.ExploreChrome)a.findViewById(R.id.explore_chrome)).getContentTop()),frame.top);assertEquals(actual.getWidth()-insets.right,frame.right);assertEquals(actual.getHeight()-insets.bottom,frame.bottom);assertEquals(0,((android.view.View)actual.getParent()).getPaddingTop());
            for(boolean portrait:new boolean[]{true,false}){
                List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,portrait,commits);Insets cutout=portrait?Insets.of(17,136,29,63):Insets.of(136,23,63,37);map.setSafeInsets(cutout);Rect safe=(Rect)field(map,"safeViewport");double pad=a.getResources().getDimension(R.dimen.spacing_md);BoundingBox world=a.getEventViewModel().getState().getValue().getEventData().getFloorPlan().getBoundary().getBounds();
                for(int direction=0;direction<4;direction++){
                    float dx=direction==0?100000:direction==1?-100000:0,dy=direction==2?100000:direction==3?-100000:0;drag(map,dx,dy,MotionEvent.ACTION_UP);MapTransform t=map.getTransformSnapshot();
                    double x1=t.screenX(world.getMinX(),world.getMinY()),x2=t.screenX(world.getMaxX(),world.getMaxY()),y1=t.screenY(world.getMinX(),world.getMinY()),y2=t.screenY(world.getMaxX(),world.getMaxY());
                    if(direction==0)assertEquals(safe.left+pad,Math.min(x1,x2),1e-6);if(direction==1)assertEquals(safe.right-pad,Math.max(x1,x2),1e-6);if(direction==2)assertEquals(safe.top+pad,Math.min(y1,y2),1e-6);if(direction==3)assertEquals(safe.bottom-pad,Math.max(y1,y2),1e-6);
                }map.release();
            }
        });}
    }
    @Test public void realFragmentCommitsOncePreservingBusinessStateAndDataset()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            a.getEventViewModel().dispatch(new AddSelection("plc_0001"));a.getEventViewModel().dispatch(new ToggleFavorite("plc_0001"));a.getEventViewModel().dispatch(new SetQuickZoneFilter("zone_a"));a.getEventViewModel().dispatch(new CommitViewport(3,new WorldPoint(81.75,51.075)));
            EventUiState before=a.getEventViewModel().getState().getValue();SpatialMapView map=a.findViewById(R.id.spatial_map);long builds=map.getGeometryBuildCount();
            event(map,MotionEvent.ACTION_DOWN,500,500);event(map,MotionEvent.ACTION_MOVE,600,570);assertSame(before,a.getEventViewModel().getState().getValue());event(map,MotionEvent.ACTION_UP,600,570);
            EventUiState after=a.getEventViewModel().getState().getValue();assertNotEquals(before.getViewport().getWorldCenter(),after.getViewport().getWorldCenter());assertEquals(3,after.getViewport().getRelativeZoom(),0);assertSame(before.getVisitor(),after.getVisitor());assertSame(before.getDiscovery(),after.getDiscovery());assertSame(before.getRoute(),after.getRoute());assertSame(before.getPresentation(),after.getPresentation());assertSame(before.getEventData(),after.getEventData());assertEquals(before.getLoadGeneration(),after.getLoadGeneration());assertEquals(builds,map.getGeometryBuildCount());
        });}
    }
    @Test public void translationPreservesLabelSetOffsetsLodAndWorldGeometry()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,true,commits);MapRenderer renderer=(MapRenderer)field(map,"renderer");LabelLayout.Placed[] before=(LabelLayout.Placed[])field(renderer,"labels");long builds=map.getGeometryBuildCount();int lod=map.getLod();MapTransform start=map.getTransformSnapshot();
            drag(map,60,40,MotionEvent.ACTION_UP);LabelLayout.Placed[] after=(LabelLayout.Placed[])field(renderer,"labels");assertTrue(before.length>0);assertEquals(before.length,after.length);double dx=map.getTransformSnapshot().getOffsetX()-start.getOffsetX(),dy=map.getTransformSnapshot().getOffsetY()-start.getOffsetY();
            for(int i=0;i<before.length;i++){assertEquals(before[i].id,after[i].id);assertEquals(before[i].text,after[i].text);assertEquals(before[i].left+dx,after[i].left,1e-8);assertEquals(before[i].top+dy,after[i].top,1e-8);}assertEquals(lod,map.getLod());assertEquals(builds,map.getGeometryBuildCount());map.release();
        });}
    }
    @Test public void compactBoothCodesAreUniqueSingleLineAndSourceCodesRemainUnchanged()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{try{
            Method format=MapRenderer.class.getDeclaredMethod("displayCode",Place.class);format.setAccessible(true);Set<String> codes=new HashSet<>();int booths=0;
            for(Place place:a.getEventViewModel().getState().getValue().getEventData().getFloorPlan().getPlacesById().values()){
                String original=place.getCode(),label=(String)format.invoke(null,place);
                if(place.getType()==PlaceType.BOOTH)booths++;
                // Approved A52 conversion and compact D35 forum label retain source codes.
                if(place.getType()==PlaceType.BOOTH||original.equals("D035")){assertTrue(label.matches("[A-Z][0-9]{2}"));assertEquals(Integer.parseInt(original.substring(1)),Integer.parseInt(label.substring(1)));assertTrue(codes.add(label));}else assertEquals(original,label);
                assertEquals(original,place.getCode());
            }assertEquals(197,booths);
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}});}
    }
    @Test public void idleAfterPanStopsDrawingAndRecreationRetainsCommittedViewport()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);AtomicReference<MapViewportState> committed=new AtomicReference<>();AtomicReference<Object> dataset=new AtomicReference<>();
            scenario.onActivity(a->{a.getEventViewModel().dispatch(new CommitViewport(3,new WorldPoint(81.75,51.075)));SpatialMapView map=a.findViewById(R.id.spatial_map);drag(map,80,60,MotionEvent.ACTION_UP);committed.set(a.getEventViewModel().getState().getValue().getViewport());dataset.set(a.getEventViewModel().getState().getValue().getEventData());});
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();Thread.sleep(300);long[] draws={0};scenario.onActivity(a->draws[0]=((SpatialMapView)a.findViewById(R.id.spatial_map)).getDrawCount());Thread.sleep(500);scenario.onActivity(a->assertEquals(draws[0],((SpatialMapView)a.findViewById(R.id.spatial_map)).getDrawCount()));
            scenario.recreate();ready(scenario);scenario.onActivity(a->{EventUiState restored=a.getEventViewModel().getState().getValue();assertEquals(committed.get().getRelativeZoom(),restored.getViewport().getRelativeZoom(),0);assertEquals(committed.get().getWorldCenter(),restored.getViewport().getWorldCenter());assertSame(dataset.get(),restored.getEventData());});
        }
    }
}
