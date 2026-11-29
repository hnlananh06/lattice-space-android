package com.latticespace.app.ui.map;

import com.latticespace.app.domain.model.geometry.BoundingBox;

/** View-owned ordered visibility batch with conservative world-space coverage, not new geometry. */
final class VisiblePlaceBatch {
    private BoundingBox[] bounds=new BoundingBox[0];
    private int[] indices=new int[0];
    private int size;private long builds;private boolean ready;
    private double left,top,right,bottom;
    void reset(BoundingBox[] next){bounds=next.clone();indices=new int[next.length];size=0;ready=false;}
    void prepare(double l,double t,double r,double b,double margin){
        double ql=l-margin,qt=t-margin,qr=r+margin,qb=b+margin;
        if(ready&&ql>=left&&qt>=top&&qr<=right&&qb<=bottom)return;
        double px=(qr-ql)*.25,py=(qb-qt)*.25;
        left=ql-px;top=qt-py;right=qr+px;bottom=qb+py;size=0;
        for(int i=0;i<bounds.length;i++){BoundingBox box=bounds[i];if(box.getMaxX()>=left&&box.getMinX()<=right&&box.getMaxY()>=top&&box.getMinY()<=bottom)indices[size++]=i;}
        ready=true;builds++;
    }
    int size(){return size;}
    int indexAt(int n){return indices[n];}
    long builds(){return builds;}
}
