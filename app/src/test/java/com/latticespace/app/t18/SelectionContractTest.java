package com.latticespace.app.t18;

import org.junit.*;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.t11.TestData;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.registration.AvailabilityStatus;
import com.latticespace.app.ui.map.RenderPolicy;

public class SelectionContractTest {
    private StateReducer reducer;private EventUiState ready;
    @Before public void setup(){reducer=new StateReducer();EventUiState loading=reducer.reduce(EventUiState.initial(),new LoadRequested(),0);ready=reducer.reduce(loading,new LoadSucceeded(loading.getLoadGeneration(),TestData.data()),0);}
    @Test public void readOnlyGuardAgreesWithDispatchForEveryRuntimePlaceAndInvalidId(){
        List<String> ids=new ArrayList<>(ready.getEventData().getFloorPlan().getPlacesById().keySet());ids.add("plc_missing");ids.add(null);
        for(String id:ids){long revision=ready.getRevision();FeedbackCode error=reducer.addSelectionError(ready,id);EventUiState after=reducer.reduce(ready,new AddSelection(id),0);assertEquals("guard for "+id,error==null,after.getVisitor().getSelectedIds().contains(id));if(error!=null)assertEquals(error,after.getFeedback().getCode());assertTrue(ready.getVisitor().getSelectedIds().isEmpty());assertEquals(revision,ready.getRevision());assertSame(ready.getEventData(),after.getEventData());}
        assertEquals(FeedbackCode.NOT_READY,reducer.addSelectionError(EventUiState.initial(),TestData.open().getId()));
    }
    @Test public void guardTracksDuplicateFilterUnavailableAndRegistrationWithoutChangingSnapshots(){
        String id=TestData.one().getId();assertNull(reducer.addSelectionError(ready,id));EventUiState selected=reducer.reduce(ready,new AddSelection(id),0);assertEquals(FeedbackCode.ALREADY_SELECTED,reducer.addSelectionError(selected,id));
        EventUiState query=reducer.reduce(ready,new UpdateQuery("no-such-exhibitor-xyz"),0);query=reducer.reduce(query,new CommitQuery(query.getQueryGeneration(),"no-such-exhibitor-xyz"),0);assertEquals(FeedbackCode.OUTSIDE_FILTER,reducer.addSelectionError(query,id));
        for(Place p:ready.getEventData().getFloorPlan().getPlacesById().values())if(p.getCapabilities().isRegistrable()&&new StateProjection().availability(ready,p.getId())==AvailabilityStatus.UNAVAILABLE)assertEquals(FeedbackCode.NO_SLOTS,reducer.addSelectionError(ready,p.getId()));
        EventUiState confirm=reducer.reduce(ready,new RequestRegister(id),0);EventUiState registered=reducer.reduce(confirm,new ConfirmRegister(id,confirm.getPendingConfirmation().getToken()),0);assertEquals(FeedbackCode.ALREADY_REGISTERED,reducer.addSelectionError(registered,id));assertTrue(registered.getVisitor().getSelectedIds().isEmpty());assertTrue(ready.getVisitor().getRegistrationStatusById().isEmpty());
    }
    @Test public void multiSelectionRetainsInsertionOrderAfterFocusFilteringRemoveAndReadd(){
        String a=TestData.open().getId(),b=TestData.facility().getId();EventUiState s=reducer.reduce(ready,new TapPlace(a),0);assertTrue(s.getVisitor().getSelectedIds().isEmpty());s=reducer.reduce(s,new AddSelection(a),0);s=reducer.reduce(s,new TapPlace(b),0);s=reducer.reduce(s,new AddSelection(b),0);s=reducer.reduce(s,new AddSelection(a),0);assertEquals(Arrays.asList(a,b),new ArrayList<>(s.getVisitor().getSelectedIds()));
        s=reducer.reduce(s,new SetQuickZoneFilter("zone_d"),0);EventUiState before=s;s=reducer.reduce(s,new RemoveSelection(a),0);assertEquals(b,s.getSheet().getFocusedPlaceId());assertSame(before.getDiscovery(),s.getDiscovery());assertSame(before.getViewport(),s.getViewport());assertSame(before.getRoute(),s.getRoute());assertEquals(before.getVisitor().getRegistrationStatusById(),s.getVisitor().getRegistrationStatusById());
        s=reducer.reduce(s,new ClearAppliedFilters(),0);s=reducer.reduce(s,new AddSelection(a),0);assertEquals(Arrays.asList(b,a),new ArrayList<>(s.getVisitor().getSelectedIds()));assertEquals(Arrays.asList(b,a),Arrays.asList(new StateProjection().selected(s).get(0).getId(),new StateProjection().selected(s).get(1).getId()));
    }
    @Test public void facilityOverlayAndFocusAreIndependentAndRemovalRestoresDerivedState(){
        String id=TestData.facility().getId();EventUiState focus=reducer.reduce(ready,new TapPlace(id),0),selected=reducer.reduce(focus,new AddSelection(id),0);RenderPolicy.Style style=RenderPolicy.style(selected,id,new StateProjection());assertTrue(style.focus&&style.selectedOverlay);assertEquals(MapVisualState.NOT_APPLICABLE,style.visual);assertEquals(0xffe8e2d6,style.fill);assertNull(new StateProjection().remainingSlots(selected,id));EventUiState removed=reducer.reduce(selected,new RemoveSelection(id),0);style=RenderPolicy.style(removed,id,new StateProjection());assertTrue(style.focus);assertFalse(style.selectedOverlay);assertEquals(MapVisualState.NOT_APPLICABLE,style.visual);assertEquals(0xffe8e2d6,style.fill);
        String booth=TestData.open().getId();EventUiState b=reducer.reduce(ready,new AddSelection(booth),0);b=reducer.reduce(b,new RemoveSelection(booth),0);assertEquals(MapVisualState.AVAILABLE,new StateProjection().visual(b,booth));
    }
    @Test public void nonSelectableCapabilityUsesExistingGuardWithoutMutatingRuntimeDataset(){
        com.latticespace.app.domain.model.event.EventData data=TestData.data();com.latticespace.app.domain.model.spatial.FloorPlan floor=data.getFloorPlan();Place p=TestData.open();com.latticespace.app.domain.model.place.PlaceCapabilities c=p.getCapabilities();
        Place excluded=new Place(p.getId(),p.getCode(),p.getType(),p.getSubtype(),p.getZoneId(),p.getDisplayName(),p.getShortName(),p.getGeometry(),p.getLabelAnchor(),p.getFocusAnchor(),new com.latticespace.app.domain.model.place.PlaceCapabilities(c.isSearchable(),false,c.isFavoritable(),c.isRegistrable(),c.isNavigable()),p.getDetails(),p.getRegistrationConfig(),p.getAccessPointIds(),p.getBoothClass());
        Map<String,Place> places=new LinkedHashMap<>(floor.getPlacesById());places.put(p.getId(),excluded);
        com.latticespace.app.domain.model.spatial.FloorPlan modified=new com.latticespace.app.domain.model.spatial.FloorPlan(floor.getId(),floor.getCoordinateSystem(),floor.getBoundary(),floor.getZonesById(),floor.getRegions(),places,floor.getWalkways(),floor.getObstacles(),floor.getWalls(),floor.getWalkableArea());
        EventUiState.Builder b=ready.edit();b.eventData=new com.latticespace.app.domain.model.event.EventData(data.getMetadata(),data.getEvent(),modified,data.getExhibitorsById(),data.getNavigationGraph());EventUiState s=b.build();assertEquals(FeedbackCode.NOT_SELECTABLE,reducer.addSelectionError(s,p.getId()));EventUiState denied=reducer.reduce(s,new AddSelection(p.getId()),0);assertEquals(FeedbackCode.NOT_SELECTABLE,denied.getFeedback().getCode());assertTrue(denied.getVisitor().getSelectedIds().isEmpty());assertTrue(TestData.open().getCapabilities().isSelectable());
    }

}
