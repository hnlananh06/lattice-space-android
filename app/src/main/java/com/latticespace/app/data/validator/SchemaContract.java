package com.latticespace.app.data.validator;
import java.util.*;
import java.util.regex.Pattern;
import java.math.BigDecimal;
import java.time.*;
import com.latticespace.app.domain.model.ModelChecks;
import com.google.gson.*;
import com.latticespace.app.domain.repository.*;
/** Explicit structural checks derived from locked T08 schema v1.0.0; not Gson validation. */
final class SchemaContract {
 private SchemaContract() {}
 private static void fail(String path,String reason) throws DataLoadException {int split=path.indexOf(':');throw new DataLoadException(DataErrorCode.INVALID_DATA,path.substring(0,split),path.substring(split+1),null,reason);}
 private static void check(boolean ok,String path,String reason) throws DataLoadException {if(!ok)fail(path,reason);}
 private static void kind(JsonElement v,String type,String p) throws DataLoadException {
  boolean valid=type.equals("null")?v.isJsonNull():type.equals("object")?v.isJsonObject():type.equals("array")?v.isJsonArray():v.isJsonPrimitive()&&(type.equals("string")?v.getAsJsonPrimitive().isString():type.equals("boolean")?v.getAsJsonPrimitive().isBoolean():v.getAsJsonPrimitive().isNumber());check(valid,p,"Expected "+type);
  if(type.equals("number")||type.equals("integer")){check(Double.isFinite(v.getAsDouble()),p,"Nonfinite number");if(type.equals("integer")){try{v.getAsBigDecimal().intValueExact();}catch(ArithmeticException outOfRange){fail(p,"Integer must be exactly representable as Java int");}}}
 }
 static void validate(String name,JsonObject value) throws DataLoadException {switch(name){
 case "event.json":def22(value,name+":$");break;
 case "floor-plan.json":def23(value,name+":$");break;
 case "place-details.json":def24(value,name+":$");break;
 case "navigation-graph.json":def25(value,name+":$");break;
 case "dataset-manifest.json":def26(value,name+":$");break;
 default:throw new IllegalArgumentException("Unknown data file");}}
 private static void rule0(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
 }
 private static void rule1(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
 }
 private static void def0(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("x"),p+"."+"x","Required field missing");
  check(o.has("y"),p+"."+"y","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("x","y").contains(key),p+"."+key,"Unknown field");
  if(o.has("x"))rule0(o.get("x"),p+"."+"x");
  if(o.has("y"))rule1(o.get("y"),p+"."+"y");
  }
 }
 private static void rule2(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"RECTANGLE\"")),p,"Constant mismatch");
 }
 private static void rule3(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
 }
 private static void rule4(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
 }
 private static void rule5(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>0,p,"Number outside bounds");
 }
 private static void rule6(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>0,p,"Number outside bounds");
 }
 private static void def1(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("x"),p+"."+"x","Required field missing");
  check(o.has("y"),p+"."+"y","Required field missing");
  check(o.has("width"),p+"."+"width","Required field missing");
  check(o.has("height"),p+"."+"height","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("type","x","y","width","height").contains(key),p+"."+key,"Unknown field");
  if(o.has("type"))rule2(o.get("type"),p+"."+"type");
  if(o.has("x"))rule3(o.get("x"),p+"."+"x");
  if(o.has("y"))rule4(o.get("y"),p+"."+"y");
  if(o.has("width"))rule5(o.get("width"),p+"."+"width");
  if(o.has("height"))rule6(o.get("height"),p+"."+"height");
  }
 }
 private static void rule7(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"POLYGON\"")),p,"Constant mismatch");
 }
 private static void rule9(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void rule8(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule9(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=3,p,"Invalid array size");
  Set<JsonElement> unique=new HashSet<>();for(JsonElement e:v.getAsJsonArray())check(unique.add(e),p,"Duplicate array item");
 }
 private static void rule12(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void rule11(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule12(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=3,p,"Invalid array size");
  Set<JsonElement> unique=new HashSet<>();for(JsonElement e:v.getAsJsonArray())check(unique.add(e),p,"Duplicate array item");
 }
 private static void rule10(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule11(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=0,p,"Invalid array size");
 }
 private static void def2(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("outerRing"),p+"."+"outerRing","Required field missing");
  check(o.has("holes"),p+"."+"holes","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("type","outerRing","holes").contains(key),p+"."+key,"Unknown field");
  if(o.has("type"))rule7(o.get("type"),p+"."+"type");
  if(o.has("outerRing"))rule8(o.get("outerRing"),p+"."+"outerRing");
  if(o.has("holes"))rule10(o.get("holes"),p+"."+"holes");
  }
 }
 private static void rule13(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"POINT\"")),p,"Constant mismatch");
 }
 private static void rule14(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void def3(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("point"),p+"."+"point","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("type","point").contains(key),p+"."+key,"Unknown field");
  if(o.has("type"))rule13(o.get("type"),p+"."+"type");
  if(o.has("point"))rule14(o.get("point"),p+"."+"point");
  }
 }
 private static void rule15(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"POLYLINE\"")),p,"Constant mismatch");
 }
 private static void rule17(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void rule16(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule17(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=2,p,"Invalid array size");
 }
 private static void def4(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("points"),p+"."+"points","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("type","points").contains(key),p+"."+key,"Unknown field");
  if(o.has("type"))rule15(o.get("type"),p+"."+"type");
  if(o.has("points"))rule16(o.get("points"),p+"."+"points");
  }
 }
 private static void rule18(JsonElement v,String p) throws DataLoadException {
  def1(v,p);
 }
 private static void rule19(JsonElement v,String p) throws DataLoadException {
  def2(v,p);
 }
 private static void def5(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule18(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule19(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched==1,p,"No valid oneOf alternative");
 }
 private static void rule20(JsonElement v,String p) throws DataLoadException {
  def1(v,p);
 }
 private static void rule21(JsonElement v,String p) throws DataLoadException {
  def2(v,p);
 }
 private static void rule22(JsonElement v,String p) throws DataLoadException {
  def3(v,p);
 }
 private static void def6(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule20(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule21(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule22(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched==1,p,"No valid oneOf alternative");
 }
 private static void rule23(JsonElement v,String p) throws DataLoadException {
  kind(v,"boolean",p);
 }
 private static void rule24(JsonElement v,String p) throws DataLoadException {
  kind(v,"boolean",p);
 }
 private static void rule25(JsonElement v,String p) throws DataLoadException {
  kind(v,"boolean",p);
 }
 private static void rule26(JsonElement v,String p) throws DataLoadException {
  kind(v,"boolean",p);
 }
 private static void rule27(JsonElement v,String p) throws DataLoadException {
  kind(v,"boolean",p);
 }
 private static void def7(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("searchable"),p+"."+"searchable","Required field missing");
  check(o.has("selectable"),p+"."+"selectable","Required field missing");
  check(o.has("favoritable"),p+"."+"favoritable","Required field missing");
  check(o.has("registrable"),p+"."+"registrable","Required field missing");
  check(o.has("navigable"),p+"."+"navigable","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("searchable","selectable","favoritable","registrable","navigable").contains(key),p+"."+key,"Unknown field");
  if(o.has("searchable"))rule23(o.get("searchable"),p+"."+"searchable");
  if(o.has("selectable"))rule24(o.get("selectable"),p+"."+"selectable");
  if(o.has("favoritable"))rule25(o.get("favoritable"),p+"."+"favoritable");
  if(o.has("registrable"))rule26(o.get("registrable"),p+"."+"registrable");
  if(o.has("navigable"))rule27(o.get("navigable"),p+"."+"navigable");
  }
 }
 private static void rule28(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^plc_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule29(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^([ABCD][0-9]{3}|[HMLS][0-9]{2})$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule30(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("BOOTH","CONFERENCE","MEETING","DEMONSTRATION","FACILITY").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule31(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("EXHIBITION_BOOTH","CONFERENCE_HALL","FORUM","MEETING_ROOM","B2B_MEETING_AREA","LIVE_LAB","DEMO_AREA","ENTRANCE","EXIT","INFORMATION_DESK","REGISTRATION_DESK","RESTROOM","LOUNGE","DINING_AREA").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule32(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^zone_[a-z]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule33(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule34(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule35(JsonElement v,String p) throws DataLoadException {
  def6(v,p);
 }
 private static void rule36(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void rule37(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void rule38(JsonElement v,String p) throws DataLoadException {
  def7(v,p);
 }
 private static void rule40(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^ent_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule39(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule40(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=0,p,"Invalid array size");
  Set<JsonElement> unique=new HashSet<>();for(JsonElement e:v.getAsJsonArray())check(unique.add(e),p,"Duplicate array item");
 }
 private static void rule41(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("STANDARD","PREMIUM","ISLAND").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule44(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"BOOTH\"")),p,"Constant mismatch");
 }
 private static void rule43(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("type"))rule44(o.get("type"),p+"."+"type");
  }
 }
 private static void rule46(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("EXHIBITION_BOOTH").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule45(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("subtype"))rule46(o.get("subtype"),p+"."+"subtype");
  }
 }
 private static void rule42(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule43(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule45(v,p);
 }
 private static void rule49(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"CONFERENCE\"")),p,"Constant mismatch");
 }
 private static void rule48(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("type"))rule49(o.get("type"),p+"."+"type");
  }
 }
 private static void rule51(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("CONFERENCE_HALL","FORUM").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule50(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("subtype"))rule51(o.get("subtype"),p+"."+"subtype");
  }
 }
 private static void rule47(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule48(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule50(v,p);
 }
 private static void rule54(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"MEETING\"")),p,"Constant mismatch");
 }
 private static void rule53(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("type"))rule54(o.get("type"),p+"."+"type");
  }
 }
 private static void rule56(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("MEETING_ROOM","B2B_MEETING_AREA").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule55(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("subtype"))rule56(o.get("subtype"),p+"."+"subtype");
  }
 }
 private static void rule52(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule53(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule55(v,p);
 }
 private static void rule59(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"DEMONSTRATION\"")),p,"Constant mismatch");
 }
 private static void rule58(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("type"))rule59(o.get("type"),p+"."+"type");
  }
 }
 private static void rule61(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("LIVE_LAB","DEMO_AREA").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule60(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("subtype"))rule61(o.get("subtype"),p+"."+"subtype");
  }
 }
 private static void rule57(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule58(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule60(v,p);
 }
 private static void rule64(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"FACILITY\"")),p,"Constant mismatch");
 }
 private static void rule63(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("type"))rule64(o.get("type"),p+"."+"type");
  }
 }
 private static void rule66(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("ENTRANCE","EXIT","INFORMATION_DESK","REGISTRATION_DESK","RESTROOM","LOUNGE","DINING_AREA").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule65(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("subtype"))rule66(o.get("subtype"),p+"."+"subtype");
  }
 }
 private static void rule62(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule63(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule65(v,p);
 }
 private static void rule69(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"BOOTH\"")),p,"Constant mismatch");
 }
 private static void rule68(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("type"))rule69(o.get("type"),p+"."+"type");
  }
 }
 private static void rule70(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("boothClass"),p+"."+"boothClass","Required field missing");
  }
 }
 private static void rule72(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("boothClass"),p+"."+"boothClass","Required field missing");
  }
 }
 private static void rule71(JsonElement v,String p) throws DataLoadException {
  boolean forbidden=false;try{rule72(v,p);forbidden=true;}catch(DataLoadException rejected){ /* Expected nonmatch. */ }check(!forbidden,p,"Forbidden field/shape");
 }
 private static void rule67(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule68(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule70(v,p);
  if(!condition)rule71(v,p);
 }
 private static void rule75(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"FACILITY\"")),p,"Constant mismatch");
 }
 private static void rule74(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("type"))rule75(o.get("type"),p+"."+"type");
  }
 }
 private static void rule78(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("false")),p,"Constant mismatch");
 }
 private static void rule77(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("registrable"))rule78(o.get("registrable"),p+"."+"registrable");
  }
 }
 private static void rule76(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("capabilities"))rule77(o.get("capabilities"),p+"."+"capabilities");
  }
 }
 private static void rule73(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule74(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule76(v,p);
 }
 private static void rule82(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("true")),p,"Constant mismatch");
 }
 private static void rule81(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("navigable"))rule82(o.get("navigable"),p+"."+"navigable");
  }
 }
 private static void rule80(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("capabilities"))rule81(o.get("capabilities"),p+"."+"capabilities");
  }
 }
 private static void rule84(JsonElement v,String p) throws DataLoadException {
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
 }
 private static void rule83(JsonElement v,String p) throws DataLoadException {
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  if(o.has("accessPointIds"))rule84(o.get("accessPointIds"),p+"."+"accessPointIds");
  }
 }
 private static void rule79(JsonElement v,String p) throws DataLoadException {
  boolean condition=true;try{rule80(v,p);}catch(DataLoadException rejected){condition=false;}
  if(condition)rule83(v,p);
 }
 private static void def8(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("code"),p+"."+"code","Required field missing");
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("subtype"),p+"."+"subtype","Required field missing");
  check(o.has("zoneId"),p+"."+"zoneId","Required field missing");
  check(o.has("displayName"),p+"."+"displayName","Required field missing");
  check(o.has("shortName"),p+"."+"shortName","Required field missing");
  check(o.has("geometry"),p+"."+"geometry","Required field missing");
  check(o.has("labelAnchor"),p+"."+"labelAnchor","Required field missing");
  check(o.has("focusAnchor"),p+"."+"focusAnchor","Required field missing");
  check(o.has("capabilities"),p+"."+"capabilities","Required field missing");
  check(o.has("accessPointIds"),p+"."+"accessPointIds","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","code","type","subtype","zoneId","displayName","shortName","geometry","labelAnchor","focusAnchor","capabilities","accessPointIds","boothClass").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule28(o.get("id"),p+"."+"id");
  if(o.has("code"))rule29(o.get("code"),p+"."+"code");
  if(o.has("type"))rule30(o.get("type"),p+"."+"type");
  if(o.has("subtype"))rule31(o.get("subtype"),p+"."+"subtype");
  if(o.has("zoneId"))rule32(o.get("zoneId"),p+"."+"zoneId");
  if(o.has("displayName"))rule33(o.get("displayName"),p+"."+"displayName");
  if(o.has("shortName"))rule34(o.get("shortName"),p+"."+"shortName");
  if(o.has("geometry"))rule35(o.get("geometry"),p+"."+"geometry");
  if(o.has("labelAnchor"))rule36(o.get("labelAnchor"),p+"."+"labelAnchor");
  if(o.has("focusAnchor"))rule37(o.get("focusAnchor"),p+"."+"focusAnchor");
  if(o.has("capabilities"))rule38(o.get("capabilities"),p+"."+"capabilities");
  if(o.has("accessPointIds"))rule39(o.get("accessPointIds"),p+"."+"accessPointIds");
  if(o.has("boothClass"))rule41(o.get("boothClass"),p+"."+"boothClass");
  }
  rule42(v,p);
  rule47(v,p);
  rule52(v,p);
  rule57(v,p);
  rule62(v,p);
  rule67(v,p);
  rule73(v,p);
  rule79(v,p);
 }
 private static void rule85(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^zone_[a-z]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule86(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("A","B","C","D","H","M","L","S").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule87(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule88(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^#[0-9A-Fa-f]{6}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void def9(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("code"),p+"."+"code","Required field missing");
  check(o.has("displayName"),p+"."+"displayName","Required field missing");
  check(o.has("overviewColor"),p+"."+"overviewColor","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","code","displayName","overviewColor").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule85(o.get("id"),p+"."+"id");
  if(o.has("code"))rule86(o.get("code"),p+"."+"code");
  if(o.has("displayName"))rule87(o.get("displayName"),p+"."+"displayName");
  if(o.has("overviewColor"))rule88(o.get("overviewColor"),p+"."+"overviewColor");
  }
 }
 private static void rule89(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^zrg_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule90(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^zone_[a-z]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule91(JsonElement v,String p) throws DataLoadException {
  def2(v,p);
 }
 private static void def10(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("zoneId"),p+"."+"zoneId","Required field missing");
  check(o.has("geometry"),p+"."+"geometry","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","zoneId","geometry").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule89(o.get("id"),p+"."+"id");
  if(o.has("zoneId"))rule90(o.get("zoneId"),p+"."+"zoneId");
  if(o.has("geometry"))rule91(o.get("geometry"),p+"."+"geometry");
  }
 }
 private static void rule92(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^wlk_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule93(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("MAIN_WALKWAY","SECONDARY_WALKWAY","INTERNAL_WALKWAY").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule94(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>0,p,"Number outside bounds");
 }
 private static void rule95(JsonElement v,String p) throws DataLoadException {
  def5(v,p);
 }
 private static void def11(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("width"),p+"."+"width","Required field missing");
  check(o.has("geometry"),p+"."+"geometry","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","type","width","geometry").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule92(o.get("id"),p+"."+"id");
  if(o.has("type"))rule93(o.get("type"),p+"."+"type");
  if(o.has("width"))rule94(o.get("width"),p+"."+"width");
  if(o.has("geometry"))rule95(o.get("geometry"),p+"."+"geometry");
  }
 }
 private static void rule96(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^obs_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule97(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("RESTRICTED_AREA","COLUMN","BARRIER","FIXTURE").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule98(JsonElement v,String p) throws DataLoadException {
  def5(v,p);
 }
 private static void def12(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("geometry"),p+"."+"geometry","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","type","geometry").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule96(o.get("id"),p+"."+"id");
  if(o.has("type"))rule97(o.get("type"),p+"."+"type");
  if(o.has("geometry"))rule98(o.get("geometry"),p+"."+"geometry");
  }
 }
 private static void rule99(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^wal_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule100(JsonElement v,String p) throws DataLoadException {
  def4(v,p);
 }
 private static void rule101(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>0,p,"Number outside bounds");
 }
 private static void def13(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("centerline"),p+"."+"centerline","Required field missing");
  check(o.has("thickness"),p+"."+"thickness","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","centerline","thickness").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule99(o.get("id"),p+"."+"id");
  if(o.has("centerline"))rule100(o.get("centerline"),p+"."+"centerline");
  if(o.has("thickness"))rule101(o.get("thickness"),p+"."+"thickness");
  }
 }
 private static void rule102(JsonElement v,String p) throws DataLoadException {
  kind(v,"boolean",p);
 }
 private static void rule103(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule104(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule106(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule107(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule105(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule106(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule107(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void def14(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("registrationOpen"),p+"."+"registrationOpen","Required field missing");
  check(o.has("totalCapacity"),p+"."+"totalCapacity","Required field missing");
  check(o.has("initialAvailableSlots"),p+"."+"initialAvailableSlots","Required field missing");
  check(o.has("unavailableReason"),p+"."+"unavailableReason","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("registrationOpen","totalCapacity","initialAvailableSlots","unavailableReason").contains(key),p+"."+key,"Unknown field");
  if(o.has("registrationOpen"))rule102(o.get("registrationOpen"),p+"."+"registrationOpen");
  if(o.has("totalCapacity"))rule103(o.get("totalCapacity"),p+"."+"totalCapacity");
  if(o.has("initialAvailableSlots"))rule104(o.get("initialAvailableSlots"),p+"."+"initialAvailableSlots");
  if(o.has("unavailableReason"))rule105(o.get("unavailableReason"),p+"."+"unavailableReason");
  }
 }
 private static void rule108(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^([01][0-9]|2[0-3]):[0-5][0-9]$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule109(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^([01][0-9]|2[0-3]):[0-5][0-9]$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void def15(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("opensAt"),p+"."+"opensAt","Required field missing");
  check(o.has("closesAt"),p+"."+"closesAt","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("opensAt","closesAt").contains(key),p+"."+key,"Unknown field");
  if(o.has("opensAt"))rule108(o.get("opensAt"),p+"."+"opensAt");
  if(o.has("closesAt"))rule109(o.get("closesAt"),p+"."+"closesAt");
  }
 }
 private static void rule110(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^plc_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule111(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule113(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^exh_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule114(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule112(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule113(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule114(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void rule116(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule117(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule115(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule116(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule117(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void rule119(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule118(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule119(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=0,p,"Invalid array size");
  Set<JsonElement> unique=new HashSet<>();for(JsonElement e:v.getAsJsonArray())check(unique.add(e),p,"Duplicate array item");
 }
 private static void rule121(JsonElement v,String p) throws DataLoadException {
  def15(v,p);
 }
 private static void rule122(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule120(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule121(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule122(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void rule124(JsonElement v,String p) throws DataLoadException {
  def14(v,p);
 }
 private static void rule125(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule123(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule124(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule125(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void def16(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("placeId"),p+"."+"placeId","Required field missing");
  check(o.has("description"),p+"."+"description","Required field missing");
  check(o.has("exhibitorId"),p+"."+"exhibitorId","Required field missing");
  check(o.has("imageAssetPath"),p+"."+"imageAssetPath","Required field missing");
  check(o.has("tags"),p+"."+"tags","Required field missing");
  check(o.has("openingHours"),p+"."+"openingHours","Required field missing");
  check(o.has("registrationConfig"),p+"."+"registrationConfig","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("placeId","description","exhibitorId","imageAssetPath","tags","openingHours","registrationConfig").contains(key),p+"."+key,"Unknown field");
  if(o.has("placeId"))rule110(o.get("placeId"),p+"."+"placeId");
  if(o.has("description"))rule111(o.get("description"),p+"."+"description");
  if(o.has("exhibitorId"))rule112(o.get("exhibitorId"),p+"."+"exhibitorId");
  if(o.has("imageAssetPath"))rule115(o.get("imageAssetPath"),p+"."+"imageAssetPath");
  if(o.has("tags"))rule118(o.get("tags"),p+"."+"tags");
  if(o.has("openingHours"))rule120(o.get("openingHours"),p+"."+"openingHours");
  if(o.has("registrationConfig"))rule123(o.get("registrationConfig"),p+"."+"registrationConfig");
  }
 }
 private static void rule126(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^exh_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule127(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule128(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule129(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule131(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule132(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule130(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule131(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule132(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void rule134(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
 }
 private static void rule135(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule133(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule134(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule135(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void def17(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("name"),p+"."+"name","Required field missing");
  check(o.has("industry"),p+"."+"industry","Required field missing");
  check(o.has("description"),p+"."+"description","Required field missing");
  check(o.has("logoAssetPath"),p+"."+"logoAssetPath","Required field missing");
  check(o.has("websiteUrl"),p+"."+"websiteUrl","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","name","industry","description","logoAssetPath","websiteUrl").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule126(o.get("id"),p+"."+"id");
  if(o.has("name"))rule127(o.get("name"),p+"."+"name");
  if(o.has("industry"))rule128(o.get("industry"),p+"."+"industry");
  if(o.has("description"))rule129(o.get("description"),p+"."+"description");
  if(o.has("logoAssetPath"))rule130(o.get("logoAssetPath"),p+"."+"logoAssetPath");
  if(o.has("websiteUrl"))rule133(o.get("websiteUrl"),p+"."+"websiteUrl");
  }
 }
 private static void rule136(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^nod_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule137(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void rule139(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("JUNCTION","CORNER","ACCESS","ENTRANCE","EXIT").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule138(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule139(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
  Set<JsonElement> unique=new HashSet<>();for(JsonElement e:v.getAsJsonArray())check(unique.add(e),p,"Duplicate array item");
 }
 private static void def18(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("point"),p+"."+"point","Required field missing");
  check(o.has("roles"),p+"."+"roles","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","point","roles").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule136(o.get("id"),p+"."+"id");
  if(o.has("point"))rule137(o.get("point"),p+"."+"point");
  if(o.has("roles"))rule138(o.get("roles"),p+"."+"roles");
  }
 }
 private static void rule140(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^edg_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule141(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^nod_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule142(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^nod_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule143(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("MAIN_WALKWAY","SECONDARY_WALKWAY","INTERNAL_WALKWAY").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule144(JsonElement v,String p) throws DataLoadException {
  def4(v,p);
 }
 private static void rule145(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>0,p,"Number outside bounds");
 }
 private static void rule146(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("true")),p,"Constant mismatch");
 }
 private static void def19(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("fromNodeId"),p+"."+"fromNodeId","Required field missing");
  check(o.has("toNodeId"),p+"."+"toNodeId","Required field missing");
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("geometry"),p+"."+"geometry","Required field missing");
  check(o.has("weight"),p+"."+"weight","Required field missing");
  check(o.has("bidirectional"),p+"."+"bidirectional","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","fromNodeId","toNodeId","type","geometry","weight","bidirectional").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule140(o.get("id"),p+"."+"id");
  if(o.has("fromNodeId"))rule141(o.get("fromNodeId"),p+"."+"fromNodeId");
  if(o.has("toNodeId"))rule142(o.get("toNodeId"),p+"."+"toNodeId");
  if(o.has("type"))rule143(o.get("type"),p+"."+"type");
  if(o.has("geometry"))rule144(o.get("geometry"),p+"."+"geometry");
  if(o.has("weight"))rule145(o.get("weight"),p+"."+"weight");
  if(o.has("bidirectional"))rule146(o.get("bidirectional"),p+"."+"bidirectional");
  }
 }
 private static void rule147(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^ent_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule148(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^plc_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule149(JsonElement v,String p) throws DataLoadException {
  def0(v,p);
 }
 private static void rule150(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^nod_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule151(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^acc_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule152(JsonElement v,String p) throws DataLoadException {
  def4(v,p);
 }
 private static void rule153(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void def20(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("placeId"),p+"."+"placeId","Required field missing");
  check(o.has("point"),p+"."+"point","Required field missing");
  check(o.has("accessNodeId"),p+"."+"accessNodeId","Required field missing");
  check(o.has("connectorId"),p+"."+"connectorId","Required field missing");
  check(o.has("connector"),p+"."+"connector","Required field missing");
  check(o.has("length"),p+"."+"length","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("id","placeId","point","accessNodeId","connectorId","connector","length").contains(key),p+"."+key,"Unknown field");
  if(o.has("id"))rule147(o.get("id"),p+"."+"id");
  if(o.has("placeId"))rule148(o.get("placeId"),p+"."+"placeId");
  if(o.has("point"))rule149(o.get("point"),p+"."+"point");
  if(o.has("accessNodeId"))rule150(o.get("accessNodeId"),p+"."+"accessNodeId");
  if(o.has("connectorId"))rule151(o.get("connectorId"),p+"."+"connectorId");
  if(o.has("connector"))rule152(o.get("connector"),p+"."+"connector");
  if(o.has("length"))rule153(o.get("length"),p+"."+"length");
  }
 }
 private static void rule154(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"CARTESIAN_2D\"")),p,"Constant mismatch");
 }
 private static void rule155(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"TOP_LEFT\"")),p,"Constant mismatch");
 }
 private static void rule156(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"RIGHT\"")),p,"Constant mismatch");
 }
 private static void rule157(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"DOWN\"")),p,"Constant mismatch");
 }
 private static void rule158(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"METER\"")),p,"Constant mismatch");
 }
 private static void rule159(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"SIMULATED\"")),p,"Constant mismatch");
 }
 private static void rule160(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("2")),p,"Constant mismatch");
 }
 private static void rule161(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>0,p,"Number outside bounds");
 }
 private static void rule162(JsonElement v,String p) throws DataLoadException {
  kind(v,"number",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>0,p,"Number outside bounds");
 }
 private static void def21(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("type"),p+"."+"type","Required field missing");
  check(o.has("origin"),p+"."+"origin","Required field missing");
  check(o.has("xDirection"),p+"."+"xDirection","Required field missing");
  check(o.has("yDirection"),p+"."+"yDirection","Required field missing");
  check(o.has("unit"),p+"."+"unit","Required field missing");
  check(o.has("scaleMode"),p+"."+"scaleMode","Required field missing");
  check(o.has("precision"),p+"."+"precision","Required field missing");
  check(o.has("width"),p+"."+"width","Required field missing");
  check(o.has("height"),p+"."+"height","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("type","origin","xDirection","yDirection","unit","scaleMode","precision","width","height").contains(key),p+"."+key,"Unknown field");
  if(o.has("type"))rule154(o.get("type"),p+"."+"type");
  if(o.has("origin"))rule155(o.get("origin"),p+"."+"origin");
  if(o.has("xDirection"))rule156(o.get("xDirection"),p+"."+"xDirection");
  if(o.has("yDirection"))rule157(o.get("yDirection"),p+"."+"yDirection");
  if(o.has("unit"))rule158(o.get("unit"),p+"."+"unit");
  if(o.has("scaleMode"))rule159(o.get("scaleMode"),p+"."+"scaleMode");
  if(o.has("precision"))rule160(o.get("precision"),p+"."+"precision");
  if(o.has("width"))rule161(o.get("width"),p+"."+"width");
  if(o.has("height"))rule162(o.get("height"),p+"."+"height");
  }
 }
 private static void rule163(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"1.0.0\"")),p,"Constant mismatch");
 }
 private static void rule164(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^evt_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule165(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[0-9]+\\.[0-9]+\\.[0-9]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule166(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^evt_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule167(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule168(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule169(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule170(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule171(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule172(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  try{LocalDate.parse(v.getAsString());}catch(DateTimeException e){fail(p,"Invalid date");}
 }
 private static void rule173(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  try{LocalDate.parse(v.getAsString());}catch(DateTimeException e){fail(p,"Invalid date");}
 }
 private static void rule174(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule176(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(ModelChecks.hasText(v.getAsString()),p,"Pattern mismatch");
  check(v.getAsString().codePointCount(0,v.getAsString().length())>=1,p,"Text too short");
 }
 private static void rule177(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule175(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule176(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule177(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void rule179(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
 }
 private static void rule180(JsonElement v,String p) throws DataLoadException {
  kind(v,"null",p);
 }
 private static void rule178(JsonElement v,String p) throws DataLoadException {
  int matched=0;
  try{rule179(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  try{rule180(v,p);matched++;}catch(DataLoadException rejected){ /* Alternative did not match. */ }
  check(matched>0,p,"No valid anyOf alternative");
 }
 private static void rule181(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("true")),p,"Constant mismatch");
 }
 private static void def22(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("schemaVersion"),p+"."+"schemaVersion","Required field missing");
  check(o.has("datasetId"),p+"."+"datasetId","Required field missing");
  check(o.has("revision"),p+"."+"revision","Required field missing");
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("name"),p+"."+"name","Required field missing");
  check(o.has("description"),p+"."+"description","Required field missing");
  check(o.has("organizerName"),p+"."+"organizerName","Required field missing");
  check(o.has("venueName"),p+"."+"venueName","Required field missing");
  check(o.has("venueAddress"),p+"."+"venueAddress","Required field missing");
  check(o.has("startDate"),p+"."+"startDate","Required field missing");
  check(o.has("endDate"),p+"."+"endDate","Required field missing");
  check(o.has("timeZoneId"),p+"."+"timeZoneId","Required field missing");
  check(o.has("bannerAssetPath"),p+"."+"bannerAssetPath","Required field missing");
  check(o.has("websiteUrl"),p+"."+"websiteUrl","Required field missing");
  check(o.has("mock"),p+"."+"mock","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("schemaVersion","datasetId","revision","id","name","description","organizerName","venueName","venueAddress","startDate","endDate","timeZoneId","bannerAssetPath","websiteUrl","mock").contains(key),p+"."+key,"Unknown field");
  if(o.has("schemaVersion"))rule163(o.get("schemaVersion"),p+"."+"schemaVersion");
  if(o.has("datasetId"))rule164(o.get("datasetId"),p+"."+"datasetId");
  if(o.has("revision"))rule165(o.get("revision"),p+"."+"revision");
  if(o.has("id"))rule166(o.get("id"),p+"."+"id");
  if(o.has("name"))rule167(o.get("name"),p+"."+"name");
  if(o.has("description"))rule168(o.get("description"),p+"."+"description");
  if(o.has("organizerName"))rule169(o.get("organizerName"),p+"."+"organizerName");
  if(o.has("venueName"))rule170(o.get("venueName"),p+"."+"venueName");
  if(o.has("venueAddress"))rule171(o.get("venueAddress"),p+"."+"venueAddress");
  if(o.has("startDate"))rule172(o.get("startDate"),p+"."+"startDate");
  if(o.has("endDate"))rule173(o.get("endDate"),p+"."+"endDate");
  if(o.has("timeZoneId"))rule174(o.get("timeZoneId"),p+"."+"timeZoneId");
  if(o.has("bannerAssetPath"))rule175(o.get("bannerAssetPath"),p+"."+"bannerAssetPath");
  if(o.has("websiteUrl"))rule178(o.get("websiteUrl"),p+"."+"websiteUrl");
  if(o.has("mock"))rule181(o.get("mock"),p+"."+"mock");
  }
 }
 private static void rule182(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"1.0.0\"")),p,"Constant mismatch");
 }
 private static void rule183(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^evt_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule184(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[0-9]+\\.[0-9]+\\.[0-9]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule185(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^flr_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule186(JsonElement v,String p) throws DataLoadException {
  def21(v,p);
 }
 private static void rule187(JsonElement v,String p) throws DataLoadException {
  def2(v,p);
 }
 private static void rule189(JsonElement v,String p) throws DataLoadException {
  def9(v,p);
 }
 private static void rule188(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule189(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
 }
 private static void rule191(JsonElement v,String p) throws DataLoadException {
  def10(v,p);
 }
 private static void rule190(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule191(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
 }
 private static void rule193(JsonElement v,String p) throws DataLoadException {
  def8(v,p);
 }
 private static void rule192(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule193(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=150,p,"Invalid array size");
  check(v.getAsJsonArray().size()<=250,p,"Invalid array size");
 }
 private static void rule195(JsonElement v,String p) throws DataLoadException {
  def11(v,p);
 }
 private static void rule194(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule195(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
 }
 private static void rule197(JsonElement v,String p) throws DataLoadException {
  def12(v,p);
 }
 private static void rule196(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule197(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=0,p,"Invalid array size");
 }
 private static void rule199(JsonElement v,String p) throws DataLoadException {
  def13(v,p);
 }
 private static void rule198(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule199(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=0,p,"Invalid array size");
 }
 private static void rule200(JsonElement v,String p) throws DataLoadException {
  def2(v,p);
 }
 private static void def23(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("schemaVersion"),p+"."+"schemaVersion","Required field missing");
  check(o.has("datasetId"),p+"."+"datasetId","Required field missing");
  check(o.has("revision"),p+"."+"revision","Required field missing");
  check(o.has("id"),p+"."+"id","Required field missing");
  check(o.has("coordinateSystem"),p+"."+"coordinateSystem","Required field missing");
  check(o.has("boundary"),p+"."+"boundary","Required field missing");
  check(o.has("zones"),p+"."+"zones","Required field missing");
  check(o.has("zoneRegions"),p+"."+"zoneRegions","Required field missing");
  check(o.has("places"),p+"."+"places","Required field missing");
  check(o.has("walkways"),p+"."+"walkways","Required field missing");
  check(o.has("obstacles"),p+"."+"obstacles","Required field missing");
  check(o.has("walls"),p+"."+"walls","Required field missing");
  check(o.has("walkableArea"),p+"."+"walkableArea","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("schemaVersion","datasetId","revision","id","coordinateSystem","boundary","zones","zoneRegions","places","walkways","obstacles","walls","walkableArea").contains(key),p+"."+key,"Unknown field");
  if(o.has("schemaVersion"))rule182(o.get("schemaVersion"),p+"."+"schemaVersion");
  if(o.has("datasetId"))rule183(o.get("datasetId"),p+"."+"datasetId");
  if(o.has("revision"))rule184(o.get("revision"),p+"."+"revision");
  if(o.has("id"))rule185(o.get("id"),p+"."+"id");
  if(o.has("coordinateSystem"))rule186(o.get("coordinateSystem"),p+"."+"coordinateSystem");
  if(o.has("boundary"))rule187(o.get("boundary"),p+"."+"boundary");
  if(o.has("zones"))rule188(o.get("zones"),p+"."+"zones");
  if(o.has("zoneRegions"))rule190(o.get("zoneRegions"),p+"."+"zoneRegions");
  if(o.has("places"))rule192(o.get("places"),p+"."+"places");
  if(o.has("walkways"))rule194(o.get("walkways"),p+"."+"walkways");
  if(o.has("obstacles"))rule196(o.get("obstacles"),p+"."+"obstacles");
  if(o.has("walls"))rule198(o.get("walls"),p+"."+"walls");
  if(o.has("walkableArea"))rule200(o.get("walkableArea"),p+"."+"walkableArea");
  }
 }
 private static void rule201(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"1.0.0\"")),p,"Constant mismatch");
 }
 private static void rule202(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^evt_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule203(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[0-9]+\\.[0-9]+\\.[0-9]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule205(JsonElement v,String p) throws DataLoadException {
  def16(v,p);
 }
 private static void rule204(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule205(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=150,p,"Invalid array size");
 }
 private static void rule207(JsonElement v,String p) throws DataLoadException {
  def17(v,p);
 }
 private static void rule206(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule207(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=0,p,"Invalid array size");
 }
 private static void def24(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("schemaVersion"),p+"."+"schemaVersion","Required field missing");
  check(o.has("datasetId"),p+"."+"datasetId","Required field missing");
  check(o.has("revision"),p+"."+"revision","Required field missing");
  check(o.has("details"),p+"."+"details","Required field missing");
  check(o.has("exhibitors"),p+"."+"exhibitors","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("schemaVersion","datasetId","revision","details","exhibitors").contains(key),p+"."+key,"Unknown field");
  if(o.has("schemaVersion"))rule201(o.get("schemaVersion"),p+"."+"schemaVersion");
  if(o.has("datasetId"))rule202(o.get("datasetId"),p+"."+"datasetId");
  if(o.has("revision"))rule203(o.get("revision"),p+"."+"revision");
  if(o.has("details"))rule204(o.get("details"),p+"."+"details");
  if(o.has("exhibitors"))rule206(o.get("exhibitors"),p+"."+"exhibitors");
  }
 }
 private static void rule208(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"1.0.0\"")),p,"Constant mismatch");
 }
 private static void rule209(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^evt_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule210(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[0-9]+\\.[0-9]+\\.[0-9]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule211(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^flr_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule213(JsonElement v,String p) throws DataLoadException {
  def18(v,p);
 }
 private static void rule212(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule213(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
 }
 private static void rule215(JsonElement v,String p) throws DataLoadException {
  def19(v,p);
 }
 private static void rule214(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule215(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
 }
 private static void rule217(JsonElement v,String p) throws DataLoadException {
  def20(v,p);
 }
 private static void rule216(JsonElement v,String p) throws DataLoadException {
  kind(v,"array",p);
  for(int i=0;i<v.getAsJsonArray().size();i++)rule217(v.getAsJsonArray().get(i),p+"["+i+"]");
  check(v.getAsJsonArray().size()>=1,p,"Invalid array size");
 }
 private static void def25(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("schemaVersion"),p+"."+"schemaVersion","Required field missing");
  check(o.has("datasetId"),p+"."+"datasetId","Required field missing");
  check(o.has("revision"),p+"."+"revision","Required field missing");
  check(o.has("floorId"),p+"."+"floorId","Required field missing");
  check(o.has("nodes"),p+"."+"nodes","Required field missing");
  check(o.has("edges"),p+"."+"edges","Required field missing");
  check(o.has("accessPoints"),p+"."+"accessPoints","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("schemaVersion","datasetId","revision","floorId","nodes","edges","accessPoints").contains(key),p+"."+key,"Unknown field");
  if(o.has("schemaVersion"))rule208(o.get("schemaVersion"),p+"."+"schemaVersion");
  if(o.has("datasetId"))rule209(o.get("datasetId"),p+"."+"datasetId");
  if(o.has("revision"))rule210(o.get("revision"),p+"."+"revision");
  if(o.has("floorId"))rule211(o.get("floorId"),p+"."+"floorId");
  if(o.has("nodes"))rule212(o.get("nodes"),p+"."+"nodes");
  if(o.has("edges"))rule214(o.get("edges"),p+"."+"edges");
  if(o.has("accessPoints"))rule216(o.get("accessPoints"),p+"."+"accessPoints");
  }
 }
 private static void rule218(JsonElement v,String p) throws DataLoadException {
  check(v.equals(JsonParser.parseString("\"1.0.0\"")),p,"Constant mismatch");
 }
 private static void rule219(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^evt_[0-9]{4,}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule220(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[0-9]+\\.[0-9]+\\.[0-9]+$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule221(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Arrays.asList("DESIGN_FIXTURE","RUNTIME_MOCK").contains(v.getAsString()),p,"Invalid enum");
 }
 private static void rule222(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[a-f0-9]{64}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule223(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[a-f0-9]{64}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule225(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule226(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule227(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule228(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule229(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule230(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule231(JsonElement v,String p) throws DataLoadException {
  kind(v,"integer",p);
  check(v.getAsBigDecimal().compareTo(new BigDecimal("0"))>=0,p,"Number outside bounds");
 }
 private static void rule224(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("places"),p+"."+"places","Required field missing");
  check(o.has("zones"),p+"."+"zones","Required field missing");
  check(o.has("zoneRegions"),p+"."+"zoneRegions","Required field missing");
  check(o.has("walkways"),p+"."+"walkways","Required field missing");
  check(o.has("nodes"),p+"."+"nodes","Required field missing");
  check(o.has("edges"),p+"."+"edges","Required field missing");
  check(o.has("accessPoints"),p+"."+"accessPoints","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("places","zones","zoneRegions","walkways","nodes","edges","accessPoints").contains(key),p+"."+key,"Unknown field");
  if(o.has("places"))rule225(o.get("places"),p+"."+"places");
  if(o.has("zones"))rule226(o.get("zones"),p+"."+"zones");
  if(o.has("zoneRegions"))rule227(o.get("zoneRegions"),p+"."+"zoneRegions");
  if(o.has("walkways"))rule228(o.get("walkways"),p+"."+"walkways");
  if(o.has("nodes"))rule229(o.get("nodes"),p+"."+"nodes");
  if(o.has("edges"))rule230(o.get("edges"),p+"."+"edges");
  if(o.has("accessPoints"))rule231(o.get("accessPoints"),p+"."+"accessPoints");
  }
 }
 private static void rule233(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[a-f0-9]{64}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule234(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[a-f0-9]{64}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule235(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[a-f0-9]{64}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule236(JsonElement v,String p) throws DataLoadException {
  kind(v,"string",p);
  check(Pattern.compile("^[a-f0-9]{64}$").matcher(v.getAsString()).find(),p,"Pattern mismatch");
 }
 private static void rule232(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("event.json"),p+"."+"event.json","Required field missing");
  check(o.has("floor-plan.json"),p+"."+"floor-plan.json","Required field missing");
  check(o.has("place-details.json"),p+"."+"place-details.json","Required field missing");
  check(o.has("navigation-graph.json"),p+"."+"navigation-graph.json","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("event.json","floor-plan.json","place-details.json","navigation-graph.json").contains(key),p+"."+key,"Unknown field");
  if(o.has("event.json"))rule233(o.get("event.json"),p+"."+"event.json");
  if(o.has("floor-plan.json"))rule234(o.get("floor-plan.json"),p+"."+"floor-plan.json");
  if(o.has("place-details.json"))rule235(o.get("place-details.json"),p+"."+"place-details.json");
  if(o.has("navigation-graph.json"))rule236(o.get("navigation-graph.json"),p+"."+"navigation-graph.json");
  }
 }
 private static void def26(JsonElement v,String p) throws DataLoadException {
  kind(v,"object",p);
  if(v.isJsonObject()){JsonObject o=v.getAsJsonObject();
  check(o.has("schemaVersion"),p+"."+"schemaVersion","Required field missing");
  check(o.has("datasetId"),p+"."+"datasetId","Required field missing");
  check(o.has("revision"),p+"."+"revision","Required field missing");
  check(o.has("status"),p+"."+"status","Required field missing");
  check(o.has("baselineSha256"),p+"."+"baselineSha256","Required field missing");
  check(o.has("sourcePdfSha256"),p+"."+"sourcePdfSha256","Required field missing");
  check(o.has("counts"),p+"."+"counts","Required field missing");
  check(o.has("fileSha256"),p+"."+"fileSha256","Required field missing");
  for(String key:o.keySet())check(Arrays.asList("schemaVersion","datasetId","revision","status","baselineSha256","sourcePdfSha256","counts","fileSha256").contains(key),p+"."+key,"Unknown field");
  if(o.has("schemaVersion"))rule218(o.get("schemaVersion"),p+"."+"schemaVersion");
  if(o.has("datasetId"))rule219(o.get("datasetId"),p+"."+"datasetId");
  if(o.has("revision"))rule220(o.get("revision"),p+"."+"revision");
  if(o.has("status"))rule221(o.get("status"),p+"."+"status");
  if(o.has("baselineSha256"))rule222(o.get("baselineSha256"),p+"."+"baselineSha256");
  if(o.has("sourcePdfSha256"))rule223(o.get("sourcePdfSha256"),p+"."+"sourcePdfSha256");
  if(o.has("counts"))rule224(o.get("counts"),p+"."+"counts");
  if(o.has("fileSha256"))rule232(o.get("fileSha256"),p+"."+"fileSha256");
  }
 }
}
