package com.latticespace.app.t12;
import org.junit.*;
import static org.junit.Assert.*;
import com.latticespace.app.ui.map.RenderPolicy;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.t11.TestData;
import java.util.*;
public class RenderPolicyTest {
 private StateReducer r;private EventUiState s;
 @Before public void ready(){r=new StateReducer();s=r.reduce(EventUiState.initial(),new LoadRequested(),0);s=r.reduce(s,new LoadSucceeded(s.getLoadGeneration(),TestData.data()),0);}
 private void go(com.latticespace.app.application.action.UiAction a){s=r.reduce(s,a,0);}
 private RenderPolicy.Style style(String id){return RenderPolicy.style(s,id,new StateProjection());}
 @Test public void exactSemanticPalette(){assertEquals(0xffe3f1e9,style(TestData.open().getId()).fill);assertEquals(0xff246044,style(TestData.open().getId()).border);assertEquals(0xffe8e2d6,style(TestData.facility().getId()).fill);}
 @Test public void selectedThenRegisteredPrecedence(){String id=TestData.one().getId();go(new AddSelection(id));assertEquals(0xffdfe8f5,style(id).fill);go(new RequestRegister(id));go(new ConfirmRegister(id,s.getPendingConfirmation().getToken()));assertEquals(0xfff8edcb,style(id).fill);assertEquals(MapVisualState.REGISTERED,style(id).visual);}
 @Test public void selectedFacilityKeepsNeutralAndCheck(){String id=TestData.facility().getId();go(new AddSelection(id));assertEquals(MapVisualState.NOT_APPLICABLE,style(id).visual);assertEquals(0xffe8e2d6,style(id).fill);assertTrue(style(id).selectedOverlay);}
 @Test public void retiredFavoriteCannotAffectFocus(){String id=TestData.open().getId();go(new ToggleFavorite(id));go(new Locate(id));RenderPolicy.Style a=style(id);assertFalse(a.favorite);assertTrue(a.focus);assertEquals(MapVisualState.AVAILABLE,a.visual);}
 @Test public void zoneModeKeepsSemanticBorderAndState(){String id=TestData.one().getId();go(new AddSelection(id));int border=style(id).border;go(new SetMapDisplayMode(MapDisplayMode.ZONE));assertEquals(RenderPolicy.semanticFill(MapVisualState.SELECTED),style(id).fill);assertEquals(border,style(id).border);assertEquals(MapVisualState.SELECTED,style(id).visual);}
 @Test public void unmatchedDimDoesNotMutateSelection(){String id=TestData.open().getId();go(new AddSelection(id));go(new SetQuickZoneFilter("zone_d"));assertEquals(0.28f,style(id).alpha,0);assertTrue(s.getVisitor().getSelectedIds().contains(id));}
 @Test public void lodInitialBoundaries(){assertEquals(0,RenderPolicy.initialLod(0.8));assertEquals(0,RenderPolicy.initialLod(1.499));assertEquals(1,RenderPolicy.initialLod(1.5));assertEquals(2,RenderPolicy.initialLod(2.5));assertEquals(3,RenderPolicy.initialLod(4));assertEquals(3,RenderPolicy.initialLod(8));}
 @Test public void lodHysteresisUpAndDown(){assertEquals(0,RenderPolicy.nextLod(0,1.6));assertEquals(1,RenderPolicy.nextLod(0,1.65));assertEquals(1,RenderPolicy.nextLod(1,1.4));assertEquals(0,RenderPolicy.nextLod(1,1.34));assertEquals(3,RenderPolicy.nextLod(0,8));assertEquals(0,RenderPolicy.nextLod(3,0.8));assertThrows(IllegalArgumentException.class,()->RenderPolicy.initialLod(Double.NaN));}
 @Test public void labelPriorityAndLodFallback(){assertEquals(0,RenderPolicy.priority(true,false,false,MapVisualState.AVAILABLE,true));assertEquals(1,RenderPolicy.priority(false,false,true,MapVisualState.AVAILABLE,false));assertEquals(2,RenderPolicy.priority(false,false,false,MapVisualState.REGISTERED,false));assertEquals("CODE",RenderPolicy.labelOptions(1,"Full Name","Short","CODE")[0]);assertArrayEquals(new String[]{"Full Name","Short","CODE"},RenderPolicy.labelOptions(3,"Full Name","Short","CODE"));}
 @Test public void cancelledUsesDerivedAvailableFill(){String id=TestData.one().getId();go(new RequestRegister(id));go(new ConfirmRegister(id,s.getPendingConfirmation().getToken()));go(new RequestCancel(id));go(new ConfirmCancel(id,s.getPendingConfirmation().getToken()));assertEquals(0xffe3f1e9,style(id).fill);assertEquals(MapVisualState.AVAILABLE,style(id).visual);}
 @Test public void unavailableHasExactNeutralSemanticPalette(){String id=TestData.data().getFloorPlan().getPlacesById().values().stream().filter(p->p.getRegistrationConfig()!=null&&(!p.getRegistrationConfig().isRegistrationOpen()||p.getRegistrationConfig().getInitialAvailableSlots()==0)).findFirst().get().getId();assertEquals(0xffe5e7eb,style(id).fill);assertEquals(0xff475569,style(id).border);}
}
