package com.latticespace.app.ui.personal;
import android.os.Bundle;
import android.widget.*;
import com.latticespace.app.R;
import com.latticespace.app.ui.common.UiKit;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction.*;
import androidx.navigation.fragment.NavHostFragment;
public final class PersonalSpaceFragment extends PageFragment {
 protected int title(){return R.string.ui_personal;}
 private void list(boolean registered){Bundle b=new Bundle();b.putBoolean("registered",registered);NavHostFragment.findNavController(this).navigate(R.id.my_places_fragment,b);}
 protected void content(EventUiState s){
  LinearLayout header=card(body);header.setBackground(UiKit.surface(requireContext(),R.color.brand_primary,8));TextView name=UiKit.title(header,t(R.string.ui_guest));name.setTextColor(-1);TextView hint=UiKit.body(header,t(R.string.ui_guest_hint));hint.setTextColor(-1);
  LinearLayout stats=UiKit.row(requireContext());for(boolean registered:new boolean[]{true,false}){int count=registered?projection.registeredIds(s).size():s.getVisitor().getSelectedIds().size();com.google.android.material.button.MaterialButton stat=UiKit.button(requireContext(),count+"\n"+t(registered?R.string.ui_registered:R.string.ui_selected),false,()->list(registered));android.text.SpannableString value=new android.text.SpannableString(stat.getText());int split=value.toString().indexOf('\n');value.setSpan(new android.text.style.RelativeSizeSpan(24f/14),0,split,0);value.setSpan(new android.text.style.RelativeSizeSpan(12f/14),split+1,value.length(),0);stat.setText(value);stat.setSingleLine(false);stats.addView(stat,new LinearLayout.LayoutParams(0,UiKit.dp(requireContext(),88),1));}body.addView(stats);
  boolean wide=getResources().getConfiguration().screenWidthDp>=600;LinearLayout columns=UiKit.row(requireContext()),left=UiKit.column(requireContext()),right=UiKit.column(requireContext());if(wide){columns.setGravity(android.view.Gravity.TOP);columns.addView(left,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,-2,1);rp.leftMargin=UiKit.dp(requireContext(),16);columns.addView(right,rp);body.addView(columns);}else{body.addView(left);body.addView(right);}
  LinearLayout route=card(left);UiKit.title(route,t(R.string.ui_route_overview));UiKit.body(route,s.getRoute().getActiveRoute()==null?t(R.string.ui_route_empty):s.getRoute().getActiveRoute().getRequest().getOrderedStopIds().size()+" "+t(R.string.ui_stops));action(route,s.getRoute().getActiveRoute()==null?R.string.ui_route_planner:R.string.ui_route_overview,()->explore(s.getRoute().getActiveRoute()==null?new OpenRoutePlanner():new ShowRouteOverview()));
  LinearLayout info=card(right);action(info,R.string.ui_event_info,()->go(R.id.event_information_fragment));action(info,R.string.ui_about,()->go(R.id.about_fragment));UiKit.body(body,t(R.string.ui_session_notice));
 }
}
