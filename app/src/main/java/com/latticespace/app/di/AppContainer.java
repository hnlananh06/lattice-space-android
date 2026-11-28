package com.latticespace.app.di;
import android.content.Context;
import com.latticespace.app.data.source.AssetJsonDataSource;
import com.latticespace.app.data.repository.MockEventRepository;
import com.latticespace.app.domain.repository.EventRepository;
/** Lightweight composition root; only application assets cross into the data source. */
public final class AppContainer {
    private final EventRepository repository;
    public AppContainer(Context context){repository=new MockEventRepository(new AssetJsonDataSource(context.getApplicationContext().getAssets()));}
    public EventViewModelFactory getEventViewModelFactory(){return new EventViewModelFactory(repository);}
}
