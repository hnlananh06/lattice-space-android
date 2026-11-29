package com.latticespace.app.domain.service;

import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.spatial.Place;
import java.util.*;

/** Pure Java fixed-order routing. Work and caches live within one cancellable request. */
public final class RoutingEngine {
    public static final int MAX_STOPS=3;
    public static final class Failure extends Exception {
        private final RouteError error;
        public Failure(RouteError.Code code,String message){super(message);error=new RouteError(code,message);}
        public RouteError getError(){return error;}
    }
    public RouteResult calculate(EventData data,RouteRequest request) throws Failure {
        if(request.getOrderedStopIds().size()>MAX_STOPS)throw new Failure(RouteError.Code.TOO_MANY_STOPS,"Choose at most three stops, excluding origin");
        if(!data.getMetadata().getRevision().equals(request.getDatasetRevision()))throw new Failure(RouteError.Code.STALE_REQUEST,"Dataset revision changed");
        List<String> ids=new ArrayList<>();ids.add(request.getOriginId());ids.addAll(request.getOrderedStopIds());Set<String> unique=new HashSet<>();List<List<AccessPoint>> layers=new ArrayList<>();
        for(String id:ids){
            if(!unique.add(id))throw new Failure(id.equals(request.getOriginId())?RouteError.Code.ORIGIN_IS_DESTINATION:RouteError.Code.DUPLICATE_STOP,"Repeated stop");
            Place place=data.getFloorPlan().getPlacesById().get(id);if(place==null)throw new Failure(RouteError.Code.INVALID_PLACE,"Unknown place");
            if(!place.getCapabilities().isNavigable())throw new Failure(RouteError.Code.NOT_NAVIGABLE,"Place is not navigable");
            List<AccessPoint> access=new ArrayList<>();for(String key:place.getAccessPointIds()){AccessPoint a=data.getNavigationGraph().getAccessPointsById().get(key);if(a==null||!a.getPlaceId().equals(id))throw new Failure(RouteError.Code.INVALID_GRAPH,"Invalid access reference");access.add(a);}
            if(access.isEmpty())throw new Failure(RouteError.Code.NO_ACCESS_POINT,"Place has no access point");access.sort(Comparator.comparing(AccessPoint::getId));layers.add(access);
        }
        DijkstraSolver solver=new DijkstraSolver(data.getNavigationGraph());List<AccessPoint> chosen=new AccessPointOptimizer().choose(layers,solver);
        try{return new RouteAssembler().assemble(request,chosen,solver);}catch(IllegalStateException|IllegalArgumentException e){throw new Failure(RouteError.Code.INVALID_GRAPH,"Cannot assemble continuous route: "+e.getMessage());}
    }
}
