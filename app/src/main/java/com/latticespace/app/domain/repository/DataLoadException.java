package com.latticespace.app.domain.repository;
public final class DataLoadException extends Exception {
 private final DataErrorCode code; private final String file; private final String fieldPath; private final String entityId;
 public DataLoadException(DataErrorCode code,String file,String fieldPath,String entityId,String reason){super(code+" "+file+" "+fieldPath+(entityId==null?"":" ["+entityId+"]")+": "+reason);this.code=code;this.file=file;this.fieldPath=fieldPath;this.entityId=entityId;}
 public DataErrorCode getCode(){return code;} public String getFile(){return file;} public String getFieldPath(){return fieldPath;} public String getEntityId(){return entityId;}
}
