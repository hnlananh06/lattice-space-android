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

public final class ZoneRegion  {
    private final String id;
    private final String zoneId;
    private final Polygon geometry;
    public ZoneRegion(String id, String zoneId, Polygon geometry) {
        this.id = ModelChecks.id(id,"zrg");
        this.zoneId = ModelChecks.id(zoneId,"zone");
        this.geometry = ModelChecks.present(geometry,"geometry");

    }
    public String getId() { return id; }
    public String getZoneId() { return zoneId; }
    public Polygon getGeometry() { return geometry; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;ZoneRegion value=(ZoneRegion)other;return (( ZoneRegion) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
