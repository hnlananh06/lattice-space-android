package com.latticespace.app.application.viewmodel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.Objects;
import java.util.ArrayDeque;
import java.util.concurrent.ExecutorService;
import com.latticespace.app.application.action.UiAction;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.repository.EventRepository;
/** Activity-scoped single state owner. Fragment recreation neither starts load nor creates a session. */
public final class EventViewModel extends ViewModel {
    private final MutableLiveData<EventUiState> state=new MutableLiveData<>(EventUiState.initial());
    private final StateReducer reducer=new StateReducer();
    private final MainDispatcher main;
    private final EffectDispatcher effects;
    private volatile boolean cleared;
    private final ArrayDeque<UiAction> actions=new ArrayDeque<>();
    private boolean draining;
    public EventViewModel(EventRepository repository,ExecutorService executor,boolean ownsExecutor,MainDispatcher main,RouteEffect routing){this.main=Objects.requireNonNull(main);effects=new EffectDispatcher(Objects.requireNonNull(repository),Objects.requireNonNull(executor),ownsExecutor,main,this::dispatch,routing);}
    public LiveData<EventUiState> getState(){return state;}
    public void dispatch(UiAction action){
        if(cleared||action==null)return;
        if(!main.isMainThread()){main.execute(()->dispatch(action));return;}
        actions.addLast(action);
        if(draining)return;
        draining=true;
        try {
            while(!cleared&&!actions.isEmpty()){
                UiAction current=actions.removeFirst();
                EventUiState previous=state.getValue();
                EventUiState next=reducer.reduce(previous,current,main.now());
                if(next!=previous){state.setValue(next);effects.after(previous,next,current);}
            }
        } finally {draining=false;if(cleared)actions.clear();}
    }
    @Override protected void onCleared(){cleared=true;effects.close();}
}
