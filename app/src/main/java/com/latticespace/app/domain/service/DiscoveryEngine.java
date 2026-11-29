package com.latticespace.app.domain.service;
import java.util.*;
import java.util.function.Predicate;
import java.text.Normalizer;
import com.latticespace.app.domain.model.event.EventData;
import com.latticespace.app.domain.model.spatial.Place;
/** Pure search/ranking; caller supplies immutable filter predicates without application dependencies. */
public final class DiscoveryEngine {
 public static String normalize(String text){String n=Normalizer.normalize(text.toLowerCase(Locale.ROOT).replace('đ','d'),Normalizer.Form.NFD);StringBuilder b=new StringBuilder();boolean space=false;for(int i=0;i<n.length();){int cp=n.codePointAt(i);i+=Character.charCount(cp);int type=Character.getType(cp);if(type==Character.NON_SPACING_MARK||type==Character.COMBINING_SPACING_MARK||type==Character.ENCLOSING_MARK)continue;if(Character.isWhitespace(cp)||Character.isSpaceChar(cp)||cp==0x85||cp==0xfeff){if(b.length()>0)space=true;}else{if(space)b.append(' ');b.appendCodePoint(cp);space=false;}}return b.toString();}
 private static String compactCode(String code){int split=0;while(split<code.length()&&!Character.isDigit(code.charAt(split)))split++;if(split==code.length())return code;String digits=code.substring(split);for(int i=0;i<digits.length();i++)if(!Character.isDigit(digits.charAt(i)))return code;int first=0;while(digits.length()-first>2&&digits.charAt(first)=='0')first++;return code.substring(0,split)+digits.substring(first);}
 private int rank(Place p,String q){if(q.isEmpty())return 0;String c=normalize(p.getCode()),compact=compactCode(c),d=normalize(p.getDisplayName()),s=normalize(p.getShortName());if(c.equals(q)||compact.equals(q))return 0;if(c.startsWith(q)||compact.startsWith(q))return 1;if(d.equals(q))return 2;if(d.startsWith(q))return 3;if(d.contains(q)||s.contains(q))return 4;if(c.contains(q)||compact.contains(q))return 5;return Integer.MAX_VALUE;}
 public List<String> find(EventData data,String query,Predicate<Place> filter){String q=normalize(query);List<Place> found=new ArrayList<>();for(Place p:data.getFloorPlan().getPlacesById().values())if((q.isEmpty()||p.getCapabilities().isSearchable())&&rank(p,q)!=Integer.MAX_VALUE&&filter.test(p))found.add(p);found.sort(Comparator.comparingInt((Place p)->rank(p,q)).thenComparing(Place::getCode).thenComparing(Place::getId));List<String> ids=new ArrayList<>();for(Place p:found)ids.add(p.getId());return Collections.unmodifiableList(ids);}
}
