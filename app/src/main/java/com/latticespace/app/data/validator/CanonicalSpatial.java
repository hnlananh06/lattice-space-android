package com.latticespace.app.data.validator;
import com.google.gson.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
public final class CanonicalSpatial {
 private static final Gson JSON=new GsonBuilder().disableHtmlEscaping().serializeNulls().create();
 private CanonicalSpatial() {}
 public static String sha(byte[] raw){try{StringBuilder out=new StringBuilder();for(byte b:MessageDigest.getInstance("SHA-256").digest(raw))out.append(String.format(Locale.ROOT,"%02x",b&255));return out.toString();}catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}}
 private static String ring(JsonArray points){String best=null;for(int start=0;start<points.size();start++){StringBuilder s=new StringBuilder("[");for(int n=0;n<points.size();n++){if(n>0)s.append(',');s.append(canonical(points.get((start+n)%points.size())));}s.append(']');String value=s.toString();if(best==null||value.compareTo(best)<0)best=value;}return best==null?"[]":best;}
 public static String canonical(JsonElement value){
  if(value.isJsonNull())return "null";
  if(value.isJsonPrimitive()){JsonPrimitive p=value.getAsJsonPrimitive();return p.isNumber()?p.getAsBigDecimal().stripTrailingZeros().toPlainString():JSON.toJson(p);}
  if(value.isJsonArray()){List<String> parts=new ArrayList<>();for(JsonElement item:value.getAsJsonArray())parts.add(canonical(item));return "["+String.join(",",parts)+"]";}
  JsonObject object=value.getAsJsonObject();List<String> keys=new ArrayList<>(object.keySet());Collections.sort(keys);List<String> parts=new ArrayList<>();boolean polygon=object.has("type")&&"POLYGON".equals(object.get("type").getAsString());
  for(String key:keys){String item;if(polygon&&key.equals("outerRing"))item=ring(object.getAsJsonArray(key));else if(polygon&&key.equals("holes")){List<String> rings=new ArrayList<>();for(JsonElement hole:object.getAsJsonArray(key))rings.add(ring(hole.getAsJsonArray()));item="["+String.join(",",rings)+"]";}else item=canonical(object.get(key));parts.add(JSON.toJson(key)+":"+item);}return "{"+String.join(",",parts)+"}";
 }
 public static String fingerprint(JsonObject floor,JsonObject graph){JsonArray both=new JsonArray();for(JsonObject source:new JsonObject[]{floor,graph}){JsonObject copy=source.deepCopy();copy.remove("schemaVersion");copy.remove("datasetId");copy.remove("revision");both.add(copy);}return sha(canonical(both).getBytes(StandardCharsets.UTF_8));}
}
