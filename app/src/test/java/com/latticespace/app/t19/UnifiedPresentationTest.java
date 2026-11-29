package com.latticespace.app.t19;
import org.junit.Test;
import static org.junit.Assert.*;
import com.latticespace.app.ui.map.RenderPolicy;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.domain.model.place.PlaceType;
import com.latticespace.app.t11.TestData;
public class UnifiedPresentationTest {
 @Test public void everyLegacyModeAndLodUsesOnlySemanticPlaceFill(){
  MapVisualState[] states={MapVisualState.AVAILABLE,MapVisualState.SELECTED,MapVisualState.REGISTERED,MapVisualState.UNAVAILABLE,MapVisualState.NOT_APPLICABLE};int[] colors={0xffe3f1e9,0xffdfe8f5,0xfff8edcb,0xffe5e7eb,0xffe8e2d6};
  for(int i=0;i<states.length;i++)for(MapDisplayMode mode:MapDisplayMode.values())for(int lod=0;lod<4;lod++)for(PlaceType type:PlaceType.values())assertEquals(mode+"/"+lod+"/"+states[i],colors[i],RenderPolicy.visibleFill(states[i],mode,lod,type,0xffabcdef,false,false,false));
 }
 @Test public void legacyZoneActionCannotIntroduceHiddenZoneColoredBoothsOrFacilities(){
  StateReducer r=new StateReducer();EventUiState s=r.reduce(EventUiState.initial(),new LoadRequested(),0);s=r.reduce(s,new LoadSucceeded(s.getLoadGeneration(),TestData.data()),0);EventUiState zone=r.reduce(s,new SetMapDisplayMode(MapDisplayMode.ZONE),0);StateProjection p=new StateProjection();for(String id:s.getEventData().getFloorPlan().getPlacesById().keySet()){assertEquals(RenderPolicy.style(s,id,p).fill,RenderPolicy.style(zone,id,p).fill);assertEquals(RenderPolicy.style(s,id,p).border,RenderPolicy.style(zone,id,p).border);}assertSame(s.getVisitor(),zone.getVisitor());assertSame(s.getViewport(),zone.getViewport());
 }
}
