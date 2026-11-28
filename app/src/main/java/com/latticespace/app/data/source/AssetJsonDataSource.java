package com.latticespace.app.data.source;
import android.content.res.AssetManager;
import android.os.Looper;
import java.io.*;
/** Holds AssetManager only, never an Activity; application layer owns scheduling. */
public final class AssetJsonDataSource implements AssetDataSource {
 private final AssetManager assets;
 public AssetJsonDataSource(AssetManager assets){if(assets==null)throw new IllegalArgumentException("AssetManager required");this.assets=assets;}
 @Override public byte[] read(String fileName) throws IOException {
  if(Looper.myLooper()==Looper.getMainLooper())throw new IOException("Load assets on the application-owned background executor");
  if(!fileName.matches("(event|floor-plan|place-details|navigation-graph|dataset-manifest)\\.json"))throw new IOException("Unexpected asset name");
  try(InputStream in=assets.open("data/"+fileName);ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] buffer=new byte[8192];int read;while((read=in.read(buffer))!=-1)out.write(buffer,0,read);return out.toByteArray();
  }
 }
}
