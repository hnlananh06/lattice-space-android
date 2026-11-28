package com.latticespace.app;
import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.Before;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.io.*;
import java.security.MessageDigest;
import com.google.gson.*;
import com.latticespace.app.data.repository.MockEventRepository;
import com.latticespace.app.domain.repository.DataLoadException;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.spatial.Place;
import com.latticespace.app.domain.model.place.PlaceType;

public class RepositoryContractsTest {
 private Map<String,byte[]> files;
 @Before public void setup() throws Exception {
  Path root=Paths.get(System.getProperty("user.dir"));while(!Files.exists(root.resolve("settings.gradle")))root=root.getParent();
  files=new LinkedHashMap<>();for(String n:Arrays.asList("event","floor-plan","place-details","navigation-graph","dataset-manifest"))files.put(n+".json",Files.readAllBytes(root.resolve("app/src/main/assets/data/"+n+".json")));
 }
 private MockEventRepository repository(){return new MockEventRepository(name->{byte[] b=files.get(name);if(b==null)throw new FileNotFoundException(name);return b;});}
 private static String hash(byte[] bytes) {try{StringBuilder s=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(bytes))s.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return s.toString();}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
 private void edit(String name,Consumer<JsonObject> change){JsonObject o=JsonParser.parseString(new String(files.get(name),StandardCharsets.UTF_8)).getAsJsonObject();change.accept(o);files.put(name,new GsonBuilder().serializeNulls().disableHtmlEscaping().create().toJson(o).getBytes(StandardCharsets.UTF_8));repair(name);}
 private void repair(String name){if(name.equals("dataset-manifest.json"))return;JsonObject m=JsonParser.parseString(new String(files.get("dataset-manifest.json"),StandardCharsets.UTF_8)).getAsJsonObject();m.getAsJsonObject("fileSha256").addProperty(name,hash(files.get(name)));files.put("dataset-manifest.json",m.toString().getBytes(StandardCharsets.UTF_8));}
 private JsonObject first(JsonObject o,String key){return o.getAsJsonArray(key).get(0).getAsJsonObject();}
 private void rejected(){DataLoadException e=assertThrows(DataLoadException.class,()->repository().load());assertNotNull(e.getCode());assertNotNull(e.getFile());assertNotNull(e.getFieldPath());}
 @Test public void completeConsistentImmutableLoad() throws Exception {
  EventData data=repository().load(),again=repository().load();assertEquals(226,data.getFloorPlan().getPlacesById().size());assertEquals(data,again);assertEquals(253,data.getNavigationGraph().getEdgesById().size());
  assertThrows(UnsupportedOperationException.class,()->data.getFloorPlan().getPlacesById().clear());assertThrows(UnsupportedOperationException.class,()->data.getMetadata().getFileSha256().clear());
  for(Place p:data.getFloorPlan().getPlacesById().values())if(p.getType()==PlaceType.FACILITY){assertNull(p.getRegistrationConfig());assertNull(p.getDetails().getOpeningHours());}
  assertNull(data.getEvent().getBannerAssetPath());assertFalse(data.getExhibitorsById().isEmpty());
 }
 @Test public void failedReloadDoesNotMutatePublishedData() throws Exception {EventData old=repository().load();files.remove("floor-plan.json");rejected();assertEquals(226,old.getFloorPlan().getPlacesById().size());}
 @Test public void missingFile(){files.remove("event.json");rejected();}
 @Test public void malformedJson(){files.put("event.json","{oops".getBytes(StandardCharsets.UTF_8));rejected();}
 @Test public void invalidUtf8(){files.put("event.json",new byte[]{(byte)0xc3,0x28});rejected();}
 @Test public void duplicateKey(){String s=new String(files.get("event.json"),StandardCharsets.UTF_8);files.put("event.json",s.replaceFirst("\\{","{\"id\":\"evt_0001\",").getBytes(StandardCharsets.UTF_8));repair("event.json");rejected();}
 @Test public void unsupportedVersion(){edit("event.json",o->o.addProperty("schemaVersion","9.0.0"));rejected();}
 @Test public void rejectsDesignFixture(){edit("dataset-manifest.json",o->o.addProperty("status","DESIGN_FIXTURE"));rejected();}
 @Test public void hashMismatch(){files.put("event.json",(new String(files.get("event.json"),StandardCharsets.UTF_8)+" ").getBytes(StandardCharsets.UTF_8));rejected();}
 @Test public void revisionMismatch(){edit("event.json",o->o.addProperty("revision","1.0.2"));rejected();}
 @Test public void duplicatePlaceId(){edit("floor-plan.json",o->o.getAsJsonArray("places").get(1).getAsJsonObject().addProperty("id",first(o,"places").get("id").getAsString()));rejected();}
 @Test public void missingZone(){edit("floor-plan.json",o->first(o,"places").addProperty("zoneId","zone_z"));rejected();}
 @Test public void missingDetails(){edit("place-details.json",o->o.getAsJsonArray("details").remove(0));rejected();}
 @Test public void invalidTypeSubtype(){edit("floor-plan.json",o->first(o,"places").addProperty("subtype","EXHIBITION_BOOTH"));rejected();}
 @Test public void invalidCapacity(){edit("place-details.json",o->{for(JsonElement e:o.getAsJsonArray("details")){JsonElement cfg=e.getAsJsonObject().get("registrationConfig");if(!cfg.isJsonNull()){JsonObject c=cfg.getAsJsonObject();c.addProperty("initialAvailableSlots",999);break;}}});rejected();}
 @Test public void facilityCannotRegister(){edit("place-details.json",o->{JsonObject c=new JsonObject();c.addProperty("registrationOpen",true);c.addProperty("totalCapacity",5);c.addProperty("initialAvailableSlots",3);c.add("unavailableReason",JsonNull.INSTANCE);first(o,"details").add("registrationConfig",c);});rejected();}
 @Test public void rejectsNonfinite(){String raw=new String(files.get("floor-plan.json"),StandardCharsets.UTF_8).replaceFirst("\"x\"\\s*:\\s*[-0-9.]+","\"x\":NaN");files.put("floor-plan.json",raw.getBytes(StandardCharsets.UTF_8));repair("floor-plan.json");rejected();}
 @Test public void invalidRectangle(){edit("floor-plan.json",o->{for(JsonElement e:o.getAsJsonArray("places")){JsonObject g=e.getAsJsonObject().getAsJsonObject("geometry");if("RECTANGLE".equals(g.get("type").getAsString())){g.addProperty("width",-1);break;}}});rejected();}
 @Test public void missingHole(){edit("floor-plan.json",o->{for(JsonElement e:o.getAsJsonArray("zoneRegions")){JsonArray holes=e.getAsJsonObject().getAsJsonObject("geometry").getAsJsonArray("holes");if(holes.size()>0){holes.remove(0);break;}}});rejected();}
 @Test public void wrongGraphReference(){edit("navigation-graph.json",o->first(o,"edges").addProperty("fromNodeId","nod_9999"));rejected();}
 @Test public void wrongEdgeWeight(){edit("navigation-graph.json",o->first(o,"edges").addProperty("weight",999));rejected();}
 @Test public void wrongAccessPoint(){edit("navigation-graph.json",o->first(o,"accessPoints").addProperty("placeId","plc_9999"));rejected();}
 @Test public void assetTraversal(){edit("event.json",o->o.addProperty("bannerAssetPath","images/../secret.png"));rejected();}
 @Test public void unknownField(){edit("event.json",o->o.addProperty("visitorState","REGISTERED"));rejected();}
 @Test public void changedCoordinateFailsBaseline(){edit("floor-plan.json",o->first(o,"places").getAsJsonObject("labelAnchor").addProperty("x",2.14));rejected();}
 @Test public void datesMustBeOrdered(){edit("event.json",o->o.addProperty("endDate","2025-01-01"));rejected();}

