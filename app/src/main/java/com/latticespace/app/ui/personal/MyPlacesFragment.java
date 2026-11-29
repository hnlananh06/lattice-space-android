package com.latticespace.app.ui.personal;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.*;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.latticespace.app.R;
import com.latticespace.app.ui.common.*;
import com.latticespace.app.ui.explore.ContextPanels;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.service.DiscoveryEngine;
import java.util.*;

public final class MyPlacesFragment extends PageFragment {
 private boolean registered=true;private String query="";private int order;private PlaceListAdapter adapter;private RecyclerView list;private LinearLayout empty;private TextView count;
 protected int title(){return R.string.ui_my_places;}
 @Override public void onCreate(Bundle b){super.onCreate(b);registered=b!=null?b.getBoolean("registered"):getArguments()==null||getArguments().getBoolean("registered",true);if(b!=null){query=b.getString("query","");order=b.getInt("order");}}
 @Override public void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("registered",registered);b.putString("query",query);b.putInt("order",order);}
 protected void content(EventUiState s){
  TabLayout tabs=new TabLayout(requireContext());tabs.setId(R.id.my_places_tabs);tabs.addTab(tabs.newTab().setText(R.string.ui_registered));tabs.addTab(tabs.newTab().setText(R.string.ui_selected));tabs.selectTab(tabs.getTabAt(registered?0:1));body.addView(tabs);tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener(){public void onTabSelected(TabLayout.Tab t){registered=t.getPosition()==0;showList();}public void onTabUnselected(TabLayout.Tab t){}public void onTabReselected(TabLayout.Tab t){}});
  LinearLayout search=UiKit.row(requireContext());EditText input=UiKit.input(requireContext(),t(R.string.ui_search_hint));input.setId(R.id.my_places_query);input.setText(query);search.addView(input,new LinearLayout.LayoutParams(0,UiKit.dp(requireContext(),56),1));search.addView(UiKit.button(requireContext(),t(R.string.ui_sort),false,()->new MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.ui_sort).setSingleChoiceItems(new String[]{t(R.string.ui_sort_saved),t(R.string.ui_sort_name),t(R.string.ui_sort_code)},order,(d,w)->{order=w;d.dismiss();showList();}).show()));body.addView(search);UiKit.watch(input,value->{query=value;showList();});count=UiKit.body(body,"");
  list=new RecyclerView(requireContext());list.setLayoutManager(getResources().getConfiguration().screenWidthDp>=840?new GridLayoutManager(requireContext(),2):new LinearLayoutManager(requireContext()));adapter=new PlaceListAdapter(p->explore(new TapPlace(p.getId())),p->explore(new Locate(p.getId())));adapter.setMoreActions((anchor,p)->{PopupMenu menu=new PopupMenu(requireContext(),anchor);menu.getMenu().add(t(R.string.ui_locate)).setOnMenuItemClickListener(item->{explore(new Locate(p.getId()));return true;});menu.getMenu().add(t(R.string.ui_directions)).setOnMenuItemClickListener(item->{RouteActions.directions(requireContext(),()->state,a->{model.dispatch(a);if(a instanceof OpenRoutePlanner)explore(null);},p.getId());return true;});menu.getMenu().add(t(registered?R.string.ui_cancel_registration:R.string.selection_remove).replace("%1$s",com.latticespace.app.ui.explore.PlaceExplorerSheet.compactCode(p))).setOnMenuItemClickListener(item->{model.dispatch(registered?new RequestCancel(p.getId()):new RemoveSelection(p.getId()));return true;});menu.show();});list.setAdapter(adapter);body.addView(list,new LinearLayout.LayoutParams(-1,UiKit.dp(requireContext(),getResources().getConfiguration().orientation==2?220:460)));empty=UiKit.column(requireContext());body.addView(empty);showList();
 }
 private void showList(){if(adapter==null||state==null)return;List<Place> values=new ArrayList<>(registered?projection.registered(state):projection.selected(state));String q=DiscoveryEngine.normalize(query);values.removeIf(p->!DiscoveryEngine.normalize(p.getDisplayName()+" "+p.getShortName()+" "+p.getCode()+" "+com.latticespace.app.ui.explore.PlaceExplorerSheet.compactCode(p)).contains(q));if(order==1)values.sort(Comparator.comparing(p->DiscoveryEngine.normalize(p.getDisplayName())));else if(order==2)values.sort(Comparator.comparing(Place::getCode));count.setText(getString(R.string.ui_result_count,values.size()));list.setVisibility(values.isEmpty()?View.GONE:View.VISIBLE);empty.setVisibility(values.isEmpty()?View.VISIBLE:View.GONE);empty.removeAllViews();if(values.isEmpty()){ContextPanels.empty(empty,!query.isEmpty()?R.string.ui_no_results:registered?R.string.ui_empty_registered:R.string.ui_empty_selected,!query.isEmpty()?R.string.ui_no_results_hint:registered?R.string.ui_empty_registered_hint:R.string.ui_empty_selected_hint);UiKit.action(empty,t(R.string.ui_explore),true,()->explore(null));}adapter.render(state,values);}
 @Override public void onDestroyView(){if(list!=null)list.setAdapter(null);list=null;adapter=null;empty=null;count=null;super.onDestroyView();}
}
