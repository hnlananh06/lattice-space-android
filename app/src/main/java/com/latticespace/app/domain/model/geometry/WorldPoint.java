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

public final class WorldPoint  {
    private final double x;
    private final double y;
    public WorldPoint(double x, double y) {
        this.x = ModelChecks.finite(x);
        this.y = ModelChecks.finite(y);

    }
    public double getX() { return x; }
    public double getY() { return y; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;WorldPoint value=(WorldPoint)other;return Double.compare(x, value.x) == 0 && Double.compare(y, value.y) == 0; }
    @Override public int hashCode() { return Objects.hash(x, y); }

}
