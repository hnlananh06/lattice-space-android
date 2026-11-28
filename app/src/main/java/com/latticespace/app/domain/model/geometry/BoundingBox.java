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

public final class BoundingBox  {
    private final double minX;
    private final double minY;
    private final double maxX;
    private final double maxY;
    public BoundingBox(double minX, double minY, double maxX, double maxY) {
        this.minX = ModelChecks.finite(minX);
        this.minY = ModelChecks.finite(minY);
        this.maxX = ModelChecks.finite(maxX);
        this.maxY = ModelChecks.finite(maxY);
ModelChecks.require(minX<=maxX && minY<=maxY,"Invalid bounds");
    }
    public double getMinX() { return minX; }
    public double getMinY() { return minY; }
    public double getMaxX() { return maxX; }
    public double getMaxY() { return maxY; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;BoundingBox value=(BoundingBox)other;return Double.compare(minX, value.minX) == 0 && Double.compare(minY, value.minY) == 0 && Double.compare(maxX, value.maxX) == 0 && Double.compare(maxY, value.maxY) == 0; }
    @Override public int hashCode() { return Objects.hash(minX, minY, maxX, maxY); }

}
