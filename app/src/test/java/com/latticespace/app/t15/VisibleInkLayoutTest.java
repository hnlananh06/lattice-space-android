package com.latticespace.app.t15;

import static org.junit.Assert.*;
import java.util.*;
import org.junit.Test;
import com.latticespace.app.ui.map.LabelLayout;

public class VisibleInkLayoutTest {
    // Advance/line height include whitespace; only the ink rectangle occupies the booth.
    private final LabelLayout.Measurer font=(text,role)->new LabelLayout.Size(80,40,-29,-11,29,11);
    private LabelLayout.Candidate code(String id,double x){return new LabelLayout.Candidate(id,5,x,50,0,new String[]{"B15"},(l,t,r,b)->r-l<=60&&b-t<=24).useVisibleInk();}
    @Test public void glyphFitsEvenWhenAdvanceAndLineBoxExceedBooth(){
        List<LabelLayout.Placed> out=LabelLayout.layout(Collections.singletonList(code("booth",50)),font,0,0,100,100,4,4);assertEquals(1,out.size());assertEquals("B15",out.get(0).text);
        assertTrue(LabelLayout.layout(Collections.singletonList(new LabelLayout.Candidate("legacy",5,50,50,0,new String[]{"B15"},(l,t,r,b)->r-l<=60&&b-t<=24)),font,0,0,100,100,4,4).isEmpty());
    }
    @Test public void reservedIconsStillRejectActualInkCollisionWithRequiredGap(){
        assertTrue(LabelLayout.layout(Collections.singletonList(code("booth",50)),font,0,0,100,100,4,4,Collections.singletonList(new LabelLayout.Box(81,40,90,60))).isEmpty());
        assertEquals(1,LabelLayout.layout(Collections.singletonList(code("booth",50)),font,0,0,100,100,4,4,Collections.singletonList(new LabelLayout.Box(84,40,90,60))).size());
    }
    @Test public void equivalentBoothsHaveSameEligibilityRegardlessInputOrder(){
        List<LabelLayout.Candidate> forward=Arrays.asList(code("b",110),code("a",40)),reverse=Arrays.asList(code("a",40),code("b",110));
        List<LabelLayout.Placed> a=LabelLayout.layout(forward,font,0,0,200,100,4,4),b=LabelLayout.layout(reverse,font,0,0,200,100,4,4);assertEquals(2,a.size());assertEquals(a.get(0).id,b.get(0).id);assertEquals(a.get(1).id,b.get(1).id);
    }
    @Test public void translatedLabelsRetainTextAndUseInkForViewportClipping(){
        LabelLayout.Placed before=LabelLayout.layout(Collections.singletonList(code("booth",50)),font,0,0,100,100,4,4).get(0);
        LabelLayout.Placed after=LabelLayout.translate(new LabelLayout.Placed[]{before},10,-5)[0];assertSame(before.text,after.text);assertEquals(before.left+10,after.left,0);assertEquals(before.top-5,after.top,0);
        assertTrue(after.inside(30,33,90,57));assertFalse(after.inside(31,33,90,57));
    }
}
