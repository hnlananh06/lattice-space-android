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

public final class CoordinateSystem  {
    private final String type;
    private final String origin;
    private final String xDirection;
    private final String yDirection;
    private final String unit;
    private final String scaleMode;
    private final int precision;
    private final double width;
    private final double height;
    public CoordinateSystem(String type, String origin, String xDirection, String yDirection, String unit, String scaleMode, int precision, double width, double height) {
        this.type = ModelChecks.text(type);
        this.origin = ModelChecks.text(origin);
        this.xDirection = ModelChecks.text(xDirection);
        this.yDirection = ModelChecks.text(yDirection);
        this.unit = ModelChecks.text(unit);
        this.scaleMode = ModelChecks.text(scaleMode);
        this.precision = precision;
        this.width = ModelChecks.finite(width);
        this.height = ModelChecks.finite(height);
ModelChecks.require(type.equals("CARTESIAN_2D")&&origin.equals("TOP_LEFT")&&xDirection.equals("RIGHT")&&yDirection.equals("DOWN")&&unit.equals("METER")&&scaleMode.equals("SIMULATED")&&precision==2&&width>0&&height>0,"Invalid coordinate system");
    }
    public String getType() { return type; }
    public String getOrigin() { return origin; }
    public String getXDirection() { return xDirection; }
    public String getYDirection() { return yDirection; }
    public String getUnit() { return unit; }
    public String getScaleMode() { return scaleMode; }
    public int getPrecision() { return precision; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;CoordinateSystem value=(CoordinateSystem)other;return Objects.equals(type, value.type) && Objects.equals(origin, value.origin) && Objects.equals(xDirection, value.xDirection) && Objects.equals(yDirection, value.yDirection) && Objects.equals(unit, value.unit) && Objects.equals(scaleMode, value.scaleMode) && precision == value.precision && Double.compare(width, value.width) == 0 && Double.compare(height, value.height) == 0; }
    @Override public int hashCode() { return Objects.hash(type, origin, xDirection, yDirection, unit, scaleMode, precision, width, height); }

}
