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
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle savedInstanceState){binding=FragmentExploreBinding.inflate(inflater,container,false);return binding.getRoot();}
    @Override public void onViewCreated(@NonNull View view,@Nullable Bundle savedInstanceState){
        super.onViewCreated(view,savedInstanceState);
        EventViewModel model=new ViewModelProvider(requireActivity()).get(EventViewModel.class);
        binding.spatialMap.setSafeInsets(((com.latticespace.app.ui.MainActivity)requireActivity()).getMapSafeInsets());
        binding.retryLoad.setOnClickListener(v->model.dispatch(new Retry()));
        binding.spatialMap.setOnViewportCommandConsumed(id->model.dispatch(new com.latticespace.app.application.action.UiAction.ConsumeViewportCommand(id)));
        binding.spatialMap.setOnViewportCommitted(viewport->model.dispatch(new com.latticespace.app.application.action.UiAction.CommitViewport(viewport.getRelativeZoom(),viewport.getWorldCenter())));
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
    }
    @Override public void onDestroyView(){binding.retryLoad.setOnClickListener(null);binding.spatialMap.release();binding=null;super.onDestroyView();}
}
