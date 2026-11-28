package com.latticespace.app.ui.map;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.ScaleGestureDetector;
import com.latticespace.app.application.state.MapViewportState;
import androidx.annotation.Nullable;
import com.latticespace.app.application.state.EventUiState;
import com.latticespace.app.domain.model.geometry.BoundingBox;

/** One Canvas viewport, no per-place Views or local writable business state. */
public final class SpatialMapView extends View {
    private MapRenderer renderer;
    private ViewportController viewport;
    private EventUiState state;
    private Object dataset;
    private long drawCount;
    private androidx.core.graphics.Insets safeInsets=androidx.core.graphics.Insets.NONE;
    private final android.graphics.Rect safeViewport=new android.graphics.Rect();
    public void setSafeInsets(androidx.core.graphics.Insets insets){if(!safeInsets.equals(insets)){finishPan(true);safeInsets=insets;prepare();}}
    private final int touchSlop;
    private final ScaleGestureDetector scaleDetector;
    private int panPointer=-1;
    private float downX,downY,lastX,lastY;
    private boolean dragging,panFramePending;
    private boolean gestureActive,scaling,tapSuppressed;
    private float focusX,focusY;
    private long panGeneration;
    private MapTransform panStart;
    private java.util.function.Consumer<MapViewportState> viewportCommitted;
    private final Runnable panFrame=()->{panFramePending=false;if(currentGesture())renderTransient();};
    public void setOnViewportCommitted(java.util.function.Consumer<MapViewportState> listener){viewportCommitted=listener;}
    private java.util.function.LongConsumer commandConsumed;
    private long executedCommand;
    public void setOnViewportCommandConsumed(java.util.function.LongConsumer listener){commandConsumed=listener;}

