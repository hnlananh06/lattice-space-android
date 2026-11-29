package com.latticespace.app.completion;
import org.junit.Test;
import static org.junit.Assert.*;
import com.latticespace.app.ui.map.*;
import com.latticespace.app.application.state.MapViewportState;
import com.latticespace.app.domain.model.geometry.*;
public class ViewportTargetTest {
 @Test public void targetFitsUnoccludedFrameInBothRotations(){for(int rotation:new int[]{0,90}){ViewportController v=new ViewportController(new BoundingBox(0,0,200,100),new MapViewportState(1,new WorldPoint(100,50)));v.resize(new BoundingBox(0,0,1000,800),16,rotation);BoundingBox available=new BoundingBox(0,0,600,600),object=new BoundingBox(80,40,100,60);MapTransform t=v.targetForBounds(object,available,8);ScreenPoint a=t.worldToScreen(new WorldPoint(80,40)),b=t.worldToScreen(new WorldPoint(100,60));assertTrue(Math.min(a.getX(),b.getX())>=16-1e-6);assertTrue(Math.max(a.getX(),b.getX())<=584+1e-6);assertTrue(Math.min(a.getY(),b.getY())>=16-1e-6);assertTrue(Math.max(a.getY(),b.getY())<=584+1e-6);}}
 @Test public void zeroExtentRouteIsFiniteAndZoomBounded(){ViewportController v=new ViewportController(new BoundingBox(0,0,200,100),new MapViewportState(1,new WorldPoint(100,50)));v.resize(new BoundingBox(0,0,1000,800),16,0);MapTransform t=v.targetForBounds(new BoundingBox(100,50,100,50),new BoundingBox(0,0,1000,800),8);assertTrue(Double.isFinite(t.getScale()));assertTrue(v.setTransientTransform(t,v.getGeneration()));assertEquals(8,v.getRelativeZoom(),1e-6);}
 @Test public void fitAndCommitUseSameUnobscuredClampWithFullViewportZoomReference(){
  BoundingBox world=new BoundingBox(0,0,200,100),full=new BoundingBox(0,0,2000,1000),available=new BoundingBox(0,0,1400,1000),object=new BoundingBox(100,10,200,90);
  ViewportController v=new ViewportController(world,new MapViewportState(1,new WorldPoint(100,50)));
  v.resize(full,16,0,available);MapTransform target=v.targetForBounds(object,available,8);assertTrue(v.setTransientTransform(target,v.getGeneration()));MapViewportState snapshot=v.snapshotForCommit();v.synchronize(snapshot,null);
  MapTransform committed=v.getTransform();ScreenPoint right=committed.worldToScreen(new WorldPoint(200,90));assertTrue("committing must not re-center underneath sheet",right.getX()<=1384+1e-6);assertEquals(target.getOffsetX(),committed.getOffsetX(),1e-6);
  v.panBy(100000,0,v.getGeneration());assertTrue(v.getTransform().screenX(0,0)<=16+1e-6);
 }
}
