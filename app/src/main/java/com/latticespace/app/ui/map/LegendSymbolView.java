package com.latticespace.app.ui.map;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import androidx.core.content.res.ResourcesCompat;
import com.latticespace.app.R;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.spatial.Place;

/** Non-interactive samples of the shared semantic tokens, zone identity and actual glyphs. */
public final class LegendSymbolView extends View {
    private final RouteMarkerPainter routePainter;
    private final Paint paint=new Paint(3);
    private final RectF box=new RectF();
    private final Path check=MapGlyphs.check(),ticket=MapGlyphs.ticketCheck(),glyph;
    private final String kind,zoneCode;
    private final MapVisualState visual;
    private final int fill,border,rotation;
    private final boolean directional;
    private final float density,textBaseline;
    private final DashPathEffect dash;
    public LegendSymbolView(Context context){
        this(context,null,"state",MapVisualState.AVAILABLE,null,0,MapDisplayMode.STATUS,0,0,null);
    }
    public LegendSymbolView(Context c,EventData data,String kind,MapVisualState visual,Place sample,int zoneColor,MapDisplayMode legacyMode,int lod,int rotation,String zoneCode){
        super(c);routePainter=new RouteMarkerPainter(c);this.kind=kind;this.visual=visual;this.rotation=rotation;this.zoneCode=zoneCode;density=getResources().getDisplayMetrics().density;
        fill=kind.equals("zone")?zoneColor:RenderPolicy.semanticFill(visual);
        border=kind.equals("zone")?MapGlyphs.zoneBorder(zoneColor):RenderPolicy.semanticBorder(visual);
        Path arrow=sample==null?null:GeometryCache.directionalIcon(data,sample);directional=arrow!=null;glyph=directional?arrow:sample==null?null:MapGlyphs.functions().get(sample.getSubtype());
        dash=new DashPathEffect(new float[]{RenderPolicy.FOCUS_DASH_DP*density,RenderPolicy.FOCUS_GAP_DP*density},0);
        paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);paint.setTypeface(ResourcesCompat.getFont(c,R.font.plus_jakarta_sans_semibold));paint.setTextSize(10*getResources().getDisplayMetrics().scaledDensity);paint.setTextAlign(Paint.Align.CENTER);Paint.FontMetrics metrics=paint.getFontMetrics();textBaseline=-(metrics.ascent+metrics.descent)/2;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);float cx=getWidth()/2f,cy=getHeight()/2f,size=20*density;box.set(cx-size/2,cy-size/2,cx+size/2,cy+size/2);paint.setPathEffect(null);paint.setStyle(Paint.Style.FILL);paint.setColor(fill);paint.setAlpha(kind.equals("zone")?RenderPolicy.ZONE_BACKGROUND_ALPHA:255);
        if(kind.startsWith("route")){if(kind.equals("routeLine"))routePainter.line(c,cx-9*density,cy,cx+9*density,cy);else if(kind.equals("routeOrigin"))routePainter.origin(c,cx,cy);else routePainter.stop(c,cx,cy,"1");return;}
        if(kind.equals("dimmed")){int saved=c.saveLayerAlpha(0,0,getWidth(),getHeight(),Math.round(255*RenderPolicy.FILTER_ALPHA));c.drawRect(box,paint);paint.setColor(border);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(RenderPolicy.placeStrokeDp(visual,false,false)*density);c.drawRect(box,paint);c.restoreToCount(saved);return;}
        c.drawRect(box,paint);paint.setAlpha(255);paint.setColor(kind.equals("focus")?RenderPolicy.FOCUS_COLOR:border);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth((kind.equals("focus")?RenderPolicy.FOCUS_STROKE_DP:kind.equals("restricted")||kind.equals("zone")?1.5f:RenderPolicy.placeStrokeDp(visual,false,false))*density);
        if(kind.equals("focus")||kind.equals("zone"))paint.setPathEffect(dash);c.drawRect(box,paint);paint.setPathEffect(null);
        if(kind.equals("zone")&&zoneCode!=null){paint.setStyle(Paint.Style.FILL);paint.setColor(RenderPolicy.semanticBorder(MapVisualState.SELECTED));c.drawText(zoneCode,cx,cy+textBaseline,paint);return;}
        if(kind.equals("function")&&glyph!=null){paint.setStrokeWidth(1.5f*density);int save=c.save();if(directional)c.rotate(rotation,cx,cy);unit(c,glyph,cx,cy,18*density);c.restoreToCount(save);}
        if(visual==MapVisualState.SELECTED||visual==MapVisualState.REGISTERED){paint.setStrokeWidth(2*density);unit(c,visual==MapVisualState.REGISTERED?ticket:check,cx,cy,(visual==MapVisualState.REGISTERED?14:10)*density);}
        if(visual==MapVisualState.UNAVAILABLE&&!kind.equals("restricted")){paint.setStrokeWidth(1.5f*density);c.drawCircle(cx,cy,4*density,paint);c.drawLine(cx-3*density,cy+3*density,cx+3*density,cy-3*density,paint);}
    }
    private void unit(Canvas c,Path path,float x,float y,float size){int save=c.save();c.translate(x,y);c.scale(size,size);float old=paint.getStrokeWidth();paint.setStrokeWidth(old/size);c.drawPath(path,paint);paint.setStrokeWidth(old);c.restoreToCount(save);}
}
