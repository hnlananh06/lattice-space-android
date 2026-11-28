package com.latticespace.app.data.repository;

import java.util.*;
import java.io.*;
import com.latticespace.app.data.source.AssetDataSource;
import com.latticespace.app.data.validator.*;
import com.latticespace.app.data.mapper.EventDataMapper;
import com.latticespace.app.domain.repository.*;
import com.latticespace.app.domain.model.event.EventData;

/** Synchronous, stateless load on the application-owned executor; never publishes partial data. */
public final class MockEventRepository implements EventRepository {
    private final AssetDataSource source;
    public MockEventRepository(AssetDataSource source){if(source==null)throw new IllegalArgumentException("Data source required");this.source=source;}
    @Override public EventData load() throws DataLoadException {
        Map<String,byte[]> bytes=new LinkedHashMap<>();
        for(String name:EventDataValidator.FILES){
            try{byte[] raw=source.read(name);if(raw==null)throw new FileNotFoundException(name);bytes.put(name,raw.clone());}
            catch(FileNotFoundException e){throw new DataLoadException(DataErrorCode.IO,name,"$",null,e.getMessage());}
            catch(IOException e){throw new DataLoadException(DataErrorCode.IO,name,"$",null,e.getMessage());}
        }
        ValidatedDataset validated=new EventDataValidator().validate(bytes);
        return new EventDataMapper().map(validated);
    }
}
