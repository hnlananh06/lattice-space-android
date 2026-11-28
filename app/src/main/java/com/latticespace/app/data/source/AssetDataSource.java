package com.latticespace.app.data.source;
import java.io.IOException;
/** Injectable byte source; returned bytes are copied by the repository. */
public interface AssetDataSource { byte[] read(String fileName) throws IOException; }
