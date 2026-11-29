package com.latticespace.app.domain.service;

import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.spatial.*;

/** Pure Java spatial queries over one immutable FloorPlan. No visitor/filter or UI ownership. */
public final class HitTestEngine {
    private static final double EPS=1e-8;
    public enum Status { HIT, EMPTY, AMBIGUOUS }
    public static final class Result {
        private final Status status;private final String placeId;
        private Result(Status status,String placeId){this.status=status;this.placeId=placeId;}
        public Status getStatus(){return status;}
        public String getPlaceId(){return placeId;}
    }
    /** Screen-space distances supplied only for markers in the current rendered snapshot. */
    public static final class MarkerHit {
        final String id;final double distance,visibleRadius,touchRadius;
        public MarkerHit(String id,double distance,double visibleRadius,double touchRadius){
            this.id=ModelChecks.id(id,"plc");this.distance=ModelChecks.finite(distance);this.visibleRadius=ModelChecks.finite(visibleRadius);this.touchRadius=ModelChecks.finite(touchRadius);
            ModelChecks.require(distance>=0&&visibleRadius>0&&touchRadius>=visibleRadius,"Invalid marker hit radii");
        }
    }
    private static final Result EMPTY=new Result(Status.EMPTY,null),AMBIGUOUS=new Result(Status.AMBIGUOUS,null);
    private static final class Shape {
        final Geometry geometry;final BoundingBox bounds;final List<List<WorldPoint>> rings=new ArrayList<>();
        Shape(Geometry geometry){
            this.geometry=geometry;bounds=geometry.getBounds();
            if(geometry instanceof Rectangle){Rectangle r=(Rectangle)geometry;rings.add(Arrays.asList(new WorldPoint(r.getX(),r.getY()),new WorldPoint(r.getX()+r.getWidth(),r.getY()),new WorldPoint(r.getX()+r.getWidth(),r.getY()+r.getHeight()),new WorldPoint(r.getX(),r.getY()+r.getHeight())));}
            else if(geometry instanceof Polygon){Polygon p=(Polygon)geometry;rings.add(p.getOuterRing());rings.addAll(p.getHoles());}
        }
        boolean broad(WorldPoint p,double tolerance){return p.getX()>=bounds.getMinX()-tolerance&&p.getX()<=bounds.getMaxX()+tolerance&&p.getY()>=bounds.getMinY()-tolerance&&p.getY()<=bounds.getMaxY()+tolerance;}
        boolean inHole(WorldPoint p){for(int i=1;i<rings.size();i++)if(ringLocation(p,rings.get(i))==1)return true;return false;}
        boolean contains(WorldPoint p){
            if(rings.isEmpty()||!broad(p,EPS)||ringLocation(p,rings.get(0))<0)return false;
            return !inHole(p);
        }
        WorldPoint closest(WorldPoint p){
            double best=Double.POSITIVE_INFINITY,x=0,y=0;
            for(List<WorldPoint> ring:rings)for(int i=0;i<ring.size();i++){
                WorldPoint a=ring.get(i),b=ring.get((i+1)%ring.size());double dx=b.getX()-a.getX(),dy=b.getY()-a.getY(),length=dx*dx+dy*dy;
                double t=length==0?0:Math.max(0,Math.min(1,((p.getX()-a.getX())*dx+(p.getY()-a.getY())*dy)/length));double qx=a.getX()+t*dx,qy=a.getY()+t*dy,d=Math.hypot(p.getX()-qx,p.getY()-qy);
                if(d<best){best=d;x=qx;y=qy;}
            }
            return new WorldPoint(x,y);
        }
        boolean crosses(WorldPoint a,WorldPoint b){
            if(contains(a)||contains(b))return true;
            for(List<WorldPoint> ring:rings)for(int i=0;i<ring.size();i++)if(intersects(a,b,ring.get(i),ring.get((i+1)%ring.size())))return true;
            return false;
        }
        boolean insideStrict(WorldPoint p){
            if(rings.isEmpty()||!broad(p,0)||ringLocation(p,rings.get(0))!=1)return false;
            for(int i=1;i<rings.size();i++)if(ringLocation(p,rings.get(i))>=0)return false;
            return true;
        }
        /** Crossing another Place's interior blocks tolerance; merely touching its shared
         * endpoint/boundary must leave competing candidates ambiguous, not turn them empty. */
        boolean crossesInterior(WorldPoint a,WorldPoint b){
            if(Math.max(a.getX(),b.getX())<bounds.getMinX()||Math.min(a.getX(),b.getX())>bounds.getMaxX()||Math.max(a.getY(),b.getY())<bounds.getMinY()||Math.min(a.getY(),b.getY())>bounds.getMaxY())return false;
            if(insideStrict(a)||insideStrict(b))return true;
            List<Double> cuts=new ArrayList<>(Arrays.asList(0d,1d));double dx=b.getX()-a.getX(),dy=b.getY()-a.getY();
            for(List<WorldPoint> ring:rings)for(int i=0;i<ring.size();i++){
                WorldPoint c=ring.get(i),d=ring.get((i+1)%ring.size());double ex=d.getX()-c.getX(),ey=d.getY()-c.getY(),den=dx*ey-dy*ex;
                if(Math.abs(den)<=EPS)continue;
                double qx=c.getX()-a.getX(),qy=c.getY()-a.getY(),t=(qx*ey-qy*ex)/den,u=(qx*dy-qy*dx)/den;
                if(t>=0&&t<=1&&u>=0&&u<=1)cuts.add(t);
            }
            Collections.sort(cuts);
            for(int i=1;i<cuts.size();i++){double t=(cuts.get(i-1)+cuts.get(i))/2;if(insideStrict(new WorldPoint(a.getX()+t*dx,a.getY()+t*dy)))return true;}
            return false;
        }
    }
    private static final class Entry {
        final Place place;final Shape shape;final int order;
        Entry(Place place,int order){this.place=place;shape=new Shape(place.getGeometry());this.order=order;}
    }
    private static final class WallSegment {
        final WorldPoint a,b;final double radius;
        WallSegment(WorldPoint a,WorldPoint b,double radius){this.a=a;this.b=b;this.radius=radius;}
    }
    private final Map<String,Entry> entries=new LinkedHashMap<>();
    private final List<Shape> obstacles=new ArrayList<>();
    private final List<WallSegment> walls=new ArrayList<>();
    public HitTestEngine(FloorPlan floor){
        ModelChecks.present(floor,"floor plan");int order=0;
        // This is the same immutable iteration order used by GeometryCache/MapRenderer.
        for(Place place:floor.getPlacesById().values())entries.put(place.getId(),new Entry(place,order++));
        for(Obstacle obstacle:floor.getObstacles())obstacles.add(new Shape(obstacle.getGeometry()));
        for(Wall wall:floor.getWalls()){List<WorldPoint> points=wall.getCenterline().getPoints();for(int i=1;i<points.size();i++)walls.add(new WallSegment(points.get(i-1),points.get(i),wall.getThickness()/2));}
    }
    public Result hit(WorldPoint point,Collection<String> candidateIds,double toleranceWorld,Collection<MarkerHit> markers){
        ModelChecks.present(point,"tap point");ModelChecks.present(candidateIds,"candidate IDs");ModelChecks.present(markers,"markers");ModelChecks.finite(toleranceWorld);ModelChecks.require(toleranceWorld>=0&&toleranceWorld<=.5,"Invalid boundary tolerance");
        if(blocked(point,point))return EMPTY;
        Set<String> candidates=new HashSet<>(candidateIds);Entry exact=null;boolean exactMarker=false;
        for(String id:candidates){Entry e=entries.get(id);if(e!=null&&!(e.shape.geometry instanceof Point)&&e.shape.broad(point,EPS)&&e.shape.contains(point)&&wins(e,exact))exact=e;}
        for(MarkerHit marker:markers){Entry e=entries.get(marker.id);if(e==null||!candidates.contains(marker.id)||!(e.shape.geometry instanceof Point)||marker.distance>marker.visibleRadius)continue;
            if(blocked(point,e.place.getLabelAnchor()))continue;
            if(!exactMarker||wins(e,exact)){exact=e;exactMarker=true;}
        }
        if(exact!=null)return new Result(Status.HIT,exact.place.getId());
        Set<String> nearby=new LinkedHashSet<>();
        for(String id:candidates){Entry e=entries.get(id);if(e==null||e.shape.geometry instanceof Point||!e.shape.broad(point,toleranceWorld)||e.shape.inHole(point))continue;
            WorldPoint closest=e.shape.closest(point);
            if(GeometryMath.distance(point,closest)<=toleranceWorld+EPS&&!occluded(point,closest,e))nearby.add(id);
        }
        for(MarkerHit marker:markers){Entry e=entries.get(marker.id);if(e!=null&&candidates.contains(marker.id)&&e.shape.geometry instanceof Point&&marker.distance<=marker.touchRadius&&!occluded(point,e.place.getLabelAnchor(),e))nearby.add(marker.id);}
        return nearby.isEmpty()?EMPTY:nearby.size()>1?AMBIGUOUS:new Result(Status.HIT,nearby.iterator().next());
    }
    private static boolean wins(Entry candidate,Entry current){return current==null||candidate.order>current.order||candidate.order==current.order&&candidate.place.getId().compareTo(current.place.getId())<0;}
    private boolean occluded(WorldPoint from,WorldPoint to,Entry target){
        if(blocked(from,to))return true;
        for(Entry e:entries.values())if(e!=target&&!(e.shape.geometry instanceof Point)&&e.shape.crossesInterior(from,to))return true;
        return false;
    }
    private boolean blocked(WorldPoint a,WorldPoint b){
        for(Shape shape:obstacles)if(shape.crosses(a,b))return true;
        for(WallSegment w:walls)if(segmentDistance(a,b,w.a,w.b)<=w.radius+EPS)return true;
        return false;
    }
    // Ring location: -1 outside, 0 boundary, 1 interior. Hole boundaries remain real edges.
    private static int ringLocation(WorldPoint p,List<WorldPoint> ring){
        boolean inside=false;for(int i=0,j=ring.size()-1;i<ring.size();j=i++){
            WorldPoint a=ring.get(j),b=ring.get(i);if(distance(p,a,b)<=EPS)return 0;
            if((a.getY()>p.getY())!=(b.getY()>p.getY())&&p.getX()<(b.getX()-a.getX())*(p.getY()-a.getY())/(b.getY()-a.getY())+a.getX())inside=!inside;
        }return inside?1:-1;
    }
    private static double distance(WorldPoint p,WorldPoint a,WorldPoint b){
        double dx=b.getX()-a.getX(),dy=b.getY()-a.getY(),length=dx*dx+dy*dy;
        double t=length==0?0:Math.max(0,Math.min(1,((p.getX()-a.getX())*dx+(p.getY()-a.getY())*dy)/length));
        return Math.hypot(p.getX()-a.getX()-t*dx,p.getY()-a.getY()-t*dy);
    }
    private static double cross(WorldPoint a,WorldPoint b,WorldPoint c){return (b.getX()-a.getX())*(c.getY()-a.getY())-(b.getY()-a.getY())*(c.getX()-a.getX());}
    private static boolean intersects(WorldPoint a,WorldPoint b,WorldPoint c,WorldPoint d){
        double x=cross(a,b,c),y=cross(a,b,d),z=cross(c,d,a),w=cross(c,d,b);
        return ((x>EPS&&y< -EPS||x< -EPS&&y>EPS)&&(z>EPS&&w< -EPS||z< -EPS&&w>EPS))||distance(a,c,d)<=EPS||distance(b,c,d)<=EPS||distance(c,a,b)<=EPS||distance(d,a,b)<=EPS;
    }
    private static double segmentDistance(WorldPoint a,WorldPoint b,WorldPoint c,WorldPoint d){return intersects(a,b,c,d)?0:Math.min(Math.min(distance(a,c,d),distance(b,c,d)),Math.min(distance(c,a,b),distance(d,a,b)));}
}
