package com.latticespace.app.ui.map;

import static org.junit.Assert.*;
import android.graphics.*;
import android.os.Build;
import android.os.SystemClock;
import android.view.*;
import android.widget.FrameLayout;
import androidx.core.graphics.Insets;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.domain.model.geometry.WorldPoint;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.service.HitTestEngine;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.projection.StateProjection;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class HitTestingInstrumentedTest {
    private void ready(ActivityScenario<MainActivity> scenario)throws Exception{
        CountDownLatch latch=new CountDownLatch(1);AtomicReference<EventUiState> latest=new AtomicReference<>();scenario.onActivity(a->a.getEventViewModel().getState().observe(a,s->{latest.set(s);if(s.getLoadStatus()==LoadStatus.READY||s.getLoadStatus()==LoadStatus.ERROR)latch.countDown();}));
        boolean completed=latch.await(30,TimeUnit.SECONDS);assertTrue("load completion: "+(latest.get()==null?"no lifecycle delivery":latest.get().getLoadStatus()+" "+latest.get().getLoadError()),completed);InstrumentationRegistry.getInstrumentation().waitForIdleSync();scenario.onActivity(a->assertEquals(LoadStatus.READY,a.getEventViewModel().getState().getValue().getLoadStatus()));
    }
    private void frame(ActivityScenario<MainActivity> scenario)throws Exception{CountDownLatch done=new CountDownLatch(1);scenario.onActivity(a->a.findViewById(R.id.spatial_map).postOnAnimation(done::countDown));assertTrue(done.await(5,TimeUnit.SECONDS));InstrumentationRegistry.getInstrumentation().waitForIdleSync();}
    private static Object field(Object o,String name){try{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(Exception e){throw new AssertionError(e);}}
    private Place place(EventUiState state,String code){return state.getEventData().getFloorPlan().getPlacesById().values().stream().filter(p->p.getCode().equals(code)).findFirst().get();}
    private EventUiState state(MainActivity a,double zoom,WorldPoint center){EventUiState.Builder b=a.getEventViewModel().getState().getValue().edit();b.viewport=new MapViewportState(zoom,center);b.viewportCommand=null;return b.build();}
    private SpatialMapView standalone(MainActivity a,EventUiState state){SpatialMapView map=new SpatialMapView(a);map.layout(0,0,1080,1920);map.submitState(state);return map;}
    private void draw(SpatialMapView map){Bitmap bitmap=Bitmap.createBitmap(map.getWidth(),map.getHeight(),Bitmap.Config.ARGB_8888);map.draw(new Canvas(bitmap));bitmap.recycle();}
    private ScreenPoint pixel(SpatialMapView map,Place place){return map.getTransformSnapshot().worldToScreen(place.getLabelAnchor());}
    private void event(View view,int action,float x,float y,boolean dispatch){long now=SystemClock.uptimeMillis();MotionEvent e=MotionEvent.obtain(now,now,action,x,y,0);if(dispatch)view.dispatchTouchEvent(e);else ((SpatialMapView)view).onTouchEvent(e);e.recycle();}
    private void tap(SpatialMapView map,ScreenPoint p){event(map,MotionEvent.ACTION_DOWN,(float)p.getX(),(float)p.getY(),false);event(map,MotionEvent.ACTION_UP,(float)p.getX(),(float)p.getY(),false);}
    private void two(SpatialMapView map,int action,float cx,float cy,float span){
        MotionEvent.PointerProperties[] properties=new MotionEvent.PointerProperties[2];MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[2];for(int i=0;i<2;i++){properties[i]=new MotionEvent.PointerProperties();properties[i].id=i;properties[i].toolType=MotionEvent.TOOL_TYPE_FINGER;coords[i]=new MotionEvent.PointerCoords();coords[i].x=cx+(i==0?-span/2:span/2);coords[i].y=cy;coords[i].pressure=1;coords[i].size=1;}long now=SystemClock.uptimeMillis();MotionEvent e=MotionEvent.obtain(now,now,action,2,properties,coords,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);map.onTouchEvent(e);e.recycle();
    }
    @Test public void fragmentTapTogglesAndEmptyTapClearsFocusWithoutViewportOrBusinessMutation()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);AtomicReference<EventUiState> before=new AtomicReference<>();
            scenario.onActivity(a->{a.getEventViewModel().dispatch(new AddSelection("plc_0065"));a.getEventViewModel().dispatch(new ToggleFavorite("plc_0065"));before.set(a.getEventViewModel().getState().getValue());});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);tap(map,pixel(map,place(before.get(),"C007")));EventUiState after=a.getEventViewModel().getState().getValue();assertEquals(place(before.get(),"C007").getId(),after.getSheet().getFocusedPlaceId());assertSame(before.get().getViewport(),after.getViewport());assertSame(before.get().getVisitor(),after.getVisitor());assertSame(before.get().getDiscovery(),after.getDiscovery());assertSame(before.get().getRoute(),after.getRoute());assertSame(before.get().getEventData(),after.getEventData());});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);tap(map,pixel(map,place(before.get(),"C007")));assertNull(a.getEventViewModel().getState().getValue().getSheet().getFocusedPlaceId());});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);tap(map,pixel(map,place(before.get(),"C007")));});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);tap(map,map.getTransformSnapshot().worldToScreen(new WorldPoint(75,49.65)));EventUiState after=a.getEventViewModel().getState().getValue();assertNull(after.getSheet().getFocusedPlaceId());assertSame(before.get().getVisitor(),after.getVisitor());assertSame(before.get().getViewport(),after.getViewport());});
        }
    }
    @Test public void rendererResolvesRectangleAndLPolygonAtAllZoomEndpointsAndRotations()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{EventUiState base=a.getEventViewModel().getState().getValue();
            for(int rotation:new int[]{0,90}){int w=rotation==0?1920:1080,h=rotation==0?1080:1920;Rect safe=new Rect(100,136,w-63,h-63);Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);MapRenderer renderer=new MapRenderer(a);
                for(double zoom:new double[]{.8,1,2.43,8})for(String code:new String[]{"C007","A046"}){Place p=place(base,code);EventUiState s=state(a,zoom,p.getLabelAnchor());ViewportController c=new ViewportController(s.getEventData().getFloorPlan(),s.getViewport());c.resize(new com.latticespace.app.domain.model.geometry.BoundingBox(safe.left,safe.top,safe.right,safe.bottom),42,rotation);MapTransform t=c.getTransform();renderer.prepare(s,t,w,h,safe,zoom);renderer.draw(new Canvas(bitmap));ScreenPoint xy=t.worldToScreen(p.getLabelAnchor());HitTestEngine.Result hit=renderer.hitTest(xy.getX(),xy.getY(),t,renderer.getHitRevision(t));assertNotNull(code+" "+rotation+" "+zoom,hit);assertEquals(HitTestEngine.Status.HIT,hit.getStatus());assertEquals(p.getId(),hit.getPlaceId());assertEquals(1,renderer.getGeometryBuildCount());}
                bitmap.recycle();
            }
        });}
    }
    @Test public void rendererRejectsUndrawnAndStaleFramesAndOutsideSafeViewport()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{EventUiState base=a.getEventViewModel().getState().getValue();Place p=place(base,"C007");EventUiState s=state(a,3,p.getLabelAnchor());ViewportController c=new ViewportController(s.getEventData().getFloorPlan(),s.getViewport());Rect safe=new Rect(100,136,1000,1800);c.resize(new com.latticespace.app.domain.model.geometry.BoundingBox(safe.left,safe.top,safe.right,safe.bottom),42,90);MapRenderer renderer=new MapRenderer(a);MapTransform old=c.getTransform();renderer.prepare(s,old,1080,1920,safe,3);ScreenPoint xy=old.worldToScreen(p.getLabelAnchor());assertNull(renderer.hitTest(xy.getX(),xy.getY(),old,renderer.getHitRevision(old)));Bitmap bitmap=Bitmap.createBitmap(1080,1920,Bitmap.Config.ARGB_8888);renderer.draw(new Canvas(bitmap));long revision=renderer.getHitRevision(old);assertEquals(p.getId(),renderer.hitTest(xy.getX(),xy.getY(),old,revision).getPlaceId());assertNull(renderer.hitTest(99,500,old,revision));assertNull(renderer.hitTest(1000,500,old,revision));
            c.panBy(35,20,c.getGeneration());MapTransform next=c.getTransform();renderer.prepare(s,next,1080,1920,safe,3);assertNull(renderer.hitTest(xy.getX(),xy.getY(),old,revision));assertNull(renderer.hitTest(500,700,next,renderer.getHitRevision(next)));renderer.draw(new Canvas(bitmap));xy=next.worldToScreen(p.getLabelAnchor());assertEquals(p.getId(),renderer.hitTest(xy.getX(),xy.getY(),next,renderer.getHitRevision(next)).getPlaceId());EventUiState feedback=new StateReducer().reduce(s,new AddSelection("invalid-id"),0);assertFalse(renderer.prepare(feedback,next,1080,1920,safe,3));assertEquals(p.getId(),renderer.hitTest(xy.getX(),xy.getY(),next,renderer.getHitRevision(next)).getPlaceId());bitmap.recycle();
        });}
    }
    @SuppressWarnings("unchecked")
    @Test public void pointMarkerUsesRenderedVisibilityAnd24dpTargetAtActualPosition()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{try{EventUiState s=state(a,1,new WorldPoint(81.75,51.075));Place p=place(s,"S07");ViewportController c=new ViewportController(s.getEventData().getFloorPlan(),s.getViewport());c.resize(new com.latticespace.app.domain.model.geometry.BoundingBox(0,0,1920,1080),42,0);MapTransform t=c.getTransform();MapRenderer renderer=new MapRenderer(a);renderer.prepare(s,t,1920,1080);Field field=MapRenderer.class.getDeclaredField("visibleFunctionIcons");field.setAccessible(true);Set<String> hidden=new HashSet<>((Set<String>)field.get(renderer));hidden.remove(p.getId());field.set(renderer,hidden);Bitmap bitmap=Bitmap.createBitmap(1920,1080,Bitmap.Config.ARGB_8888);renderer.draw(new Canvas(bitmap));ScreenPoint xy=t.worldToScreen(p.getLabelAnchor());HitTestEngine.Result invisible=renderer.hitTest(xy.getX(),xy.getY(),t,renderer.getHitRevision(t));assertTrue(invisible.getStatus()!=HitTestEngine.Status.HIT||!p.getId().equals(invisible.getPlaceId()));
            EventUiState focused=new StateReducer().reduce(s,new TapPlace(p.getId()),0);renderer.prepare(focused,t,1920,1080);renderer.draw(new Canvas(bitmap));assertEquals(p.getId(),renderer.hitTest(xy.getX(),xy.getY(),t,renderer.getHitRevision(t)).getPlaceId());double radius=24*a.getResources().getDisplayMetrics().density;assertEquals(p.getId(),renderer.hitTest(xy.getX()+radius-.5,xy.getY(),t,renderer.getHitRevision(t)).getPlaceId());HitTestEngine.Result beyond=renderer.hitTest(xy.getX()+radius+.5,xy.getY(),t,renderer.getHitRevision(t));assertTrue(beyond.getStatus()!=HitTestEngine.Status.HIT||!p.getId().equals(beyond.getPlaceId()));bitmap.recycle();
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}});}
    }
    @Test public void validTapEmitsOnceButDragCancelPointerTransitionAndLargeUpDoNot()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{EventUiState base=a.getEventViewModel().getState().getValue();Place p=place(base,"C007");SpatialMapView map=standalone(a,state(a,3,p.getLabelAnchor()));List<String> hits=new ArrayList<>();map.setOnPlaceTapped(hits::add);draw(map);ScreenPoint xy=pixel(map,p);float x=(float)xy.getX(),y=(float)xy.getY(),slop=ViewConfiguration.get(a).getScaledTouchSlop();event(map,MotionEvent.ACTION_DOWN,x,y,false);event(map,MotionEvent.ACTION_MOVE,x+slop/4,y,false);event(map,MotionEvent.ACTION_UP,x+slop/4,y,false);event(map,MotionEvent.ACTION_UP,x+slop/4,y,false);assertEquals(Collections.singletonList(p.getId()),hits);
            event(map,MotionEvent.ACTION_DOWN,x,y,false);event(map,MotionEvent.ACTION_MOVE,x+100,y,false);event(map,MotionEvent.ACTION_MOVE,x,y,false);event(map,MotionEvent.ACTION_UP,x,y,false);assertEquals(1,hits.size());draw(map);
            event(map,MotionEvent.ACTION_DOWN,x,y,false);event(map,MotionEvent.ACTION_CANCEL,x,y,false);event(map,MotionEvent.ACTION_UP,x,y,false);assertEquals(1,hits.size());
            event(map,MotionEvent.ACTION_DOWN,x,y,false);event(map,MotionEvent.ACTION_UP,x+100,y,false);assertEquals(1,hits.size());
            event(map,MotionEvent.ACTION_DOWN,x-100,y,false);two(map,MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),x,y,200);two(map,MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),x,y,200);event(map,MotionEvent.ACTION_UP,x-100,y,false);assertEquals(1,hits.size());map.release();
        });}
    }
    @Test public void gestureRejectsNewGenerationAndChangedRenderRevisionEvenAfterRedraw()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{EventUiState base=a.getEventViewModel().getState().getValue();Place p=place(base,"C007");EventUiState initial=state(a,3,p.getLabelAnchor());SpatialMapView map=standalone(a,initial);List<String> hits=new ArrayList<>();map.setOnPlaceTapped(hits::add);draw(map);ScreenPoint xy=pixel(map,p);event(map,MotionEvent.ACTION_DOWN,(float)xy.getX(),(float)xy.getY(),false);EventUiState newer=state(a,2,p.getLabelAnchor());map.submitState(newer);draw(map);event(map,MotionEvent.ACTION_UP,(float)xy.getX(),(float)xy.getY(),false);assertTrue(hits.isEmpty());
            xy=pixel(map,p);event(map,MotionEvent.ACTION_DOWN,(float)xy.getX(),(float)xy.getY(),false);EventUiState focusChange=new StateReducer().reduce(newer,new TapPlace(place(base,"B017").getId()),0);map.submitState(focusChange);draw(map);event(map,MotionEvent.ACTION_UP,(float)xy.getX(),(float)xy.getY(),false);assertTrue(hits.isEmpty());map.release();
        });}
    }
    @Test public void tapAfterRealPanAndNativePinchUsesLatestDisplayedTransform()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{EventUiState s=a.getEventViewModel().getState().getValue();Place p=place(s,"C007");a.getEventViewModel().dispatch(new CommitViewport(3,p.getLabelAnchor()));});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);event(map,MotionEvent.ACTION_DOWN,500,700,false);event(map,MotionEvent.ACTION_MOVE,560,740,false);event(map,MotionEvent.ACTION_UP,560,740,false);assertNull(a.getEventViewModel().getState().getValue().getSheet().getFocusedPlaceId());});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);ScreenPoint center=pixel(map,place(a.getEventViewModel().getState().getValue(),"C007"));float x=(float)center.getX(),y=(float)center.getY(),span=Build.VERSION.SDK_INT>=29?Math.max(600,ViewConfiguration.get(a).getScaledMinimumScalingSpan()+120):600;event(map,MotionEvent.ACTION_DOWN,x-span/2,y,false);two(map,MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),x,y,span);two(map,MotionEvent.ACTION_MOVE,x,y,span*1.2f);two(map,MotionEvent.ACTION_MOVE,x+20,y+10,span*1.4f);two(map,MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),x+20,y+10,span*1.4f);event(map,MotionEvent.ACTION_UP,x+20-span*.7f,y+10,false);assertNull(a.getEventViewModel().getState().getValue().getSheet().getFocusedPlaceId());assertTrue(a.getEventViewModel().getState().getValue().getViewport().getRelativeZoom()>3);});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);EventUiState before=a.getEventViewModel().getState().getValue();Place p=place(before,"C007");tap(map,pixel(map,p));EventUiState after=a.getEventViewModel().getState().getValue();assertEquals(p.getId(),after.getSheet().getFocusedPlaceId());assertSame(before.getViewport(),after.getViewport());assertSame(before.getVisitor(),after.getVisitor());});
        }
    }
    @Test public void consumingOverlayPreventsTapFromReachingMap()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);FrameLayout parent=(FrameLayout)map.getParent();View overlay=new View(a);int[] received={0};overlay.setOnTouchListener((v,e)->{received[0]++;return true;});parent.addView(overlay,new FrameLayout.LayoutParams(-1,-1));overlay.layout(0,0,parent.getWidth(),parent.getHeight());try{EventUiState before=a.getEventViewModel().getState().getValue();ScreenPoint p=pixel(map,place(before,"C007"));event(parent,MotionEvent.ACTION_DOWN,(float)p.getX(),(float)p.getY(),true);event(parent,MotionEvent.ACTION_UP,(float)p.getX(),(float)p.getY(),true);assertEquals(2,received[0]);assertSame(before,a.getEventViewModel().getState().getValue());}finally{parent.removeView(overlay);}});}
    }
    @Test public void unavailablePlaceOutsideFilterCanFocusWithoutSelectionOrFilterMutation()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{Place p=place(a.getEventViewModel().getState().getValue(),"B017");a.getEventViewModel().dispatch(new SetQuickZoneFilter("zone_a"));a.getEventViewModel().dispatch(new CommitViewport(2.43,p.getLabelAnchor()));});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);EventUiState before=a.getEventViewModel().getState().getValue();Place p=place(before,"B017");StateProjection projection=new StateProjection();assertFalse(projection.discover(before,false).getMatchedIds().contains(p.getId()));assertEquals(MapVisualState.UNAVAILABLE,projection.visual(before,p.getId()));tap(map,pixel(map,p));EventUiState after=a.getEventViewModel().getState().getValue();assertEquals(p.getId(),after.getSheet().getFocusedPlaceId());assertSame(before.getDiscovery(),after.getDiscovery());assertSame(before.getVisitor(),after.getVisitor());assertSame(before.getRoute(),after.getRoute());assertSame(before.getViewport(),after.getViewport());assertTrue(after.getVisitor().getSelectedIds().isEmpty());});
        }
    }
    @Test public void safeViewportRejectsOuterTapsAndRestrictedAreaReturnsValidEmpty()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{SpatialMapView map=standalone(a,state(a,1,new WorldPoint(81.75,51.075)));map.setSafeInsets(Insets.of(100,136,80,63));List<String> hits=new ArrayList<>();map.setOnPlaceTapped(hits::add);draw(map);MapTransform before=map.getTransformSnapshot();for(ScreenPoint xy:Arrays.asList(new ScreenPoint(99,700),new ScreenPoint(1001,700),new ScreenPoint(500,135),new ScreenPoint(500,1858)))tap(map,xy);assertTrue(hits.isEmpty());assertSame(before,map.getTransformSnapshot());tap(map,before.worldToScreen(new WorldPoint(161,70)));assertEquals(1,hits.size());assertNull(hits.get(0));map.release();});}
    }
}
