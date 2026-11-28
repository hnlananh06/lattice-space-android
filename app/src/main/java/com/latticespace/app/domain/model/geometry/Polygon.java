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

public final class Polygon implements PlaceGeometry, AreaGeometry {
    private final List<WorldPoint> outerRing;
    private final List<List<WorldPoint>> holes;
    public Polygon(List<WorldPoint> outerRing, List<List<WorldPoint>> holes) {
        this.outerRing = GeometryMath.ring(outerRing,true);
        this.holes = GeometryMath.holes(holes);
GeometryMath.validateHoles(this.outerRing,this.holes);
    }
    public List<WorldPoint> getOuterRing() { return outerRing; }
    public List<List<WorldPoint>> getHoles() { return holes; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Polygon value=(Polygon)other;return Objects.equals(outerRing, value.outerRing) && Objects.equals(holes, value.holes); }
    @Override public int hashCode() { return Objects.hash(outerRing, holes); }
public GeometryType getType(){return GeometryType.POLYGON;} public BoundingBox getBounds(){return GeometryMath.bounds(outerRing);} public double area(){double a=Math.abs(GeometryMath.signedArea(outerRing));for(List<WorldPoint> h:holes)a-=Math.abs(GeometryMath.signedArea(h));return a;}
}
