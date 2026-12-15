// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.ui;
public final class V4BagLayoutTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> c;
        try{c=Class.forName("com.shatteredpixel.shatteredpixeldungeon.ui.V4BagLayout");}
        catch(ClassNotFoundException e){throw new AssertionError("missing responsive inventory layout");}
        var fit=c.getMethod("fit",int.class,int.class,boolean.class,int.class);
        var x=c.getMethod("x",int.class);var y=c.getMethod("y",int.class);
        var width=c.getField("width");var height=c.getField("height");var sw=c.getField("slotWidth");var sh=c.getField("slotHeight");
        var cargo=c.getField("cargoHeaderY");var cols=c.getField("cargoColumns");
        for(boolean land:new boolean[]{false,true})for(int w=land?220:119;w<=(land?400:240);w+=7)
        for(int h=land?130:195;h<=(land?240:380);h+=11)for(int count:new int[]{25,26,30}){
            Object a=fit.invoke(null,w,h,land,count);int aw=width.getInt(a),ah=height.getInt(a),s=sw.getInt(a),t=sh.getInt(a),sep=cargo.getInt(a);
            require(aw<=w&&ah<=h,"window cropped "+w+"x"+h);require(s>=20&&t>=20,"unusable slot");
            if(land)require(cols.getInt(a)==10,"landscape cargo not widened");else require(cols.getInt(a)==5,"portrait grid changed");
            for(int i=0;i<count;i++){
                int xx=(int)x.invoke(a,i),yy=(int)y.invoke(a,i);
                require(xx>=0&&xx+s<=aw&&yy>=14&&yy+t<=ah,"slot outside panel");
                require(i<5?yy+t<=sep:yy>=sep+9,"missing equipment separation");
                for(int j=0;j<i;j++){
                    int px=(int)x.invoke(a,j),py=(int)y.invoke(a,j);
                    require(xx+s<=px||px+s<=xx||yy+t<=py||py+t<=yy,"overlap "+i+"/"+j);
                }
            }
        }
        System.out.println("OK "+checks+" responsive inventory assertions");
    }
}
