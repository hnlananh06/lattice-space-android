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

public final class NavigationGraph  {
    private final String floorId;
    private final Map<String,GraphNode> nodesById;
    private final Map<String,GraphEdge> edgesById;
    private final Map<String,AccessPoint> accessPointsById;
    public NavigationGraph(String floorId, Map<String,GraphNode> nodesById, Map<String,GraphEdge> edgesById, Map<String,AccessPoint> accessPointsById) {
        this.floorId = ModelChecks.id(floorId,"flr");
        this.nodesById = ModelChecks.map(nodesById);
        this.edgesById = ModelChecks.map(edgesById);
        this.accessPointsById = ModelChecks.map(accessPointsById);
for(Map.Entry<String,GraphNode> n:this.nodesById.entrySet())ModelChecks.require(n.getKey().equals(n.getValue().getId()),"Node index key mismatch");
Map<String,List<GraphEdge>> adjacency=new LinkedHashMap<>();for(String id:this.nodesById.keySet())adjacency.put(id,new ArrayList<>());Set<String> physical=new HashSet<>();
for(Map.Entry<String,GraphEdge> row:this.edgesById.entrySet()){
 GraphEdge e=row.getValue();ModelChecks.require(row.getKey().equals(e.getId()),"Edge index key mismatch");GraphNode a=this.nodesById.get(e.getFromNodeId()),b=this.nodesById.get(e.getToNodeId());ModelChecks.require(a!=null&&b!=null,"Missing edge node");
 List<WorldPoint> pts=e.getGeometry().getPoints();ModelChecks.require(GeometryMath.distance(a.getPoint(),pts.get(0))<=1e-6&&GeometryMath.distance(b.getPoint(),pts.get(pts.size()-1))<=1e-6,"Edge geometry endpoints differ");
 String key=GeometryMath.physicalPathKey(pts);ModelChecks.require(physical.add(key),"Duplicate physical edge");adjacency.get(e.getFromNodeId()).add(e);adjacency.get(e.getToNodeId()).add(e);
}
Map<String,List<GraphEdge>> frozen=new LinkedHashMap<>();for(Map.Entry<String,List<GraphEdge>> row:adjacency.entrySet()){row.getValue().sort(Comparator.comparing(GraphEdge::getId));frozen.put(row.getKey(),ModelChecks.list(row.getValue()));}this.adjacency=ModelChecks.map(frozen);
Set<String> connectorIds=new HashSet<>();for(Map.Entry<String,AccessPoint> row:this.accessPointsById.entrySet()){AccessPoint a=row.getValue();ModelChecks.require(row.getKey().equals(a.getId())&&connectorIds.add(a.getConnectorId()),"Access index/connector identity mismatch");GraphNode n=this.nodesById.get(a.getAccessNodeId());List<WorldPoint> p=a.getConnector().getPoints();ModelChecks.require(n!=null&&GeometryMath.distance(n.getPoint(),p.get(p.size()-1))<=1e-6,"Invalid access node/connector endpoint");}
    }
    public String getFloorId() { return floorId; }
    public Map<String,GraphNode> getNodesById() { return nodesById; }
    public Map<String,GraphEdge> getEdgesById() { return edgesById; }
    public Map<String,AccessPoint> getAccessPointsById() { return accessPointsById; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;NavigationGraph value=(NavigationGraph)other;return Objects.equals(floorId, value.floorId) && Objects.equals(nodesById, value.nodesById) && Objects.equals(edgesById, value.edgesById) && Objects.equals(accessPointsById, value.accessPointsById); }
    @Override public int hashCode() { return Objects.hash(floorId, nodesById, edgesById, accessPointsById); }
private final Map<String,List<GraphEdge>> adjacency; public Map<String,List<GraphEdge>> getAdjacency(){return adjacency;}
}
