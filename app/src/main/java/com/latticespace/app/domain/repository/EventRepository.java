package com.latticespace.app.domain.repository;
import com.latticespace.app.domain.model.event.EventData;
/** Synchronous atomic load. Application/T11 owns the background executor and error handling. */
public interface EventRepository { EventData load() throws DataLoadException; }
