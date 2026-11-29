package com.latticespace.app.di;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import java.util.concurrent.Executors;
import com.latticespace.app.application.viewmodel.*;
import com.latticespace.app.domain.repository.EventRepository;
/** A worker is allocated only when a new Activity-scoped ViewModel is actually created. */
public final class EventViewModelFactory implements ViewModelProvider.Factory {
    private final EventRepository repository;
    public EventViewModelFactory(EventRepository repository){this.repository=repository;}
    @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> modelClass){if(modelClass!=EventViewModel.class)throw new IllegalArgumentException("Unsupported ViewModel "+modelClass);return modelClass.cast(new EventViewModel(repository,Executors.newSingleThreadExecutor(),true,new HandlerMainDispatcher(),(data,request)->{try{return new com.latticespace.app.domain.service.RoutingEngine().calculate(data,request);}catch(com.latticespace.app.domain.service.RoutingEngine.Failure e){throw new RouteEffect.Failure(e.getError());}}));}
}
