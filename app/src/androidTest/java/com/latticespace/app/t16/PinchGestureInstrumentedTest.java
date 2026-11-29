package com.latticespace.app.ui.map;

import static org.junit.Assert.*;
import android.graphics.*;
import android.os.Build;
import android.os.SystemClock;
import android.view.*;
import androidx.core.graphics.Insets;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.domain.model.geometry.WorldPoint;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PinchGestureInstrumentedTest {
    private void ready(ActivityScenario<MainActivity> scenario)throws Exception{
        CountDownLatch latch=new CountDownLatch(1);scenario.onActivity(a->a.getEventViewModel().getState().observe(a,s->{if(s.getLoadStatus()==LoadStatus.READY||s.getLoadStatus()==LoadStatus.ERROR)latch.countDown();}));
        assertTrue(latch.await(30,TimeUnit.SECONDS));InstrumentationRegistry.getInstrumentation().waitForIdleSync();scenario.onActivity(a->assertEquals(LoadStatus.READY,a.getEventViewModel().getState().getValue().getLoadStatus()));
    }
    private static Object field(Object o,String name){try{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(Exception e){throw new AssertionError(e);}}
    private static ViewportController controller(SpatialMapView map){return (ViewportController)field(map,"viewport");}
    private EventUiState state(MainActivity a,double zoom){EventUiState.Builder b=a.getEventViewModel().getState().getValue().edit();b.viewport=new MapViewportState(zoom,new WorldPoint(81.75,51.075));b.viewportCommand=null;return b.build();}
    private SpatialMapView map(MainActivity a,boolean portrait,double zoom,List<MapViewportState> commits){SpatialMapView map=new SpatialMapView(a);map.layout(0,0,portrait?1080:1920,portrait?1920:1080);map.submitState(state(a,zoom));map.setOnViewportCommitted(commits::add);return map;}
    private float span(MainActivity a){return Build.VERSION.SDK_INT>=29?Math.max(600,ViewConfiguration.get(a).getScaledMinimumScalingSpan()+120):600;}
    private void sameTransform(MapTransform a,MapTransform b){assertEquals(a.getScale(),b.getScale(),1e-7);assertEquals(a.getOffsetX(),b.getOffsetX(),1e-7);assertEquals(a.getOffsetY(),b.getOffsetY(),1e-7);}
    private static final class Touch {
        final SpatialMapView map;final long down=SystemClock.uptimeMillis();long time=down;float cx,cy,span;
        Touch(SpatialMapView map){this.map=map;cx=map.getWidth()*.45f;cy=map.getHeight()*.48f;}
        void event(int action,int[] ids,float[] xs,float[] ys){
            MotionEvent.PointerProperties[] properties=new MotionEvent.PointerProperties[ids.length];MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[ids.length];
            for(int i=0;i<ids.length;i++){properties[i]=new MotionEvent.PointerProperties();properties[i].id=ids[i];properties[i].toolType=MotionEvent.TOOL_TYPE_FINGER;coords[i]=new MotionEvent.PointerCoords();coords[i].x=xs[i];coords[i].y=ys[i];coords[i].pressure=1;coords[i].size=1;}
            MotionEvent e=MotionEvent.obtain(down,time+=16,action,ids.length,properties,coords,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);assertTrue(map.onTouchEvent(e));e.recycle();
        }
        void one(int action,int id,float x,float y){event(action,new int[]{id},new float[]{x},new float[]{y});}
        void two(int action){event(action,new int[]{0,1},new float[]{cx-span/2,cx+span/2},new float[]{cy,cy});}
        void begin(float start){span=start;one(MotionEvent.ACTION_DOWN,0,cx-span/2,cy);two(MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT));move(start*1.2f,cx,cy);}
        void move(float next,float x,float y){span=next;cx=x;cy=y;two(MotionEvent.ACTION_MOVE);}
        void close(){two(MotionEvent.ACTION_POINTER_UP|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT));one(MotionEvent.ACTION_UP,0,cx-span/2,cy);}
        void cancel(){two(MotionEvent.ACTION_CANCEL);}
    }
    @Test public void nativeDetectorAnchorsStationaryAndMovingCentroidsInBothRotations()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{for(boolean portrait:new boolean[]{true,false}){
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,portrait,3,commits);Touch touch=new Touch(map);touch.begin(span(a));assertTrue(((ScaleGestureDetector)field(map,"scaleDetector")).isInProgress());MapTransform before=map.getTransformSnapshot();WorldPoint anchor=before.screenToWorld(new ScreenPoint(touch.cx,touch.cy));float base=touch.span;
            touch.move(base*1.15f,touch.cx,touch.cy);assertEquals(3.45,controller(map).getRelativeZoom(),1e-5);ScreenPoint same=map.getTransformSnapshot().worldToScreen(anchor);assertEquals(touch.cx,same.getX(),1e-4);assertEquals(touch.cy,same.getY(),1e-4);
            anchor=map.getTransformSnapshot().screenToWorld(new ScreenPoint(touch.cx,touch.cy));touch.move(touch.span*1.1f,touch.cx+35,touch.cy-20);ScreenPoint moved=map.getTransformSnapshot().worldToScreen(anchor);assertEquals(touch.cx,moved.getX(),1e-4);assertEquals(touch.cy,moved.getY(),1e-4);assertTrue(commits.isEmpty());touch.close();assertEquals(1,commits.size());assertEquals(3*1.15*1.1,commits.get(0).getRelativeZoom(),1e-5);map.release();
        }});}
    }
    @Test public void nativeDetectorReversesAtBothLimitsWithinTheSameGesture()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{for(boolean portrait:new boolean[]{true,false}){
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView max=map(a,portrait,7.9,commits);Touch high=new Touch(max);high.begin(span(a));high.move(high.span*2,high.cx,high.cy);assertEquals(8,controller(max).getRelativeZoom(),0);high.move(high.span*1.05f,high.cx,high.cy);assertEquals(8,controller(max).getRelativeZoom(),0);high.move(high.span*.9f,high.cx,high.cy);assertEquals(7.2,controller(max).getRelativeZoom(),1e-5);high.close();max.release();
            SpatialMapView min=map(a,portrait,.9,new ArrayList<>());Touch low=new Touch(min);low.begin(span(a)*2);low.move(low.span*.5f,low.cx,low.cy);assertEquals(.8,controller(min).getRelativeZoom(),1e-10);low.move(low.span*.98f,low.cx,low.cy);assertEquals(.8,controller(min).getRelativeZoom(),1e-10);low.move(low.span*1.1f,low.cx,low.cy);assertEquals(.88,controller(min).getRelativeZoom(),1e-5);low.close();min.release();
        }});}
    }
    @Test public void panTransfersToPinchAndRebasesRemainingPointerWithoutTapOrJump()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,true,3,commits);int[] clicks={0};map.setOnClickListener(v->clicks[0]++);Touch touch=new Touch(map);touch.span=span(a);touch.one(MotionEvent.ACTION_DOWN,0,touch.cx-touch.span/2,touch.cy);touch.one(MotionEvent.ACTION_MOVE,0,touch.cx-touch.span/2+60,touch.cy+40);touch.cx+=60;touch.cy+=40;
            touch.two(MotionEvent.ACTION_POINTER_DOWN|(1<<MotionEvent.ACTION_POINTER_INDEX_SHIFT));touch.move(touch.span*1.2f,touch.cx,touch.cy);touch.move(touch.span*1.1f,touch.cx+25,touch.cy+15);assertTrue(commits.isEmpty());MapTransform beforeLift=map.getTransformSnapshot();
            touch.two(MotionEvent.ACTION_POINTER_UP);sameTransform(beforeLift,map.getTransformSnapshot());assertEquals(1,commits.size());float x=touch.cx+touch.span/2,y=touch.cy;touch.one(MotionEvent.ACTION_MOVE,1,x+60,y+40);assertEquals(beforeLift.getOffsetX()+60,map.getTransformSnapshot().getOffsetX(),1e-5);assertEquals(beforeLift.getOffsetY()+40,map.getTransformSnapshot().getOffsetY(),1e-5);assertEquals(beforeLift.getScale(),map.getTransformSnapshot().getScale(),0);assertEquals(1,commits.size());touch.one(MotionEvent.ACTION_UP,1,x+60,y+40);assertEquals(2,commits.size());assertEquals(0,clicks[0]);map.release();
        });}
    }
    @Test public void thirdPointerChangesRebaseCentroidWithoutTranslationJump()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,false,3,commits);Touch touch=new Touch(map);touch.begin(span(a));touch.move(touch.span*1.1f,touch.cx,touch.cy);MapTransform before=map.getTransformSnapshot();int[] ids={0,1,2};float[] xs={touch.cx-touch.span/2,touch.cx+touch.span/2,touch.cx},ys={touch.cy,touch.cy,touch.cy+200};
            touch.event(MotionEvent.ACTION_POINTER_DOWN|(2<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),ids,xs,ys);sameTransform(before,map.getTransformSnapshot());touch.event(MotionEvent.ACTION_POINTER_UP|(2<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),ids,xs,ys);sameTransform(before,map.getTransformSnapshot());assertTrue(commits.isEmpty());touch.move(touch.span,touch.cx+20,touch.cy+15);assertEquals(before.getOffsetX()+20,map.getTransformSnapshot().getOffsetX(),1e-4);assertEquals(before.getOffsetY()+15,map.getTransformSnapshot().getOffsetY(),1e-4);assertEquals(before.getScale(),map.getTransformSnapshot().getScale(),1e-6);touch.close();assertEquals(1,commits.size());map.release();
        });}
    }
    @Test public void cancelCommitsOnceAndNewViewportOrCommandRejectsStalePinch()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,true,3,commits);Touch touch=new Touch(map);touch.begin(span(a));touch.move(touch.span*1.2f,touch.cx,touch.cy);touch.cancel();assertEquals(1,commits.size());touch.one(MotionEvent.ACTION_UP,0,touch.cx,touch.cy);assertEquals(1,commits.size());
            commits.clear();Touch stale=new Touch(map);stale.begin(span(a));stale.move(stale.span*1.2f,stale.cx,stale.cy);map.submitState(state(a,2));MapTransform latest=map.getTransformSnapshot();stale.move(stale.span*1.1f,stale.cx,stale.cy);stale.cancel();assertSame(latest,map.getTransformSnapshot());assertTrue(commits.isEmpty());
            Touch command=new Touch(map);command.begin(span(a));command.move(command.span*1.2f,command.cx,command.cy);List<Long> consumed=new ArrayList<>();map.setOnViewportCommandConsumed(consumed::add);EventUiState.Builder b=state(a,2).edit();b.viewportCommand=new ViewportCommand(91,ViewportCommand.Kind.FOCUS,"plc_0001",null);map.submitState(b.build());command.cancel();assertTrue(commits.isEmpty());assertTrue(consumed.isEmpty());map.release();
        });}
    }
    @Test public void fragmentPublishesZoomOnlyAtGestureBoundaryAndPreservesBusinessState()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            a.getEventViewModel().dispatch(new AddSelection("plc_0001"));a.getEventViewModel().dispatch(new ToggleFavorite("plc_0001"));a.getEventViewModel().dispatch(new SetQuickZoneFilter("zone_a"));a.getEventViewModel().dispatch(new CommitViewport(3,new WorldPoint(81.75,51.075)));EventUiState before=a.getEventViewModel().getState().getValue();SpatialMapView map=a.findViewById(R.id.spatial_map);long builds=map.getGeometryBuildCount();Touch touch=new Touch(map);touch.begin(span(a));touch.move(touch.span*1.2f,touch.cx+20,touch.cy+10);assertSame(before,a.getEventViewModel().getState().getValue());assertEquals(3.6,controller(map).getRelativeZoom(),1e-5);touch.close();EventUiState after=a.getEventViewModel().getState().getValue();assertEquals(3.6,after.getViewport().getRelativeZoom(),1e-5);assertSame(before.getVisitor(),after.getVisitor());assertSame(before.getDiscovery(),after.getDiscovery());assertSame(before.getRoute(),after.getRoute());assertSame(before.getPresentation(),after.getPresentation());assertSame(before.getEventData(),after.getEventData());assertEquals(before.getLoadGeneration(),after.getLoadGeneration());assertEquals(builds,map.getGeometryBuildCount());
        });}
    }
    private void frame(ActivityScenario<MainActivity> scenario)throws Exception{CountDownLatch frame=new CountDownLatch(1);scenario.onActivity(a->a.findViewById(R.id.spatial_map).postOnAnimation(frame::countDown));assertTrue(frame.await(5,TimeUnit.SECONDS));InstrumentationRegistry.getInstrumentation().waitForIdleSync();}
    @Test public void lodUpdatesBeforeCommitAcrossThresholdsAndIdleRedrawStops()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);AtomicReference<Touch> gesture=new AtomicReference<>();long[] builds={0};
            scenario.onActivity(a->{a.getEventViewModel().dispatch(new CommitViewport(1,new WorldPoint(81.75,51.075)));SpatialMapView map=a.findViewById(R.id.spatial_map);builds[0]=map.getGeometryBuildCount();Touch t=new Touch(map);gesture.set(t);t.begin(span(a));t.move(t.span*1.8f,t.cx,t.cy);});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);assertEquals(1,map.getLod());assertEquals(1,a.getEventViewModel().getState().getValue().getViewport().getRelativeZoom(),0);Touch t=gesture.get();t.move(t.span*1.7f,t.cx,t.cy);});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);assertEquals(2,map.getLod());assertEquals(1,a.getEventViewModel().getState().getValue().getViewport().getRelativeZoom(),0);Touch t=gesture.get();t.move(t.span*1.5f,t.cx,t.cy);});frame(scenario);
            scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);assertEquals(3,map.getLod());assertEquals(builds[0],map.getGeometryBuildCount());assertEquals(1,a.getEventViewModel().getState().getValue().getViewport().getRelativeZoom(),0);gesture.get().close();});frame(scenario);
            Thread.sleep(300);long[] draws={0};scenario.onActivity(a->draws[0]=((SpatialMapView)a.findViewById(R.id.spatial_map)).getDrawCount());Thread.sleep(500);scenario.onActivity(a->assertEquals(draws[0],((SpatialMapView)a.findViewById(R.id.spatial_map)).getDrawCount()));
        }
    }
    private List<String> labelSet(MapRenderer renderer){List<String> result=new ArrayList<>();for(LabelLayout.Placed p:(LabelLayout.Placed[])field(renderer,"labels"))result.add(p.id+":"+p.text);return result;}
    @Test public void zoomRoundTripRetainsDeterministicCompactLabelsCacheAndCulling()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{for(int rotation:new int[]{0,90}){
            EventUiState state=state(a,2.1);ViewportController c=new ViewportController(state.getEventData().getFloorPlan(),state.getViewport());c.resize(new com.latticespace.app.domain.model.geometry.BoundingBox(0,0,1080,1920),42,rotation);MapRenderer renderer=new MapRenderer(a);Rect safe=new Rect(0,0,1080,1920);renderer.prepare(state,c.getTransform(),1080,1920,safe,c.getRelativeZoom());List<String> before=labelSet(renderer);assertFalse(before.isEmpty());ScreenPoint center=new ScreenPoint(540,960);c.zoomBy(1.02,center,center,c.getGeneration());renderer.prepare(state,c.getTransform(),1080,1920,safe,c.getRelativeZoom());c.zoomBy(1/1.02,center,center,c.getGeneration());renderer.prepare(state,c.getTransform(),1080,1920,safe,c.getRelativeZoom());assertEquals(before,labelSet(renderer));assertEquals(1,renderer.getGeometryBuildCount());
            c.zoomBy(10,center,center,c.getGeneration());renderer.prepare(state,c.getTransform(),1080,1920,safe,c.getRelativeZoom());Bitmap bitmap=Bitmap.createBitmap(1080,1920,Bitmap.Config.ARGB_8888);renderer.draw(new Canvas(bitmap));assertTrue(renderer.getLastDrawnPlaceCount()>0&&renderer.getLastDrawnPlaceCount()<226);assertEquals(1,renderer.getGeometryBuildCount());bitmap.recycle();
        }});}
    }
    @Test public void recreationDuringPinchCommitsAndRestoresZoomAndWorldCenter()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);AtomicReference<MapViewportState> expected=new AtomicReference<>();AtomicReference<Object> data=new AtomicReference<>();
            scenario.onActivity(a->{a.getEventViewModel().dispatch(new CommitViewport(3,new WorldPoint(81.75,51.075)));SpatialMapView map=a.findViewById(R.id.spatial_map);Touch t=new Touch(map);t.begin(span(a));t.move(t.span*1.2f,t.cx+25,t.cy+15);assertEquals(3,a.getEventViewModel().getState().getValue().getViewport().getRelativeZoom(),0);expected.set(controller(map).snapshotForCommit());data.set(a.getEventViewModel().getState().getValue().getEventData());});
            scenario.recreate();ready(scenario);scenario.onActivity(a->{EventUiState restored=a.getEventViewModel().getState().getValue();assertEquals(expected.get().getRelativeZoom(),restored.getViewport().getRelativeZoom(),1e-8);assertEquals(expected.get().getWorldCenter(),restored.getViewport().getWorldCenter());assertSame(data.get(),restored.getEventData());});
        }
    }
    @Test public void insetAndSizeChangesCommitTransientZoomBeforeRecomputingSafeFit()throws Exception{
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
            List<MapViewportState> commits=new ArrayList<>();SpatialMapView map=map(a,false,3,commits);EventUiState[] latest={state(a,3)};map.setOnViewportCommitted(v->{commits.add(v);EventUiState.Builder b=latest[0].edit();b.viewport=v;latest[0]=b.build();map.submitState(latest[0]);});
            Touch t=new Touch(map);t.begin(span(a));t.move(t.span*1.2f,t.cx,t.cy);map.setSafeInsets(Insets.of(136,63,0,63));assertEquals(1,commits.size());assertEquals(3.6,controller(map).getRelativeZoom(),1e-5);t.cancel();assertEquals(1,commits.size());
            Touch resize=new Touch(map);resize.begin(span(a));resize.move(resize.span*1.1f,resize.cx,resize.cy);double zoom=controller(map).getRelativeZoom();map.layout(0,0,1080,1920);assertEquals(2,commits.size());assertEquals(90,map.getTransformSnapshot().getRotation());assertEquals(zoom,controller(map).getRelativeZoom(),1e-8);assertEquals(1,map.getGeometryBuildCount());map.release();
        });}
    }
}
