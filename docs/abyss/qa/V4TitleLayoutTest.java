// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.ui;
public final class V4TitleLayoutTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> c;try{c=Class.forName("com.shatteredpixel.shatteredpixeldungeon.ui.V4TitleLayout");}catch(ClassNotFoundException e){throw new AssertionError("missing responsive title layout");}
        var fit=c.getMethod("fit",int.class,int.class,boolean.class);
        var rect=c.getMethod("rect",int.class);
        for(boolean land:new boolean[]{false,true})for(int w=land?220:119;w<=(land?640:300);w+=7)
        for(int h=land?130:195;h<=(land?360:640);h+=11){
            Object a=fit.invoke(null,w,h,land);require(a!=null,"missing ordinary layout");
            int[][] r=new int[10][];for(int i=0;i<10;i++){
                r[i]=(int[])rect.invoke(a,i);int[] p=r[i];
                require(p.length==4&&p[0]>=0&&p[1]>=0&&p[2]>0&&p[3]>0&&p[0]+p[2]<=w&&p[1]+p[3]<=h,"outside safe area "+w+"x"+h+" action="+i);
                if(i<8)require(p[3]>=16,"too small");
                for(int j=0;j<i;j++){int[] q=r[j];require(p[0]+p[2]<=q[0]||q[0]+q[2]<=p[0]||p[1]+p[3]<=q[1]||q[1]+q[3]<=p[1],"overlap "+i+"/"+j);}
            }
            require(r[0][3]>r[2][3]&&r[0][2]>r[2][2],"primary not dominant");
            require(r[1][2]==r[0][2],"camp width");
            require(r[9][1]>r[7][1],"footer order");
        }
        require(fit.invoke(null,60,80,false)==null,"tiny viewport must fall back");
        require(fit.invoke(null,220,128,true)==null,"short landscape must fall back");
        require(fit.invoke(null,220,129,true)==null,"short landscape must fall back");
        System.out.println("OK "+checks+" title layout assertions");
    }
}
