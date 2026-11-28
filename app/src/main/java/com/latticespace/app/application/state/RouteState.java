package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class RouteState {
    private final RouteDraft draft;
    private final RouteResult activeRoute;
    private final RouteStatus status;
    private final RouteError error;
    private final long requestRevision;
    public RouteState(RouteDraft draft, RouteResult activeRoute, RouteStatus status, RouteError error, long requestRevision) {
        this.draft = draft;
        this.activeRoute = activeRoute;
        this.status = status;
        this.error = error;
        this.requestRevision = requestRevision;
        ModelChecks.present(draft,"draft");ModelChecks.present(status,"status");ModelChecks.require(requestRevision>=0,"Negative route revision");ModelChecks.require(status!=RouteStatus.SUCCESS||activeRoute!=null,"Success requires route");
    }
    public RouteDraft getDraft() { return draft; }
    public RouteResult getActiveRoute() { return activeRoute; }
    public RouteStatus getStatus() { return status; }
    public RouteError getError() { return error; }
    public long getRequestRevision() { return requestRevision; }
public static RouteState empty(){return new RouteState(RouteDraft.empty(),null,RouteStatus.IDLE,null,0);}
}