 @Test public void integerOverflowMustNotWrapBusinessCapacity() {edit("place-details.json",o->{for(JsonElement e:o.getAsJsonArray("details")){JsonElement value=e.getAsJsonObject().get("registrationConfig");if(!value.isJsonNull()){JsonObject c=value.getAsJsonObject();c.addProperty("registrationOpen",true);c.addProperty("totalCapacity",10);c.addProperty("initialAvailableSlots",4294967301L);break;}}});rejected();}
 @Test public void cyclicRotationAcceptedButWindingChangesRejected() throws Exception {
  edit("floor-plan.json",o->{JsonArray ring=first(o,"zoneRegions").getAsJsonObject("geometry").getAsJsonArray("outerRing");JsonElement first=ring.remove(0);ring.add(first);});assertEquals(226,repository().load().getFloorPlan().getPlacesById().size());
  edit("floor-plan.json",o->{JsonObject geometry=first(o,"zoneRegions").getAsJsonObject("geometry");JsonArray ring=geometry.getAsJsonArray("outerRing"),reverse=new JsonArray();for(int i=ring.size()-1;i>=0;i--)reverse.add(ring.get(i));geometry.add("outerRing",reverse);});rejected();
 }
 @Test public void validatedDtoCopiesCannotMutateMapping() throws Exception {com.latticespace.app.data.validator.ValidatedDataset value=new com.latticespace.app.data.validator.EventDataValidator().validate(files);com.latticespace.app.data.dto.DatasetDto.EventDto copy=value.dto("event.json",com.latticespace.app.data.dto.DatasetDto.EventDto.class);String original=copy.name;copy.name="changed outside";assertEquals(original,new com.latticespace.app.data.mapper.EventDataMapper().map(value).getEvent().getName());}
 @Test public void invalidAggregateCountsRejected() throws Exception {EventData d=repository().load();Map<String,Integer> counts=new LinkedHashMap<>(d.getMetadata().getCounts());counts.put("places",1);com.latticespace.app.domain.model.event.DatasetMetadata m=d.getMetadata();com.latticespace.app.domain.model.event.DatasetMetadata bad=new com.latticespace.app.domain.model.event.DatasetMetadata(m.getSchemaVersion(),m.getDatasetId(),m.getRevision(),m.getBaselineSha256(),m.getSourcePdfSha256(),m.getFileSha256(),counts);assertThrows(IllegalArgumentException.class,()->new EventData(bad,d.getEvent(),d.getFloorPlan(),d.getExhibitorsById(),d.getNavigationGraph()));}
 @Test public void sourceIoHasTypedFileError() {MockEventRepository repo=new MockEventRepository(name->{throw new IOException("controlled read failure");});DataLoadException e=assertThrows(DataLoadException.class,repo::load);assertEquals(com.latticespace.app.domain.repository.DataErrorCode.IO,e.getCode());assertEquals("event.json",e.getFile());}
 @Test public void extraVertexRejectedEvenIfCollinear() {edit("floor-plan.json",o->{JsonArray ring=first(o,"zoneRegions").getAsJsonObject("geometry").getAsJsonArray("outerRing");JsonObject a=ring.get(0).getAsJsonObject(),b=ring.get(1).getAsJsonObject(),mid=new JsonObject();mid.addProperty("x",(a.get("x").getAsDouble()+b.get("x").getAsDouble())/2);mid.addProperty("y",(a.get("y").getAsDouble()+b.get("y").getAsDouble())/2);JsonArray next=new JsonArray();next.add(a);next.add(mid);for(int i=1;i<ring.size();i++)next.add(ring.get(i));first(o,"zoneRegions").getAsJsonObject("geometry").add("outerRing",next);});rejected();}

