package com.latticespace.app.ui.map;

import java.util.*;

/** Deterministic screen-space collision/fallback pass, invoked when a render snapshot changes. */
public final class LabelLayout {
    private LabelLayout() {}
    public interface Fits { boolean contains(double left,double top,double right,double bottom); }
    public interface Measurer { Size measure(String text,int role); }
    public static final class Size {
        public final double width,height;
        public Size(double width,double height){this.width=width;this.height=height;}
    }
    public static final class Box {
        public final double left,top,right,bottom;
        public Box(double left,double top,double right,double bottom){this.left=left;this.top=top;this.right=right;this.bottom=bottom;}
    }
    public static final class Icon {
        public final String id;public final int priority;public final Box bounds;
        public Icon(String id,int priority,Box bounds){this.id=id;this.priority=priority;this.bounds=bounds;}
    }
    public static Set<String> declutterIcons(List<Icon> candidates,double gap){
        List<Icon> ordered=new ArrayList<>(candidates);ordered.sort(Comparator.comparingInt((Icon i)->i.priority).thenComparing(i->i.id));List<Box> occupied=new ArrayList<>();Set<String> result=new LinkedHashSet<>();
        for(Icon icon:ordered){boolean collision=false;for(Box b:occupied)if(overlaps(icon.bounds,b,gap)){collision=true;break;}if(!collision){result.add(icon.id);occupied.add(icon.bounds);}}
        return Collections.unmodifiableSet(result);
    }
    private static boolean overlaps(Box a,Box b,double gap){return a.left<b.right+gap&&a.right>b.left-gap&&a.top<b.bottom+gap&&a.bottom>b.top-gap;}
    public static final class Candidate {
        public final String id;
        public final int priority,role;
        public final double x,y;
        private final String[] options;
        private final Fits fits;
        private final int[] roles;
        public Candidate(String id,int priority,double x,double y,int role,String[] options,Fits fits){this(id,priority,x,y,role,options,defaultRoles(options.length,role),fits);}
        public Candidate(String id,int priority,double x,double y,int role,String[] options,int[] roles,Fits fits){if(options.length!=roles.length)throw new IllegalArgumentException("Option/font mismatch");this.id=id;this.priority=priority;this.x=x;this.y=y;this.role=role;this.options=options.clone();this.roles=roles.clone();this.fits=fits;}
        private static int[] defaultRoles(int size,int role){int[] result=new int[size];Arrays.fill(result,role);return result;}
    }
    public static final class Placed {
        public final String id,text;
        final String[] lines;
        public final int role;
        public final double left,top,right,bottom;
        private Placed(Candidate c,String text,int role,double l,double t,double r,double b){id=c.id;this.role=role;this.text=text;lines=text.split("\n",-1);left=l;top=t;right=r;bottom=b;}
    }
    public static List<Placed> layout(List<Candidate> candidates,Measurer measurer,double left,double top,double right,double bottom,double padding,double gap){
        return layout(candidates,measurer,left,top,right,bottom,padding,gap,Collections.emptyList());
    }
    public static List<Placed> layout(List<Candidate> candidates,Measurer measurer,double left,double top,double right,double bottom,double padding,double gap,List<Box> reserved){
        List<Candidate> sorted=new ArrayList<>(candidates);sorted.sort(Comparator.comparingInt((Candidate c)->c.priority).thenComparing(c->c.id));
        List<Placed> placed=new ArrayList<>();Set<String> placedIds=new HashSet<>();
        for(Candidate c:sorted)for(int option=0;option<c.options.length;option++){
            if(placedIds.contains(c.id))break;
            String text=c.options[option];int role=c.roles[option];
            if(text==null||text.isEmpty())continue;
            Size size=measurer.measure(text,role);double l=c.x-size.width/2-padding,t=c.y-size.height/2-padding,r=c.x+size.width/2+padding,b=c.y+size.height/2+padding;
            if(l<left||t<top||r>right||b>bottom||!c.fits.contains(l,t,r,b))continue;
            boolean collision=false;for(Box p:reserved)if(l<p.right+gap&&r>p.left-gap&&t<p.bottom+gap&&b>p.top-gap){collision=true;break;}
            for(Placed p:placed)if(l<p.right+gap&&r>p.left-gap&&t<p.bottom+gap&&b>p.top-gap){collision=true;break;}
            if(!collision){placed.add(new Placed(c,text,role,l,t,r,b));placedIds.add(c.id);break;}
        }
        return Collections.unmodifiableList(placed);
    }
}
