package com.latticespace.app.application.state;
import java.util.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;
import com.latticespace.app.domain.repository.DataLoadException;
public final class VisitorState {
    private final Set<String> selectedIds;
    /** Read-only legacy contract; Favorite is outside product scope since T19. */
    private static final Set<String> NO_FAVORITES = Collections.unmodifiableSet(Collections.emptySet());
    private final Map<String,RegistrationStatus> registrationStatusById;
    public VisitorState(Set<String> selectedIds, Set<String> favoriteIds, Map<String,RegistrationStatus> registrationStatusById) {
        this.selectedIds = ModelChecks.set(selectedIds);
        ModelChecks.present(favoriteIds,"legacy favorite IDs");
        this.registrationStatusById = ModelChecks.map(registrationStatusById);
        for(String id:selectedIds)ModelChecks.id(id,"plc");for(String id:favoriteIds)ModelChecks.id(id,"plc");for(Map.Entry<String,RegistrationStatus> e:registrationStatusById.entrySet()){ModelChecks.id(e.getKey(),"plc");ModelChecks.require(e.getValue()!=RegistrationStatus.NONE,"NONE must be implicit");ModelChecks.require(e.getValue()!=RegistrationStatus.REGISTERED||!selectedIds.contains(e.getKey()),"Registered and selected overlap");}
    }
    public Set<String> getSelectedIds() { return selectedIds; }
    public Set<String> getFavoriteIds() { return NO_FAVORITES; }
    public Map<String,RegistrationStatus> getRegistrationStatusById() { return registrationStatusById; }
public static VisitorState empty(){return new VisitorState(Collections.emptySet(),Collections.emptySet(),Collections.emptyMap());}
 public RegistrationStatus status(String id){return registrationStatusById.getOrDefault(id,RegistrationStatus.NONE);}
}
