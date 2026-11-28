package com.latticespace.app.t11;
import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ActivityScenario;
import com.latticespace.app.ui.MainActivity;
import com.latticespace.app.application.viewmodel.EventViewModel;
import com.latticespace.app.application.action.UiAction.*;
import com.latticespace.app.application.state.*;
import com.latticespace.app.domain.model.spatial.Place;
@RunWith(AndroidJUnit4.class)
public final class StateLifecycleInstrumentedTest {
 @Test public void assetsReadyAndRecreationRetainsSessionWithoutReload() throws Exception {
  try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
   CountDownLatch ready=new CountDownLatch(1);AtomicReference<EventViewModel> original=new AtomicReference<>();AtomicReference<EventUiState> before=new AtomicReference<>();
   scenario.onActivity(activity->{EventViewModel vm=activity.getEventViewModel();original.set(vm);vm.getState().observe(activity,s->{if(s.getLoadStatus()==LoadStatus.READY)ready.countDown();});});
   assertTrue("runtime assets READY",ready.await(15,TimeUnit.SECONDS));
   scenario.onActivity(activity->{EventViewModel vm=activity.getEventViewModel();EventUiState s=vm.getState().getValue();assertEquals(226,s.getEventData().getFloorPlan().getPlacesById().size());Place p=s.getEventData().getFloorPlan().getPlacesById().values().stream().filter(x->x.getRegistrationConfig()!=null&&x.getRegistrationConfig().isRegistrationOpen()&&x.getRegistrationConfig().getInitialAvailableSlots()>0).findFirst().get();vm.dispatch(new AddSelection(p.getId()));vm.dispatch(new ToggleFavorite(p.getId()));vm.dispatch(new Locate(p.getId()));vm.dispatch(new ConsumeViewportCommand(vm.getState().getValue().getViewportCommand().getId()));before.set(vm.getState().getValue());});
   scenario.recreate();scenario.onActivity(activity->{assertSame(original.get(),activity.getEventViewModel());assertSame(before.get(),activity.getEventViewModel().getState().getValue());assertEquals(1,activity.getEventViewModel().getState().getValue().getLoadGeneration());assertNull(activity.getEventViewModel().getState().getValue().getViewportCommand());});
  }
 }
 @Test public void acknowledgedConfirmationDoesNotReplayOnRecreation() throws Exception {
  try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
   CountDownLatch ready=new CountDownLatch(1);scenario.onActivity(a->a.getEventViewModel().getState().observe(a,s->{if(s.getLoadStatus()==LoadStatus.READY)ready.countDown();}));assertTrue(ready.await(15,TimeUnit.SECONDS));
   AtomicReference<String> registered=new AtomicReference<>();
   scenario.onActivity(a->{EventViewModel vm=a.getEventViewModel();Place p=vm.getState().getValue().getEventData().getFloorPlan().getPlacesById().values().stream().filter(x->x.getRegistrationConfig()!=null&&x.getRegistrationConfig().isRegistrationOpen()&&x.getRegistrationConfig().getInitialAvailableSlots()>0).findFirst().get();registered.set(p.getId());vm.dispatch(new RequestRegister(p.getId()));long token=vm.getState().getValue().getPendingConfirmation().getToken();vm.dispatch(new ConfirmRegister(p.getId(),token));assertNull(vm.getState().getValue().getPendingConfirmation());});
   scenario.recreate();scenario.onActivity(a->{assertNull(a.getEventViewModel().getState().getValue().getPendingConfirmation());assertEquals(com.latticespace.app.domain.model.registration.RegistrationStatus.REGISTERED,a.getEventViewModel().getState().getValue().getVisitor().status(registered.get()));});
  }
 }
}
