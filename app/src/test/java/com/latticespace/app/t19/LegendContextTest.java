package com.latticespace.app.t19;
import org.junit.*;
import static org.junit.Assert.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.t11.TestData;
public class LegendContextTest {
 private StateReducer r;private EventUiState s;
 @Before public void ready(){r=new StateReducer();s=r.reduce(EventUiState.initial(),new LoadRequested(),0);s=r.reduce(s,new LoadSucceeded(s.getLoadGeneration(),TestData.data()),0);}
 private void go(com.latticespace.app.application.action.UiAction a){s=r.reduce(s,a,0);}
 @Test public void legendRetainsFocusAndRestoresSelectedTabAndHeight(){String id=TestData.open().getId();go(new TapPlace(id));go(new AddSelection(id));go(new SetSheetTab(SheetTab.SELECTED));go(new SetSheetHeight(SheetHeight.EXPANDED));EventUiState before=s;go(new ShowLegend());assertEquals(id,s.getSheet().getFocusedPlaceId());assertSame(before.getVisitor(),s.getVisitor());assertSame(before.getViewport(),s.getViewport());go(new DismissContext());assertEquals(SheetTab.SELECTED,s.getSheet().getTab());assertEquals(SheetHeight.EXPANDED,s.getSheet().getHeight());assertEquals(id,s.getSheet().getFocusedPlaceId());}
 @Test public void emptyTapKeepsLegendAndDoesNotResurrectFocusOnClose(){go(new TapPlace(TestData.open().getId()));go(new ShowLegend());go(new ClearFocus());assertEquals(SheetContext.LEGEND,s.getSheet().getContext());assertNull(s.getSheet().getFocusedPlaceId());go(new DismissContext());assertEquals(SheetContext.NONE,s.getSheet().getContext());assertNull(s.getSheet().getFocusedPlaceId());assertEquals(SheetHeight.HIDDEN,s.getSheet().getHeight());}
 @Test public void placeTapLeavesLegendForNewInformationAndPreservesSelection(){String old=TestData.open().getId(),next=TestData.facility().getId();go(new TapPlace(old));go(new AddSelection(old));go(new SetSheetTab(SheetTab.SELECTED));go(new ShowLegend());go(new TapPlace(next));assertEquals(SheetContext.PLACE_EXPLORER,s.getSheet().getContext());assertEquals(SheetTab.INFO,s.getSheet().getTab());assertEquals(next,s.getSheet().getFocusedPlaceId());assertTrue(s.getVisitor().getSelectedIds().contains(old));}
}
