package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class ViewportCommand {
    private final long id;
    private final Kind kind;
    private final String placeId;
    private final Long routeRevision;
    public ViewportCommand(long id, Kind kind, String placeId, Long routeRevision) {
        this.id = id;
        this.kind = kind;
        this.placeId = placeId;
        this.routeRevision = routeRevision;
        ModelChecks.require(id>0,"Command ID");ModelChecks.present(kind,"kind");
    }
    public long getId() { return id; }
    public Kind getKind() { return kind; }
    public String getPlaceId() { return placeId; }
    public Long getRouteRevision() { return routeRevision; }
public enum Kind { FIT_INITIAL, RESET, FOCUS, FIT_ROUTE, ZOOM }
}
