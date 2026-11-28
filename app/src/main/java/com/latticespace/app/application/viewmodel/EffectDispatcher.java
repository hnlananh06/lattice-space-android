package com.latticespace.app.application.viewmodel;
import java.util.concurrent.*;
import java.util.function.Consumer;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.*;
/** Owns cancellable work, never business state. All completions pass through generation-guarded actions. */
final class EffectDispatcher {
    private final EventRepository repository;
    private final ExecutorService executor;
    private final boolean ownsExecutor;
    private final MainDispatcher main;
    private final Consumer<UiAction> dispatch;
    private final RouteEffect routing;
    private Future<?> load,route;
    private MainDispatcher.Cancellation debounce,selectionExpiry,favoriteExpiry;
    private volatile boolean closed;
    EffectDispatcher(EventRepository repository,ExecutorService executor,boolean ownsExecutor,MainDispatcher main,Consumer<UiAction> dispatch,RouteEffect routing){this.repository=repository;this.executor=executor;this.ownsExecutor=ownsExecutor;this.main=main;this.dispatch=dispatch;this.routing=routing;}
    private void post(UiAction action){main.execute(()->{if(!closed)dispatch.accept(action);});}
    void after(EventUiState old,EventUiState next,UiAction action){
        if(closed||old==next)return;
        if(next.getLoadGeneration()!=old.getLoadGeneration()){
            if(load!=null)load.cancel(true);long generation=next.getLoadGeneration();
            try{load=executor.submit(()->{try{post(new LoadSucceeded(generation,repository.load()));}catch(DataLoadException error){post(new LoadFailed(generation,error));}});}catch(RejectedExecutionException e){post(new LoadFailed(generation,new DataLoadException(DataErrorCode.IO,"dataset","$",null,"Load executor unavailable")));}
        }
        if(next.getQueryGeneration()!=old.getQueryGeneration()){
            if(debounce!=null)debounce.cancel();
            if(action instanceof UpdateQuery){long generation=next.getQueryGeneration();String text=next.getDiscovery().getQueryText();debounce=main.schedule(()->{if(!closed)dispatch.accept(new CommitQuery(generation,text));},200);}
        }
        if(next.getSelectionUndo()!=old.getSelectionUndo()){
            if(selectionExpiry!=null)selectionExpiry.cancel();
            UndoState u=next.getSelectionUndo();if(u!=null)selectionExpiry=main.schedule(()->{if(!closed)dispatch.accept(new ExpireUndo(u.getToken()));},Math.max(0,u.getExpiresAt()-main.now()));
        }
        if(next.getFavoriteUndo()!=old.getFavoriteUndo()){
            if(favoriteExpiry!=null)favoriteExpiry.cancel();
            UndoState u=next.getFavoriteUndo();if(u!=null)favoriteExpiry=main.schedule(()->{if(!closed)dispatch.accept(new ExpireUndo(u.getToken()));},Math.max(0,u.getExpiresAt()-main.now()));
        }
        if(next.getRoute()!=old.getRoute()){
            if(route!=null)route.cancel(true);
            if(action instanceof CalculateRoute&&next.getRoute().getStatus()==RouteStatus.CALCULATING){
                long revision=next.getRoute().getRequestRevision();String dataset=next.getEventData().getMetadata().getRevision();
                if(routing==null){dispatch.accept(new RouteFailed(revision,dataset,new RouteError(RouteError.Code.INVALID_GRAPH,"Routing computation is not installed in T11")));return;}
                RouteRequest request=new RouteRequest(next.getRoute().getDraft().getOriginId(),next.getRoute().getDraft().getOrderedStopIds(),revision,dataset);
                try{route=executor.submit(()->{try{post(new RouteCompleted(routing.calculate(next.getEventData(),request)));}catch(RouteEffect.Failure error){post(new RouteFailed(revision,dataset,error.getError()));}});}catch(RejectedExecutionException e){post(new RouteFailed(revision,dataset,new RouteError(RouteError.Code.INVALID_GRAPH,"Route executor unavailable")));}
            }
        }
    }
    void close(){closed=true;if(load!=null)load.cancel(true);if(route!=null)route.cancel(true);if(debounce!=null)debounce.cancel();if(selectionExpiry!=null)selectionExpiry.cancel();if(favoriteExpiry!=null)favoriteExpiry.cancel();if(ownsExecutor)executor.shutdownNow();}
}
