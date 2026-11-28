package com.latticespace.app.domain.model.navigation;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class RouteRequest {
    private final String originId;
    private final List<String> orderedStopIds;
    private final long requestRevision;
    private final String datasetRevision;
    public RouteRequest(String originId, List<String> orderedStopIds, long requestRevision, String datasetRevision) {
        this.originId = originId;
        this.orderedStopIds = ModelChecks.list(orderedStopIds);
        this.requestRevision = requestRevision;
        this.datasetRevision = datasetRevision;
        new RouteDraft(originId,orderedStopIds);ModelChecks.id(originId,"plc");ModelChecks.require(!orderedStopIds.isEmpty()&&requestRevision>=0,"Empty route request");ModelChecks.text(datasetRevision);
    }
    public String getOriginId() { return originId; }
    public List<String> getOrderedStopIds() { return orderedStopIds; }
    public long getRequestRevision() { return requestRevision; }
    public String getDatasetRevision() { return datasetRevision; }

}
