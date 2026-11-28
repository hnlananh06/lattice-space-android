package com.latticespace.app.domain.model.geometry;

import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;

/** Pure world-geometry validation, not viewport/hit-testing or runtime Boolean geometry. */
public final class GeometryMath {
    private static final double EPS = 1e-6;
    private GeometryMath() {}
    public static double distance(WorldPoint a,WorldPoint b) { return Math.hypot(a.getX()-b.getX(),a.getY()-b.getY()); }
    public static BoundingBox bounds(List<WorldPoint> p) {
        ModelChecks.require(!p.isEmpty(),"Points required");double x=Double.POSITIVE_INFINITY,y=x,X=-x,Y=-x;
        for(WorldPoint a:p){x=Math.min(x,a.getX());y=Math.min(y,a.getY());X=Math.max(X,a.getX());Y=Math.max(Y,a.getY());}return new BoundingBox(x,y,X,Y);
    }
    public static double signedArea(List<WorldPoint> p) {
        double area=0;for(int i=0;i<p.size();i++){WorldPoint a=p.get(i),b=p.get((i+1)%p.size());area+=a.getX()*b.getY()-b.getX()*a.getY();}return area/2;
    }
    private static double cross(WorldPoint a,WorldPoint b,WorldPoint c) { return (b.getX()-a.getX())*(c.getY()-a.getY())-(b.getY()-a.getY())*(c.getX()-a.getX()); }
    private static boolean on(WorldPoint p,WorldPoint a,WorldPoint b) { return Math.abs(cross(a,b,p))<=EPS && p.getX()>=Math.min(a.getX(),b.getX())-EPS&&p.getX()<=Math.max(a.getX(),b.getX())+EPS&&p.getY()>=Math.min(a.getY(),b.getY())-EPS&&p.getY()<=Math.max(a.getY(),b.getY())+EPS; }
    private static boolean intersects(WorldPoint a,WorldPoint b,WorldPoint c,WorldPoint d) {
        double x=cross(a,b,c),y=cross(a,b,d),z=cross(c,d,a),w=cross(c,d,b);
        return ((x>EPS&&y< -EPS||x< -EPS&&y>EPS)&&(z>EPS&&w< -EPS||z< -EPS&&w>EPS))||on(a,c,d)||on(b,c,d)||on(c,a,b)||on(d,a,b);
    }
    private static boolean boundariesMeet(List<WorldPoint> a,List<WorldPoint> b) {
        for(int i=0;i<a.size();i++)for(int j=0;j<b.size();j++)if(intersects(a.get(i),a.get((i+1)%a.size()),b.get(j),b.get((j+1)%b.size())))return true;return false;
    }
    private static boolean inside(WorldPoint p,List<WorldPoint> r) {
        boolean inside=false;for(int i=0,j=r.size()-1;i<r.size();j=i++){
            WorldPoint a=r.get(i),b=r.get(j);if(on(p,a,b))return false;
            if((a.getY()>p.getY())!=(b.getY()>p.getY())&&p.getX()<(b.getX()-a.getX())*(p.getY()-a.getY())/(b.getY()-a.getY())+a.getX())inside=!inside;
        }return inside;
    }
    public static List<WorldPoint> ring(List<WorldPoint> input,boolean outer) {
        List<WorldPoint> p=new ArrayList<>(ModelChecks.list(input));
        ModelChecks.require(p.size()>=3&&new HashSet<>(p).size()==p.size(),"Ring needs distinct open vertices");
        for(int i=0;i<p.size();i++)for(int j=i+1;j<p.size();j++){
            if(j==i+1||i==0&&j==p.size()-1)continue;
            ModelChecks.require(!intersects(p.get(i),p.get((i+1)%p.size()),p.get(j),p.get((j+1)%p.size())),"Self-intersecting ring");
        }
        double area=signedArea(p);ModelChecks.require(Math.abs(area)>EPS,"Zero-area ring");if((area>0)!=outer)Collections.reverse(p);return Collections.unmodifiableList(p);
    }
    public static List<List<WorldPoint>> holes(List<List<WorldPoint>> input) {
        ModelChecks.present(input,"holes");List<List<WorldPoint>> result=new ArrayList<>();for(List<WorldPoint> h:input)result.add(ring(h,false));return Collections.unmodifiableList(result);
    }
    public static void validateHoles(List<WorldPoint> outer,List<List<WorldPoint>> holes) {
        double area=Math.abs(signedArea(outer));
        for(int i=0;i<holes.size();i++){
            List<WorldPoint> h=holes.get(i);ModelChecks.require(!boundariesMeet(outer,h),"Hole touches outer boundary");for(WorldPoint p:h)ModelChecks.require(inside(p,outer),"Hole outside outer ring");area-=Math.abs(signedArea(h));
            for(int j=0;j<i;j++){List<WorldPoint> other=holes.get(j);ModelChecks.require(!boundariesMeet(h,other)&&!inside(h.get(0),other)&&!inside(other.get(0),h),"Overlapping holes");}
        }ModelChecks.require(area>EPS,"Invalid polygon area");
    }

    /** Comparison-only physical edge identity; does not modify its stored geometry. */
    public static String physicalPathKey(List<WorldPoint> points) {
        List<WorldPoint> reduced=new ArrayList<>();
        for(WorldPoint point:points){
            if(!reduced.isEmpty()&&point.equals(reduced.get(reduced.size()-1)))continue;
            while(reduced.size()>=2){
                WorldPoint a=reduced.get(reduced.size()-2),b=reduced.get(reduced.size()-1);
                double dot=(b.getX()-a.getX())*(point.getX()-b.getX())+(b.getY()-a.getY())*(point.getY()-b.getY());
                if(cross(a,b,point)!=0||dot<0)break;
                reduced.remove(reduced.size()-1);
            }
            reduced.add(point);
        }
        List<String> values=new ArrayList<>();for(WorldPoint p:reduced)values.add(p.getX()+","+p.getY());
        String forward=String.join(";",values);Collections.reverse(values);String reverse=String.join(";",values);
        return forward.compareTo(reverse)<0?forward:reverse;
    }
}
