package com.latticespace.app.ui.map;

import android.content.Context;
import android.graphics.*;
import androidx.core.content.res.ResourcesCompat;
import com.latticespace.app.R;

/** Shared screen-space route samples and map markers; resources are prepared once. */
public final class RouteMarkerPainter {
    public static final float HALO_DP=5, LINE_DP=3, RADIUS_DP=12;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG),text=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF badge=new RectF();
    private final float density,baseline;
    private final float[] widths=new float[4];
    public RouteMarkerPainter(Context context){density=context.getResources().getDisplayMetrics().density;text.setTypeface(ResourcesCompat.getFont(context,R.font.plus_jakarta_sans_semibold));text.setTextSize(12*context.getResources().getDisplayMetrics().scaledDensity);text.setTextAlign(Paint.Align.CENTER);text.setColor(RenderPolicy.ROUTE_START);Paint.FontMetrics fm=text.getFontMetrics();baseline=-(fm.ascent+fm.descent)/2;for(int i=1;i<=3;i++)widths[i]=Math.max(RADIUS_DP*density,text.measureText(String.valueOf(i))/2+5*density); }
    public float halfWidth(String value){return value.length()==1&&value.charAt(0)>='1'&&value.charAt(0)<='3'?widths[value.charAt(0)-'0']:Math.max(RADIUS_DP*density,text.measureText(value)/2+5*density);}
    public void origin(Canvas c,float x,float y){paint.setStyle(Paint.Style.FILL);paint.setColor(RenderPolicy.ROUTE_START);c.drawCircle(x,y,5*density,paint);}
    public void anchor(Canvas c,float x,float y){paint.setStyle(Paint.Style.FILL);paint.setColor(RenderPolicy.ROUTE_STOP);c.drawCircle(x,y,4*density,paint);}
    public void line(Canvas c,float x1,float y1,float x2,float y2){paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeWidth(HALO_DP*density);paint.setColor(Color.WHITE);c.drawLine(x1,y1,x2,y2,paint);paint.setStrokeWidth(LINE_DP*density);paint.setColor(RenderPolicy.ROUTE_COLOR);c.drawLine(x1,y1,x2,y2,paint);}
    public void stop(Canvas c,float x,float y,String value){float hw=halfWidth(value),radius=RADIUS_DP*density;badge.set(x-hw,y-radius,x+hw,y+radius);paint.setStyle(Paint.Style.FILL);paint.setColor(RenderPolicy.ROUTE_STOP);c.drawRoundRect(badge,radius,radius,paint);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.5f*density);paint.setColor(Color.WHITE);c.drawRoundRect(badge,radius,radius,paint);paint.setStyle(Paint.Style.FILL);c.drawText(value,x,y+baseline,text);}
}
