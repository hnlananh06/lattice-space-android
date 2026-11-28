package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class SheetContextSnapshot {
    private final SheetContext context;
    private final SheetHeight height;
    private final SheetTab tab;
    private final String focusedPlaceId;
    private final SheetContextSnapshot previousContext;
    public SheetContextSnapshot(SheetContext context, SheetHeight height, SheetTab tab, String focusedPlaceId) {this(context,height,tab,focusedPlaceId,null);}
    public SheetContextSnapshot(SheetContext context, SheetHeight height, SheetTab tab, String focusedPlaceId, SheetContextSnapshot previousContext) {
        this.previousContext=previousContext;
        this.context = context;
        this.height = height;
        this.tab = tab;
        this.focusedPlaceId = focusedPlaceId;
        ModelChecks.present(context,"context");ModelChecks.present(height,"height");ModelChecks.present(tab,"tab");if(focusedPlaceId!=null)ModelChecks.id(focusedPlaceId,"plc");
    }
    public SheetContext getContext() { return context; }
    public SheetHeight getHeight() { return height; }
    public SheetTab getTab() { return tab; }
    public String getFocusedPlaceId() { return focusedPlaceId; }

    public SheetContextSnapshot getPreviousContext(){return previousContext;}
}
