package com.latticespace.app.ui.map;

import com.latticespace.app.application.state.MapViewportState;
import com.latticespace.app.application.state.ViewportCommand;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.geometry.BoundingBox;
import com.latticespace.app.domain.model.geometry.WorldPoint;
import com.latticespace.app.domain.model.spatial.FloorPlan;

/** View-owned mathematical foundation, used by one owner/dispatch thread.
 * Keeps transient pixels separate from immutable committed world state. No dispatch, gestures,
 * animation or command execution occurs here. Android callers convert 16dp to px before resize.
 */
public final class ViewportController {
    private final BoundingBox worldBounds;
    private MapViewportState committed;
    private BoundingBox viewportPx;
    private BoundingBox contentPx;
    private double paddingPx;
    private int rotation;
    private MapTransform transform;
    private long generation;
    private long commandId;

    public ViewportController(FloorPlan floorPlan, MapViewportState committed) {
        this(boundsOf(floorPlan), committed);
    }

    public ViewportController(BoundingBox worldBounds, MapViewportState committed) {
        MapTransform.width(worldBounds);
        MapTransform.height(worldBounds);
        this.worldBounds = worldBounds;
        this.committed = ModelChecks.present(committed, "committed viewport");
    }

    private static BoundingBox boundsOf(FloorPlan floor) {
        ModelChecks.present(floor, "floor plan");
        return floor.getBoundary().getBounds();
    }

    public BoundingBox getWorldBounds() { return worldBounds; }
    public MapViewportState getCommittedState() { return committed; }
    public long getGeneration() { return generation; }
    public boolean isReady() { return transform != null; }

    public MapTransform getTransform() {
        if (!isReady()) throw new IllegalStateException("Viewport has not enough measured space for a transform");
        return transform;
    }

    /** False explicitly means deferred: null/zero bounds or padding leaves no usable area.
     * Negative/nonfinite parameters throw, and failures never overwrite a valid transform.
     */
    public boolean resize(BoundingBox viewportPx, double paddingPx) {
        return resize(viewportPx,paddingPx,0);
    }

    public boolean resize(BoundingBox viewportPx,double paddingPx,int rotation) {
        return resize(viewportPx,paddingPx,rotation,viewportPx);
    }

    /** One pan clamp frame, excluding settled overlays. Full safe viewport remains the zoom reference. */
    public boolean resize(BoundingBox viewportPx,double paddingPx,int rotation,BoundingBox contentPx) {
        ModelChecks.require(rotation==0||rotation==90,"Rotation must be 0 or 90");
        MapTransform.padding(paddingPx);
        if (sameBounds(this.viewportPx, viewportPx) && Double.compare(this.paddingPx, paddingPx) == 0 && this.rotation==rotation && sameBounds(this.contentPx,contentPx)) {
            return isReady();
        }
        int oldRotation=this.rotation;BoundingBox oldContent=this.contentPx;this.rotation=rotation;this.contentPx=contentPx;MapTransform next;
        try{next=calculate(viewportPx,paddingPx,committed);}catch(RuntimeException e){this.rotation=oldRotation;this.contentPx=oldContent;throw e;}
        this.viewportPx = viewportPx;
        this.paddingPx = paddingPx;
        this.transform = next;
        generation++;
        return isReady();
    }

    /** Observe only T11's existing viewport and command identity. A command stays owned by T11:
     * callers defer execution while !isReady(), recheck its current ID, then acknowledge by ID.
     * This method does not execute/consume/reset a command or mutate business state.
     */
    public void synchronize(MapViewportState committed, ViewportCommand command) {
        ModelChecks.present(committed, "committed viewport");
        long nextCommandId = command == null ? 0 : command.getId();
        boolean changed = Double.compare(this.committed.getRelativeZoom(), committed.getRelativeZoom()) != 0
                || !this.committed.getWorldCenter().equals(committed.getWorldCenter());
        MapTransform next = changed ? calculate(viewportPx, paddingPx, committed) : transform;
        if (changed || commandId != nextCommandId) generation++;
        this.committed = committed;
        this.commandId = nextCommandId;
        this.transform = next;
    }

    /** Pure transient update, without publishing EventUiState. Resize/state/new command invalidates
     * old generations. The future gesture/animation owner commits only at its defined boundary.
     */
    public boolean setTransientTransform(MapTransform candidate, long expectedGeneration) {
        if (generation != expectedGeneration || !isReady()) return false;
        ModelChecks.present(candidate, "transient transform");
        ModelChecks.require(candidate.getRotation()==rotation,"Transient rotation mismatch");
        validateScale(candidate.getScale());
        this.transform = candidate;
        return true;
    }

    /** Screen delta only; existing rotation-aware clamp remains the single bounds policy. */
    public boolean panBy(double dx,double dy,long expectedGeneration) {
        if(generation!=expectedGeneration||!isReady())return false;
        ModelChecks.finite(dx);ModelChecks.finite(dy);
        MapTransform old=transform;
        MapTransform next=new MapTransform(old.getScale(),old.getOffsetX()+dx,old.getOffsetY()+dy,rotation).clampTo(worldBounds,contentPx,paddingPx);
        if(Double.compare(old.getOffsetX(),next.getOffsetX())==0&&Double.compare(old.getOffsetY(),next.getOffsetY())==0)return false;
        return setTransientTransform(next,expectedGeneration);
    }

