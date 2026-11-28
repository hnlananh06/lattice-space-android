package com.latticespace.app.ui.map;

import com.latticespace.app.application.state.MapViewportState;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.geometry.BoundingBox;
import com.latticespace.app.domain.model.geometry.WorldPoint;

/** Immutable uniform scale/translation shared by forward rendering and inverse hit testing.
 * All screen values are local pixels. Conversion never clamps or flips Y.
 */
public final class MapTransform {
    private final int rotation;
    private final double scale;
    private final double offsetX;
    private final double offsetY;

    public MapTransform(double scale, double offsetX, double offsetY) {
        this(scale,offsetX,offsetY,0);
    }

    public MapTransform(double scale,double offsetX,double offsetY,int rotation) {
        ModelChecks.require(rotation==0||rotation==90,"Rotation must be 0 or 90");this.rotation=rotation;
        this.scale = positive(scale, "scale");
        this.offsetX = ModelChecks.finite(offsetX);
        this.offsetY = ModelChecks.finite(offsetY);
    }

    public double getScale() { return scale; }
    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }

    public int getRotation(){return rotation;}
    // One-axis overloads retain the T14 zero-rotation contract; rotated clients use pairs.
    public double screenX(double x){requireUnrotated();return screenX(x,0);}
    public double screenY(double y){requireUnrotated();return screenY(0,y);}
    public double worldX(double x){requireUnrotated();return worldX(x,offsetY);}
    public double worldY(double y){requireUnrotated();return worldY(offsetX,y);}
    private void requireUnrotated(){if(rotation!=0)throw new IllegalStateException("Rotated transform requires both coordinates");}
    public double screenX(double x,double y){ModelChecks.finite(x);ModelChecks.finite(y);return ModelChecks.finite((rotation==90?-y:x)*scale+offsetX);}
    public double screenY(double x,double y){ModelChecks.finite(x);ModelChecks.finite(y);return ModelChecks.finite((rotation==90?x:y)*scale+offsetY);}
    public double worldX(double x,double y){ModelChecks.finite(x);ModelChecks.finite(y);return ModelChecks.finite(rotation==90?(y-offsetY)/scale:(x-offsetX)/scale);}
    public double worldY(double x,double y){ModelChecks.finite(x);ModelChecks.finite(y);return ModelChecks.finite(rotation==90?-(x-offsetX)/scale:(y-offsetY)/scale);}
    public ScreenPoint worldToScreen(WorldPoint p){ModelChecks.present(p,"world point");return new ScreenPoint(screenX(p.getX(),p.getY()),screenY(p.getX(),p.getY()));}
    public WorldPoint screenToWorld(ScreenPoint p){ModelChecks.present(p,"screen point");return new WorldPoint(worldX(p.getX(),p.getY()),worldY(p.getX(),p.getY()));}
    public static BoundingBox rotatedBounds(BoundingBox world,int rotation){
        ModelChecks.require(rotation==0||rotation==90,"Rotation must be 0 or 90");width(world);height(world);
        return rotation==0?world:new BoundingBox(-world.getMaxY(),world.getMinX(),-world.getMinY(),world.getMaxX());
    }
    public BoundingBox visibleWorldBounds(BoundingBox viewport){
        double ax=worldX(viewport.getMinX(),viewport.getMinY()),ay=worldY(viewport.getMinX(),viewport.getMinY());
        double bx=worldX(viewport.getMaxX(),viewport.getMaxY()),by=worldY(viewport.getMaxX(),viewport.getMaxY());
        return new BoundingBox(Math.min(ax,bx),Math.min(ay,by),Math.max(ax,bx),Math.max(ay,by));
    }

    /** Strict fit primitive: an unmeasured/occluded viewport has no valid fit scale. */
    public static double fitScale(BoundingBox world, BoundingBox viewportPx, double paddingPx) {
        double width = width(world), height = height(world);
        double availableWidth = width(viewportPx) - 2 * padding(paddingPx);
        double availableHeight = height(viewportPx) - 2 * paddingPx;
        positive(availableWidth, "available width");
        positive(availableHeight, "available height");
        return positive(Math.min(availableWidth / width, availableHeight / height), "fit scale");
    }

    public static MapTransform fromViewport(BoundingBox world, BoundingBox viewportPx,
                                           double paddingPx, MapViewportState committed) {
        return fromViewport(world,viewportPx,paddingPx,committed,0);
    }

    public static MapTransform fromViewport(BoundingBox world,BoundingBox viewportPx,double paddingPx,MapViewportState committed,int rotation) {
        ModelChecks.present(committed, "committed viewport");
        double scale = positive(fitScale(rotatedBounds(world,rotation), viewportPx, paddingPx) * committed.getRelativeZoom(), "scaled fit");
        return new MapTransform(scale,
                centerX(viewportPx) - scale * (rotation==90?-committed.getWorldCenter().getY():committed.getWorldCenter().getX()),
                centerY(viewportPx) - scale * (rotation==90?committed.getWorldCenter().getX():committed.getWorldCenter().getY()),rotation);
    }

    /** Mathematical pan bound only; gesture ownership and timing belong to T15/T16. */
    public MapTransform clampTo(BoundingBox world, BoundingBox viewportPx) {
        world=rotatedBounds(world,rotation);width(viewportPx);height(viewportPx);
        return new MapTransform(scale,
                clampAxis(offsetX, world.getMinX(), world.getMaxX(), viewportPx.getMinX(), viewportPx.getMaxX()),
                clampAxis(offsetY, world.getMinY(), world.getMaxY(), viewportPx.getMinY(), viewportPx.getMaxY()),rotation);
    }

    /** Same clamp policy, with the agreed outer content padding in safe local pixels. */
    public MapTransform clampTo(BoundingBox world,BoundingBox viewportPx,double paddingPx) {
        padding(paddingPx);
        positive(width(viewportPx)-2*paddingPx,"safe width");positive(height(viewportPx)-2*paddingPx,"safe height");
        return clampTo(world,new BoundingBox(viewportPx.getMinX()+paddingPx,viewportPx.getMinY()+paddingPx,viewportPx.getMaxX()-paddingPx,viewportPx.getMaxY()-paddingPx));
    }

    private double clampAxis(double offset, double worldMin, double worldMax, double viewMin, double viewMax) {
        double extent = ModelChecks.finite((worldMax - worldMin) * scale);
        double viewExtent = viewMax - viewMin;
        if (extent <= viewExtent) {
            return ModelChecks.finite(viewMin + viewExtent / 2 - scale * (worldMin + (worldMax - worldMin) / 2));
        }
        double low = ModelChecks.finite(viewMax - worldMax * scale);
        double high = ModelChecks.finite(viewMin - worldMin * scale);
        return Math.max(low, Math.min(high, offset));
    }

    /** Anchor at an already selected positive scale; relative zoom limits are controller/caller policy.
     * Clamp separately afterward: a map boundary may prevent exact anchor retention.
     */
    public MapTransform anchor(ScreenPoint oldCentroid, ScreenPoint newCentroid, double nextScale) {
        positive(nextScale, "next scale");
        ModelChecks.present(newCentroid, "new centroid");
        WorldPoint anchor = screenToWorld(oldCentroid);
        return new MapTransform(nextScale,
                newCentroid.getX() - nextScale * (rotation==90?-anchor.getY():anchor.getX()),
                newCentroid.getY() - nextScale * (rotation==90?anchor.getX():anchor.getY()),rotation);
    }

    static double positive(double value, String name) {
        ModelChecks.finite(value);
        ModelChecks.require(value > 0, name + " must be positive");
        return value;
    }

    static double padding(double value) {
        ModelChecks.finite(value);
        ModelChecks.require(value >= 0, "Negative pixel padding");
        return value;
    }

    static double width(BoundingBox bounds) {
        ModelChecks.present(bounds, "bounds");
        return positive(bounds.getMaxX() - bounds.getMinX(), "bounds width");
    }

    static double height(BoundingBox bounds) {
        ModelChecks.present(bounds, "bounds");
        return positive(bounds.getMaxY() - bounds.getMinY(), "bounds height");
    }

    static double centerX(BoundingBox bounds) { return ModelChecks.finite(bounds.getMinX() + width(bounds) / 2); }
    static double centerY(BoundingBox bounds) { return ModelChecks.finite(bounds.getMinY() + height(bounds) / 2); }
}
