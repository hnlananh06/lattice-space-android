package com.latticespace.app.data.source;
import java.io.*;
import java.nio.*;
import java.nio.charset.*;
import java.math.BigDecimal;
import java.util.*;
import com.google.gson.*;
import com.google.gson.stream.*;
import com.latticespace.app.domain.repository.*;
/** Strict byte decoding and duplicate-aware parsing before Gson DTO conversion. */
public final class StrictJson {
 private StrictJson() {}
 public static JsonObject parse(byte[] bytes,String file) throws DataLoadException {
  String text;
  try{text=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();}
  catch(CharacterCodingException e){throw error(DataErrorCode.JSON_PARSE,file,"$",e.getMessage());}
  try(JsonReader reader=new JsonReader(new StringReader(text))){
   reader.setStrictness(Strictness.STRICT);JsonElement value=read(reader,file,"$",0);
   if(reader.peek()!=JsonToken.END_DOCUMENT||!value.isJsonObject())throw error(DataErrorCode.JSON_PARSE,file,"$","Expected one JSON object");return value.getAsJsonObject();
  }catch(IOException|IllegalStateException|NumberFormatException e){throw error(DataErrorCode.JSON_PARSE,file,"$",e.getMessage());}
 }
 private static JsonElement read(JsonReader reader,String file,String path,int depth) throws IOException,DataLoadException {
  if(depth>64)throw error(DataErrorCode.JSON_PARSE,file,path,"JSON nesting limit");
  switch(reader.peek()){
   case BEGIN_OBJECT: JsonObject object=new JsonObject();Set<String> keys=new HashSet<>();reader.beginObject();while(reader.hasNext()){String key=reader.nextName();if(!keys.add(key))throw error(DataErrorCode.JSON_PARSE,file,path+"."+key,"Duplicate JSON key");object.add(key,read(reader,file,path+"."+key,depth+1));}reader.endObject();return object;
   case BEGIN_ARRAY: JsonArray array=new JsonArray();reader.beginArray();while(reader.hasNext())array.add(read(reader,file,path+"["+array.size()+"]",depth+1));reader.endArray();return array;
   case STRING:return new JsonPrimitive(reader.nextString());
   case NUMBER: BigDecimal number=new BigDecimal(reader.nextString());if(!Double.isFinite(number.doubleValue()))throw error(DataErrorCode.JSON_PARSE,file,path,"Nonfinite/out-of-range number");return new JsonPrimitive(number);
   case BOOLEAN:return new JsonPrimitive(reader.nextBoolean());
   case NULL:reader.nextNull();return JsonNull.INSTANCE;
   default:throw error(DataErrorCode.JSON_PARSE,file,path,"Unexpected token");
  }
 }
 private static DataLoadException error(DataErrorCode code,String file,String path,String reason){return new DataLoadException(code,file,path,null,reason);}
}
