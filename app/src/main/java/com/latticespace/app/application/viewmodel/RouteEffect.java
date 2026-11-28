package com.latticespace.app.application.viewmodel;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.navigation.*;
/** Future routing adapter boundary. T11 supplies no production path generator. */
public interface RouteEffect {
    RouteResult calculate(EventData data, RouteRequest request) throws Failure;
    final class Failure extends Exception {
        private final RouteError error;
        public Failure(RouteError error){super(error.getMessage());this.error=error;}
        public RouteError getError(){return error;}
    }
}
