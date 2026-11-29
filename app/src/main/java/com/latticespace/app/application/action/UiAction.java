package com.latticespace.app.application.action;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
import com.latticespace.app.application.state.*;
public interface UiAction {
    final class LoadRequested implements UiAction {
        public LoadRequested() {}
    }
    final class Retry implements UiAction {
        public Retry() {}
    }
    final class LoadSucceeded implements UiAction {
        public final long generation;
        public final EventData data;
        public LoadSucceeded(long generation, EventData data) {this.generation=generation;this.data=data;}
    }
    final class LoadFailed implements UiAction {
        public final long generation;
        public final DataLoadException error;
        public LoadFailed(long generation, DataLoadException error) {this.generation=generation;this.error=error;}
    }
    final class AddSelection implements UiAction {
        public final String id;
        public AddSelection(String id) {this.id=id;}
    }
    final class RemoveSelection implements UiAction {
        public final String id;
        public RemoveSelection(String id) {this.id=id;}
    }
    final class ClearSelection implements UiAction {
        public ClearSelection() {}
    }
    final class UndoSelection implements UiAction {
        public final long token;
        public UndoSelection(long token) {this.token=token;}
    }
    final class ToggleFavorite implements UiAction {
        public final String id;
        public ToggleFavorite(String id) {this.id=id;}
    }
    final class UndoFavorite implements UiAction {
        public final long token;
        public UndoFavorite(long token) {this.token=token;}
    }
    final class TapPlace implements UiAction {
        public final String id;
        public TapPlace(String id) {this.id=id;}
    }
    final class Locate implements UiAction {
        public final String id;
        public Locate(String id) {this.id=id;}
    }
    final class ClearFocus implements UiAction {
        public ClearFocus() {}
    }
    final class RequestRegister implements UiAction {
        public final String id;
        public RequestRegister(String id) {this.id=id;}
    }
    final class ConfirmRegister implements UiAction {
        public final String id;
        public final long token;
        public ConfirmRegister(String id, long token) {this.id=id;this.token=token;}
    }
    final class RequestCancel implements UiAction {
        public final String id;
        public RequestCancel(String id) {this.id=id;}
    }
    final class ConfirmCancel implements UiAction {
        public final String id;
        public final long token;
        public ConfirmCancel(String id, long token) {this.id=id;this.token=token;}
    }
    final class DismissConfirmation implements UiAction {
        public final long token;
        public DismissConfirmation(long token) {this.token=token;}
    }
    final class UpdateQuery implements UiAction {
        public final String text;
        public UpdateQuery(String text) {this.text=text;}
    }
    final class CommitQuery implements UiAction {
        public final long generation;
        public final String text;
        public CommitQuery(long generation, String text) {this.generation=generation;this.text=text;}
    }
    final class ClearQuery implements UiAction {
        public ClearQuery() {}
    }
    final class ClearAllDiscovery implements UiAction {
        public ClearAllDiscovery() {}
    }
    final class OpenFilter implements UiAction {
        public OpenFilter() {}
    }
    final class EditDraft implements UiAction {
        public final FilterCriteria filters;
        public EditDraft(FilterCriteria filters) {this.filters=filters;}
    }
    final class ClearDraft implements UiAction {
        public ClearDraft() {}
    }
    final class ApplyFilter implements UiAction {
        public ApplyFilter() {}
    }
    final class DismissFilter implements UiAction {
        public DismissFilter() {}
    }
    final class ClearAppliedFilters implements UiAction {
        public ClearAppliedFilters() {}
    }
    final class SetQuickZoneFilter implements UiAction {
        public final String zoneId;
        public SetQuickZoneFilter(String zoneId) {this.zoneId=zoneId;}
    }
    final class SetMapDisplayMode implements UiAction {
        public final MapDisplayMode mode;
        public SetMapDisplayMode(MapDisplayMode mode) {this.mode=mode;}
    }
    final class TogglePureMap implements UiAction {
        public TogglePureMap() {}
    }
    final class CommitViewport implements UiAction {
        public final double zoom;
        public final WorldPoint center;
        public CommitViewport(double zoom, WorldPoint center) {this.zoom=zoom;this.center=center;}
    }
    final class ZoomViewport implements UiAction {
        public final double factor;
        public ZoomViewport(double factor) { this.factor=factor; }
    }
    final class ResetViewport implements UiAction {
        public ResetViewport() {}
    }
    final class SetSheetHeight implements UiAction {
        public final SheetHeight height;
        public SetSheetHeight(SheetHeight height) {this.height=height;}
    }
    final class SetSheetTab implements UiAction {
        public final SheetTab tab;
        public SetSheetTab(SheetTab tab) {this.tab=tab;}
    }
    final class ShowLegend implements UiAction {
        public ShowLegend() {}
    }
    final class DismissContext implements UiAction {
        public DismissContext() {}
    }
    final class RestoreContext implements UiAction {
        public RestoreContext() {}
    }
    final class Back implements UiAction {
        public Back() {}
    }
    final class EditRouteDraft implements UiAction {
        public final RouteDraft draft;
        public EditRouteDraft(RouteDraft draft) {this.draft=draft;}
    }
    final class CalculateRoute implements UiAction {
        public CalculateRoute() {}
    }
    final class RouteCompleted implements UiAction {
        public final RouteResult result;
        public RouteCompleted(RouteResult result) {this.result=result;}
    }
    final class RouteFailed implements UiAction {
        public final long requestRevision;
        public final String datasetRevision;
        public final RouteError error;
        public RouteFailed(long requestRevision, String datasetRevision, RouteError error) {this.requestRevision=requestRevision;this.datasetRevision=datasetRevision;this.error=error;}
    }
    final class RequestEndRoute implements UiAction {
        public RequestEndRoute() {}
    }
    final class EndRoute implements UiAction {
        public final long token;
        public EndRoute(long token) {this.token=token;}
    }
    final class ConsumeFeedback implements UiAction {
        public final long id;
        public ConsumeFeedback(long id) {this.id=id;}
    }
    final class ConsumeViewportCommand implements UiAction {
        public final long id;
        public ConsumeViewportCommand(long id) {this.id=id;}
    }
    final class ExpireUndo implements UiAction {
        public final long token;
        public ExpireUndo(long token) {this.token=token;}
    }
    final class OpenRoutePlanner implements UiAction {}
    final class ShowRouteOverview implements UiAction {}
    final class ShowSelected implements UiAction {}
}
