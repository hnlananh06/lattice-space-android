package com.latticespace.app.domain.model.navigation;
import java.util.*;
import java.time.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.*;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.exhibitor.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;

public final class GraphEdge  {
    private final String id;
    private final String fromNodeId;
    private final String toNodeId;
    private final WalkwayType type;
    private final Polyline geometry;
    private final double weight;
    private final boolean bidirectional;
    public GraphEdge(String id, String fromNodeId, String toNodeId, WalkwayType type, Polyline geometry, double weight, boolean bidirectional) {
        this.id = ModelChecks.id(id,"edg");
        this.fromNodeId = ModelChecks.id(fromNodeId,"nod");
        this.toNodeId = ModelChecks.id(toNodeId,"nod");
        this.type = ModelChecks.present(type,"type");
        this.geometry = ModelChecks.present(geometry,"geometry");
        this.weight = ModelChecks.finite(weight);
        this.bidirectional = bidirectional;
ModelChecks.require(!fromNodeId.equals(toNodeId)&&weight>0&&bidirectional&&Math.abs(weight-geometry.length())<=1e-6,"Invalid edge endpoints/weight/direction");
    }
    public String getId() { return id; }
    public String getFromNodeId() { return fromNodeId; }
    public String getToNodeId() { return toNodeId; }
    public WalkwayType getType() { return type; }
    public Polyline getGeometry() { return geometry; }
    public double getWeight() { return weight; }
    public boolean isBidirectional() { return bidirectional; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;GraphEdge value=(GraphEdge)other;return (( GraphEdge) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
