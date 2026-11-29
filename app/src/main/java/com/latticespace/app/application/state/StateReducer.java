package com.latticespace.app.application.state;

import java.util.*;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.*;
import com.latticespace.app.domain.service.*;

/** Pure transitions: time is an explicit input, and no I/O or scheduling occurs here. */
public final class StateReducer {
    private final RegistrationService registration = new RegistrationService();
    private final AvailabilityResolver availability = new AvailabilityResolver();
    private final StateProjection projection = new StateProjection();

    public EventUiState reduce(EventUiState s, UiAction action, long now) {
        // Favorite was removed from product scope by the owner (T19). Legacy actions are inert.
        if (action == null || action instanceof ToggleFavorite || action instanceof UndoFavorite) return s;
        EventUiState.Builder b = s.edit();
        long id = s.getRevision() + 1;
        b.revision = id;
        if (action instanceof LoadRequested || action instanceof Retry) {
            b.loadGeneration = s.getLoadGeneration() + 1;
            b.loadStatus = LoadStatus.LOADING;
            b.loadError = null;
        } else if (action instanceof LoadSucceeded) {
            LoadSucceeded a = (LoadSucceeded) action;
            if (a.generation != s.getLoadGeneration() || s.getLoadStatus() != LoadStatus.LOADING) return s;
            if (a.data == null) return feedback(s, id, FeedbackCode.INVALID_ACTION, null);
            if (s.getEventData() != null && (!s.getEventData().getMetadata().getDatasetId().equals(a.data.getMetadata().getDatasetId()) || !s.getEventData().getMetadata().getRevision().equals(a.data.getMetadata().getRevision()))) {
                b.loadStatus=LoadStatus.ERROR;
                b.loadError=new DataLoadException(DataErrorCode.INVALID_DATA,"dataset-manifest.json","$.revision",null,"Changing the dataset in an active guest session is unsupported");
            } else {
                b.eventData=a.data;b.loadStatus=LoadStatus.READY;b.loadError=null;
                if(s.getEventData()==null){b.viewport=fit(a.data);b.viewportCommand=new ViewportCommand(id,ViewportCommand.Kind.FIT_INITIAL,null,null);}
            }
        } else if(action instanceof LoadFailed) {
            LoadFailed a=(LoadFailed)action;
            if(a.generation!=s.getLoadGeneration()||s.getLoadStatus()!=LoadStatus.LOADING)return s;
            b.loadStatus=LoadStatus.ERROR;b.loadError=Objects.requireNonNull(a.error);
        } else if(action instanceof ConsumeFeedback) {
            if(s.getFeedback()==null||s.getFeedback().getId()!=((ConsumeFeedback)action).id)return s;
            b.feedback=null;
        } else if(action instanceof ConsumeViewportCommand) {
            if(s.getViewportCommand()==null||s.getViewportCommand().getId()!=((ConsumeViewportCommand)action).id)return s;
            b.viewportCommand=null;
        } else if(action instanceof ExpireUndo) {
            long token=((ExpireUndo)action).token;boolean changed=false;
            if(s.getSelectionUndo()!=null&&s.getSelectionUndo().getToken()==token&&now>=s.getSelectionUndo().getExpiresAt()){b.selectionUndo=null;changed=true;}
            if(!changed)return s;
        } else if(s.getEventData()==null) {
            return feedback(s,id,FeedbackCode.NOT_READY,null);
        } else if(action instanceof AddSelection) {
            String placeId=((AddSelection)action).id;Place p=place(s,placeId);
            FeedbackCode error=selectionError(s,p,true);
            if(error!=null)return feedback(s,id,error,placeId);
            Set<String> selected=new LinkedHashSet<>(s.getVisitor().getSelectedIds());selected.add(placeId);
            b.visitor=visitor(selected,s.getVisitor().getRegistrationStatusById());
            b.selectionUndo=touch(b.selectionUndo,placeId);
        } else if(action instanceof RemoveSelection) {
            String placeId=((RemoveSelection)action).id;
            if(place(s,placeId)==null)return feedback(s,id,FeedbackCode.INVALID_PLACE,placeId);
            Set<String> selected=new LinkedHashSet<>(s.getVisitor().getSelectedIds());selected.remove(placeId);
            b.visitor=visitor(selected,s.getVisitor().getRegistrationStatusById());b.selectionUndo=touch(b.selectionUndo,placeId);
        } else if(action instanceof ClearSelection) {
            if(s.getVisitor().getSelectedIds().isEmpty())return s;
            b.selectionUndo=new UndoState(id,now+5000,new ArrayList<>(s.getVisitor().getSelectedIds()),s.getVisitor().getSelectedIds(),Collections.emptySet());
            b.visitor=visitor(Collections.emptySet(),s.getVisitor().getRegistrationStatusById());b.feedback=new UiFeedback(id,FeedbackCode.UNDO_AVAILABLE,null,id);
        } else if(action instanceof UndoSelection) {
            UndoState u=s.getSelectionUndo();
            if(!validUndo(u,((UndoSelection)action).token,now))return s;
            Set<String> current=s.getVisitor().getSelectedIds(),merged=new LinkedHashSet<>();
            for(String old:u.getOriginalOrder()){
                if(current.contains(old)){if(!u.getTouchedIds().contains(old))merged.add(old);continue;}
                if(u.getRemovedIds().contains(old)&&!u.getTouchedIds().contains(old)&&selectionError(s,place(s,old),false)==null)merged.add(old);
            }
            merged.addAll(current);b.visitor=visitor(merged,s.getVisitor().getRegistrationStatusById());b.selectionUndo=null;
        } else if(action instanceof RequestRegister || action instanceof RequestCancel) {
            boolean cancel=action instanceof RequestCancel;String placeId=cancel?((RequestCancel)action).id:((RequestRegister)action).id;
            RegistrationService.Result result=registration.transition(place(s,placeId),s.getVisitor().status(placeId),cancel?RegistrationService.Intent.CANCEL:RegistrationService.Intent.REGISTER);
            if(!result.isSuccess())return feedback(s,id,FeedbackCode.valueOf(result.getError().name()),placeId);
            b.pendingConfirmation=new PendingConfirmation(id,cancel?PendingConfirmation.Kind.CANCEL:PendingConfirmation.Kind.REGISTER,placeId);
        } else if(action instanceof ConfirmRegister || action instanceof ConfirmCancel) {
            boolean cancel=action instanceof ConfirmCancel;String placeId=cancel?((ConfirmCancel)action).id:((ConfirmRegister)action).id;long token=cancel?((ConfirmCancel)action).token:((ConfirmRegister)action).token;
            PendingConfirmation pending=s.getPendingConfirmation();
            if(pending==null||pending.getToken()!=token||!Objects.equals(pending.getPlaceId(),placeId)||pending.getKind()!=(cancel?PendingConfirmation.Kind.CANCEL:PendingConfirmation.Kind.REGISTER))return feedback(s,id,FeedbackCode.STALE_CONFIRMATION,placeId);
            RegistrationService.Result result=registration.transition(place(s,placeId),s.getVisitor().status(placeId),cancel?RegistrationService.Intent.CANCEL:RegistrationService.Intent.REGISTER);
            b.pendingConfirmation=null;
            if(!result.isSuccess()){b.feedback=new UiFeedback(id,FeedbackCode.valueOf(result.getError().name()),placeId,null);}
            else {
                Map<String,RegistrationStatus> statuses=new LinkedHashMap<>(s.getVisitor().getRegistrationStatusById());statuses.put(placeId,result.getStatus());
                Set<String> selected=new LinkedHashSet<>(s.getVisitor().getSelectedIds());if(!cancel)selected.remove(placeId);
                b.visitor=visitor(selected,statuses);b.selectionUndo=touch(b.selectionUndo,placeId);
            }
        } else if(action instanceof DismissConfirmation) {
            if(s.getPendingConfirmation()==null||s.getPendingConfirmation().getToken()!=((DismissConfirmation)action).token)return s;b.pendingConfirmation=null;
        } else if(action instanceof UpdateQuery) {
            String text=((UpdateQuery)action).text;if(text==null)return feedback(s,id,FeedbackCode.INVALID_ACTION,null);
            b.queryGeneration=s.getQueryGeneration()+1;b.discovery=new DiscoveryState(text,s.getDiscovery().getAppliedQuery(),s.getDiscovery().getAppliedFilters(),s.getDiscovery().getDraftFilters());
        } else if(action instanceof CommitQuery) {
            CommitQuery a=(CommitQuery)action;if(a.generation!=s.getQueryGeneration()||!Objects.equals(a.text,s.getDiscovery().getQueryText()))return s;
            b.discovery=new DiscoveryState(s.getDiscovery().getQueryText(),a.text,s.getDiscovery().getAppliedFilters(),s.getDiscovery().getDraftFilters());
        } else if(action instanceof ClearQuery || action instanceof ClearAllDiscovery) {
            b.queryGeneration=s.getQueryGeneration()+1;b.discovery=new DiscoveryState("","",action instanceof ClearAllDiscovery?FilterCriteria.empty():s.getDiscovery().getAppliedFilters(),s.getDiscovery().getDraftFilters());
        } else if(action instanceof OpenFilter) {
            if(s.getPresentation().isPureMap())return s;
            b.discovery=discovery(s,s.getDiscovery().getAppliedFilters(),s.getDiscovery().getAppliedFilters());b.sheet=temporary(s,SheetContext.FILTER);
        } else if(action instanceof EditDraft || action instanceof ClearDraft) {
            if(s.getDiscovery().getDraftFilters()==null)return s;
            FilterCriteria f=action instanceof ClearDraft?FilterCriteria.empty():((EditDraft)action).filters;
            if(!validFilters(s,f))return feedback(s,id,FeedbackCode.INVALID_FILTER,null);
            b.discovery=discovery(s,s.getDiscovery().getAppliedFilters(),f);
        } else if(action instanceof ApplyFilter || action instanceof DismissFilter) {
            if(s.getDiscovery().getDraftFilters()==null)return s;
            b.discovery=discovery(s,action instanceof ApplyFilter?s.getDiscovery().getDraftFilters():s.getDiscovery().getAppliedFilters(),null);b.sheet=restore(s);
        } else if(action instanceof ClearAppliedFilters) {
            b.discovery=discovery(s,FilterCriteria.empty(),s.getDiscovery().getDraftFilters());
        } else if(action instanceof SetQuickZoneFilter) {
            if(s.getSheet().getContext()==SheetContext.FILTER||s.getSheet().getContext()==SheetContext.LEGEND||s.getSheet().getContext()==SheetContext.ROUTE_PLANNER||s.getSheet().getContext()==SheetContext.ROUTE_OVERVIEW)return s;
            String zone=((SetQuickZoneFilter)action).zoneId;
            if(zone!=null&&!s.getEventData().getFloorPlan().getZonesById().containsKey(zone))return feedback(s,id,FeedbackCode.INVALID_FILTER,null);
            FilterCriteria f=s.getDiscovery().getAppliedFilters();b.discovery=discovery(s,new FilterCriteria(zone==null?Collections.emptySet():Collections.singleton(zone),f.getTypes(),f.getStatuses()),s.getDiscovery().getDraftFilters());
        } else if(action instanceof TapPlace || action instanceof Locate || action instanceof ClearFocus) {
            String placeId=action instanceof TapPlace?((TapPlace)action).id:action instanceof Locate?((Locate)action).id:null;
            if(placeId!=null&&place(s,placeId)==null)return feedback(s,id,FeedbackCode.INVALID_PLACE,placeId);
            if(s.getSheet().getContext()==SheetContext.LEGEND&&!(action instanceof Locate)&&!s.getPresentation().isPureMap()){
                if(placeId==null||Objects.equals(placeId,s.getSheet().getFocusedPlaceId()))b.sheet=new BottomSheetState(SheetContext.LEGEND,s.getSheet().getHeight(),s.getSheet().getTab(),null,withoutFocus(s.getSheet().getPreviousContext()));
                else b.sheet=new BottomSheetState(SheetContext.PLACE_EXPLORER,SheetHeight.COLLAPSED,SheetTab.INFO,placeId,null);
                deriveSheet(b);return b.build();
            }
            if(!s.getPresentation().isPureMap()&&s.getSheet().getContext()!=SheetContext.PLACE_EXPLORER&&s.getSheet().getContext()!=SheetContext.NONE&&!(action instanceof Locate))return s;
            if(action instanceof TapPlace&&!s.getPresentation().isPureMap()&&Objects.equals(placeId,s.getSheet().getFocusedPlaceId()))placeId=null;
            if((action instanceof Locate||s.getPresentation().isPureMap())&&s.getDiscovery().getDraftFilters()!=null)b.discovery=discovery(s,s.getDiscovery().getAppliedFilters(),null);
            if(placeId==null)b.sheet=new BottomSheetState(SheetContext.NONE,SheetHeight.HIDDEN,s.getSheet().getTab(),null,null);
            else {
                b.presentation=new MapPresentationState(s.getPresentation().getDisplayMode(),false);
                SheetHeight height=s.getSheet().getContext()==SheetContext.PLACE_EXPLORER&&s.getSheet().getHeight()==SheetHeight.EXPANDED?SheetHeight.EXPANDED:SheetHeight.COLLAPSED;
                b.sheet=new BottomSheetState(SheetContext.PLACE_EXPLORER,height,s.getSheet().getTab(),placeId,null);
                if(action instanceof Locate)b.viewportCommand=new ViewportCommand(id,ViewportCommand.Kind.FOCUS,placeId,null);
            }
        } else if(action instanceof SetMapDisplayMode) {
            MapDisplayMode mode=((SetMapDisplayMode)action).mode;if(mode==null)return feedback(s,id,FeedbackCode.INVALID_ACTION,null);if(mode==s.getPresentation().getDisplayMode())return s;b.presentation=new MapPresentationState(mode,s.getPresentation().isPureMap());
        } else if(action instanceof TogglePureMap) {
            boolean pure=!s.getPresentation().isPureMap();b.presentation=new MapPresentationState(s.getPresentation().getDisplayMode(),pure);
            if(pure)b.sheet=new BottomSheetState(s.getSheet().getContext(),SheetHeight.HIDDEN,s.getSheet().getTab(),s.getSheet().getFocusedPlaceId(),s.getSheet().snapshot());else b.sheet=restore(s);
        } else if(action instanceof CommitViewport) {
            CommitViewport a=(CommitViewport)action;try{b.viewport=new MapViewportState(a.zoom,a.center);}catch(IllegalArgumentException e){return feedback(s,id,FeedbackCode.INVALID_VIEWPORT,null);}
        } else if(action instanceof ZoomViewport) {
            double factor=((ZoomViewport)action).factor;
            if(!Double.isFinite(factor)||factor<=0)return feedback(s,id,FeedbackCode.INVALID_VIEWPORT,null);
            b.viewport=new MapViewportState(Math.max(.8,Math.min(8,s.getViewport().getRelativeZoom()*factor)),s.getViewport().getWorldCenter());
            b.viewportCommand=new ViewportCommand(id,ViewportCommand.Kind.ZOOM,null,null);
        } else if(action instanceof ResetViewport) {
            b.viewport=fit(s.getEventData());b.viewportCommand=new ViewportCommand(id,ViewportCommand.Kind.RESET,null,null);
        } else if(action instanceof SetSheetHeight) {
            SheetHeight height=((SetSheetHeight)action).height;if(height==null)return feedback(s,id,FeedbackCode.INVALID_ACTION,null);
            if(s.getPresentation().isPureMap())return s;
            if(s.getSheet().getContext()==SheetContext.NONE){
                if(height!=SheetHeight.COLLAPSED&&height!=SheetHeight.EXPANDED)return s;
                if(!s.getVisitor().getSelectedIds().isEmpty())b.sheet=new BottomSheetState(SheetContext.PLACE_EXPLORER,height,SheetTab.SELECTED,null,null);
                else if(s.getRoute().getActiveRoute()!=null)b.sheet=new BottomSheetState(SheetContext.ROUTE_OVERVIEW,height,SheetTab.INFO,null,null);
                else return s;
                deriveSheet(b);return b.build();
            }
            if(height==SheetHeight.HIDDEN||height==SheetHeight.MINI){b.sheet=restore(s);if(s.getSheet().getContext()==SheetContext.FILTER)b.discovery=discovery(s,s.getDiscovery().getAppliedFilters(),null);}else b.sheet=new BottomSheetState(s.getSheet().getContext(),height,s.getSheet().getTab(),s.getSheet().getFocusedPlaceId(),s.getSheet().getPreviousContext());
        } else if(action instanceof SetSheetTab) {
            SheetTab tab=((SetSheetTab)action).tab;if(tab==null)return feedback(s,id,FeedbackCode.INVALID_ACTION,null);b.sheet=new BottomSheetState(s.getSheet().getContext(),s.getSheet().getHeight(),tab,s.getSheet().getFocusedPlaceId(),s.getSheet().getPreviousContext());
        } else if(action instanceof ShowLegend) {
            if(s.getPresentation().isPureMap())return s;if(s.getSheet().getContext()==SheetContext.FILTER)b.discovery=discovery(s,s.getDiscovery().getAppliedFilters(),null);b.sheet=temporary(s,SheetContext.LEGEND);
        } else if(action instanceof DismissContext || action instanceof RestoreContext || action instanceof Back) {
            if(action instanceof Back&&s.getPresentation().isPureMap()){b.presentation=new MapPresentationState(s.getPresentation().getDisplayMode(),false);b.sheet=restore(s);}
            else if(action instanceof Back&&s.getSheet().getHeight()==SheetHeight.EXPANDED)b.sheet=new BottomSheetState(s.getSheet().getContext(),SheetHeight.COLLAPSED,s.getSheet().getTab(),s.getSheet().getFocusedPlaceId(),s.getSheet().getPreviousContext());
            else {if(s.getSheet().getContext()==SheetContext.FILTER)b.discovery=discovery(s,s.getDiscovery().getAppliedFilters(),null);b.sheet=restore(s);}
        } else if(action instanceof OpenRoutePlanner || action instanceof ShowRouteOverview || action instanceof ShowSelected) {
            if(s.getPresentation().isPureMap())return s;
            if(action instanceof ShowRouteOverview&&s.getRoute().getActiveRoute()==null)return feedback(s,id,FeedbackCode.INVALID_ACTION,null);
            if(s.getSheet().getContext()==SheetContext.FILTER)b.discovery=discovery(s,s.getDiscovery().getAppliedFilters(),null);
            if(action instanceof ShowSelected)b.sheet=new BottomSheetState(SheetContext.PLACE_EXPLORER,SheetHeight.COLLAPSED,SheetTab.SELECTED,null,null);
            else b.sheet=temporary(s,action instanceof OpenRoutePlanner?SheetContext.ROUTE_PLANNER:SheetContext.ROUTE_OVERVIEW);
        } else if(action instanceof EditRouteDraft) {
            RouteDraft draft=((EditRouteDraft)action).draft;if(draft==null)return feedback(s,id,FeedbackCode.INVALID_ACTION,null);
            RouteError error=routeGuard(s,draft,false);if(error!=null){b.route=new RouteState(s.getRoute().getDraft(),s.getRoute().getActiveRoute(),RouteStatus.ERROR,error,s.getRoute().getRequestRevision());}
            else b.route=new RouteState(draft,s.getRoute().getActiveRoute(),RouteStatus.IDLE,null,s.getRoute().getRequestRevision()+1);
        } else if(action instanceof CalculateRoute) {
            RouteError error=routeGuard(s,s.getRoute().getDraft(),true);
            b.route=new RouteState(s.getRoute().getDraft(),s.getRoute().getActiveRoute(),error==null?RouteStatus.CALCULATING:RouteStatus.ERROR,error,s.getRoute().getRequestRevision()+1);
        } else if(action instanceof RouteCompleted) {
            RouteResult result=((RouteCompleted)action).result;
            if(result==null||!currentRoute(s,result.getRequest().getRequestRevision(),result.getRequest().getDatasetRevision()))return s;
            RouteRequest request=result.getRequest();if(!Objects.equals(request.getOriginId(),s.getRoute().getDraft().getOriginId())||!request.getOrderedStopIds().equals(s.getRoute().getDraft().getOrderedStopIds()))return s;
            for(int i=0;i<result.getChosenAccessIds().size();i++){AccessPoint a=s.getEventData().getNavigationGraph().getAccessPointsById().get(result.getChosenAccessIds().get(i));String expected=i==0?request.getOriginId():request.getOrderedStopIds().get(i-1);if(a==null||!a.getPlaceId().equals(expected))return feedback(s,id,FeedbackCode.INVALID_ACTION,null);}
            b.route=new RouteState(s.getRoute().getDraft(),result,RouteStatus.SUCCESS,null,s.getRoute().getRequestRevision());b.viewportCommand=new ViewportCommand(id,ViewportCommand.Kind.FIT_ROUTE,null,s.getRoute().getRequestRevision());
            if(s.getSheet().getContext()==SheetContext.ROUTE_PLANNER)b.sheet=new BottomSheetState(SheetContext.ROUTE_OVERVIEW,s.getSheet().getHeight(),SheetTab.INFO,null,s.getSheet().getPreviousContext());
        } else if(action instanceof RouteFailed) {
            RouteFailed a=(RouteFailed)action;if(!currentRoute(s,a.requestRevision,a.datasetRevision))return s;
            b.route=new RouteState(s.getRoute().getDraft(),s.getRoute().getActiveRoute(),a.error.getCode()==RouteError.Code.NO_PATH?RouteStatus.NO_PATH:RouteStatus.ERROR,a.error,s.getRoute().getRequestRevision());
        } else if(action instanceof RequestEndRoute) {
            if(s.getRoute().getActiveRoute()==null&&s.getRoute().getStatus()!=RouteStatus.CALCULATING)return s;b.pendingConfirmation=new PendingConfirmation(id,PendingConfirmation.Kind.END_ROUTE,null);
        } else if(action instanceof EndRoute) {
            if(s.getPendingConfirmation()==null||s.getPendingConfirmation().getKind()!=PendingConfirmation.Kind.END_ROUTE||s.getPendingConfirmation().getToken()!=((EndRoute)action).token)return feedback(s,id,FeedbackCode.STALE_CONFIRMATION,null);
            b.pendingConfirmation=null;b.route=new RouteState(RouteDraft.empty(),null,RouteStatus.IDLE,null,s.getRoute().getRequestRevision()+1);
            if(s.getViewportCommand()!=null&&s.getViewportCommand().getKind()==ViewportCommand.Kind.FIT_ROUTE)b.viewportCommand=null;
        } else return feedback(s,id,FeedbackCode.INVALID_ACTION,null);
        if(b.viewportCommand!=null&&b.viewportCommand.getKind()==ViewportCommand.Kind.FOCUS&&!Objects.equals(b.viewportCommand.getPlaceId(),b.sheet.getFocusedPlaceId()))b.viewportCommand=null;
        if(b.route.getRequestRevision()!=s.getRoute().getRequestRevision()&&b.viewportCommand!=null&&b.viewportCommand.getKind()==ViewportCommand.Kind.FIT_ROUTE)b.viewportCommand=null;
        deriveSheet(b);
        return b.build();
    }

