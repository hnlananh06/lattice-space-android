package com.latticespace.app.domain.model.spatial;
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

public final class Walkway  {
    private final String id;
    private final WalkwayType type;
    private final double width;
    private final AreaGeometry geometry;
    public Walkway(String id, WalkwayType type, double width, AreaGeometry geometry) {
        this.id = ModelChecks.id(id,"wlk");
        this.type = ModelChecks.present(type,"type");
        this.width = ModelChecks.finite(width);
        this.geometry = ModelChecks.present(geometry,"geometry");
ModelChecks.require(width>0,"Walkway width must be positive");
    }
    public String getId() { return id; }
    public WalkwayType getType() { return type; }
    public double getWidth() { return width; }
    public AreaGeometry getGeometry() { return geometry; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Walkway value=(Walkway)other;return (( Walkway) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