 @Test public void exhibitorErrorReportsOwnFileAndId() {String[] id={null};edit("place-details.json",o->{JsonObject e=first(o,"exhibitors");id[0]=e.get("id").getAsString();e.addProperty("logoAssetPath","images/../bad.png");});DataLoadException e=assertThrows(DataLoadException.class,()->repository().load());assertEquals("place-details.json",e.getFile());assertEquals(id[0],e.getEntityId());assertTrue(e.getFieldPath().contains("exhibitors"));}
 @Test public void loadErrorsUseApprovedT08Categories() throws Exception {
  files.remove("event.json");assertCode("IO");setup();
  files.put("event.json","{oops".getBytes(StandardCharsets.UTF_8));assertCode("JSON_PARSE");setup();
  edit("event.json",o->o.addProperty("schemaVersion","9.0.0"));assertCode("SCHEMA_VERSION");setup();
  edit("event.json",o->o.addProperty("endDate","2025-01-01"));assertCode("INVALID_DATA");setup();
  files.put("event.json",(new String(files.get("event.json"),StandardCharsets.UTF_8)+" ").getBytes(StandardCharsets.UTF_8));assertCode("INTEGRITY_MISMATCH");
 }
 private void assertCode(String expected) {assertEquals(expected,assertThrows(DataLoadException.class,()->repository().load()).getCode().name());}
}
