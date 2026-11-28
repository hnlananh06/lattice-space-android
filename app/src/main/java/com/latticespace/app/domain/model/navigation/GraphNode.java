package com.latticespace.app.domain.model.navigation;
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

public final class GraphNode  {
    private final String id;
    private final WorldPoint point;
    private final Set<NodeRole> roles;
    public GraphNode(String id, WorldPoint point, Set<NodeRole> roles) {
        this.id = ModelChecks.id(id,"nod");
        this.point = ModelChecks.present(point,"point");
        this.roles = ModelChecks.set(roles);
ModelChecks.require(!roles.isEmpty(),"Node roles required");
    }
    public String getId() { return id; }
    public WorldPoint getPoint() { return point; }
    public Set<NodeRole> getRoles() { return roles; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;GraphNode value=(GraphNode)other;return (( GraphNode) other).id.equals(id); }
    @Override public int hashCode() { return Objects.hash(id); }

}
