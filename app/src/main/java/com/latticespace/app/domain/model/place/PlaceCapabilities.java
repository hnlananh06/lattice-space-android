package com.latticespace.app.domain.model.place;
import java.util.*;
import java.time.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.latticespace.app.domain.model.event.*;
import com.latticespace.app.domain.model.spatial.*;
import com.latticespace.app.domain.model.geometry.*;
import com.latticespace.app.domain.model.place.*;
import com.latticespace.app.domain.model.exhibitor.*;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.navigation.*;

public final class PlaceCapabilities  {
    private final boolean searchable;
    private final boolean selectable;
    private final boolean favoritable;
    private final boolean registrable;
    private final boolean navigable;
    public PlaceCapabilities(boolean searchable, boolean selectable, boolean favoritable, boolean registrable, boolean navigable) {
        this.searchable = searchable;
        this.selectable = selectable;
        this.favoritable = favoritable;
        this.registrable = registrable;
        this.navigable = navigable;

    }
    public boolean isSearchable() { return searchable; }
    public boolean isSelectable() { return selectable; }
    public boolean isFavoritable() { return favoritable; }
    public boolean isRegistrable() { return registrable; }
    public boolean isNavigable() { return navigable; }
    @Override public boolean equals(Object other) { if(this==other)return true;if(other==null||getClass()!=other.getClass())return false;PlaceCapabilities value=(PlaceCapabilities)other;return searchable == value.searchable && selectable == value.selectable && favoritable == value.favoritable && registrable == value.registrable && navigable == value.navigable; }
    @Override public int hashCode() { return Objects.hash(searchable, selectable, favoritable, registrable, navigable); }

}
