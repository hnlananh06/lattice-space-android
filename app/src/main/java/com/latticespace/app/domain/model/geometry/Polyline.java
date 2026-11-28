package com.latticespace.app.domain.model.geometry;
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

public final class Polyline implements Geometry {
    private final List<WorldPoint> points;
    public Polyline(List<WorldPoint> points) {
        this.points = ModelChecks.list(points);
ModelChecks.require(points.size()>=2,"Polyline needs two points");
    }
    public List<WorldPoint> getPoints() { return points; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Polyline value=(Polyline)other;return Objects.equals(points, value.points); }
    @Override public int hashCode() { return Objects.hash(points); }
public GeometryType getType(){return GeometryType.POLYLINE;} public BoundingBox getBounds(){return GeometryMath.bounds(points);} public double length(){double sum=0;for(int i=1;i<points.size();i++)sum+=GeometryMath.distance(points.get(i-1),points.get(i));return sum;}
}
