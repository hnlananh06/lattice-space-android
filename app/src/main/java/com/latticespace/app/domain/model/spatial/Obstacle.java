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

public final class Obstacle  {
    private final String id;
    private final ObstacleType type;
    private final AreaGeometry geometry;
    public Obstacle(String id, ObstacleType type, AreaGeometry geometry) {
        this.id = ModelChecks.id(id,"obs");
        this.type = ModelChecks.present(type,"type");
        this.geometry = ModelChecks.present(geometry,"geometry");

    }
    public String getId() { return id; }
    public ObstacleType getType() { return type; }
    public AreaGeometry getGeometry() { return geometry; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;Obstacle value=(Obstacle)other;return (( Obstacle) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
