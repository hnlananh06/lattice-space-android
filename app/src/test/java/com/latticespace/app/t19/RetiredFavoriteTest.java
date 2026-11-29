package com.latticespace.app.t19;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.ui.map.RenderPolicy;
import com.latticespace.app.t11.TestData;
public class RetiredFavoriteTest {
 private final StateReducer reducer=new StateReducer();
 private EventUiState ready(){EventUiState s=reducer.reduce(EventUiState.initial(),new LoadRequested(),0);return reducer.reduce(s,new LoadSucceeded(s.getLoadGeneration(),TestData.data()),0);}
 @Test public void retiredActionsAreIdentityNoOpsEvenBeforeLoad(){EventUiState initial=EventUiState.initial();assertSame(initial,reducer.reduce(initial,new ToggleFavorite("plc_0001"),0));assertSame(initial,reducer.reduce(initial,new UndoFavorite(1),0));}
 @Test public void retiredActionsPreserveFocusSelectionRegistrationDiscoveryAndRoute(){EventUiState s=ready();String id=TestData.open().getId();s=reducer.reduce(s,new AddSelection(id),0);s=reducer.reduce(s,new Locate(id),0);EventUiState before=s;assertSame(before,reducer.reduce(s,new ToggleFavorite(id),0));assertSame(before,reducer.reduce(s,new UndoFavorite(1),0));assertNull(s.getFavoriteUndo());assertTrue(new StateProjection().favorites(s).isEmpty());assertFalse(RenderPolicy.style(s,id,new StateProjection()).favorite);}
 @Test public void legacyFavoriteInputCannotPopulateStateOrCanvas(){EventUiState s=ready();String id=TestData.open().getId();VisitorState v=new VisitorState(Collections.emptySet(),Collections.singleton(id),Collections.emptyMap());assertTrue(v.getFavoriteIds().isEmpty());assertThrows(UnsupportedOperationException.class,()->v.getFavoriteIds().add(id));EventUiState.Builder b=s.edit();b.visitor=v;s=b.build();assertFalse(RenderPolicy.style(s,id,new StateProjection()).favorite);}
}
