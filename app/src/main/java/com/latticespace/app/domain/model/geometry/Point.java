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

public final class Point implements PlaceGeometry {
    private final WorldPoint point;
    public Point(WorldPoint point) {
        this.point = ModelChecks.present(point,"point");

    }
    public WorldPoint getPoint() { return point; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Point value=(Point)other;return Objects.equals(point, value.point); }
    @Override public int hashCode() { return Objects.hash(point); }
public GeometryType getType(){return GeometryType.POINT;} public BoundingBox getBounds(){return new BoundingBox(point.getX(),point.getY(),point.getX(),point.getY());}
}
