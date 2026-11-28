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

public final class AccessPoint  {
    private final String id;
    private final String placeId;
    private final WorldPoint point;
    private final String accessNodeId;
    private final String connectorId;
    private final Polyline connector;
    private final double length;
    public AccessPoint(String id, String placeId, WorldPoint point, String accessNodeId, String connectorId, Polyline connector, double length) {
        this.id = ModelChecks.id(id,"ent");
        this.placeId = ModelChecks.id(placeId,"plc");
        this.point = ModelChecks.present(point,"point");
        this.accessNodeId = ModelChecks.id(accessNodeId,"nod");
        this.connectorId = ModelChecks.id(connectorId,"acc");
        this.connector = ModelChecks.present(connector,"connector");
        this.length = ModelChecks.finite(length);
ModelChecks.require(length>=0&&Math.abs(length-connector.length())<=1e-6&&GeometryMath.distance(point,connector.getPoints().get(0))<=1e-6,"Invalid connector");
    }
    public String getId() { return id; }
    public String getPlaceId() { return placeId; }
    public WorldPoint getPoint() { return point; }
    public String getAccessNodeId() { return accessNodeId; }
    public String getConnectorId() { return connectorId; }
    public Polyline getConnector() { return connector; }
    public double getLength() { return length; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;AccessPoint value=(AccessPoint)other;return (( AccessPoint) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
