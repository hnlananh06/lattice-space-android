package com.latticespace.app.ui.map;
import android.graphics.Path;
import com.latticespace.app.domain.model.place.PlaceSubtype;
import java.util.*;
/** Existing Canvas glyphs shared with its legend; initialized outside draw(). */
public final class MapGlyphs {
 private MapGlyphs(){}
 public static int zoneBorder(int color){float[] hsv=new float[3];android.graphics.Color.colorToHSV(color,hsv);hsv[1]=Math.max(.36f,hsv[1]*2.6f);hsv[2]*=.53f;return android.graphics.Color.HSVToColor(hsv);}

 private static final Map<PlaceSubtype,Path> ICONS=create();
 public static Map<PlaceSubtype,Path> functions(){return ICONS;}
 public static boolean hasSymbol(com.latticespace.app.domain.model.spatial.Place p){return p.getType()==com.latticespace.app.domain.model.place.PlaceType.FACILITY||ICONS.containsKey(p.getSubtype());}
 private static Map<PlaceSubtype,Path> create(){Map<PlaceSubtype,Path> facilityIcons=new EnumMap<>(PlaceSubtype.class);

        Path info=new Path();info.addCircle(0,0,0.4f,Path.Direction.CW);info.moveTo(0,-0.02f);info.lineTo(0,0.25f);info.addCircle(0,-0.22f,0.025f,Path.Direction.CW);facilityIcons.put(PlaceSubtype.INFORMATION_DESK,info);
        Path people=new Path();for(float x:new float[]{-0.2f,0.2f}){people.addCircle(x,-0.28f,0.075f,Path.Direction.CW);people.moveTo(x,-0.12f);people.lineTo(x,0.18f);people.moveTo(x-0.1f,0.05f);people.lineTo(x,0.18f);people.lineTo(x+0.1f,0.05f);people.moveTo(x,0.18f);people.lineTo(x-0.07f,0.4f);people.moveTo(x,0.18f);people.lineTo(x+0.07f,0.4f);}facilityIcons.put(PlaceSubtype.RESTROOM,people);
        Path cup=new Path();cup.moveTo(-0.3f,-0.15f);cup.lineTo(-0.3f,0.25f);cup.quadTo(0,0.5f,0.25f,0.25f);cup.lineTo(0.25f,-0.15f);cup.close();cup.moveTo(0.25f,-0.1f);cup.cubicTo(0.55f,-0.1f,0.55f,0.2f,0.25f,0.2f);cup.moveTo(-0.1f,-0.3f);cup.lineTo(-0.1f,-0.45f);facilityIcons.put(PlaceSubtype.DINING_AREA,cup);
        Path chair=new Path();chair.moveTo(-0.3f,-0.35f);chair.lineTo(-0.3f,0.15f);chair.lineTo(0.3f,0.15f);chair.lineTo(0.3f,-0.1f);chair.moveTo(-0.2f,0.15f);chair.lineTo(-0.2f,0.4f);chair.moveTo(0.2f,0.15f);chair.lineTo(0.2f,0.4f);facilityIcons.put(PlaceSubtype.LOUNGE,chair);
        Path registration=new Path();registration.addRect(-0.3f,-0.35f,0.3f,0.4f,Path.Direction.CW);registration.moveTo(-0.15f,-0.1f);registration.lineTo(-0.02f,0.08f);registration.lineTo(0.19f,-0.17f);registration.moveTo(-0.15f,0.25f);registration.lineTo(0.15f,0.25f);facilityIcons.put(PlaceSubtype.REGISTRATION_DESK,registration);
        Path hall=new Path();hall.addRect(-.4f,-.4f,.4f,.04f,Path.Direction.CW);hall.moveTo(0,.04f);hall.lineTo(0,.16f);
        for(float x:new float[]{-.28f,0,.28f}){hall.addCircle(x,.24f,.065f,Path.Direction.CW);hall.moveTo(x-.09f,.43f);hall.quadTo(x,.31f,x+.09f,.43f);}facilityIcons.put(PlaceSubtype.CONFERENCE_HALL,hall);
        Path meeting=new Path();meeting.addRoundRect(-.2f,-.17f,.2f,.2f,.07f,.07f,Path.Direction.CW);meeting.addCircle(-.36f,0,.075f,Path.Direction.CW);meeting.addCircle(.36f,0,.075f,Path.Direction.CW);meeting.addCircle(0,-.36f,.075f,Path.Direction.CW);facilityIcons.put(PlaceSubtype.MEETING_ROOM,meeting);
        Path forum=new Path();forum.moveTo(-.4f,-.36f);forum.lineTo(.22f,-.36f);forum.lineTo(.22f,.08f);forum.lineTo(-.09f,.08f);forum.lineTo(-.25f,.27f);forum.lineTo(-.25f,.08f);forum.lineTo(-.4f,.08f);forum.close();forum.moveTo(.25f,-.1f);forum.lineTo(.43f,-.1f);forum.lineTo(.43f,.31f);forum.lineTo(.29f,.31f);forum.lineTo(.29f,.44f);forum.lineTo(.13f,.31f);forum.lineTo(-.02f,.31f);facilityIcons.put(PlaceSubtype.FORUM,forum);
    return Collections.unmodifiableMap(facilityIcons);}
 public static Path check(){Path p=new Path();p.moveTo(-.35f,0);p.lineTo(-.08f,.28f);p.lineTo(.38f,-.3f);return p;}
 public static Path ticketCheck(){Path p=new Path();p.moveTo(-.45f,-.3f);p.lineTo(.45f,-.3f);p.lineTo(.45f,-.12f);p.quadTo(.28f,0,.45f,.12f);p.lineTo(.45f,.3f);p.lineTo(-.45f,.3f);p.lineTo(-.45f,.12f);p.quadTo(-.28f,0,-.45f,-.12f);p.close();p.moveTo(-.18f,0);p.lineTo(-.04f,.13f);p.lineTo(.20f,-.13f);return p;}
}
