package com.latticespace.app.ui.map;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;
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
    private java.util.function.LongConsumer commandConsumed;
    private long executedCommand;
    public void setOnViewportCommandConsumed(java.util.function.LongConsumer listener){commandConsumed=listener;}

    public SpatialMapView(Context context){this(context,null);}
    public SpatialMapView(Context context,@Nullable AttributeSet attrs){super(context,attrs);setWillNotDraw(false);}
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
        if(!viewport.resize(new BoundingBox(0,0,getWidth(),getHeight()),paddingPx,getHeight()>getWidth()?90:0))return;
        if(renderer.prepare(state,viewport.getTransform(),getWidth(),getHeight()))invalidate();
        com.latticespace.app.application.state.ViewportCommand command=state.getViewportCommand();
        if(command!=null&&command.getKind()==com.latticespace.app.application.state.ViewportCommand.Kind.FIT_INITIAL&&command.getId()!=executedCommand&&commandConsumed!=null){
            long id=command.getId();post(()->{if(state!=null&&state.getViewportCommand()!=null&&state.getViewportCommand().getId()==id&&viewport!=null&&viewport.isReady()&&commandConsumed!=null&&executedCommand!=id){executedCommand=id;commandConsumed.accept(id);}});
        }
    }
    @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);prepare();}
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);drawCount++;if(renderer!=null&&viewport!=null&&viewport.isReady())renderer.draw(canvas);else canvas.drawColor(0xfffaf9f6);}
    /** Clear view-owned graphics references with the Fragment view lifecycle. */
    public void release(){commandConsumed=null;renderer=null;viewport=null;state=null;dataset=null;}
    @Nullable public MapTransform getTransformSnapshot(){return viewport!=null&&viewport.isReady()?viewport.getTransform():null;}
    public long getDrawCount(){return drawCount;}
    public int getCachedPlaceCount(){return renderer==null?0:renderer.getCachedPlaceCount();}
    public int getLastDrawnPlaceCount(){return renderer==null?0:renderer.getLastDrawnPlaceCount();}
    public long getGeometryBuildCount(){return renderer==null?0:renderer.getGeometryBuildCount();}
    public int getLod(){return renderer==null?0:renderer.getLod();}
}
