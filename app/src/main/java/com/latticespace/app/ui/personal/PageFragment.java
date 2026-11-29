package com.latticespace.app.ui.personal;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import com.latticespace.app.R;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.ui.common.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.projection.StateProjection;
import com.latticespace.app.application.viewmodel.EventViewModel;

/** Shared read-only Activity state and native page chrome; subclasses own presentation only. */
public abstract class PageFragment extends Fragment {
 protected EventViewModel model;protected EventUiState state;protected final StateProjection projection=new StateProjection();protected LinearLayout body,root;private ScrollView scroll;private Runnable restoreScroll;private ConfirmationUi confirmations;private Object data,visitor,route;
 protected abstract int title();protected abstract void content(EventUiState s);
 protected String t(int id){return getString(id);}
 @Override public View onCreateView(LayoutInflater i,ViewGroup c,Bundle savedState){com.latticespace.app.databinding.FragmentProductPageBinding binding=com.latticespace.app.databinding.FragmentProductPageBinding.inflate(i,c,false);root=binding.getRoot();body=binding.productPageBody;scroll=binding.productPageScroll;LinearLayout bar=binding.productPageHeader;bar.addView(UiKit.icon(requireContext(),R.drawable.ui_back,t(R.string.ui_back),()->NavHostFragment.findNavController(this).popBackStack()),new LinearLayout.LayoutParams(UiKit.dp(requireContext(),48),UiKit.dp(requireContext(),56)));TextView heading=UiKit.text(requireContext(),t(title()),R.style.TextAppearance_LatticeSpace_TitleLarge);bar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(body==null)return;int width=Math.min(root.getWidth()-root.getPaddingLeft()-root.getPaddingRight(),UiKit.dp(requireContext(),this instanceof PersonalSpaceFragment||this instanceof MyPlacesFragment?960:720));android.widget.FrameLayout.LayoutParams lp=(android.widget.FrameLayout.LayoutParams)body.getLayoutParams();if(lp.width!=width){lp.width=width;lp.gravity=Gravity.CENTER_HORIZONTAL;body.setLayoutParams(lp);}});return root;}
 @Override public void onViewCreated(View v,Bundle saved){super.onViewCreated(v,saved);model=new ViewModelProvider(requireActivity()).get(EventViewModel.class);confirmations=new ConfirmationUi(requireContext(),model);model.getState().observe(getViewLifecycleOwner(),s->{state=s;confirmations.render(s);if(data!=s.getEventData()||visitor!=s.getVisitor()||route!=s.getRoute()){data=s.getEventData();visitor=s.getVisitor();route=s.getRoute();redraw();}});androidx.core.view.ViewCompat.requestApplyInsets(requireActivity().findViewById(android.R.id.content));}
 protected void redraw(){if(body==null||state==null)return;int y=scroll.getScrollY();ScrollView target=scroll;if(restoreScroll!=null)target.removeCallbacks(restoreScroll);body.removeAllViews();if(state.getEventData()==null)UiKit.body(body,t(R.string.map_loading));else content(state);restoreScroll=()->{if(scroll==target&&body!=null)target.scrollTo(0,y);};target.post(restoreScroll);}
 protected void go(int destination){NavHostFragment.findNavController(this).navigate(destination);}
 protected void explore(UiAction action){if(action!=null)model.dispatch(action);NavHostFragment.findNavController(this).popBackStack(R.id.explore_fragment,false);}
 protected LinearLayout card(LinearLayout parent){LinearLayout c=UiKit.column(requireContext());c.setPadding(UiKit.dp(requireContext(),16),UiKit.dp(requireContext(),12),UiKit.dp(requireContext(),16),UiKit.dp(requireContext(),12));c.setBackground(UiKit.surface(requireContext(),R.color.surface,8));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=UiKit.dp(requireContext(),12);parent.addView(c,lp);return c;}
 protected void action(LinearLayout p,int label,Runnable run){UiKit.action(p,t(label),false,run);}
 @Override public void onDestroyView(){if(scroll!=null&&restoreScroll!=null)scroll.removeCallbacks(restoreScroll);restoreScroll=null;confirmations.close();data=null;visitor=null;route=null;body=null;root=null;scroll=null;model=null;super.onDestroyView();}
}
