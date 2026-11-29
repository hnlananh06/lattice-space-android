package com.latticespace.app.completion;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.t11.TestData;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.service.RoutingEngine;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
public class RouteStopLimitTest {
 @Test public void threeStopsAcceptedFourthRejectedWithoutLosingDraftOrSelection() {
  StateReducer r=new StateReducer();EventUiState s=r.reduce(EventUiState.initial(),new LoadRequested(),0);s=r.reduce(s,new LoadSucceeded(s.getLoadGeneration(),TestData.data()),0);List<String> p=new ArrayList<>(s.getEventData().getFloorPlan().getPlacesById().keySet());RouteDraft valid=new RouteDraft(p.get(0),p.subList(1,4));s=r.reduce(s,new EditRouteDraft(valid),0);assertEquals(RouteStatus.IDLE,s.getRoute().getStatus());EventUiState n=r.reduce(s,new EditRouteDraft(new RouteDraft(p.get(0),p.subList(1,5))),0);assertSame(valid,n.getRoute().getDraft());assertEquals(RouteError.Code.TOO_MANY_STOPS,n.getRoute().getError().getCode());assertSame(s.getVisitor(),n.getVisitor());
 }
 @Test public void engineAlsoRejectsFourStops()throws Exception {List<String> p=new ArrayList<>(TestData.data().getFloorPlan().getPlacesById().keySet());try{new RoutingEngine().calculate(TestData.data(),new RouteRequest(p.get(0),p.subList(1,5),1,TestData.data().getMetadata().getRevision()));fail();}catch(RoutingEngine.Failure e){assertEquals(RouteError.Code.TOO_MANY_STOPS,e.getError().getCode());}}
}
