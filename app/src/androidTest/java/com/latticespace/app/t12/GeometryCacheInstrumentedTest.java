package com.latticespace.app.t12;
import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import android.graphics.*;
import java.util.*;
import com.latticespace.app.ui.map.*;
import com.latticespace.app.domain.model.geometry.WorldPoint;
import com.latticespace.app.domain.model.geometry.Polygon;
@RunWith(AndroidJUnit4.class)
public class GeometryCacheInstrumentedTest {
 @Test public void polygonHoleRemainsTransparentAndCannotContainLabel(){Polygon p=new Polygon(Arrays.asList(new WorldPoint(0,0),new WorldPoint(100,0),new WorldPoint(100,100),new WorldPoint(0,100)),Collections.singletonList(Arrays.asList(new WorldPoint(40,40),new WorldPoint(40,60),new WorldPoint(60,60),new WorldPoint(60,40))));GeometryCache.Shape shape=new GeometryCache.Shape(p);Bitmap b=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(Color.WHITE);Paint paint=new Paint();paint.setColor(Color.BLACK);shape.draw(c,paint);assertEquals(Color.BLACK,b.getPixel(10,10));assertEquals(Color.WHITE,b.getPixel(50,50));shape.prepareScreen(new MapTransform(1,0,0),new Rect(0,0,100,100));assertTrue(shape.containsScreenRect(5,5,15,15));assertFalse(shape.containsScreenRect(45,45,55,55));b.recycle();}
 @Test public void concavePolygonIsNotItsBoundingRectangle(){Polygon p=new Polygon(Arrays.asList(new WorldPoint(0,0),new WorldPoint(100,0),new WorldPoint(100,30),new WorldPoint(30,30),new WorldPoint(30,100),new WorldPoint(0,100)),Collections.emptyList());GeometryCache.Shape shape=new GeometryCache.Shape(p);Bitmap b=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(Color.WHITE);Paint paint=new Paint();paint.setColor(Color.BLACK);shape.draw(c,paint);assertEquals(Color.WHITE,b.getPixel(70,70));assertEquals(Color.BLACK,b.getPixel(10,70));b.recycle();}
}
