package com.latticespace.app.ui.map;

import static org.junit.Assert.*;
import android.graphics.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.*;
import java.util.concurrent.*;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.domain.model.geometry.WorldPoint;
import com.latticespace.app.domain.model.place.PlaceSubtype;

@RunWith(AndroidJUnit4.class)
public class RotatedMapInstrumentedTest {
 private void ready(ActivityScenario<MainActivity> scenario)throws Exception{
  CountDownLatch latch=new CountDownLatch(1);scenario.onActivity(a->a.getEventViewModel().getState().observe(a,s->{if(s.getLoadStatus()==LoadStatus.READY||s.getLoadStatus()==LoadStatus.ERROR)latch.countDown();}));assertTrue(latch.await(30,TimeUnit.SECONDS));InstrumentationRegistry.getInstrumentation().waitForIdleSync();scenario.onActivity(a->assertEquals(LoadStatus.READY,a.getEventViewModel().getState().getValue().getLoadStatus()));
 }
 @Test public void resizeRetainsBusinessStateZoomAndWorldGeometryCache()throws Exception{
  try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{
   EventUiState base=a.getEventViewModel().getState().getValue();String id=base.getEventData().getFloorPlan().getPlacesById().values().stream().filter(p->p.getCapabilities().isSelectable()).findFirst().get().getId();
   a.getEventViewModel().dispatch(new AddSelection(id));a.getEventViewModel().dispatch(new ToggleFavorite(id));a.getEventViewModel().dispatch(new SetQuickZoneFilter("zone_a"));a.getEventViewModel().dispatch(new CommitViewport(2,new WorldPoint(81.75,51.075)));
   EventUiState state=a.getEventViewModel().getState().getValue();SpatialMapView map=new SpatialMapView(a);map.layout(0,0,400,800);map.submitState(state);assertEquals(90,map.getTransformSnapshot().getRotation());long builds=map.getGeometryBuildCount();double portraitScale=map.getTransformSnapshot().getScale();map.layout(0,0,800,400);assertEquals(0,map.getTransformSnapshot().getRotation());assertEquals(builds,map.getGeometryBuildCount());assertEquals(portraitScale,map.getTransformSnapshot().getScale(),1e-8);assertSame(state,a.getEventViewModel().getState().getValue());assertEquals(2,state.getViewport().getRelativeZoom(),0);assertSame(base.getEventData(),state.getEventData());assertTrue(state.getVisitor().getSelectedIds().contains(id));assertTrue(state.getVisitor().getFavoriteIds().isEmpty());map.release();
  });}
 }
 @Test public void fitInitialDefersAndOnlyAcknowledgesCurrentCommandOnce()throws Exception{
  try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);List<Long> ids=new CopyOnWriteArrayList<>();CountDownLatch ack=new CountDownLatch(1);
   scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);map.setOnViewportCommandConsumed(id->{ids.add(id);ack.countDown();});EventUiState.Builder b=a.getEventViewModel().getState().getValue().edit();b.viewportCommand=new ViewportCommand(100,ViewportCommand.Kind.FIT_INITIAL,null,null);map.layout(0,0,0,0);map.submitState(b.build());assertNull(map.getTransformSnapshot());assertTrue(ids.isEmpty());map.layout(0,0,400,800);b.viewportCommand=new ViewportCommand(101,ViewportCommand.Kind.FIT_INITIAL,null,null);map.submitState(b.build());});
   assertTrue(ack.await(15,TimeUnit.SECONDS));InstrumentationRegistry.getInstrumentation().waitForIdleSync();assertEquals(Collections.singletonList(101L),ids);
   scenario.onActivity(a->{SpatialMapView map=a.findViewById(R.id.spatial_map);EventUiState.Builder b=a.getEventViewModel().getState().getValue().edit();b.viewportCommand=new ViewportCommand(101,ViewportCommand.Kind.FIT_INITIAL,null,null);map.submitState(b.build());b.viewportCommand=new ViewportCommand(102,ViewportCommand.Kind.FOCUS,"plc_0001",null);map.submitState(b.build());});InstrumentationRegistry.getInstrumentation().waitForIdleSync();assertEquals(Collections.singletonList(101L),ids);
  }
 }
 @Test public void rotatedScreenPathsRetainHolesAndCullingBounds()throws Exception{
  try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{GeometryCache cache=new GeometryCache();cache.ensure(a.getEventViewModel().getState().getValue().getEventData());MapTransform t=new MapTransform(5,600,50,90);cache.prepareScreen(t,new Rect(0,0,900,1100));int holes=0;for(GeometryCache.ZoneEntry zone:cache.regions){com.latticespace.app.domain.model.geometry.Polygon poly=(com.latticespace.app.domain.model.geometry.Polygon)zone.shape.geometry;for(List<WorldPoint> hole:poly.getHoles()){holes++;WorldPoint first=hole.get(0);ScreenPoint p=t.worldToScreen(first);assertTrue(p.getX()>=zone.shape.screenBounds.left-1&&p.getX()<=zone.shape.screenBounds.right+1);}assertEquals(Path.FillType.EVEN_ODD,zone.shape.screenPath.getFillType());}
   // Runtime 1.0.4 has the original A/D holes and the authorized L partition hole.
   assertEquals(3,holes);long builds=cache.getBuildCount();assertFalse(cache.ensure(a.getEventViewModel().getState().getValue().getEventData()));assertEquals(builds,cache.getBuildCount());
   MapRenderer renderer=new MapRenderer(a);EventUiState.Builder b=a.getEventViewModel().getState().getValue().edit();b.viewport=new MapViewportState(8,new WorldPoint(81.75,51.075));renderer.prepare(b.build(),new MapTransform(40,2500,-2700,90),900,1100);Bitmap bitmap=Bitmap.createBitmap(900,1100,Bitmap.Config.ARGB_8888);renderer.draw(new Canvas(bitmap));assertTrue(renderer.getLastDrawnPlaceCount()>0&&renderer.getLastDrawnPlaceCount()<226);bitmap.recycle();
  });}
 }
 @Test public void polygonHoleRotatesWithSameForwardTransform(){
  com.latticespace.app.domain.model.geometry.Polygon poly=new com.latticespace.app.domain.model.geometry.Polygon(Arrays.asList(new WorldPoint(0,0),new WorldPoint(100,0),new WorldPoint(100,100),new WorldPoint(0,100)),Collections.singletonList(Arrays.asList(new WorldPoint(40,40),new WorldPoint(40,60),new WorldPoint(60,60),new WorldPoint(60,40))));GeometryCache.Shape shape=new GeometryCache.Shape(poly);MapTransform t=new MapTransform(2,220,10,90);shape.prepareScreen(t,new Rect(0,0,250,250));Bitmap bitmap=Bitmap.createBitmap(250,250,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bitmap);c.drawColor(Color.WHITE);Paint paint=new Paint();paint.setColor(Color.BLACK);c.drawPath(shape.screenPath,paint);ScreenPoint filled=t.worldToScreen(new WorldPoint(10,10)),hole=t.worldToScreen(new WorldPoint(50,50));assertEquals(Color.BLACK,bitmap.getPixel((int)filled.getX(),(int)filled.getY()));assertEquals(Color.WHITE,bitmap.getPixel((int)hole.getX(),(int)hole.getY()));assertFalse(shape.containsScreenRect(hole.getX()-2,hole.getY()-2,hole.getX()+2,hole.getY()+2));bitmap.recycle();
 }
 private int darkest(Bitmap b,double x,double y){int result=255;for(int j=-1;j<=1;j++)for(int i=-1;i<=1;i++)result=Math.min(result,Color.red(b.getPixel((int)Math.round(x)+i,(int)Math.round(y)+j)));return result;}
 @Test public void actualEntranceArrowheadRotatesIntoTheMap()throws Exception{
  try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){ready(scenario);scenario.onActivity(a->{EventUiState state=a.getEventViewModel().getState().getValue();com.latticespace.app.domain.model.spatial.Place door=state.getEventData().getFloorPlan().getPlacesById().values().stream().filter(p->p.getSubtype()==PlaceSubtype.ENTRANCE).findFirst().get();double size=16*a.getResources().getDisplayMetrics().density;for(int rotation:new int[]{0,90}){MapTransform t=new MapTransform(5,rotation==90?600:50,50,rotation);MapRenderer renderer=new MapRenderer(a);renderer.prepare(state,t,1000,1100);Bitmap bitmap=Bitmap.createBitmap(1000,1100,Bitmap.Config.ARGB_8888);renderer.draw(new Canvas(bitmap));ScreenPoint anchor=t.worldToScreen(door.getLabelAnchor());double dx=(rotation==90?0.225:-0.125)*size,dy=(rotation==90?-0.125:-0.225)*size;int head=darkest(bitmap,anchor.getX()+dx,anchor.getY()+dy),opposite=darkest(bitmap,anchor.getX()+(rotation==90?-dx:dx),anchor.getY()+(rotation==90?dy:-dy));assertTrue("arrowhead must point inward at rotation "+rotation+": "+head+" / "+opposite,head+30<opposite);bitmap.recycle();}});}
 }
}
