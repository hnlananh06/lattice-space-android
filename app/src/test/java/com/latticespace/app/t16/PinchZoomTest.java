package com.latticespace.app.t16;

import static org.junit.Assert.*;
import org.junit.Test;
import com.latticespace.app.ui.map.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.geometry.*;

public class PinchZoomTest {
    private final BoundingBox world=new BoundingBox(-30,15,170,165),safe=new BoundingBox(60,100,1060,900);
    private final ScreenPoint center=new ScreenPoint(560,500),focus=new ScreenPoint(470,430);
    private ViewportController controller(int rotation,double zoom){
        ViewportController c=new ViewportController(world,new MapViewportState(zoom,new WorldPoint(70,90)));assertTrue(c.resize(safe,16,rotation));return c;
    }
    private void anchorEquals(MapTransform t,WorldPoint anchor,ScreenPoint target){ScreenPoint actual=t.worldToScreen(anchor);assertEquals(target.getX(),actual.getX(),1e-8);assertEquals(target.getY(),actual.getY(),1e-8);}
    @Test public void stationaryOffCenterCentroidKeepsWorldAnchorInBothRotations(){
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,3);MapViewportState committed=c.getCommittedState();MapTransform before=c.getTransform();WorldPoint anchor=before.screenToWorld(focus);long g=c.getGeneration();assertTrue(c.zoomBy(1.3,focus,focus,g));assertEquals(3.9,c.getRelativeZoom(),1e-10);anchorEquals(c.getTransform(),anchor,focus);assertSame(committed,c.getCommittedState());assertEquals(g,c.getGeneration());assertEquals(rotation,c.getTransform().getRotation());}
    }
    @Test public void movingCentroidTranslatesOnceWhileScaling(){
        ScreenPoint moved=new ScreenPoint(510,405);
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,3);WorldPoint anchor=c.getTransform().screenToWorld(focus);assertTrue(c.zoomBy(1.2,focus,moved,c.getGeneration()));anchorEquals(c.getTransform(),anchor,moved);assertEquals(3.6,c.getRelativeZoom(),1e-10);}
    }
    @Test public void factorOneSupportsTwoFingerTranslationWithoutChangingScale(){
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,3);MapTransform before=c.getTransform();assertTrue(c.zoomBy(1,focus,new ScreenPoint(495,415),c.getGeneration()));assertEquals(before.getOffsetX()+25,c.getTransform().getOffsetX(),1e-8);assertEquals(before.getOffsetY()-15,c.getTransform().getOffsetY(),1e-8);assertEquals(before.getScale(),c.getTransform().getScale(),0);}
    }
    @Test public void maxClampsWithoutAccumulationAndReverseRespondsImmediately(){
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,7);long g=c.getGeneration();c.zoomBy(2,center,center,g);assertEquals(8,c.getRelativeZoom(),0);c.zoomBy(4,center,center,g);assertEquals(8,c.getRelativeZoom(),0);c.zoomBy(.9,center,center,g);assertEquals(7.2,c.getRelativeZoom(),1e-10);}
    }
    @Test public void minClampsWithoutAccumulationAndReverseRespondsImmediately(){
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,1);long g=c.getGeneration();c.zoomBy(.1,center,center,g);assertEquals(.8,c.getRelativeZoom(),1e-12);c.zoomBy(.1,center,center,g);assertEquals(.8,c.getRelativeZoom(),1e-12);c.zoomBy(1.1,center,center,g);assertEquals(.88,c.getRelativeZoom(),1e-10);anchorEquals(c.getTransform(),new WorldPoint(70,90),center);}
    }
    @Test public void invalidFactorCannotMutateTransformOrCommittedState(){
        ViewportController c=controller(0,3);MapTransform before=c.getTransform();MapViewportState committed=c.getCommittedState();long g=c.getGeneration();
        for(double factor:new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY}){assertFalse(c.zoomBy(factor,focus,focus,g));assertSame(before,c.getTransform());assertSame(committed,c.getCommittedState());assertEquals(g,c.getGeneration());}
    }
    @Test public void finiteExtremeFactorsClampToValidEndpoints(){
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,3);long g=c.getGeneration();c.zoomBy(Double.MAX_VALUE,center,center,g);assertEquals(8,c.getRelativeZoom(),0);c.zoomBy(Double.MIN_VALUE,center,center,g);assertEquals(.8,c.getRelativeZoom(),1e-12);}
    }
    @Test public void safeBoundsWinWhenCentroidMovesFarOutsideViewport(){
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,3);long g=c.getGeneration();
            for(double delta:new double[]{1e6,-1e6}){c.zoomBy(1,center,new ScreenPoint(center.getX()+delta,center.getY()+delta),g);MapTransform t=c.getTransform();ScreenPoint a=t.worldToScreen(new WorldPoint(world.getMinX(),world.getMinY())),b=t.worldToScreen(new WorldPoint(world.getMaxX(),world.getMaxY()));if(delta>0){assertEquals(76,Math.min(a.getX(),b.getX()),1e-8);assertEquals(116,Math.min(a.getY(),b.getY()),1e-8);}else{assertEquals(1044,Math.max(a.getX(),b.getX()),1e-8);assertEquals(884,Math.max(a.getY(),b.getY()),1e-8);}}
        }
    }
    @Test public void staleResizeViewportAndCommandGenerationsCannotApplyZoom(){
        ViewportController c=controller(0,3);long g=c.getGeneration();c.resize(new BoundingBox(100,60,900,1060),16,90);MapTransform latest=c.getTransform();assertFalse(c.zoomBy(1.5,focus,focus,g));assertSame(latest,c.getTransform());
        g=c.getGeneration();c.synchronize(new MapViewportState(2,new WorldPoint(70,90)),null);latest=c.getTransform();assertFalse(c.zoomBy(1.5,focus,focus,g));assertSame(latest,c.getTransform());
        g=c.getGeneration();c.synchronize(c.getCommittedState(),new ViewportCommand(73,ViewportCommand.Kind.FIT_ROUTE,null,null));latest=c.getTransform();assertFalse(c.zoomBy(1.5,focus,focus,g));assertSame(latest,c.getTransform());
        ViewportController deferred=new ViewportController(world,c.getCommittedState());assertFalse(deferred.zoomBy(1.5,focus,focus,0));
    }
    @Test public void zoomCommitAndResizeRecoverWorldCenterWithoutPixelPersistence(){
        for(int rotation:new int[]{0,90}){ViewportController c=controller(rotation,3);c.zoomBy(1.25,focus,new ScreenPoint(490,450),c.getGeneration());MapTransform before=c.getTransform();MapViewportState snapshot=c.snapshotForCommit();c.synchronize(snapshot,null);assertEquals(3.75,snapshot.getRelativeZoom(),1e-10);assertEquals(before.getOffsetX(),c.getTransform().getOffsetX(),1e-8);assertEquals(before.getOffsetY(),c.getTransform().getOffsetY(),1e-8);c.resize(new BoundingBox(30,120,1230,1020),16,rotation);assertSame(snapshot,c.getCommittedState());assertEquals(snapshot.getWorldCenter().getX(),c.snapshotForCommit().getWorldCenter().getX(),1e-8);assertEquals(snapshot.getWorldCenter().getY(),c.snapshotForCommit().getWorldCenter().getY(),1e-8);assertEquals(snapshot.getRelativeZoom(),c.getRelativeZoom(),1e-10);}
    }
    @Test public void fractionalFitScalesKeepZoomEndpointsRepresentable(){
        for(int rotation:new int[]{0,90})for(double width:new double[]{93.37,359.27,1080.33}){ViewportController c=controller(rotation,3);c.resize(new BoundingBox(0,0,width,917.39),1.3,rotation);for(double factor:new double[]{1e9,1e-9,1.1}){c.zoomBy(factor,focus,focus,c.getGeneration());assertTrue(c.getRelativeZoom()>=.8&&c.getRelativeZoom()<=8);assertTrue(Double.isFinite(c.snapshotForCommit().getWorldCenter().getX()));}}
    }
    @Test public void nominalLodAndHysteresisBoundariesRemainUnchanged(){
        double[] z={.8,1.499,1.5,2.499,2.5,3.999,4,8};int[] expected={0,0,1,1,2,2,3,3};for(int i=0;i<z.length;i++)assertEquals(expected[i],RenderPolicy.initialLod(z[i]));
        assertEquals(0,RenderPolicy.nextLod(0,1.64));assertEquals(1,RenderPolicy.nextLod(0,1.65));assertEquals(1,RenderPolicy.nextLod(1,1.35));assertEquals(0,RenderPolicy.nextLod(1,Math.nextDown(1.35)));
        assertEquals(1,RenderPolicy.nextLod(1,2.74));assertEquals(2,RenderPolicy.nextLod(1,2.75));assertEquals(2,RenderPolicy.nextLod(2,2.25));assertEquals(1,RenderPolicy.nextLod(2,Math.nextDown(2.25)));
        assertEquals(2,RenderPolicy.nextLod(2,4.39));assertEquals(3,RenderPolicy.nextLod(2,4.4));assertEquals(3,RenderPolicy.nextLod(3,3.6));assertEquals(2,RenderPolicy.nextLod(3,Math.nextDown(3.6)));
    }
}
