package com.latticespace.app.ui.map;

import com.latticespace.app.application.state.MapViewportState;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.geometry.BoundingBox;
import com.latticespace.app.domain.model.geometry.WorldPoint;

/** Immutable uniform scale/translation shared by forward rendering and inverse hit testing.
 * All screen values are local pixels. Conversion never clamps or flips Y.
 */
public final class MapTransform {
    private final double scale;
    private final double offsetX;
    private final double offsetY;

    public MapTransform(double scale, double offsetX, double offsetY) {
        this.scale = positive(scale, "scale");
        this.offsetX = ModelChecks.finite(offsetX);
        this.offsetY = ModelChecks.finite(offsetY);
    }

    public double getScale() { return scale; }
    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }

    // Scalar variants avoid allocating a point when a caller only needs one component.
    public double screenX(double worldX) { return ModelChecks.finite(ModelChecks.finite(worldX) * scale + offsetX); }
    public double screenY(double worldY) { return ModelChecks.finite(ModelChecks.finite(worldY) * scale + offsetY); }
    public double worldX(double screenX) { return ModelChecks.finite((ModelChecks.finite(screenX) - offsetX) / scale); }
    public double worldY(double screenY) { return ModelChecks.finite((ModelChecks.finite(screenY) - offsetY) / scale); }

    public ScreenPoint worldToScreen(WorldPoint point) {
        ModelChecks.present(point, "world point");
        return new ScreenPoint(screenX(point.getX()), screenY(point.getY()));
    }

    public WorldPoint screenToWorld(ScreenPoint point) {
        ModelChecks.present(point, "screen point");
        return new WorldPoint(worldX(point.getX()), worldY(point.getY()));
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
        ModelChecks.present(committed, "committed viewport");
        double scale = positive(fitScale(world, viewportPx, paddingPx) * committed.getRelativeZoom(), "scaled fit");
        return new MapTransform(scale,
                centerX(viewportPx) - scale * committed.getWorldCenter().getX(),
                centerY(viewportPx) - scale * committed.getWorldCenter().getY());
    }

    /** Mathematical pan bound only; gesture ownership and timing belong to T15/T16. */
    public MapTransform clampTo(BoundingBox world, BoundingBox viewportPx) {
        width(world); height(world); width(viewportPx); height(viewportPx);
        return new MapTransform(scale,
                clampAxis(offsetX, world.getMinX(), world.getMaxX(), viewportPx.getMinX(), viewportPx.getMaxX()),
                clampAxis(offsetY, world.getMinY(), world.getMaxY(), viewportPx.getMinY(), viewportPx.getMaxY()));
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
                newCentroid.getX() - nextScale * anchor.getX(),
                newCentroid.getY() - nextScale * anchor.getY());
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
