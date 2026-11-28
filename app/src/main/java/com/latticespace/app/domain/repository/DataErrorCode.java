package com.latticespace.app.domain.repository;

/** Public load-error categories defined by T08; detailed diagnostics remain in DataLoadException. */
public enum DataErrorCode { IO, JSON_PARSE, SCHEMA_VERSION, INVALID_DATA, INTEGRITY_MISMATCH }
