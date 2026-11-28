package com.latticespace.app.domain.model.navigation;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class RouteResult {
    private final RouteRequest request;
    private final List<String> chosenAccessIds;
    private final List<RouteLeg> legs;
    private final Polyline polyline;
    private final double totalDistance;
    private final boolean estimated;
    public RouteResult(RouteRequest request, List<String> chosenAccessIds, List<RouteLeg> legs, Polyline polyline, double totalDistance, boolean estimated) {
        this.request = request;
        this.chosenAccessIds = ModelChecks.list(chosenAccessIds);
        this.legs = ModelChecks.list(legs);
        this.polyline = polyline;
        this.totalDistance = totalDistance;
        this.estimated = estimated;
        ModelChecks.present(request,"request");ModelChecks.present(polyline,"polyline");ModelChecks.finite(totalDistance);ModelChecks.require(estimated&&totalDistance>=0&&legs.size()==request.getOrderedStopIds().size()&&chosenAccessIds.size()==legs.size()+1,"Incomplete route");double sum=0;String from=request.getOriginId();List<WorldPoint> points=new ArrayList<>();for(int i=0;i<legs.size();i++){RouteLeg leg=legs.get(i);ModelChecks.require(leg.getFromPlaceId().equals(from)&&leg.getToPlaceId().equals(request.getOrderedStopIds().get(i))&&leg.getFromAccessId().equals(chosenAccessIds.get(i))&&leg.getToAccessId().equals(chosenAccessIds.get(i+1)),"Route leg join mismatch");if(!points.isEmpty())ModelChecks.require(points.get(points.size()-1).equals(leg.getPolyline().getPoints().get(0)),"Discontinuous route");for(WorldPoint point:leg.getPolyline().getPoints())if(points.isEmpty()||!points.get(points.size()-1).equals(point))points.add(point);sum+=leg.getDistance();from=leg.getToPlaceId();}List<WorldPoint> actual=new ArrayList<>();for(WorldPoint point:polyline.getPoints())if(actual.isEmpty()||!actual.get(actual.size()-1).equals(point))actual.add(point);ModelChecks.require(points.equals(actual)&&Math.abs(sum-totalDistance)<=1e-6&&Math.abs(polyline.length()-totalDistance)<=1e-6,"Route distance/geometry mismatch");
    }
    public RouteRequest getRequest() { return request; }
    public List<String> getChosenAccessIds() { return chosenAccessIds; }
    public List<RouteLeg> getLegs() { return legs; }
    public Polyline getPolyline() { return polyline; }
    public double getTotalDistance() { return totalDistance; }
    public boolean isEstimated() { return estimated; }

}