    public SpatialMapView(Context context){this(context,null);}
    public SpatialMapView(Context context,@Nullable AttributeSet attrs){
        super(context,attrs);touchSlop=ViewConfiguration.get(context).getScaledTouchSlop();setWillNotDraw(false);
        scaleDetector=new ScaleGestureDetector(context,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
            @Override public boolean onScaleBegin(ScaleGestureDetector detector){
                if(!currentGesture()||!finiteFocus(detector))return false;
                scaling=true;tapSuppressed=true;panPointer=-1;dragging=false;
                focusX=detector.getFocusX();focusY=detector.getFocusY();
                if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            }
            @Override public boolean onScale(ScaleGestureDetector detector){
                if(!currentGesture())return false;
                if(!finiteFocus(detector))return true;
                float x=detector.getFocusX(),y=detector.getFocusY(),factor=detector.getScaleFactor();
                if(viewport.zoomBy(factor,new ScreenPoint(focusX,focusY),new ScreenPoint(x,y),panGeneration))schedulePanFrame();
                // Consume the detector span even at min/max, so reversing responds immediately.
                focusX=x;focusY=y;return true;
            }
            @Override public void onScaleEnd(ScaleGestureDetector detector){scaling=false;}
        });
        scaleDetector.setQuickScaleEnabled(false);scaleDetector.setStylusScaleEnabled(false);
    }
    private static boolean finiteFocus(ScaleGestureDetector detector){return Float.isFinite(detector.getFocusX())&&Float.isFinite(detector.getFocusY());}
    public void submitState(EventUiState state){
        if(state.getEventData()==null)return;
        if(renderer==null)renderer=new MapRenderer(getContext());
        if(dataset!=state.getEventData()){
            // A fresh immutable aggregate may share the same revision/cache; controller retains
            // only the accepted world viewport, never visitor/business data ownership.
            if(viewport==null)viewport=new ViewportController(state.getEventData().getFloorPlan(),state.getViewport());
            dataset=state.getEventData();
        }
        this.state=state;prepare();
    }
    private void prepare(){
        if(viewport==null||state==null)return;
        viewport.synchronize(state.getViewport(),state.getViewportCommand());
        float paddingPx=getResources().getDimension(com.latticespace.app.R.dimen.spacing_md);
        int l=Math.min(getWidth(),safeInsets.left),t=Math.min(getHeight(),safeInsets.top);
        safeViewport.set(l,t,Math.max(l,getWidth()-safeInsets.right),Math.max(t,getHeight()-safeInsets.bottom));
        if(!viewport.resize(new BoundingBox(safeViewport.left,safeViewport.top,safeViewport.right,safeViewport.bottom),paddingPx,safeViewport.height()>safeViewport.width()?90:0))return;
        if(gestureActive&&viewport.getGeneration()!=panGeneration)finishPan(false);
        if(renderer.prepare(state,viewport.getTransform(),getWidth(),getHeight(),safeViewport,viewport.getRelativeZoom()))invalidate();
        com.latticespace.app.application.state.ViewportCommand command=state.getViewportCommand();
        if(command!=null&&command.getKind()==com.latticespace.app.application.state.ViewportCommand.Kind.FIT_INITIAL&&command.getId()!=executedCommand&&commandConsumed!=null){
            long id=command.getId();post(()->{if(state!=null&&state.getViewportCommand()!=null&&state.getViewportCommand().getId()==id&&viewport!=null&&viewport.isReady()&&commandConsumed!=null&&executedCommand!=id){executedCommand=id;commandConsumed.accept(id);}});
        }
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);finishPan(true);prepare();}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);drawCount++;canvas.drawColor(0xfffaf9f6);if(renderer!=null&&viewport!=null&&viewport.isReady()){int saved=canvas.save();canvas.clipRect(safeViewport);renderer.draw(canvas);canvas.restoreToCount(saved);}}
    /** Clear view-owned graphics references with the Fragment view lifecycle. */
    public void release(){finishPan(true);viewportCommitted=null;commandConsumed=null;renderer=null;viewport=null;state=null;dataset=null;}
    private void renderTransient(){if(renderer!=null&&state!=null&&viewport!=null&&viewport.isReady()&&renderer.prepare(state,viewport.getTransform(),getWidth(),getHeight(),safeViewport,viewport.getRelativeZoom()))invalidate();}
    private boolean currentGesture(){return gestureActive&&viewport!=null&&viewport.isReady()&&viewport.getGeneration()==panGeneration;}
    private void schedulePanFrame(){if(!panFramePending){panFramePending=true;postOnAnimation(panFrame);}}
    private void beginPan(MotionEvent event,int index,boolean suppressTap){
        gestureActive=true;panPointer=event.getPointerId(index);downX=lastX=event.getX(index);downY=lastY=event.getY(index);
        panGeneration=viewport.getGeneration();panStart=viewport.getTransform();tapSuppressed=suppressTap;dragging=false;
    }
    private void movePan(float x,float y){
        if(!currentGesture()){finishPan(false);return;}
        if(!dragging){if(Math.hypot(x-downX,y-downY)<=touchSlop)return;dragging=true;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);}
        float dx=x-lastX,dy=y-lastY;lastX=x;lastY=y;
        if(viewport.panBy(dx,dy,panGeneration))schedulePanFrame();
    }
    /** Commit the last valid visible position on UP/CANCEL, pointer transition or detach.
     * A newer controller generation always wins; it is never overwritten by this gesture. */
    private void finishPan(boolean commit){
        boolean valid=currentGesture(),moved=valid&&panStart!=null&&(Double.compare(panStart.getScale(),viewport.getTransform().getScale())!=0||Double.compare(panStart.getOffsetX(),viewport.getTransform().getOffsetX())!=0||Double.compare(panStart.getOffsetY(),viewport.getTransform().getOffsetY())!=0);
        MapViewportState snapshot=moved&&commit?viewport.snapshotForCommit():null;
        boolean redraw=panFramePending&&commit&&valid;removeCallbacks(panFrame);panFramePending=false;panPointer=-1;dragging=false;panStart=null;gestureActive=false;scaling=false;tapSuppressed=false;
        if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
        if(redraw)renderTransient();
        if(snapshot!=null&&viewportCommitted!=null&&state!=null){
            MapViewportState old=state.getViewport();
            if(Double.compare(old.getRelativeZoom(),snapshot.getRelativeZoom())!=0||!old.getWorldCenter().equals(snapshot.getWorldCenter()))viewportCommitted.accept(snapshot);
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            finishPan(true);
            if(viewport==null||!viewport.isReady()||state==null||state.getLoadStatus()!=com.latticespace.app.application.state.LoadStatus.READY)return false;
            beginPan(event,0,false);scaleDetector.onTouchEvent(event);return true;
        }
        // Once invalidated by a newer viewport/command, ignore the old stream until fresh DOWN.
        if(!currentGesture()){finishPan(false);return true;}
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_MOVE:
                scaleDetector.onTouchEvent(event);
                if(scaling||event.getPointerCount()>1)return true;
                if(panPointer==-1)return true;
                int index=event.findPointerIndex(panPointer);
                if(event.getPointerCount()!=1||index<0){finishPan(true);return true;}
                movePan(event.getX(index),event.getY(index));return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                tapSuppressed=true;panPointer=-1;dragging=false;
                if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
                scaleDetector.onTouchEvent(event);return true;
            case MotionEvent.ACTION_POINTER_UP:
                scaleDetector.onTouchEvent(event);
                if(event.getPointerCount()==2){
                    int remaining=event.getActionIndex()==0?1:0;
                    finishPan(true);beginPan(event,remaining,true);
                }
                return true;
            case MotionEvent.ACTION_UP:
                scaleDetector.onTouchEvent(event);
                boolean tap=panPointer!=-1&&!dragging&&!tapSuppressed;
                int up=event.findPointerIndex(panPointer);
                if(dragging&&up>=0&&event.getPointerCount()==1)movePan(event.getX(up),event.getY(up));
                finishPan(true);if(tap)performClick();return true;
            case MotionEvent.ACTION_CANCEL:scaleDetector.onTouchEvent(event);finishPan(true);return true;
            default:return panPointer!=-1;
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}
    @Override protected void onDetachedFromWindow(){finishPan(true);super.onDetachedFromWindow();}
    @Nullable public MapTransform getTransformSnapshot(){return viewport!=null&&viewport.isReady()?viewport.getTransform():null;}
    public long getDrawCount(){return drawCount;}
    public int getCachedPlaceCount(){return renderer==null?0:renderer.getCachedPlaceCount();}
    public int getLastDrawnPlaceCount(){return renderer==null?0:renderer.getLastDrawnPlaceCount();}
    public long getGeometryBuildCount(){return renderer==null?0:renderer.getGeometryBuildCount();}
    public int getLod(){return renderer==null?0:renderer.getLod();}
}
