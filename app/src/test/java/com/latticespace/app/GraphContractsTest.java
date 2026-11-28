package com.latticespace.app;
import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.spatial.WalkwayType;
import com.latticespace.app.domain.model.geometry.*;
public class GraphContractsTest {
 private GraphNode node(String id,double x) { return new GraphNode(id,new WorldPoint(x,0),EnumSet.of(NodeRole.ACCESS)); }
 private GraphEdge edge(String id,String from,String to,double length) { return new GraphEdge(id,from,to,WalkwayType.MAIN_WALKWAY,new Polyline(Arrays.asList(new WorldPoint(0,0),new WorldPoint(length,0))),length,true); }
 @Test public void adjacencyBothDirectionsAndCopies() {
  Map<String,GraphNode> nodes=new LinkedHashMap<>();nodes.put("nod_0001",node("nod_0001",0));nodes.put("nod_0002",node("nod_0002",2));
  Map<String,GraphEdge> edges=new LinkedHashMap<>();edges.put("edg_0001",edge("edg_0001","nod_0001","nod_0002",2));
  NavigationGraph graph=new NavigationGraph("flr_0001",nodes,edges,Collections.emptyMap());nodes.clear();edges.clear();
  assertEquals(1,graph.getAdjacency().get("nod_0001").size());assertEquals(1,graph.getAdjacency().get("nod_0002").size());
  assertThrows(UnsupportedOperationException.class,()->graph.getAdjacency().get("nod_0001").clear());
 }
 @Test public void missingReferencesAndDuplicatePhysicalEdgesFail() {
  Map<String,GraphNode> nodes=new LinkedHashMap<>();nodes.put("nod_0001",node("nod_0001",0));
  assertThrows(IllegalArgumentException.class,()->new NavigationGraph("flr_0001",nodes,Collections.singletonMap("edg_0001",edge("edg_0001","nod_0001","nod_0002",2)),Collections.emptyMap()));
  nodes.put("nod_0002",node("nod_0002",2));Map<String,GraphEdge> edges=new LinkedHashMap<>();edges.put("edg_0001",edge("edg_0001","nod_0001","nod_0002",2));edges.put("edg_0002",edge("edg_0002","nod_0001","nod_0002",2));
  assertThrows(IllegalArgumentException.class,()->new NavigationGraph("flr_0001",nodes,edges,Collections.emptyMap()));
 }
 @Test public void edgeWeightMustMatchGeometry() {assertThrows(IllegalArgumentException.class,()->new GraphEdge("edg_0001","nod_0001","nod_0002",WalkwayType.MAIN_WALKWAY,new Polyline(Arrays.asList(new WorldPoint(0,0),new WorldPoint(2,0))),3,true));}

 @Test public void legitimateParallelPathsRemainDistinct() {
  Map<String,GraphNode> nodes=new LinkedHashMap<>();nodes.put("nod_0001",node("nod_0001",0));nodes.put("nod_0002",node("nod_0002",2));
  Map<String,GraphEdge> edges=new LinkedHashMap<>();edges.put("edg_0001",edge("edg_0001","nod_0001","nod_0002",2));Polyline detour=new Polyline(Arrays.asList(new WorldPoint(0,0),new WorldPoint(1,1),new WorldPoint(2,0)));edges.put("edg_0002",new GraphEdge("edg_0002","nod_0001","nod_0002",WalkwayType.MAIN_WALKWAY,detour,detour.length(),true));
  NavigationGraph g=new NavigationGraph("flr_0001",nodes,edges,Collections.emptyMap());assertEquals(2,g.getAdjacency().get("nod_0001").size());assertEquals(3,g.getEdgesById().get("edg_0002").getGeometry().getPoints().size());
 }
}