    /** Detector factors are incremental: clamp each update, never accumulate excess at a limit.
     * The shared transform owns centroid anchoring and the same padded safe-frame clamp as pan.
     */
    public boolean zoomBy(double factor,ScreenPoint previousCentroid,ScreenPoint currentCentroid,long expectedGeneration) {
        if(generation!=expectedGeneration||!isReady()||!Double.isFinite(factor)||factor<=0)return false;
        MapTransform old=transform;
        double fit=validateScale(old.getScale());
        double zoom=Math.max(0.8,Math.min(8,getRelativeZoom()*factor));
        MapTransform next=old.anchor(previousCentroid,currentCentroid,fit*zoom).clampTo(worldBounds,contentPx,paddingPx);
        if(Double.compare(old.getScale(),next.getScale())==0&&Double.compare(old.getOffsetX(),next.getOffsetX())==0&&Double.compare(old.getOffsetY(),next.getOffsetY())==0)return false;
        return setTransientTransform(next,expectedGeneration);
    }

    /** Derived presentation value for LOD during a gesture; no business-state publication. */
    public double getRelativeZoom() {
        MapTransform current=getTransform();
        return Math.max(0.8,Math.min(8,current.getScale()/validateScale(current.getScale())));
    }

    /** Immutable payload for a future CommitViewport action; does not dispatch or change committed. */
    public MapViewportState snapshotForCommit() {
        MapTransform current = getTransform();
        // Scale was already checked within [fit*0.8,fit*8]. Bound only division rounding,
        // never an out-of-range input scale, to keep endpoint values representable.
        double zoom = getRelativeZoom();
        WorldPoint center = current.screenToWorld(new ScreenPoint(
                MapTransform.centerX(viewportPx), MapTransform.centerY(viewportPx)));
        return new MapViewportState(zoom, center);
    }

    /** Bounds a previous projection after resize before beginning a new animation. */
    public MapTransform constrain(MapTransform candidate){
        if(candidate==null||candidate.getRotation()!=rotation)return getTransform();
        double fit=MapTransform.fitScale(MapTransform.rotatedBounds(worldBounds,rotation),viewportPx,paddingPx);
        double scale=Math.max(fit*.8,Math.min(fit*8,candidate.getScale()));
        return new MapTransform(scale,candidate.getOffsetX(),candidate.getOffsetY(),rotation).clampTo(worldBounds,contentPx,paddingPx);
    }

    /** Fit a focus/route into the unobscured content frame using the same transform/clamp. */
    public MapTransform targetForBounds(BoundingBox bounds,BoundingBox available,double maximumZoom) {
        MapTransform rotated=new MapTransform(1,0,0,rotation);
        ScreenPoint a=rotated.worldToScreen(new WorldPoint(bounds.getMinX(),bounds.getMinY()));
        ScreenPoint b=rotated.worldToScreen(new WorldPoint(bounds.getMaxX(),bounds.getMaxY()));
        double width=Math.max(1e-6,Math.abs(a.getX()-b.getX())),height=Math.max(1e-6,Math.abs(a.getY()-b.getY()));
        double fit=MapTransform.fitScale(MapTransform.rotatedBounds(worldBounds,rotation),viewportPx,paddingPx);
        double scale=Math.max(fit*.8,Math.min(fit*Math.min(8,Math.max(.8,maximumZoom)),Math.min((MapTransform.width(available)-2*paddingPx)/width,(MapTransform.height(available)-2*paddingPx)/height)));
        return new MapTransform(scale,MapTransform.centerX(available)-scale*(a.getX()+b.getX())/2,MapTransform.centerY(available)-scale*(a.getY()+b.getY())/2,rotation).clampTo(worldBounds,contentPx,paddingPx);
    }

    private double validateScale(double scale) {
        double fit = MapTransform.fitScale(MapTransform.rotatedBounds(worldBounds,rotation), viewportPx, paddingPx);
        ModelChecks.require(scale >= fit * 0.8 && scale <= fit * 8, "Transient zoom outside bounds");
        return fit;
    }

    private MapTransform calculate(BoundingBox viewport, double padding, MapViewportState state) {
        if (viewport == null) return null;
        double width = ModelChecks.finite(viewport.getMaxX() - viewport.getMinX());
        double height = ModelChecks.finite(viewport.getMaxY() - viewport.getMinY());
        double margin = ModelChecks.finite(2 * padding);
        if (width <= margin || height <= margin) return null;
        if(contentPx==null||contentPx.getMaxX()-contentPx.getMinX()<=margin||contentPx.getMaxY()-contentPx.getMinY()<=margin)return null;
        return MapTransform.fromViewport(worldBounds, viewport, padding, state,rotation).clampTo(worldBounds,contentPx,padding);
    }

    private static boolean sameBounds(BoundingBox a, BoundingBox b) {
        return a == b || a != null && a.equals(b);
    }
}