    private static EventUiState feedback(EventUiState s,long id,FeedbackCode code,String placeId){EventUiState.Builder b=s.edit();b.revision=id;b.feedback=new UiFeedback(id,code,placeId,null);return b.build();}
    private static VisitorState visitor(Set<String> selected,Map<String,RegistrationStatus> statuses){return new VisitorState(selected,Collections.emptySet(),statuses);}
    private static Place place(EventUiState s,String id){return s.getEventData()==null?null:s.getEventData().getFloorPlan().getPlacesById().get(id);}
    /** Read-only access to the exact AddSelection guard; UI must still dispatch the action. */
    public FeedbackCode addSelectionError(EventUiState state,String placeId){
        if(state.getEventData()==null)return FeedbackCode.NOT_READY;
        return selectionError(state,place(state,placeId),true);
    }
    private FeedbackCode selectionError(EventUiState s,Place p,boolean filter){if(p==null)return FeedbackCode.INVALID_PLACE;if(!p.getCapabilities().isSelectable())return FeedbackCode.NOT_SELECTABLE;if(s.getVisitor().status(p.getId())==RegistrationStatus.REGISTERED)return FeedbackCode.ALREADY_REGISTERED;if(p.getCapabilities().isRegistrable()&&availability.resolve(p,s.getVisitor().status(p.getId()))!=AvailabilityStatus.AVAILABLE)return FeedbackCode.NO_SLOTS;if(filter&&s.getVisitor().getSelectedIds().contains(p.getId()))return FeedbackCode.ALREADY_SELECTED;if(filter&&!projection.discover(s,false).getMatchedIds().contains(p.getId()))return FeedbackCode.OUTSIDE_FILTER;return null;}
    private static UndoState touch(UndoState u,String id){return u==null?null:u.touch(id);}
    private static boolean validUndo(UndoState u,long token,long now){return u!=null&&u.getToken()==token&&now<u.getExpiresAt();}
    private static DiscoveryState discovery(EventUiState s,FilterCriteria applied,FilterCriteria draft){return new DiscoveryState(s.getDiscovery().getQueryText(),s.getDiscovery().getAppliedQuery(),applied,draft);}
    private static boolean validFilters(EventUiState s,FilterCriteria f){return f!=null&&s.getEventData().getFloorPlan().getZonesById().keySet().containsAll(f.getZoneIds());}
    private static MapViewportState fit(EventData data){BoundingBox box=data.getFloorPlan().getBoundary().getBounds();return new MapViewportState(1,new WorldPoint((box.getMinX()+box.getMaxX())/2,(box.getMinY()+box.getMaxY())/2));}
    private static SheetContextSnapshot withoutFocus(SheetContextSnapshot snapshot){
        if(snapshot==null)return null;
        boolean emptyInfo=snapshot.getContext()==SheetContext.PLACE_EXPLORER&&snapshot.getTab()==SheetTab.INFO;
        return new SheetContextSnapshot(emptyInfo?SheetContext.NONE:snapshot.getContext(),emptyInfo?SheetHeight.HIDDEN:snapshot.getHeight(),snapshot.getTab(),null,withoutFocus(snapshot.getPreviousContext()));
    }
    private static BottomSheetState temporary(EventUiState s,SheetContext context){SheetContextSnapshot previous=s.getSheet().getContext()==SheetContext.FILTER||s.getSheet().getContext()==SheetContext.LEGEND?s.getSheet().getPreviousContext():s.getSheet().snapshot();return new BottomSheetState(context,SheetHeight.COLLAPSED,s.getSheet().getTab(),context==SheetContext.LEGEND?s.getSheet().getFocusedPlaceId():null,previous);}
    private static BottomSheetState restore(EventUiState s){return restore(s.getEventData(),s.getRoute(),s.getDiscovery(),s.getSheet().getPreviousContext());}
    private static BottomSheetState restore(EventData data,RouteState route,DiscoveryState discovery,SheetContextSnapshot p){
        while(p!=null){
            boolean valid=(p.getContext()!=SheetContext.ROUTE_OVERVIEW||route.getActiveRoute()!=null)
                    &&(p.getContext()!=SheetContext.FILTER||discovery.getDraftFilters()!=null)
                    &&(p.getFocusedPlaceId()==null||data!=null&&data.getFloorPlan().getPlacesById().containsKey(p.getFocusedPlaceId()));
            if(valid){if(p.getContext()==SheetContext.NONE)return BottomSheetState.empty();return new BottomSheetState(p.getContext(),p.getHeight(),p.getTab(),p.getFocusedPlaceId(),p.getPreviousContext());}
            p=p.getPreviousContext();
        }
        return BottomSheetState.empty();
    }
    private static void deriveSheet(EventUiState.Builder b){
        BottomSheetState sh=b.sheet;
        if(sh.getContext()==SheetContext.ROUTE_OVERVIEW&&b.route.getActiveRoute()==null){b.sheet=restore(b.eventData,b.route,b.discovery,sh.getPreviousContext());sh=b.sheet;}
        if(b.eventData==null||b.presentation.isPureMap()){
            if(sh.getHeight()!=SheetHeight.HIDDEN)b.sheet=new BottomSheetState(sh.getContext(),SheetHeight.HIDDEN,sh.getTab(),sh.getFocusedPlaceId(),sh.getPreviousContext());
        } else if(sh.getContext()==SheetContext.NONE){
            SheetHeight height=!b.visitor.getSelectedIds().isEmpty()||b.route.getActiveRoute()!=null?SheetHeight.MINI:SheetHeight.HIDDEN;
            if(height!=sh.getHeight())b.sheet=new BottomSheetState(SheetContext.NONE,height,sh.getTab(),null,sh.getPreviousContext());
        }
    }
    private static boolean currentRoute(EventUiState s,long revision,String dataset){return s.getRoute().getStatus()==RouteStatus.CALCULATING&&s.getRoute().getRequestRevision()==revision&&s.getEventData().getMetadata().getRevision().equals(dataset);}
    private static RouteError routeGuard(EventUiState s,RouteDraft draft,boolean calculate){if(draft.getOrderedStopIds().size()>RoutingEngine.MAX_STOPS)return new RouteError(RouteError.Code.TOO_MANY_STOPS,"Choose at most three stops, excluding origin");if(draft.getOriginId()==null&&calculate)return new RouteError(RouteError.Code.ORIGIN_REQUIRED,"Choose origin");if(draft.getOrderedStopIds().isEmpty()&&calculate)return new RouteError(RouteError.Code.DESTINATION_REQUIRED,"Choose destination");List<String> ids=new ArrayList<>(draft.getOrderedStopIds());if(draft.getOriginId()!=null)ids.add(draft.getOriginId());for(String id:ids){Place p=place(s,id);if(p==null)return new RouteError(RouteError.Code.INVALID_PLACE,"Unknown place");if(!p.getCapabilities().isNavigable())return new RouteError(RouteError.Code.NOT_NAVIGABLE,"Place is not navigable");if(p.getAccessPointIds().isEmpty())return new RouteError(RouteError.Code.NO_ACCESS_POINT,"Place has no access");}return null;}
}
