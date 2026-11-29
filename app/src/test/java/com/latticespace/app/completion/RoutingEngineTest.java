package com.latticespace.app.completion;

import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.service.*;
import com.latticespace.app.t11.TestData;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class RoutingEngineTest {
    private final EventData data=TestData.data();
    private final NavigationGraph graph=data.getNavigationGraph();
    private List<Place> places(){List<Place> list=new ArrayList<>(data.getFloorPlan().getPlacesById().values());list.removeIf(p->!p.getCapabilities().isNavigable()||p.getAccessPointIds().isEmpty());return list;}
    // Independent Bellman-Ford oracle: no production shortest-path/optimizer code.
    private double distance(String from,String to){Map<String,Double> d=new HashMap<>();for(String n:graph.getNodesById().keySet())d.put(n,Double.POSITIVE_INFINITY);d.put(from,0d);for(int i=1;i<d.size();i++){boolean changed=false;for(GraphEdge e:graph.getEdgesById().values()){double a=d.get(e.getFromNodeId()),b=d.get(e.getToNodeId());if(a+e.getWeight()<b){d.put(e.getToNodeId(),a+e.getWeight());changed=true;}if(b+e.getWeight()<a){d.put(e.getFromNodeId(),b+e.getWeight());changed=true;}}if(!changed)break;}return d.get(to);}
    private double exhaustive(List<Place> stops,int index,AccessPoint previous,double cost){if(index==stops.size())return cost;double best=Double.POSITIVE_INFINITY;for(String id:stops.get(index).getAccessPointIds()){AccessPoint a=graph.getAccessPointsById().get(id);double leg=previous==null?0:previous.getLength()+distance(previous.getAccessNodeId(),a.getAccessNodeId())+a.getLength();best=Math.min(best,exhaustive(stops,index+1,a,cost+leg));}return best;}
    @Test public void actualMultiStopMatchesExhaustiveOracleAndPreservesIntermediateAccess() throws Exception {
        List<Place> p=places();List<Place> stops=Arrays.asList(p.get(0),p.get(p.size()/3),p.get(p.size()/2),p.get(p.size()-1));
        RouteRequest request=new RouteRequest(stops.get(0).getId(),Arrays.asList(stops.get(1).getId(),stops.get(2).getId(),stops.get(3).getId()),3,data.getMetadata().getRevision());
        RouteResult r=new RoutingEngine().calculate(data,request);
        assertEquals(exhaustive(stops,0,null,0),r.getTotalDistance(),1e-6);
        assertEquals(r.getTotalDistance(),r.getPolyline().length(),1e-6);assertEquals(3,r.getLegs().size());
        for(int i=1;i<r.getLegs().size();i++){RouteLeg a=r.getLegs().get(i-1),b=r.getLegs().get(i);assertEquals(a.getToAccessId(),b.getFromAccessId());assertEquals(a.getPolyline().getPoints().get(a.getPolyline().getPoints().size()-1),b.getPolyline().getPoints().get(0));}
    }
    @Test public void singleStopReverseTraversalUsesRealEdgesAndConnectors() throws Exception {
        List<Place> p=places();Place a=p.get(p.size()-1),b=p.get(0);RouteRequest q=new RouteRequest(a.getId(),Collections.singletonList(b.getId()),1,data.getMetadata().getRevision());RouteResult r=new RoutingEngine().calculate(data,q);
        assertEquals(exhaustive(Arrays.asList(a,b),0,null,0),r.getTotalDistance(),1e-6);
        RouteLeg leg=r.getLegs().get(0);AccessPoint from=graph.getAccessPointsById().get(leg.getFromAccessId()),to=graph.getAccessPointsById().get(leg.getToAccessId());
        assertEquals(from.getPoint(),leg.getPolyline().getPoints().get(0));assertEquals(to.getPoint(),leg.getPolyline().getPoints().get(leg.getPolyline().getPoints().size()-1));
        String node=from.getAccessNodeId();for(String id:leg.getOrderedEdgeIds()){GraphEdge e=graph.getEdgesById().get(id);assertNotNull(e);assertTrue(node.equals(e.getFromNodeId())||node.equals(e.getToNodeId()));node=node.equals(e.getFromNodeId())?e.getToNodeId():e.getFromNodeId();}assertEquals(to.getAccessNodeId(),node);
    }
    @Test public void equalCostResultsAreDeterministic() throws Exception {List<Place> p=places();RouteRequest q=new RouteRequest(p.get(0).getId(),Collections.singletonList(p.get(10).getId()),1,data.getMetadata().getRevision());RoutingEngine engine=new RoutingEngine();RouteResult a=engine.calculate(data,q),b=engine.calculate(data,q);assertEquals(a.getChosenAccessIds(),b.getChosenAccessIds());assertEquals(a.getPolyline(),b.getPolyline());}
    @Test public void staleDatasetIsTypedFailure() throws Exception {List<Place> p=places();try{new RoutingEngine().calculate(data,new RouteRequest(p.get(0).getId(),Collections.singletonList(p.get(1).getId()),1,"obsolete"));fail();}catch(RoutingEngine.Failure e){assertEquals(RouteError.Code.STALE_REQUEST,e.getError().getCode());}}
    @Test public void disconnectedGraphReturnsNoPathRatherThanPartialRoute(){Map<String,GraphNode> n=new LinkedHashMap<>();n.put("nod_0001",new GraphNode("nod_0001",new WorldPoint(0,0),Collections.singleton(NodeRole.ACCESS)));n.put("nod_0002",new GraphNode("nod_0002",new WorldPoint(1,0),Collections.singleton(NodeRole.ACCESS)));NavigationGraph g=new NavigationGraph("flr_0001",n,Collections.emptyMap(),Collections.emptyMap());assertEquals(Double.POSITIVE_INFINITY,new DijkstraSolver(g).from("nod_0001").distanceTo("nod_0002"),0);}
}
