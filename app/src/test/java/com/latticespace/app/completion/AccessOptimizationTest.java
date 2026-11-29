package com.latticespace.app.completion;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.spatial.WalkwayType;
import com.latticespace.app.domain.service.*;
public class AccessOptimizationTest {
 private GraphNode node(String id,double x,double y){return new GraphNode(id,new WorldPoint(x,y),Collections.singleton(NodeRole.ACCESS));}
 private GraphEdge edge(String id,GraphNode a,GraphNode b){Polyline p=new Polyline(Arrays.asList(a.getPoint(),b.getPoint()));return new GraphEdge(id,a.getId(),b.getId(),WalkwayType.MAIN_WALKWAY,p,p.length(),true);}
 private AccessPoint door(String id,String place,GraphNode n){return new AccessPoint(id,place,n.getPoint(),n.getId(),"acc_"+id.substring(4),new Polyline(Arrays.asList(n.getPoint(),n.getPoint())),0);}
 @Test public void globalOptimizationBeatsNearestDoorGreedyAndKeepsSameIntermediateDoor()throws Exception {
  GraphNode o=node("nod_0001",0,0),a=node("nod_0002",1,0),b=node("nod_0003",0,2),z=node("nod_0004",0,3);Map<String,GraphNode> nodes=new LinkedHashMap<>();for(GraphNode n:Arrays.asList(o,a,b,z))nodes.put(n.getId(),n);Map<String,GraphEdge> edges=new LinkedHashMap<>();for(GraphEdge e:Arrays.asList(edge("edg_0001",o,a),edge("edg_0002",o,b),edge("edg_0003",b,z)))edges.put(e.getId(),e);AccessPoint origin=door("ent_0001","plc_0001",o),near=door("ent_0002","plc_0002",a),far=door("ent_0003","plc_0002",b),end=door("ent_0004","plc_0003",z);Map<String,AccessPoint> access=new LinkedHashMap<>();for(AccessPoint d:Arrays.asList(origin,near,far,end))access.put(d.getId(),d);NavigationGraph graph=new NavigationGraph("flr_0001",nodes,edges,access);DijkstraSolver solver=new DijkstraSolver(graph);List<AccessPoint> chosen=new AccessPointOptimizer().choose(Arrays.asList(Collections.singletonList(origin),Arrays.asList(near,far),Collections.singletonList(end)),solver);assertEquals(far,chosen.get(1));RouteResult r=new RouteAssembler().assemble(new RouteRequest("plc_0001",Arrays.asList("plc_0002","plc_0003"),1,"v1"),chosen,solver);assertEquals(3,r.getTotalDistance(),1e-9);assertEquals(r.getLegs().get(0).getToAccessId(),r.getLegs().get(1).getFromAccessId());
 }
 @Test public void optimizerRejectsDisconnectedLeg()throws Exception {GraphNode a=node("nod_0001",0,0),b=node("nod_0002",1,0);Map<String,GraphNode> nodes=new LinkedHashMap<>();nodes.put(a.getId(),a);nodes.put(b.getId(),b);try{new AccessPointOptimizer().choose(Arrays.asList(Collections.singletonList(door("ent_0001","plc_0001",a)),Collections.singletonList(door("ent_0002","plc_0002",b))),new DijkstraSolver(new NavigationGraph("flr_0001",nodes,Collections.emptyMap(),Collections.emptyMap())));fail();}catch(RoutingEngine.Failure failure){assertEquals(RouteError.Code.NO_PATH,failure.getError().getCode());}}
}
