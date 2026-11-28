package com.latticespace.app.ui.map;

import android.graphics.*;
import java.util.*;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.geometry.Point;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.navigation.AccessPoint;
import com.latticespace.app.domain.model.navigation.GraphEdge;
import com.latticespace.app.domain.model.place.PlaceSubtype;

/** View-owned Android resources built from immutable geometry, never inside onDraw. */
public final class GeometryCache {
    public static final class Shape {
        final Geometry geometry;
        final BoundingBox bounds;
        final RectF rect,screenBounds=new RectF();
        final Path path;
        final Path screenPath=new Path();
        private final Region screenRegion=new Region(),queryRegion=new Region();
        private final Matrix matrix=new Matrix();
        private final float[] values=new float[9];
        private MapTransform screenTransform;
        public Shape(Geometry geometry){
            this.geometry=geometry;bounds=geometry.getBounds();
            if(geometry instanceof Rectangle){Rectangle r=(Rectangle)geometry;rect=new RectF((float)r.getX(),(float)r.getY(),(float)(r.getX()+r.getWidth()),(float)(r.getY()+r.getHeight()));path=null;}
            else {rect=null;path=new Path();path.setFillType(Path.FillType.EVEN_ODD);if(geometry instanceof Polygon){Polygon p=(Polygon)geometry;ring(path,p.getOuterRing(),true);for(List<WorldPoint> h:p.getHoles())ring(path,h,true);}else if(geometry instanceof Polyline)ring(path,((Polyline)geometry).getPoints(),false);}
        }
        private static void ring(Path p,List<WorldPoint> points,boolean close){WorldPoint first=points.get(0);p.moveTo((float)first.getX(),(float)first.getY());for(int i=1;i<points.size();i++)p.lineTo((float)points.get(i).getX(),(float)points.get(i).getY());if(close)p.close();}
        public void draw(Canvas canvas,Paint paint){if(rect!=null)canvas.drawRect(rect,paint);else if(!(geometry instanceof Point))canvas.drawPath(path,paint);}
        public void prepareScreen(MapTransform t,Rect clip){
            if(screenTransform==t)return;screenTransform=t;
            float ax=(float)t.screenX(bounds.getMinX(),bounds.getMinY()),ay=(float)t.screenY(bounds.getMinX(),bounds.getMinY()),bx=(float)t.screenX(bounds.getMaxX(),bounds.getMaxY()),by=(float)t.screenY(bounds.getMaxX(),bounds.getMaxY());
            screenBounds.set(Math.min(ax,bx),Math.min(ay,by),Math.max(ax,bx),Math.max(ay,by));
            if(geometry instanceof Polygon){values[0]=t.getRotation()==90?0:(float)t.getScale();values[1]=t.getRotation()==90?-(float)t.getScale():0;values[2]=(float)t.getOffsetX();values[3]=t.getRotation()==90?(float)t.getScale():0;values[4]=t.getRotation()==90?0:(float)t.getScale();values[5]=(float)t.getOffsetY();values[6]=0;values[7]=0;values[8]=1;matrix.setValues(values);path.transform(matrix,screenPath);queryRegion.set((int)Math.floor(screenBounds.left)-1,(int)Math.floor(screenBounds.top)-1,(int)Math.ceil(screenBounds.right)+1,(int)Math.ceil(screenBounds.bottom)+1);screenRegion.setPath(screenPath,queryRegion);}
        }
        /** Label containment only, not a gesture or Place hit-test engine. */
        public boolean containsScreenRect(double l,double top,double r,double b){
            if(l<screenBounds.left||top<screenBounds.top||r>screenBounds.right||b>screenBounds.bottom)return false;
            if(rect!=null)return true;
            if(!(geometry instanceof Polygon))return false;
            queryRegion.set((int)Math.floor(l),(int)Math.floor(top),(int)Math.ceil(r),(int)Math.ceil(b));queryRegion.op(screenRegion,Region.Op.DIFFERENCE);return queryRegion.isEmpty();
        }
        boolean intersectsScreenRect(double l,double t,double r,double b){
            if(r<=screenBounds.left||l>=screenBounds.right||b<=screenBounds.top||t>=screenBounds.bottom)return false;
            if(rect!=null)return true;
            if(!(geometry instanceof Polygon))return false;
            queryRegion.set((int)Math.floor(l),(int)Math.floor(t),(int)Math.ceil(r),(int)Math.ceil(b));queryRegion.op(screenRegion,Region.Op.INTERSECT);return !queryRegion.isEmpty();
        }
        Path footprint(){Path result=new Path();if(rect!=null)result.addRect(rect,Path.Direction.CW);else if(geometry instanceof Polygon)result.set(path);return result;}
        boolean visible(double l,double t,double r,double b,double margin){return bounds.getMaxX()+margin>=l&&bounds.getMinX()-margin<=r&&bounds.getMaxY()+margin>=t&&bounds.getMinY()-margin<=b;}
    }
    static final class PlaceEntry {final Place place;final Shape shape;int zoneColor;Path directionalIcon;PlaceEntry(Place p){place=p;shape=new Shape(p.getGeometry());}}
    static final class ZoneEntry {final Zone zone;final Shape shape;final double area;final int color,borderColor;final Path fillPath=new Path();ZoneEntry(Zone z,ZoneRegion r){zone=z;color=RenderPolicy.hex(z.getOverviewColor());float[] hsv=new float[3];Color.colorToHSV(color,hsv);hsv[1]=Math.max(0.36f,hsv[1]*2.6f);hsv[2]*=0.53f;borderColor=Color.HSVToColor(hsv);shape=new Shape(r.getGeometry());area=r.getGeometry().area();}}
    static final class WallEntry {final Shape shape;final double thickness;WallEntry(Wall w){shape=new Shape(w.getCenterline());thickness=w.getThickness();}}
    PlaceEntry[] places=new PlaceEntry[0];
    ZoneEntry[] regions=new ZoneEntry[0],labelZones=new ZoneEntry[0];
    Shape[] walkways=new Shape[0],obstacles=new Shape[0];
    WallEntry[] walls=new WallEntry[0];
    Shape boundary,walkable;
    private String key;
    private long builds;
    public boolean ensure(EventData data){
        String next=data.getMetadata().getDatasetId()+":"+data.getMetadata().getRevision()+":"+data.getMetadata().getFileSha256().get("floor-plan.json")+":"+data.getMetadata().getFileSha256().get("navigation-graph.json");if(next.equals(key))return false;
        FloorPlan f=data.getFloorPlan();boundary=new Shape(f.getBoundary());walkable=new Shape(f.getWalkableArea());
        places=new PlaceEntry[f.getPlacesById().size()];int i=0;for(Place p:f.getPlacesById().values()){PlaceEntry entry=new PlaceEntry(p);entry.zoneColor=RenderPolicy.hex(f.getZonesById().get(p.getZoneId()).getOverviewColor());entry.directionalIcon=directionalIcon(data,p);places[i++]=entry;}
        regions=new ZoneEntry[f.getRegions().size()];Map<String,ZoneEntry> largest=new LinkedHashMap<>();i=0;for(ZoneRegion r:f.getRegions()){ZoneEntry entry=new ZoneEntry(f.getZonesById().get(r.getZoneId()),r);regions[i++]=entry;ZoneEntry old=largest.get(r.getZoneId());if(old==null||old.area<entry.area)largest.put(r.getZoneId(),entry);}labelZones=largest.values().toArray(new ZoneEntry[0]);
        walkways=new Shape[f.getWalkways().size()];i=0;for(Walkway w:f.getWalkways())walkways[i++]=new Shape(w.getGeometry());
        obstacles=new Shape[f.getObstacles().size()];i=0;for(Obstacle o:f.getObstacles())obstacles[i++]=new Shape(o.getGeometry());
        walls=new WallEntry[f.getWalls().size()];i=0;for(Wall w:f.getWalls())walls[i++]=new WallEntry(w);
        // Boolean operations happen once per immutable dataset revision, never in draw().
        Map<String,Path> footprints=new HashMap<>();
        for(PlaceEntry place:places){Path union=footprints.get(place.place.getZoneId());if(union==null){union=new Path();footprints.put(place.place.getZoneId(),union);}union.op(place.shape.footprint(),Path.Op.UNION);}
        Path corridors=walkable.footprint();for(Shape walkway:walkways)corridors.op(walkway.footprint(),Path.Op.UNION);
        Path boundaryPath=boundary.footprint();
        for(ZoneEntry zone:regions){
            Path footprint=footprints.get(zone.zone.getId());if(footprint==null)continue;
            zone.fillPath.set(zone.shape.path);zone.fillPath.op(footprint,Path.Op.INTERSECT);
            zone.fillPath.op(boundaryPath,Path.Op.INTERSECT);zone.fillPath.op(corridors,Path.Op.DIFFERENCE);
        }
        key=next;builds++;return true;
    }
    /** Derive an inward vector from the door's actual walkway edge; invert for EXIT.
     * Pre-rotate the unit glyph once, leaving the marker frame/text upright. */
    private static Path directionalIcon(EventData data,Place place){
        boolean entrance=place.getSubtype()==PlaceSubtype.ENTRANCE;
        if(!entrance&&place.getSubtype()!=PlaceSubtype.EXIT)return null;
        for(String id:place.getAccessPointIds()){
            AccessPoint access=data.getNavigationGraph().getAccessPointsById().get(id);
            for(GraphEdge edge:data.getNavigationGraph().getAdjacency().get(access.getAccessNodeId())){
                List<WorldPoint> points=edge.getGeometry().getPoints();boolean from=edge.getFromNodeId().equals(access.getAccessNodeId());
                WorldPoint start=points.get(from?0:points.size()-1);
                for(int j=from?1:points.size()-2;from?j<points.size():j>=0;j+=from?1:-1){
                    WorldPoint next=points.get(j);double dx=next.getX()-start.getX(),dy=next.getY()-start.getY();
                    if(Math.hypot(dx,dy)<=1e-6)continue;
                    if(!entrance){dx=-dx;dy=-dy;}
                    Path arrow=new Path();arrow.moveTo(0,0.4f);arrow.lineTo(0,-0.35f);arrow.moveTo(-0.25f,-0.1f);arrow.lineTo(0,-0.35f);arrow.lineTo(0.25f,-0.1f);
                    Matrix rotation=new Matrix();rotation.setRotate((float)(Math.toDegrees(Math.atan2(dy,dx))+90));arrow.transform(rotation);return arrow;
                }
            }
        }
        return null;
    }
    void prepareScreen(MapTransform transform,Rect clip){for(PlaceEntry p:places)p.shape.prepareScreen(transform,clip);for(ZoneEntry z:regions)z.shape.prepareScreen(transform,clip);for(Shape o:obstacles)o.prepareScreen(transform,clip);}
    boolean freeScreenRect(double l,double t,double r,double b){
        for(PlaceEntry place:places)if(place.shape.intersectsScreenRect(l,t,r,b))return false;
        for(Shape obstacle:obstacles)if(obstacle.intersectsScreenRect(l,t,r,b))return false;
        return true;
    }
    /** Keep the actual glyph clear of edges; nearby whitespace must belong to this zone's
     * nearest footprint, with ties between different zones rejected. */
    boolean zoneLabelFits(ZoneEntry zone,double l,double t,double r,double b,double reach){
        boolean within=zone.shape.containsScreenRect(l,t,r,b),interior=false;
        for(Shape obstacle:obstacles)if(obstacle.intersectsScreenRect(l,t,r,b))return false;
        double x=(l+r)/2,y=(t+b)/2,best=Double.POSITIVE_INFINITY;String nearest=null;boolean ambiguous=false;
        for(PlaceEntry place:places){
            Shape shape=place.shape;
            if(shape.intersectsScreenRect(l,t,r,b)){
                if(!zone.zone.getId().equals(place.place.getZoneId())||!shape.containsScreenRect(l,t,r,b))return false;
                interior=true;
            }
            if(place.place.getGeometry() instanceof Point)continue;
            RectF bounds=shape.screenBounds;double dx=Math.max(Math.max(bounds.left-x,0),x-bounds.right),dy=Math.max(Math.max(bounds.top-y,0),y-bounds.bottom),distance=dx*dx+dy*dy;
            if(distance<best-0.01){best=distance;nearest=place.place.getZoneId();ambiguous=false;}
            else if(Math.abs(distance-best)<=0.01&&!place.place.getZoneId().equals(nearest))ambiguous=true;
        }
        return within||!interior&&!ambiguous&&zone.zone.getId().equals(nearest)&&best<=reach*reach;
    }
    public int getPlaceCount(){return places.length;}
    public long getBuildCount(){return builds;}
}
