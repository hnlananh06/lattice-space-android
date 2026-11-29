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
import com.latticespace.app.domain.service.HitTestEngine;

/** One Canvas viewport, no per-place Views or local writable business state. */
public final class SpatialMapView extends View {
    private MapRenderer renderer;
    private final CanvasAccessibilityHelper accessibility;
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
    private long tapRenderRevision=-1;
    private java.util.function.Consumer<String> placeTapped;
    /** null ID means a valid empty tap; ambiguous/stale queries do not dispatch. */
    private java.util.function.IntConsumer lodChanged;
    private int notifiedLod=-1;
    public void setOnLodChanged(java.util.function.IntConsumer listener){lodChanged=listener;}
    private void notifyLod(){if(renderer!=null&&lodChanged!=null&&renderer.getLod()!=notifiedLod){notifiedLod=renderer.getLod();lodChanged.accept(notifiedLod);}}
    public void setOnPlaceTapped(java.util.function.Consumer<String> listener){placeTapped=listener;}
    private java.util.function.Consumer<MapViewportState> viewportCommitted;
    private final Runnable panFrame=()->{panFramePending=false;if(currentGesture())renderTransient();};
    public void setOnViewportCommitted(java.util.function.Consumer<MapViewportState> listener){viewportCommitted=listener;}
    private java.util.function.LongConsumer commandConsumed;
    private long executedCommand,activeCommand,animationGeneration,queuedCommand,queuedGeneration;
    private android.animation.ValueAnimator animator;
    private boolean commandPosted;
    private MapTransform animationStart,commandTarget;
    private java.util.function.Supplier<android.graphics.Rect> commandOcclusion;
    public void setCommandOcclusion(java.util.function.Supplier<android.graphics.Rect> supplier){commandOcclusion=supplier;}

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
        accessibility=new CanvasAccessibilityHelper(this);setFocusable(true);androidx.core.view.ViewCompat.setAccessibilityDelegate(this,accessibility);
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
        this.state=state;prepare();accessibility.invalidateRoot();
    }
    private void prepare(){
        if(viewport==null||state==null)return;
        MapTransform before=viewport.isReady()?viewport.getTransform():null;
        viewport.synchronize(state.getViewport(),state.getViewportCommand());
        float paddingPx=getResources().getDimension(com.latticespace.app.R.dimen.spacing_md);
        int l=Math.min(getWidth(),safeInsets.left),t=Math.min(getHeight(),safeInsets.top);
        safeViewport.set(l,t,Math.max(l,getWidth()-safeInsets.right),Math.max(t,getHeight()-safeInsets.bottom));
        if(!viewport.resize(new BoundingBox(safeViewport.left,safeViewport.top,safeViewport.right,safeViewport.bottom),paddingPx,(isAttachedToWindow()?getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_PORTRAIT:getHeight()>getWidth())?90:0,commandFrame()))return;
        if(gestureActive&&viewport.getGeneration()!=panGeneration)finishPan(false);
        if(animator!=null&&animationGeneration!=viewport.getGeneration())cancelAnimation(false,false);
        com.latticespace.app.application.state.ViewportCommand command=state.getViewportCommand();
        if(command!=null&&command.getId()!=executedCommand&&command.getId()!=activeCommand&&commandConsumed!=null){
            if(queuedCommand!=command.getId()||queuedGeneration!=viewport.getGeneration()){
                queuedCommand=command.getId();queuedGeneration=viewport.getGeneration();commandTarget=viewport.getTransform();animationStart=viewport.constrain(before);
                viewport.setTransientTransform(animationStart,viewport.getGeneration());
            }
            if(!commandPosted){commandPosted=true;post(()->{commandPosted=false;executeCommand();});}
        }
        if(renderer.prepare(state,viewport.getTransform(),getWidth(),getHeight(),safeViewport,viewport.getRelativeZoom()))invalidate();
        notifyLod();

    }
    private BoundingBox commandFrame(){
        double left=safeViewport.left,top=safeViewport.top,right=safeViewport.right,bottom=safeViewport.bottom;
        android.graphics.Rect occlusion=commandOcclusion==null?null:commandOcclusion.get();
        if(occlusion!=null){
            if(occlusion.left>left&&occlusion.left<right)right=occlusion.left;
            else if(occlusion.top>top&&occlusion.top<bottom)bottom=occlusion.top;
        }
        return new BoundingBox(left,top,right,bottom);
    }
    private void executeCommand(){
        if(state==null||viewport==null||!viewport.isReady()||!isAttachedToWindow())return;
        com.latticespace.app.application.state.ViewportCommand command=state.getViewportCommand();
        if(command==null||command.getId()==executedCommand||command.getId()==activeCommand)return;
        cancelAnimation(false,false);finishPan(false);
        MapTransform target=queuedCommand==command.getId()&&commandTarget!=null?commandTarget:viewport.getTransform();long duration=300;
        switch(command.getKind()){
            case FOCUS:
                com.latticespace.app.domain.model.spatial.Place p=state.getEventData().getFloorPlan().getPlacesById().get(command.getPlaceId());
                if(p==null||!p.getId().equals(state.getSheet().getFocusedPlaceId()))return;
                target=viewport.targetForBounds(p.getGeometry().getBounds(),commandFrame(),Math.max(2,viewport.getRelativeZoom()));break;
            case FIT_ROUTE:
                if(state.getRoute().getActiveRoute()==null||!java.util.Objects.equals(command.getRouteRevision(),state.getRoute().getRequestRevision()))return;
                target=viewport.targetForBounds(state.getRoute().getActiveRoute().getPolyline().getBounds(),commandFrame(),8);break;
            case RESET:duration=350;break;
            case ZOOM:duration=150;break;
            case FIT_INITIAL:duration=0;break;
        }
        activeCommand=command.getId();queuedCommand=0;animationGeneration=viewport.getGeneration();
        MapTransform from=animationStart!=null&&animationStart.getRotation()==target.getRotation()?animationStart:viewport.getTransform();
        final MapTransform end=target;final long generation=animationGeneration;
        if(duration==0||!android.animation.ValueAnimator.areAnimatorsEnabled()){
            viewport.setTransientTransform(end,generation);renderTransient();completeAnimation();return;
        }
        android.animation.ValueAnimator next=android.animation.ValueAnimator.ofFloat(0,1);animator=next;next.setDuration(duration);next.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        next.addUpdateListener(value->{
            if(animator!=next||viewport==null||viewport.getGeneration()!=generation){cancelAnimation(false,false);return;}
            double f=(Float)value.getAnimatedValue();MapTransform frame=new MapTransform(from.getScale()+(end.getScale()-from.getScale())*f,from.getOffsetX()+(end.getOffsetX()-from.getOffsetX())*f,from.getOffsetY()+(end.getOffsetY()-from.getOffsetY())*f,end.getRotation());
            if(viewport.setTransientTransform(frame,generation))renderTransient();
        });
        next.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator animation){if(animator==next){animator=null;completeAnimation();}}});next.start();
    }
    private void completeAnimation(){
        long id=activeCommand;activeCommand=0;executedCommand=id;
        if(viewport==null||state==null||viewport.getGeneration()!=animationGeneration)return;
        MapViewportState snapshot=viewport.snapshotForCommit();
        if(viewportCommitted!=null)viewportCommitted.accept(snapshot);
        if(commandConsumed!=null)commandConsumed.accept(id);
    }
    private void cancelAnimation(boolean commit,boolean acknowledge){
        android.animation.ValueAnimator previous=animator;animator=null;if(previous!=null){previous.removeAllListeners();previous.removeAllUpdateListeners();previous.cancel();}
        long id=activeCommand;
        if(id==0&&acknowledge&&state!=null&&state.getViewportCommand()!=null&&state.getViewportCommand().getId()!=executedCommand){id=state.getViewportCommand().getId();animationGeneration=viewport==null?0:viewport.getGeneration();queuedCommand=0;}
        if(id==0)return;activeCommand=0;
        if(acknowledge)executedCommand=id;
        if(commit&&viewport!=null&&viewport.isReady()&&viewport.getGeneration()==animationGeneration&&viewportCommitted!=null){MapViewportState snapshot=viewport.snapshotForCommit();viewportCommitted.accept(snapshot);}
        if(acknowledge&&commandConsumed!=null)commandConsumed.accept(id);
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);finishPan(true);prepare();}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);drawCount++;canvas.drawColor(0xfffaf9f6);if(renderer!=null&&viewport!=null&&viewport.isReady()){int saved=canvas.save();canvas.clipRect(safeViewport);renderer.draw(canvas);canvas.restoreToCount(saved);}}
    /** Clear view-owned graphics references with the Fragment view lifecycle. */
    public void release(){cancelAnimation(true,true);finishPan(true);commandOcclusion=null;placeTapped=null;viewportCommitted=null;commandConsumed=null;lodChanged=null;renderer=null;viewport=null;state=null;dataset=null;}
    private void renderTransient(){if(renderer!=null&&state!=null&&viewport!=null&&viewport.isReady()&&renderer.prepare(state,viewport.getTransform(),getWidth(),getHeight(),safeViewport,viewport.getRelativeZoom()))invalidate();notifyLod();}
    private boolean currentGesture(){return gestureActive&&viewport!=null&&viewport.isReady()&&viewport.getGeneration()==panGeneration;}
    private void schedulePanFrame(){if(!panFramePending){panFramePending=true;postOnAnimation(panFrame);}}
    private void beginPan(MotionEvent event,int index,boolean suppressTap){
        gestureActive=true;panPointer=event.getPointerId(index);downX=lastX=event.getX(index);downY=lastY=event.getY(index);
        panGeneration=viewport.getGeneration();panStart=viewport.getTransform();tapRenderRevision=renderer==null?-1:renderer.getHitRevision(panStart);tapSuppressed=suppressTap;dragging=false;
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
            cancelAnimation(true,true);finishPan(true);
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
                int up=event.findPointerIndex(panPointer);
                boolean tap=panPointer!=-1&&!dragging&&!tapSuppressed&&up>=0&&event.getPointerCount()==1&&Math.hypot(event.getX(up)-downX,event.getY(up)-downY)<=touchSlop;
                HitTestEngine.Result hit=tap&&renderer!=null?renderer.hitTest(event.getX(up),event.getY(up),panStart,tapRenderRevision):null;
                if(dragging&&up>=0&&event.getPointerCount()==1)movePan(event.getX(up),event.getY(up));
                finishPan(true);
                if(hit!=null){performClick();if(placeTapped!=null&&hit.getStatus()!=HitTestEngine.Status.AMBIGUOUS)placeTapped.accept(hit.getPlaceId());}
                return true;
            case MotionEvent.ACTION_CANCEL:scaleDetector.onTouchEvent(event);finishPan(true);return true;
            default:return panPointer!=-1;
        }
    }
    EventUiState accessibilityState(){return state;}
    android.graphics.Rect accessibilityFrame(){BoundingBox frame=commandFrame();return new android.graphics.Rect((int)frame.getMinX(),(int)frame.getMinY(),(int)frame.getMaxX(),(int)frame.getMaxY());}
    String accessibilityHit(float x,float y){if(renderer==null||viewport==null||!viewport.isReady()||!accessibilityFrame().contains((int)x,(int)y))return null;MapTransform t=viewport.getTransform();HitTestEngine.Result result=renderer.hitTest(x,y,t,renderer.getHitRevision(t));return result==null?null:result.getPlaceId();}
    boolean accessibilityClick(String id){if(placeTapped==null||state==null||state.getLoadStatus()!=com.latticespace.app.application.state.LoadStatus.READY)return false;performClick();placeTapped.accept(id);return true;}
    @Override public boolean dispatchHoverEvent(MotionEvent event){return accessibility.dispatchHoverEvent(event)||super.dispatchHoverEvent(event);}
    @Override public boolean dispatchKeyEvent(android.view.KeyEvent event){return accessibility.dispatchKeyEvent(event)||super.dispatchKeyEvent(event);}
    @Override protected void onFocusChanged(boolean gain,int direction,@Nullable android.graphics.Rect old){super.onFocusChanged(gain,direction,old);accessibility.onFocusChanged(gain,direction,old);}
    @Override public boolean performClick(){super.performClick();return true;}
    @Override protected void onDetachedFromWindow(){cancelAnimation(true,true);finishPan(true);super.onDetachedFromWindow();}
    @Nullable public MapTransform getTransformSnapshot(){return viewport!=null&&viewport.isReady()?viewport.getTransform():null;}
    public long getDrawCount(){return drawCount;}
    public int getCachedPlaceCount(){return renderer==null?0:renderer.getCachedPlaceCount();}
    public int getLastDrawnPlaceCount(){return renderer==null?0:renderer.getLastDrawnPlaceCount();}
    public long getGeometryBuildCount(){return renderer==null?0:renderer.getGeometryBuildCount();}
    public int getLod(){return renderer==null?0:renderer.getLod();}
}
