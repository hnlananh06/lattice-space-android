package com.latticespace.app.ui.map;

import java.util.Objects;
import com.latticespace.app.domain.model.ModelChecks;

/** Immutable view-local pixel coordinate, deliberately distinct from a world coordinate in meters. */
public final class ScreenPoint {
    private final double x;
    private final double y;

    public ScreenPoint(double x, double y) {
        this.x = ModelChecks.finite(x);
        this.y = ModelChecks.finite(y);
    }

    public double getX() { return x; }
    public double getY() { return y; }

    @Override public boolean equals(Object other) {
        if (!(other instanceof ScreenPoint)) return false;
        ScreenPoint p = (ScreenPoint) other;
        return Double.compare(x, p.x) == 0 && Double.compare(y, p.y) == 0;
    }

    @Override public int hashCode() { return Objects.hash(x, y); }
}
