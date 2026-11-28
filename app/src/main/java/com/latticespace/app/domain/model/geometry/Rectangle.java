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

public final class Rectangle implements PlaceGeometry, AreaGeometry {
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    public Rectangle(double x, double y, double width, double height) {
        this.x = ModelChecks.finite(x);
        this.y = ModelChecks.finite(y);
        this.width = ModelChecks.finite(width);
        this.height = ModelChecks.finite(height);
ModelChecks.require(width>0&&height>0,"Rectangle dimensions must be positive");ModelChecks.finite(x+width);ModelChecks.finite(y+height);
    }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Rectangle value=(Rectangle)other;return Double.compare(x, value.x) == 0 && Double.compare(y, value.y) == 0 && Double.compare(width, value.width) == 0 && Double.compare(height, value.height) == 0; }
    @Override public int hashCode() { return Objects.hash(x, y, width, height); }
public GeometryType getType(){return GeometryType.RECTANGLE;} public BoundingBox getBounds(){return new BoundingBox(x,y,x+width,y+height);}
}
