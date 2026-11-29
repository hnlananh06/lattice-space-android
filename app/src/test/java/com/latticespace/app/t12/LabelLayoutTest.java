package com.latticespace.app.t12;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.ui.map.LabelLayout;
public class LabelLayoutTest {
 private final LabelLayout.Measurer measure=(text,role)->new LabelLayout.Size(text.length()*10,10);
 private LabelLayout.Candidate c(String id,int priority,double x,double y,String...text){return new LabelLayout.Candidate(id,priority,x,y,0,text,(a,b,d,e)->true);}
 @Test public void highPriorityWinsCollisionRegardlessInputOrder(){List<LabelLayout.Placed> out=LabelLayout.layout(Arrays.asList(c("ordinary",5,50,50,"place"),c("focus",0,50,50,"focus")),measure,0,0,200,100,4,4);assertEquals(1,out.size());assertEquals("focus",out.get(0).id);}
 @Test public void fallbackAndPaddingRespectAvailableShape(){LabelLayout.Candidate c=new LabelLayout.Candidate("a",1,50,50,0,new String[]{"too long","short","A"},(l,t,r,b)->r-l<=30);List<LabelLayout.Placed> out=LabelLayout.layout(Collections.singletonList(c),measure,0,0,100,100,4,4);assertEquals("A",out.get(0).text);}
 @Test public void noRoomMeansGeometryOnly(){assertTrue(LabelLayout.layout(Collections.singletonList(c("a",1,5,5,"too long")),measure,0,0,20,20,4,4).isEmpty());}
 @Test public void collisionGapIsEnforced(){List<LabelLayout.Placed> out=LabelLayout.layout(Arrays.asList(c("a",1,25,25,"A"),c("b",1,46,25,"B")),measure,0,0,100,100,4,4);assertEquals(1,out.size());}
 @Test public void stableTieBreakById(){List<LabelLayout.Placed> out=LabelLayout.layout(Arrays.asList(c("z",2,50,50,"A"),c("a",2,50,50,"B")),measure,0,0,100,100,4,4);assertEquals("a",out.get(0).id);assertThrows(UnsupportedOperationException.class,()->out.clear());}
 @Test public void containsPredicatePreventsLabelsAcrossPolygonHoles(){LabelLayout.Candidate c=new LabelLayout.Candidate("hole",0,50,50,0,new String[]{"A"},(l,t,r,b)->!(l<60&&r>40&&t<60&&b>40));assertTrue(LabelLayout.layout(Collections.singletonList(c),measure,0,0,100,100,4,4).isEmpty());}
 @Test public void reservedIconBoundsPreventTextOverlap(){List<LabelLayout.Placed> out=LabelLayout.layout(Collections.singletonList(c("label",0,50,50,"A")),measure,0,0,100,100,4,4,Collections.singletonList(new LabelLayout.Box(42,42,58,58)));assertTrue(out.isEmpty());}
 @Test public void codeFallbackUsesOwnMeasuredFontRole(){LabelLayout.Candidate c=new LabelLayout.Candidate("a",1,50,50,3,new String[]{"Long name","A"},new int[]{3,0},(l,t,r,b)->r-l<=30);List<LabelLayout.Placed> out=LabelLayout.layout(Collections.singletonList(c),measure,0,0,100,100,4,4);assertEquals(0,out.get(0).role);}
 @Test public void overlappingFacilityMarkersAreDeclutteredWithoutMovingAnchors(){List<LabelLayout.Icon> icons=Arrays.asList(new LabelLayout.Icon("info",3,new LabelLayout.Box(0,0,16,16)),new LabelLayout.Icon("register",3,new LabelLayout.Box(5,0,21,16)),new LabelLayout.Icon("exit",3,new LabelLayout.Box(50,0,66,16)));Set<String> visible=LabelLayout.declutterIcons(icons,2);assertEquals(new LinkedHashSet<>(Arrays.asList("exit","info")),visible);assertThrows(UnsupportedOperationException.class,()->visible.clear());}
 @Test public void focusedFacilityWinsMarkerCollision(){List<LabelLayout.Icon> icons=Arrays.asList(new LabelLayout.Icon("info",3,new LabelLayout.Box(0,0,16,16)),new LabelLayout.Icon("register",0,new LabelLayout.Box(5,0,21,16)));assertEquals(Collections.singleton("register"),LabelLayout.declutterIcons(icons,2));}
 @Test public void alternativeZoneAnchorIsTriedAndPlacedOnlyOnce(){List<LabelLayout.Placed> out=LabelLayout.layout(Arrays.asList(c("icon",0,50,50,"i"),c("zone_a",4,50,50,"A"),c("zone_a",4,100,50,"A"),c("zone_a",4,150,50,"A")),measure,0,0,200,100,4,4);assertEquals(2,out.size());assertEquals(100,out.get(1).left+9,0);}
}
