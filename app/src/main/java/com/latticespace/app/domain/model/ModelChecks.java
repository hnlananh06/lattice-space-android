package com.latticespace.app.domain.model;
import java.util.*;
public final class ModelChecks {
 private ModelChecks() {}
 public static void require(boolean ok,String message) { if(!ok) throw new IllegalArgumentException(message); }
 public static <T> T present(T value,String name) { require(value!=null,name+" is required");return value; }
 public static boolean hasText(String value) {
  if(value==null)return false;
  for(int i=0;i<value.length();){int cp=value.codePointAt(i);i+=Character.charCount(cp);if(!Character.isWhitespace(cp)&&!Character.isSpaceChar(cp)&&cp!=0x85&&cp!=0xfeff)return true;}
  return false;
 }
 public static String text(String value) { require(hasText(value),"Nonblank text required");return value; }
 public static String id(String value,String prefix) { require(value!=null && value.matches(prefix.equals("zone")?"zone_[a-z]+":prefix+"_[0-9]{4,}"),"Invalid "+prefix+" ID");return value; }
 public static double finite(double x) { require(!Double.isNaN(x)&&!Double.isInfinite(x),"Nonfinite coordinate/value");return x; }
 public static <T> List<T> list(List<T> values) { present(values,"list");for(T v:values)present(v,"element");return Collections.unmodifiableList(new ArrayList<>(values)); }
 public static <T> Set<T> set(Set<T> values) { present(values,"set");for(T v:values)present(v,"element");return Collections.unmodifiableSet(new LinkedHashSet<>(values)); }
 public static <T> Map<String,T> map(Map<String,T> values) { present(values,"map");for(Map.Entry<String,T> e:values.entrySet()){text(e.getKey());present(e.getValue(),"value");}return Collections.unmodifiableMap(new LinkedHashMap<>(values)); }
 public static String asset(String p) { if(p!=null)require(!p.isEmpty()&&!p.startsWith("/")&&!p.contains(":")&&!p.contains("\\")&&!Arrays.asList(p.split("/",-1)).contains("..")&&!Arrays.asList(p.split("/",-1)).contains("")&&!Arrays.asList(p.split("/",-1)).contains("."),"Invalid local asset path");return p; }
 public static String website(String p) { if(p!=null){java.net.URI u=java.net.URI.create(p);require("https".equals(u.getScheme())&&u.getHost()!=null,"HTTPS URL required");}return p; }
}
