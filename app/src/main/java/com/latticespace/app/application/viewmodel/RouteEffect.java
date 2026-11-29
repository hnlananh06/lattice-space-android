package com.latticespace.app.application.viewmodel;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.navigation.*;
/** Application boundary for background domain routing; typed failures return through guarded actions. */
public interface RouteEffect {
    RouteResult calculate(EventData data, RouteRequest request) throws Failure;
    final class Failure extends Exception {
        private final RouteError error;
        public Failure(RouteError error){super(error.getMessage());this.error=error;}
        public RouteError getError(){return error;}
    }
}
