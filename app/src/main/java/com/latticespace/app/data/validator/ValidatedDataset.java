package com.latticespace.app.data.validator;
import java.util.*;
import com.google.gson.*;
/** Validation token with private snapshots; callers receive only detached DTO copies. */
public final class ValidatedDataset {
 private final Map<String,JsonObject> documents=new LinkedHashMap<>();
 private static final Gson JSON=new Gson();
 ValidatedDataset(Map<String,JsonObject> documents){for(Map.Entry<String,JsonObject> e:documents.entrySet())this.documents.put(e.getKey(),e.getValue().deepCopy());}
 public <T> T dto(String file,Class<T> type){JsonObject value=documents.get(file);if(value==null)throw new IllegalArgumentException("Unknown file");return JSON.fromJson(value,type);}
}
