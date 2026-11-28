package com.latticespace.app.domain.service;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.registration.*;
import com.latticespace.app.domain.model.ModelChecks;
public final class AvailabilityResolver {
 public Integer remainingSlots(Place place,RegistrationStatus status){if(!place.getCapabilities().isRegistrable())return null;int remaining=place.getRegistrationConfig().getInitialAvailableSlots()-(status==RegistrationStatus.REGISTERED?1:0);ModelChecks.require(remaining>=0,"Registration exceeds initial capacity");return remaining;}
 public AvailabilityStatus resolve(Place place,RegistrationStatus status){Integer slots=remainingSlots(place,status);return slots==null?AvailabilityStatus.NOT_APPLICABLE:place.getRegistrationConfig().isRegistrationOpen()&&slots>0?AvailabilityStatus.AVAILABLE:AvailabilityStatus.UNAVAILABLE;}
 public String unavailableReason(Place place,RegistrationStatus status){if(resolve(place,status)!=AvailabilityStatus.UNAVAILABLE)return null;String reason=place.getRegistrationConfig().getUnavailableReason();return reason!=null?reason:!place.getRegistrationConfig().isRegistrationOpen()?"Registration closed":"No slots available";}
}
