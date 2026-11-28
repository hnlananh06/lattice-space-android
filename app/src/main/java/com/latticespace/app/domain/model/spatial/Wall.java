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

public final class Wall  {
    private final String id;
    private final Polyline centerline;
    private final double thickness;
    public Wall(String id, Polyline centerline, double thickness) {
        this.id = ModelChecks.id(id,"wal");
        this.centerline = ModelChecks.present(centerline,"centerline");
        this.thickness = ModelChecks.finite(thickness);
ModelChecks.require(thickness>0,"Wall thickness must be positive");
    }
    public String getId() { return id; }
    public Polyline getCenterline() { return centerline; }
    public double getThickness() { return thickness; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Wall value=(Wall)other;return (( Wall) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
