package com.latticespace.app.ui.common;

import android.content.Context;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.latticespace.app.R;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.EventUiState;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.service.RoutingEngine;
import com.latticespace.app.ui.explore.PlaceExplorerSheet;
import java.util.*;
import java.util.function.*;

/** Native confirmations/choices only; committed route state remains in the reducer. */
public final class RouteActions {
 private RouteActions(){}
 public static void directions(Context context,Supplier<EventUiState> current,Consumer<UiAction> dispatch,String id){
  EventUiState s=current.get();if(s==null)return;
  if(s.getRoute().getActiveRoute()==null){open(dispatch,new RouteDraft(null,Collections.singletonList(id)));return;}
  new MaterialAlertDialogBuilder(context).setTitle(R.string.ui_directions).setItems(new String[]{context.getString(R.string.ui_route_append),context.getString(R.string.ui_route_new)},(dialog,which)->{
   EventUiState latest=current.get();if(latest==null)return;RouteResult active=latest.getRoute().getActiveRoute();
   if(which==1||active==null){open(dispatch,new RouteDraft(null,Collections.singletonList(id)));return;}
   RouteRequest request=active.getRequest();if(id.equals(request.getOriginId())||request.getOrderedStopIds().contains(id)){notice(context,R.string.ui_route_duplicate);return;}
   if(request.getOrderedStopIds().size()>=RoutingEngine.MAX_STOPS){notice(context,R.string.ui_route_limit);return;}
   List<String> stops=new ArrayList<>(request.getOrderedStopIds());stops.add(id);open(dispatch,new RouteDraft(request.getOriginId(),stops));
  }).setNegativeButton(R.string.ui_close,null).show();
 }
 public static void selected(Context context,EventUiState state,Consumer<UiAction> dispatch){
  List<String> ids=new ArrayList<>(state.getVisitor().getSelectedIds());
  if(ids.size()<=RoutingEngine.MAX_STOPS){open(dispatch,new RouteDraft(null,ids));return;}
  String[] labels=new String[ids.size()];boolean[] checked=new boolean[ids.size()];for(int i=0;i<ids.size();i++){Place p=state.getEventData().getFloorPlan().getPlacesById().get(ids.get(i));labels[i]=PlaceExplorerSheet.compactCode(p)+" · "+p.getDisplayName();}
  new MaterialAlertDialogBuilder(context).setTitle(R.string.ui_route_limit).setMultiChoiceItems(labels,checked,(dialog,index,value)->{if(value){int count=0;for(boolean b:checked)if(b)count++;if(count>RoutingEngine.MAX_STOPS){checked[index]=false;((androidx.appcompat.app.AlertDialog)dialog).getListView().setItemChecked(index,false);}}}).setPositiveButton(R.string.ui_confirm,(dialog,which)->{List<String> stops=new ArrayList<>();for(int i=0;i<ids.size();i++)if(checked[i])stops.add(ids.get(i));open(dispatch,new RouteDraft(null,stops));}).setNegativeButton(R.string.ui_close,null).show();
 }
 private static void open(Consumer<UiAction> dispatch,RouteDraft draft){dispatch.accept(new EditRouteDraft(draft));dispatch.accept(new OpenRoutePlanner());}
 private static void notice(Context c,int message){new MaterialAlertDialogBuilder(c).setMessage(message).setPositiveButton(R.string.ui_confirm,null).show();}
}
