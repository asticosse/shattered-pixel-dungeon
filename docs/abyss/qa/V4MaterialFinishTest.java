// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.Arrays;
public final class V4MaterialFinishTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    public static void main(String[] args)throws Exception{
        Class<?> c=Class.forName("V4MaterialFinish");
        var volume=c.getDeclaredMethod("volume",int[].class,int.class,int.class,boolean.class);
        var chrome=c.getDeclaredMethod("chrome",BufferedImage.class);
        int w=48,h=60;int[] p=new int[w*h];
        for(int y=4;y<56;y++)for(int x=5;x<43;x++)p[y*w+x]=0xff857e72;
        p[20*w+20]=0xfff0d7b6;p[21*w+20]=0xffdc2528;p[22*w+20]=0x909a9a9a;
        int[] old=p.clone(),a=(int[])volume.invoke(null,p,w,h,true),b=(int[])volume.invoke(null,p,w,h,false);
        require(Arrays.equals(p,old),"source mutated");require(!Arrays.equals(a,b),"no material distinction");
        int changed=0,light=0,dark=0;
        for(int i=0;i<p.length;i++){
            require(p[i]>>>24==a[i]>>>24&&p[i]>>>24==b[i]>>>24,"alpha changed");
            if(p[i]!=0xff857e72)require(p[i]==a[i]&&p[i]==b[i],"semantic cue altered");
            if(p[i]!=a[i])changed++;
            if((a[i]&255)>(p[i]&255))light++;if((a[i]&255)<(p[i]&255))dark++;
            for(int s=0;s<24;s+=8)require(Math.abs((p[i]>>>s&255)-(a[i]>>>s&255))<=20,"excessive grading");
        }
        require(changed>600&&light>100&&dark>100,"missing volume");
        BufferedImage im=new BufferedImage(512,256,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<256;y++)for(int x=0;x<512;x++)im.setRGB(x,y,0xff983a38);
        im.setRGB(38*4,0,0x80983a38);im.setRGB(39*4,1,0);
        BufferedImage out=(BufferedImage)chrome.invoke(null,im);int replaced=0;
        require(out.getWidth()==512&&out.getHeight()==256,"chrome size changed");
        for(int y=0;y<256;y++)for(int x=0;x<512;x++){
            int src=im.getRGB(x,y),dst=out.getRGB(x,y);require(src>>>24==dst>>>24,"chrome alpha changed");
            if(x<38*4||x>=44*4||y>=6*4)require(src==dst,"unrelated chrome changed");
            else if(src!=dst)replaced++;
        }
        require(replaced>500,"red chrome not replaced");
        require((out.getRGB(40*4,10)>>8&255)>(out.getRGB(40*4,10)&255),"not warm bronze");
        System.out.println("OK "+checks+" presentation material assertions");
    }
}
