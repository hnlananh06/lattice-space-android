package com.latticespace.app.domain.service;

import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.navigation.*;
import java.util.*;

/** Joins validated connector and edge polylines; never invents a straight-line shortcut. */
public final class RouteAssembler {
    public RouteResult assemble(RouteRequest request,List<AccessPoint> access,DijkstraSolver solver){
        List<RouteLeg> legs=new ArrayList<>();List<WorldPoint> whole=new ArrayList<>();List<String> chosen=new ArrayList<>();double total=0;
        for(AccessPoint a:access)chosen.add(a.getId());
        for(int i=1;i<access.size();i++){
            AccessPoint from=access.get(i-1),to=access.get(i);List<WorldPoint> points=new ArrayList<>();append(points,from.getConnector().getPoints(),false);String node=from.getAccessNodeId();List<String> edgeIds=new ArrayList<>();
            for(GraphEdge edge:solver.from(node).pathTo(to.getAccessNodeId())){
                boolean reverse=!node.equals(edge.getFromNodeId());append(points,edge.getGeometry().getPoints(),reverse);edgeIds.add(edge.getId());node=reverse?edge.getFromNodeId():edge.getToNodeId();
            }
            if(!node.equals(to.getAccessNodeId()))throw new IllegalStateException("Disconnected assembly");
            append(points,to.getConnector().getPoints(),true);Polyline line=polyline(points);double distance=line.length();
            legs.add(new RouteLeg(from.getPlaceId(),to.getPlaceId(),from.getId(),to.getId(),edgeIds,line,distance));append(whole,line.getPoints(),false);total+=distance;
        }
        return new RouteResult(request,chosen,legs,polyline(whole),total,true);
    }
    private static Polyline polyline(List<WorldPoint> points){if(points.size()==1)points.add(points.get(0));return new Polyline(points);}
    private static void append(List<WorldPoint> target,List<WorldPoint> source,boolean reverse){
        if(!target.isEmpty()&&!target.get(target.size()-1).equals(source.get(reverse?source.size()-1:0)))throw new IllegalStateException("Discontinuous geometry");
        for(int j=0;j<source.size();j++){WorldPoint p=source.get(reverse?source.size()-1-j:j);if(target.isEmpty()||!target.get(target.size()-1).equals(p))target.add(p);}
    }
}
