package com.latticespace.app.completion;
import org.junit.Test;
import static org.junit.Assert.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.service.RoutingEngine;
import com.latticespace.app.t11.TestData;
import java.util.*;

public class CompletionStateTest {
 private final StateReducer reducer=new StateReducer();
 private EventUiState ready(){EventUiState s=reducer.reduce(EventUiState.initial(),new LoadRequested(),0);return reducer.reduce(s,new LoadSucceeded(s.getLoadGeneration(),TestData.data()),0);}
 @Test public void zoomCommandChangesOnlyViewportAndHasGuardedAcknowledgement(){EventUiState s=ready();EventUiState n=reducer.reduce(s,new ZoomViewport(1.25),0);assertEquals(1.25,n.getViewport().getRelativeZoom(),0);assertEquals(ViewportCommand.Kind.ZOOM,n.getViewportCommand().getKind());assertSame(s.getVisitor(),n.getVisitor());assertSame(s.getDiscovery(),n.getDiscovery());assertSame(s.getRoute(),n.getRoute());assertSame(n,reducer.reduce(n,new ConsumeViewportCommand(n.getViewportCommand().getId()+1),0));assertNull(reducer.reduce(n,new ConsumeViewportCommand(n.getViewportCommand().getId()),0).getViewportCommand());}
 @Test public void successfulCalculationShowsOverviewOnlyWhilePlannerOwnsSheet() throws Exception {EventUiState s=ready();List<String> ids=new ArrayList<>(s.getEventData().getFloorPlan().getPlacesById().keySet());s=reducer.reduce(s,new OpenRoutePlanner(),0);s=reducer.reduce(s,new EditRouteDraft(new RouteDraft(ids.get(0),Collections.singletonList(ids.get(10)))),0);s=reducer.reduce(s,new CalculateRoute(),0);RouteResult result=new RoutingEngine().calculate(s.getEventData(),new RouteRequest(ids.get(0),Collections.singletonList(ids.get(10)),s.getRoute().getRequestRevision(),s.getEventData().getMetadata().getRevision()));EventUiState done=reducer.reduce(s,new RouteCompleted(result),0);assertEquals(SheetContext.ROUTE_OVERVIEW,done.getSheet().getContext());assertEquals(ViewportCommand.Kind.FIT_ROUTE,done.getViewportCommand().getKind());EventUiState other=reducer.reduce(s,new ShowLegend(),0);assertEquals(SheetContext.LEGEND,reducer.reduce(other,new RouteCompleted(result),0).getSheet().getContext());}
 @Test public void filterAndRegistrationKeepActiveRoute() throws Exception {EventUiState s=ready();List<String> ids=new ArrayList<>(s.getEventData().getFloorPlan().getPlacesById().keySet());s=reducer.reduce(s,new EditRouteDraft(new RouteDraft(ids.get(0),Collections.singletonList(ids.get(10)))),0);s=reducer.reduce(s,new CalculateRoute(),0);RouteResult result=new RoutingEngine().calculate(s.getEventData(),new RouteRequest(ids.get(0),Collections.singletonList(ids.get(10)),s.getRoute().getRequestRevision(),s.getEventData().getMetadata().getRevision()));s=reducer.reduce(s,new RouteCompleted(result),0);s=reducer.reduce(s,new OpenFilter(),0);s=reducer.reduce(s,new ClearDraft(),0);s=reducer.reduce(s,new ApplyFilter(),0);String id=TestData.open().getId();s=reducer.reduce(s,new RequestRegister(id),0);s=reducer.reduce(s,new ConfirmRegister(id,s.getPendingConfirmation().getToken()),0);assertSame(result,s.getRoute().getActiveRoute());}
}
