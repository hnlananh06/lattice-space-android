package com.latticespace.app.t15;

import static org.junit.Assert.*;
import org.junit.Test;
import com.latticespace.app.ui.map.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.geometry.*;

public class PanBoundsTest {
    private final BoundingBox world=new BoundingBox(10,20,110,70);
    private final BoundingBox safe=new BoundingBox(37,83,837,483);
    private final MapViewportState initial=new MapViewportState(4,new WorldPoint(60,45));
    private ViewportController controller(int rotation,double zoom){
        ViewportController c=new ViewportController(world,new MapViewportState(zoom,new WorldPoint(60,45)));
        assertTrue(c.resize(safe,16,rotation));return c;
    }
    private void edges(MapTransform t,double left,double top,double right,double bottom){
        double[] xs={t.screenX(10,20),t.screenX(110,70)},ys={t.screenY(10,20),t.screenY(110,70)};
        if(!Double.isNaN(left))assertEquals(left,Math.min(xs[0],xs[1]),1e-8);
        if(!Double.isNaN(top))assertEquals(top,Math.min(ys[0],ys[1]),1e-8);
        if(!Double.isNaN(right))assertEquals(right,Math.max(xs[0],xs[1]),1e-8);
        if(!Double.isNaN(bottom))assertEquals(bottom,Math.max(ys[0],ys[1]),1e-8);
    }
    @Test public void screenDeltaIsAppliedOnceInBothRotationsWithoutPublishing(){
        for(int rotation:new int[]{0,90}){
            ViewportController c=controller(rotation,8);MapTransform old=c.getTransform();MapViewportState committed=c.getCommittedState();long g=c.getGeneration();
            assertTrue(c.panBy(27,-19,g));MapTransform t=c.getTransform();
            assertEquals(old.getOffsetX()+27,t.getOffsetX(),1e-8);assertEquals(old.getOffsetY()-19,t.getOffsetY(),1e-8);
            assertEquals(old.getScale(),t.getScale(),0);assertEquals(rotation,t.getRotation());assertEquals(g,c.getGeneration());assertSame(committed,c.getCommittedState());
            assertEquals(8,c.snapshotForCommit().getRelativeZoom(),1e-10);
        }
    }
    @Test public void allFourLimitsExposeWorldEdgesInsideSafeFramePlusPadding(){
        for(int rotation:new int[]{0,90}){
            ViewportController c=controller(rotation,8);long g=c.getGeneration();
            assertTrue(c.panBy(1e6,1e6,g));edges(c.getTransform(),53,99,Double.NaN,Double.NaN);
            MapTransform end=c.getTransform();assertFalse(c.panBy(1,1,g));assertSame(end,c.getTransform());
            assertTrue(c.panBy(-2e6,-2e6,g));edges(c.getTransform(),Double.NaN,Double.NaN,821,467);
            assertFalse(c.panBy(-1,-1,g));
        }
    }
    @Test public void smallMapCentersOnEachAxisIndependently(){
        for(int rotation:new int[]{0,90}){
            ViewportController c=controller(rotation,0.8);MapTransform fit=c.getTransform();
            assertFalse(c.panBy(10000,-10000,c.getGeneration()));assertSame(fit,c.getTransform());
            assertEquals(437,fit.screenX(60,45),1e-8);assertEquals(283,fit.screenY(60,45),1e-8);
        }
        ViewportController c=new ViewportController(new BoundingBox(0,0,100,10),new MapViewportState(2,new WorldPoint(50,5)));
        c.resize(new BoundingBox(0,0,400,800),16,0);double y=c.getTransform().getOffsetY();
        assertTrue(c.panBy(100,100,c.getGeneration()));assertEquals(y,c.getTransform().getOffsetY(),0);
    }
    @Test public void resizeCommandAndCommittedStateRejectStalePan(){
        ViewportController c=controller(0,4);long g=c.getGeneration();
        c.resize(new BoundingBox(0,0,400,800),16,90);MapTransform latest=c.getTransform();assertFalse(c.panBy(20,30,g));assertSame(latest,c.getTransform());
        g=c.getGeneration();c.synchronize(initial,new ViewportCommand(52,ViewportCommand.Kind.RESET,null,null));latest=c.getTransform();assertFalse(c.panBy(20,30,g));assertSame(latest,c.getTransform());
        g=c.getGeneration();c.synchronize(new MapViewportState(3,new WorldPoint(65,45)),null);latest=c.getTransform();assertFalse(c.panBy(20,30,g));assertSame(latest,c.getTransform());
    }
    @Test public void invalidOrZeroDeltaCannotMutateTransform(){
        ViewportController c=controller(0,4);MapTransform t=c.getTransform();long g=c.getGeneration();assertFalse(c.panBy(0,0,g));
        assertThrows(IllegalArgumentException.class,()->c.panBy(Double.NaN,0,g));assertThrows(IllegalArgumentException.class,()->c.panBy(0,Double.POSITIVE_INFINITY,g));assertSame(t,c.getTransform());
        ViewportController deferred=new ViewportController(world,initial);assertFalse(deferred.panBy(1,2,0));
    }
    @Test public void commitSnapshotRoundTripsAfterClampedPanWithoutJump(){
        for(int rotation:new int[]{0,90}){
            ViewportController c=controller(rotation,8);c.panBy(-1e6,1e6,c.getGeneration());MapTransform before=c.getTransform();MapViewportState snapshot=c.snapshotForCommit();c.synchronize(snapshot,null);
            assertEquals(before.getOffsetX(),c.getTransform().getOffsetX(),1e-8);assertEquals(before.getOffsetY(),c.getTransform().getOffsetY(),1e-8);assertEquals(before.getScale(),c.getTransform().getScale(),1e-8);
        }
    }
    @Test public void paddedClampRejectsOccludedViewport(){
        MapTransform t=new MapTransform(2,0,0);assertThrows(IllegalArgumentException.class,()->t.clampTo(world,new BoundingBox(0,0,32,40),16));assertThrows(IllegalArgumentException.class,()->t.clampTo(world,safe,-1));
    }
}
