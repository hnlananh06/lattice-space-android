package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class EventUiState {
    private final LoadStatus loadStatus;
    private final EventData eventData;
    private final VisitorState visitor;
    private final DiscoveryState discovery;
    private final MapViewportState viewport;
    private final MapPresentationState presentation;
    private final BottomSheetState sheet;
    private final RouteState route;
    private final PendingConfirmation pendingConfirmation;
    private final UiFeedback feedback;
    private final ViewportCommand viewportCommand;
    private final DataLoadException loadError;
    private final UndoState selectionUndo;
    private final UndoState favoriteUndo;
    private final long revision;
    private final long loadGeneration;
    private final long queryGeneration;
    private EventUiState(Builder b) {
        loadStatus=b.loadStatus;
        eventData=b.eventData;
        visitor=b.visitor;
        discovery=b.discovery;
        viewport=b.viewport;
        presentation=b.presentation;
        sheet=b.sheet;
        route=b.route;
        pendingConfirmation=b.pendingConfirmation;
        feedback=b.feedback;
        viewportCommand=b.viewportCommand;
        loadError=b.loadError;
        selectionUndo=b.selectionUndo;
        favoriteUndo=b.favoriteUndo;
        revision=b.revision;
        loadGeneration=b.loadGeneration;
        queryGeneration=b.queryGeneration;
        ModelChecks.present(loadStatus,"load status");ModelChecks.present(visitor,"visitor");ModelChecks.present(discovery,"discovery");ModelChecks.present(viewport,"viewport");ModelChecks.present(presentation,"presentation");ModelChecks.present(sheet,"sheet");ModelChecks.present(route,"route");ModelChecks.require(loadStatus!=LoadStatus.READY||eventData!=null,"READY requires validated dataset");ModelChecks.require(revision>=0&&loadGeneration>=0&&queryGeneration>=0,"Negative generation");
    }
    public static EventUiState initial(){return new Builder().build();}
    public Builder edit(){return new Builder(this);}
    public LoadStatus getLoadStatus(){return loadStatus;}
    public EventData getEventData(){return eventData;}
    public VisitorState getVisitor(){return visitor;}
    public DiscoveryState getDiscovery(){return discovery;}
    public MapViewportState getViewport(){return viewport;}
    public MapPresentationState getPresentation(){return presentation;}
    public BottomSheetState getSheet(){return sheet;}
    public RouteState getRoute(){return route;}
    public PendingConfirmation getPendingConfirmation(){return pendingConfirmation;}
    public UiFeedback getFeedback(){return feedback;}
    public ViewportCommand getViewportCommand(){return viewportCommand;}
    public DataLoadException getLoadError(){return loadError;}
    public UndoState getSelectionUndo(){return selectionUndo;}
    public UndoState getFavoriteUndo(){return favoriteUndo;}
    public long getRevision(){return revision;}
    public long getLoadGeneration(){return loadGeneration;}
    public long getQueryGeneration(){return queryGeneration;}
    /** Detached construction helper; built snapshots never retain the builder. */
    public static final class Builder {
        public LoadStatus loadStatus=LoadStatus.LOADING;
        public EventData eventData=null;
        public VisitorState visitor=VisitorState.empty();
        public DiscoveryState discovery=DiscoveryState.empty();
        public MapViewportState viewport=new MapViewportState(1,new WorldPoint(0,0));
        public MapPresentationState presentation=new MapPresentationState(MapDisplayMode.STATUS,false);
        public BottomSheetState sheet=BottomSheetState.empty();
        public RouteState route=RouteState.empty();
        public PendingConfirmation pendingConfirmation=null;
        public UiFeedback feedback=null;
        public ViewportCommand viewportCommand=null;
        public DataLoadException loadError=null;
        public UndoState selectionUndo=null;
        public UndoState favoriteUndo=null;
        public long revision=0;
        public long loadGeneration=0;
        public long queryGeneration=0;
        public Builder(){}
        public Builder(EventUiState s){
            loadStatus=s.loadStatus;
            eventData=s.eventData;
            visitor=s.visitor;
            discovery=s.discovery;
            viewport=s.viewport;
            presentation=s.presentation;
            sheet=s.sheet;
            route=s.route;
            pendingConfirmation=s.pendingConfirmation;
            feedback=s.feedback;
            viewportCommand=s.viewportCommand;
            loadError=s.loadError;
            selectionUndo=s.selectionUndo;
            favoriteUndo=s.favoriteUndo;
            revision=s.revision;
            loadGeneration=s.loadGeneration;
            queryGeneration=s.queryGeneration;
        }
        public EventUiState build(){return new EventUiState(this);}
    }
}
