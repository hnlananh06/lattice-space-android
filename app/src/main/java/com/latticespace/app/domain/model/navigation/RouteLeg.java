package com.latticespace.app.domain.model.navigation;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class RouteLeg {
    private final String fromPlaceId;
    private final String toPlaceId;
    private final String fromAccessId;
    private final String toAccessId;
    private final List<String> orderedEdgeIds;
    private final Polyline polyline;
    private final double distance;
    public RouteLeg(String fromPlaceId, String toPlaceId, String fromAccessId, String toAccessId, List<String> orderedEdgeIds, Polyline polyline, double distance) {
        this.fromPlaceId = fromPlaceId;
        this.toPlaceId = toPlaceId;
        this.fromAccessId = fromAccessId;
        this.toAccessId = toAccessId;
        this.orderedEdgeIds = ModelChecks.list(orderedEdgeIds);
        this.polyline = polyline;
        this.distance = distance;
        ModelChecks.id(fromPlaceId,"plc");ModelChecks.id(toPlaceId,"plc");ModelChecks.require(!fromPlaceId.equals(toPlaceId),"Same endpoint");ModelChecks.id(fromAccessId,"ent");ModelChecks.id(toAccessId,"ent");for(String id:orderedEdgeIds)ModelChecks.id(id,"edg");ModelChecks.present(polyline,"polyline");ModelChecks.finite(distance);ModelChecks.require(distance>=0&&Math.abs(distance-polyline.length())<=1e-6,"Leg distance mismatch");
    }
    public String getFromPlaceId() { return fromPlaceId; }
    public String getToPlaceId() { return toPlaceId; }
    public String getFromAccessId() { return fromAccessId; }
    public String getToAccessId() { return toAccessId; }
    public List<String> getOrderedEdgeIds() { return orderedEdgeIds; }
    public Polyline getPolyline() { return polyline; }
    public double getDistance() { return distance; }

}
