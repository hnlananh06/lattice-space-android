package com.latticespace.app.domain.service;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.registration.*;
public final class RegistrationService {
 public enum Intent { REGISTER, CANCEL }
 public enum Error { INVALID_PLACE, NOT_REGISTRABLE, ALREADY_REGISTERED, REGISTRATION_CLOSED, NO_SLOTS, NOT_REGISTERED, STALE_CONFIRMATION }
 public static final class Result {
  private final RegistrationStatus status;private final Error error;
  private Result(RegistrationStatus status,Error error){this.status=status;this.error=error;}
  public RegistrationStatus getStatus(){return status;}public Error getError(){return error;}public boolean isSuccess(){return error==null;}
 }
 public Result transition(Place p,RegistrationStatus current,Intent intent){Error error=null;if(p==null)error=Error.INVALID_PLACE;else if(!p.getCapabilities().isRegistrable())error=Error.NOT_REGISTRABLE;else if(intent==Intent.CANCEL){if(current!=RegistrationStatus.REGISTERED)error=Error.NOT_REGISTERED;}else if(current==RegistrationStatus.REGISTERED)error=Error.ALREADY_REGISTERED;else if(!p.getRegistrationConfig().isRegistrationOpen())error=Error.REGISTRATION_CLOSED;else if(p.getRegistrationConfig().getInitialAvailableSlots()==0)error=Error.NO_SLOTS;return error==null?new Result(intent==Intent.REGISTER?RegistrationStatus.REGISTERED:RegistrationStatus.CANCELLED,null):new Result(current,error);}
}
