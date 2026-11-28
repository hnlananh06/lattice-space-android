package com.latticespace.app.ui;

import android.os.Bundle;
import androidx.lifecycle.ViewModelProvider;
import com.latticespace.app.application.viewmodel.EventViewModel;
import com.latticespace.app.application.action.UiAction.LoadRequested;
import com.latticespace.app.di.AppContainer;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.latticespace.app.databinding.ActivityMainBinding;

/** Single host for fragment navigation; owns system insets, not business state. */
public final class MainActivity extends AppCompatActivity {
    private EventViewModel eventViewModel;
    private Insets mapSafeInsets=Insets.NONE;
    public Insets getMapSafeInsets(){return mapSafeInsets;}
    public EventViewModel getEventViewModel() { return eventViewModel; }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        eventViewModel = new ViewModelProvider(this,
                new AppContainer(getApplicationContext()).getEventViewModelFactory())
                .get(EventViewModel.class);
        if (eventViewModel.getState().getValue().getLoadGeneration() == 0) {
            eventViewModel.dispatch(new LoadRequested());
        }
        WindowCompat.enableEdgeToEdge(getWindow());

        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowCompat.getInsetsController(getWindow(), binding.getRoot())
                .setAppearanceLightStatusBars(true);
        WindowCompat.getInsetsController(getWindow(), binding.getRoot())
                .setAppearanceLightNavigationBars(true);

        // Single inset owner: the Canvas stays full-bleed; map contents use this safe frame.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, windowInsets) -> {
            Insets safe = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            mapSafeInsets=safe;
            com.latticespace.app.ui.map.SpatialMapView map=view.findViewById(com.latticespace.app.R.id.spatial_map);
            if(map!=null)map.setSafeInsets(safe);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());
    }
}
