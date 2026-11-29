package com.latticespace.app.ui.explore;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.latticespace.app.R;
import com.latticespace.app.application.action.UiAction.Retry;
import com.latticespace.app.application.state.*;
import com.latticespace.app.application.viewmodel.EventViewModel;
import com.latticespace.app.databinding.FragmentExploreBinding;

/** Map-first destination observing the existing Activity-owned state; no business ownership. */
public final class ExploreFragment extends Fragment {
    private FragmentExploreBinding binding;
    private PlaceExplorerSheet sheet;
    private EventViewModel model;
    private ExploreChrome chrome;
    private com.latticespace.app.ui.common.ConfirmationUi confirmations;
    private com.google.android.material.snackbar.Snackbar selectionFeedback;
    private androidx.activity.OnBackPressedCallback legendBack;
    private final View.OnLayoutChangeListener overlayLayout=(v,l,t,r,b,ol,ot,or,ob)->positionLegendControl();
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle savedInstanceState){binding=FragmentExploreBinding.inflate(inflater,container,false);return binding.getRoot();}
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle savedInstanceState){
        super.onViewCreated(view,savedInstanceState);
        model=new ViewModelProvider(requireActivity()).get(EventViewModel.class);
        binding.spatialMap.setSafeInsets(((com.latticespace.app.ui.MainActivity)requireActivity()).getMapSafeInsets());
        sheet=view.findViewById(R.id.place_explorer);
        binding.spatialMap.setCommandOcclusion(()->{
            if(sheet==null||!sheet.isShown())return null;
            com.google.android.material.bottomsheet.BottomSheetBehavior<PlaceExplorerSheet> behavior=com.google.android.material.bottomsheet.BottomSheetBehavior.from(sheet);
            int height=model.getState().getValue().getSheet().getHeight()==SheetHeight.EXPANDED?sheet.getMeasuredHeight():Math.min(sheet.getMeasuredHeight(),behavior.getPeekHeight());
            return new android.graphics.Rect(sheet.getLeft(),binding.getRoot().getHeight()-height,sheet.getRight(),binding.getRoot().getHeight());
        });
        sheet.setSafeInsets(((com.latticespace.app.ui.MainActivity)requireActivity()).getMapSafeInsets());
        confirmations=new com.latticespace.app.ui.common.ConfirmationUi(requireContext(),model);
        chrome=new ExploreChrome(requireContext(),sheet,model::dispatch,()->{sheet.setSearchRequested(true);if(legendBack!=null)legendBack.setEnabled(true);},()->{sheet.setSearchRequested(false);if(legendBack!=null)legendBack.setEnabled(model.getState().getValue().getSheet().getContext()!=SheetContext.NONE||model.getState().getValue().getPresentation().isPureMap());},()->androidx.navigation.fragment.NavHostFragment.findNavController(this).navigate(R.id.personal_space_fragment));
        binding.getRoot().addView(chrome,new androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams(-1,-1));chrome.attachLegend(binding.legendControl);sheet.setOnPositionChanged(()->{if(chrome!=null)chrome.post(chrome::position);});chrome.setSafeInsets(((com.latticespace.app.ui.MainActivity)requireActivity()).getMapSafeInsets());
        sheet.setOnAction(action->{
            EventUiState before=model.getState().getValue();
            if(action instanceof com.latticespace.app.application.action.UiAction.OpenRoutePlanner)chrome.hideKeyboard();
            model.dispatch(action);
            EventUiState after=model.getState().getValue();
            if(action instanceof com.latticespace.app.application.action.UiAction.ClearSelection && after.getSelectionUndo()!=null){long token=after.getSelectionUndo().getToken();showSelectionFeedback(getString(R.string.ui_cleared));selectionFeedback.setAction(R.string.ui_undo,v->model.dispatch(new com.latticespace.app.application.action.UiAction.UndoSelection(token)));android.view.View bar=selectionFeedback.getView();android.view.ViewGroup.LayoutParams lp=bar.getLayoutParams();lp.width=Math.min(Math.round(320*getResources().getDisplayMetrics().density),binding.getRoot().getWidth());bar.setLayoutParams(lp);}
            if(action instanceof com.latticespace.app.application.action.UiAction.AddSelection || action instanceof com.latticespace.app.application.action.UiAction.RemoveSelection){
                String id=action instanceof com.latticespace.app.application.action.UiAction.AddSelection?((com.latticespace.app.application.action.UiAction.AddSelection)action).id:((com.latticespace.app.application.action.UiAction.RemoveSelection)action).id;
                if(before.getVisitor().getSelectedIds().contains(id)!=after.getVisitor().getSelectedIds().contains(id)){
                    String code=PlaceExplorerSheet.compactCode(after.getEventData().getFloorPlan().getPlacesById().get(id));
                    showSelectionFeedback(getString(after.getVisitor().getSelectedIds().contains(id)?R.string.selection_added:R.string.selection_removed,code));
                } else if(after.getFeedback()!=null&&after.getFeedback()!=before.getFeedback()){
                    // This component acknowledges only feedback from its own Add/Remove action.
                    UiFeedback feedback=after.getFeedback();
                    showSelectionFeedback(sheet.errorText(feedback.getCode()));
                    model.dispatch(new com.latticespace.app.application.action.UiAction.ConsumeFeedback(feedback.getId()));
                }
            }
        });
        binding.retryLoad.setOnClickListener(v->model.dispatch(new Retry()));
        binding.spatialMap.setOnViewportCommandConsumed(id->model.dispatch(new com.latticespace.app.application.action.UiAction.ConsumeViewportCommand(id)));
        binding.spatialMap.setOnViewportCommitted(viewport->model.dispatch(new com.latticespace.app.application.action.UiAction.CommitViewport(viewport.getRelativeZoom(),viewport.getWorldCenter())));
        binding.spatialMap.setOnPlaceTapped(id->{sheet.setSearchRequested(false);chrome.hideKeyboard();model.dispatch(id==null?new com.latticespace.app.application.action.UiAction.ClearFocus():new com.latticespace.app.application.action.UiAction.TapPlace(id));});
        binding.legendControl.setOnClickListener(v->{chrome.hideKeyboard();sheet.setSearchRequested(false);model.dispatch(model.getState().getValue().getSheet().getContext()==SheetContext.LEGEND?new com.latticespace.app.application.action.UiAction.DismissContext():new com.latticespace.app.application.action.UiAction.ShowLegend());});
        binding.getRoot().addOnLayoutChangeListener(overlayLayout);sheet.addOnLayoutChangeListener(overlayLayout);
        binding.spatialMap.setOnLodChanged(lod->{if(binding!=null){com.latticespace.app.ui.map.MapTransform t=binding.spatialMap.getTransformSnapshot();sheet.setLegendPresentation(lod,t==null?0:t.getRotation());}});
        legendBack=new androidx.activity.OnBackPressedCallback(false){@Override public void handleOnBackPressed(){chrome.hideKeyboard();if(sheet.isSearchRequested()){sheet.setSearchRequested(false);legendBack.setEnabled(model.getState().getValue().getSheet().getContext()!=SheetContext.NONE||model.getState().getValue().getPresentation().isPureMap());}else model.dispatch(new com.latticespace.app.application.action.UiAction.Back());}};
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),legendBack);
        if(savedInstanceState!=null)sheet.setSearchRequested(savedInstanceState.getBoolean("searchResults"));
        model.getState().observe(getViewLifecycleOwner(),this::render);
    }
    private void render(EventUiState state){
        if(binding==null)return;
        boolean error=state.getLoadStatus()==LoadStatus.ERROR,loading=state.getLoadStatus()==LoadStatus.LOADING;
        binding.loadOverlay.setVisibility(error||loading?View.VISIBLE:View.GONE);
        binding.loadProgress.setVisibility(loading?View.VISIBLE:View.GONE);
        binding.retryLoad.setVisibility(error?View.VISIBLE:View.GONE);
        String message=getString(error?R.string.map_load_error:R.string.map_loading);if(!message.contentEquals(binding.loadMessage.getText()))binding.loadMessage.setText(message);
        if(state.getEventData()!=null)binding.spatialMap.submitState(state);
        com.latticespace.app.ui.map.MapTransform transform=binding.spatialMap.getTransformSnapshot();
        sheet.setLegendPresentation(binding.spatialMap.getLod(),transform==null?0:transform.getRotation());
        sheet.render(state);
        boolean legend=state.getSheet().getContext()==SheetContext.LEGEND;
        legendBack.setEnabled(legend||state.getSheet().getContext()!=SheetContext.NONE||state.getPresentation().isPureMap()||sheet.isSearchRequested());
        confirmations.render(state);chrome.render(state);
        binding.legendControl.setVisibility(state.getLoadStatus()==LoadStatus.READY&&!state.getPresentation().isPureMap()?View.VISIBLE:View.GONE);
        binding.legendControl.setContentDescription(getString(legend?R.string.legend_close:R.string.legend_open));
        positionLegendControl();

    }
    private void positionLegendControl(){if(chrome!=null)chrome.position();}
    private void showSelectionFeedback(String message){
        if(selectionFeedback!=null)selectionFeedback.dismiss();
        selectionFeedback=com.google.android.material.snackbar.Snackbar.make(binding.getRoot(),message,com.google.android.material.snackbar.Snackbar.LENGTH_SHORT).setAnchorView(sheet);
        selectionFeedback.setBackgroundTint(0xccffffff);
        selectionFeedback.setTextColor(requireContext().getColor(R.color.brand_primary));
        View snackbar=selectionFeedback.getView();
        android.widget.TextView label=snackbar.findViewById(com.google.android.material.R.id.snackbar_text);
        float density=getResources().getDisplayMetrics().density;
        androidx.core.graphics.Insets safe=((com.latticespace.app.ui.MainActivity)requireActivity()).getMapSafeInsets();
        int available=sheet.isShown()?sheet.getWidth():binding.getRoot().getWidth()-safe.left-safe.right;
        int maximum=Math.min(Math.round(320*density),Math.max(1,available-Math.round(32*density)));
        androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams params=(androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams)snackbar.getLayoutParams();
        params.width=Math.min(maximum,Math.round(label.getPaint().measureText(message)+64*density));
        params.gravity=android.view.Gravity.BOTTOM|android.view.Gravity.END;
        params.rightMargin=safe.right+Math.round(16*density);
        params.leftMargin=safe.left+Math.round(16*density);
        snackbar.setLayoutParams(params);
        selectionFeedback.addCallback(new com.google.android.material.snackbar.Snackbar.Callback(){
            @Override public void onShown(com.google.android.material.snackbar.Snackbar bar){positionLegendControl();}
            @Override public void onDismissed(com.google.android.material.snackbar.Snackbar bar,int event){positionLegendControl();}
        });
        selectionFeedback.show();
    }
    @Override public void onSaveInstanceState(@NonNull Bundle out){super.onSaveInstanceState(out);if(sheet!=null)out.putBoolean("searchResults",sheet.isSearchRequested());}
    @Override public void onDestroyView(){if(confirmations!=null){confirmations.close();confirmations=null;}chrome=null;if(selectionFeedback!=null){selectionFeedback.dismiss();selectionFeedback=null;}binding.getRoot().removeOnLayoutChangeListener(overlayLayout);sheet.removeOnLayoutChangeListener(overlayLayout);binding.legendControl.setOnClickListener(null);binding.retryLoad.setOnClickListener(null);binding.spatialMap.release();sheet.setOnAction(null);sheet.setOnPositionChanged(null);sheet=null;binding=null;model=null;super.onDestroyView();}
}
