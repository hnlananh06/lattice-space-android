package com.latticespace.app.ui.map;
import android.graphics.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.latticespace.app.domain.model.geometry.Rectangle;
import org.junit.Test;import org.junit.runner.RunWith;import static org.junit.Assert.*;
/** Round-join rectangle strokes must retain their full-resolution raster. */
@RunWith(AndroidJUnit4.class) public class StrokePrimitiveInstrumentedTest {
 @Test public void roundedStrokeRetainsExactRasterForBothRotations(){
  for(float width:new float[]{.6f,1,2,4})for(int rotation:new int[]{0,90}){
   Bitmap expected=Bitmap.createBitmap(180,180,Bitmap.Config.ARGB_8888),actual=Bitmap.createBitmap(180,180,Bitmap.Config.ARGB_8888);Canvas ref=new Canvas(expected);Canvas result=new Canvas(actual);ref.drawColor(Color.WHITE);result.drawColor(Color.WHITE);ref.rotate(rotation,90,90);result.rotate(rotation,90,90);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(width);p.setColor(0xff245f45);RectF r=new RectF(20.25f,20.5f,150.75f,130.25f);ref.drawRect(r,p);new GeometryCache.Shape(new Rectangle(r.left,r.top,r.width(),r.height())).draw(result,p);int[] a=new int[180*180],b=new int[a.length];expected.getPixels(a,0,180,0,0,180,180);actual.getPixels(b,0,180,0,0,180,180);assertArrayEquals("full raster at stroke "+width+" rotation "+rotation,a,b);expected.recycle();actual.recycle();
  }
 }
}
