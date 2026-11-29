package com.latticespace.app.ui.map;

import java.util.*;

/** Deterministic screen-space collision/fallback pass, invoked when a render snapshot changes. */
public final class LabelLayout {
    private LabelLayout() {}
    public interface Fits { boolean contains(double left,double top,double right,double bottom); }
    public interface Measurer { Size measure(String text,int role); }
    public static final class Size {
        public final double width,height,inkLeft,inkTop,inkRight,inkBottom;
        public Size(double width,double height){this(width,height,-width/2,-height/2,width/2,height/2);}
        public Size(double width,double height,double l,double t,double r,double b){this.width=width;this.height=height;inkLeft=l;inkTop=t;inkRight=r;inkBottom=b;}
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
        private double x,y;
        private final String[] options;
        private final Fits fits;
        private final int[] roles;
        private boolean visibleInk;
        void moveTo(double x,double y){this.x=x;this.y=y;}
        public Candidate useVisibleInk(){visibleInk=true;return this;}
        public Candidate(String id,int priority,double x,double y,int role,String[] options,Fits fits){this(id,priority,x,y,role,options,defaultRoles(options.length,role),fits);}
        public Candidate(String id,int priority,double x,double y,int role,String[] options,int[] roles,Fits fits){if(options.length!=roles.length)throw new IllegalArgumentException("Option/font mismatch");this.id=id;this.priority=priority;this.x=x;this.y=y;this.role=role;this.options=options.clone();this.roles=roles.clone();this.fits=fits;}
        private static int[] defaultRoles(int size,int role){int[] result=new int[size];Arrays.fill(result,role);return result;}
    }
    public static final class Placed {
        public final String id,text;
        final String[] lines;
        final Box collisionBounds;
        public boolean inside(double l,double t,double r,double b){return collisionBounds.left>=l&&collisionBounds.top>=t&&collisionBounds.right<=r&&collisionBounds.bottom<=b;}
        public final int role;
        public final double left,top,right,bottom;
        private Placed(Placed p,double dx,double dy){id=p.id;text=p.text;lines=p.lines;role=p.role;left=p.left+dx;top=p.top+dy;right=p.right+dx;bottom=p.bottom+dy;Box c=p.collisionBounds;collisionBounds=new Box(c.left+dx,c.top+dy,c.right+dx,c.bottom+dy);}
        private Placed(Candidate c,String text,int role,double l,double t,double r,double b,Box collision){collisionBounds=collision;id=c.id;this.role=role;this.text=text;lines=text.split("\n",-1);left=l;top=t;right=r;bottom=b;}
    }
    private static Placed translated(Placed p,double dx,double dy){return new Placed(p,dx,dy);}
    public static Placed[] translate(Placed[] source,double dx,double dy){Placed[] out=new Placed[source.length];for(int i=0;i<source.length;i++)out[i]=translated(source[i],dx,dy);return out;}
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
            double cl=c.visibleInk?c.x+size.inkLeft-0.5:l,ct=c.visibleInk?c.y+size.inkTop-0.5:t,cr=c.visibleInk?c.x+size.inkRight+0.5:r,cb=c.visibleInk?c.y+size.inkBottom+0.5:b;
            if(cl<left||ct<top||cr>right||cb>bottom)continue;
            boolean collision=false;for(Box p:reserved)if(cl<p.right+gap&&cr>p.left-gap&&ct<p.bottom+gap&&cb>p.top-gap){collision=true;break;}
            if(!collision)for(Placed p:placed)if(cl<p.collisionBounds.right+gap&&cr>p.collisionBounds.left-gap&&ct<p.collisionBounds.bottom+gap&&cb>p.collisionBounds.top-gap){collision=true;break;}
            // Region/geometry predicates can be expensive; an occluded candidate is already rejected.
            if(!collision&&c.fits.contains(cl,ct,cr,cb)){placed.add(new Placed(c,text,role,l,t,r,b,new Box(cl,ct,cr,cb)));placedIds.add(c.id);break;}
        }
        return Collections.unmodifiableList(placed);
    }
}
