// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.Arrays;

/** Checks actual generated atlases and composes a static comparison, not a game screenshot. */
public final class RegionalReliefProof {
    static void require(boolean value,String msg){if(!value)throw new AssertionError(msg);}
    static boolean vault(int i){return i==16||i==32||i==79||i==111||i>=160&&i<=166;}
    static boolean occupied(int i,boolean cave){return !cave||vault(i)||i>=168&&i<=182||i<12||cave&&i>=12&&i<=15||i>=17&&i<=31||i>=33&&i<=47||i>=48&&i<=78||i>=80&&i<=110||i>=113&&i<=127||i>=129&&i<=135||i>=136&&i<=158;}
    static void check(BufferedImage a,boolean cave) {
        require(a.getWidth()==768&&a.getHeight()==2208,"wrong atlas size");
        int count=0,maxRim=0;
        for(int i=0;i<184;i++){
            int ox=i%8*96,oy=i/8*96,pixels=0;
            for(int y=0;y<96;y++)for(int x=0;x<96;x++)if((a.getRGB(ox+x,oy+y)>>>24)>0)pixels++;
            require((pixels>0)==occupied(i,cave),"invalid occupancy "+i);
            if(!cave&&(i<=15||i==112)||i<12||i>=129&&i<=135||i>=136&&i<=139||i>=144&&i<=158||i>=168&&i<=182)require(pixels==9216,"wall not opaque "+i);
            else if(pixels>0&&i<112&&!vault(i)&&!(i>=12&&i<=15)){
                require((a.getRGB(ox+48,oy+48)>>>24)==0,"walkable centre obscured "+i);
                require(pixels<9216/2,"oversized rim "+i+" pixels="+pixels);
                maxRim=Math.max(maxRim,pixels);
            }
            if(cave&&i>=12&&i<=15){
                require(pixels>0&&pixels<9216/2,"bridge obscures floor "+i);
                for(int y=32;y<64;y++)for(int x=32;x<64;x++)
                    require((a.getRGB(ox+x,oy+y)>>>24)==0,"bridge hides center "+i);
                int pair=i%2==0?i+1:i-1,px=pair%8*96,py=pair/8*96;
                for(int k=0;k<96;k++){
                    int start=i<14?a.getRGB(ox,oy+k):a.getRGB(ox+k,oy);
                    int end=i<14?a.getRGB(ox+95,oy+k):a.getRGB(ox+k,oy+95);
                    int adjacent=i<14?a.getRGB(px,py+k):a.getRGB(px+k,py);
                    require(start==end&&start==adjacent,"bridge joint mismatch "+i+"/"+k);
                }
            }
            if(i>=113&&i<=127){
                require(pixels>0&&pixels<9216,"solid or empty cliff "+i);
                int mask=i-112;
                int centerBottom=a.getRGB(ox+48,oy+94)>>>24;
                if((mask&4)==0)require(centerBottom==0,"cliff face closes abyss "+i);
                if((mask&1)!=0)require((a.getRGB(ox+48,oy+2)>>>24)>0,"missing upper cliff ledge "+i);
                if((mask&1)==0)require((a.getRGB(ox+48,oy+48)>>>24)==0,"side face fills abyss "+i);
            }
            if(pixels>0)count++;
        }
        for(int id=136;id<=139;id++){
            int ox=id%8*96,oy=id/8*96,pair=id%2==0?id+1:id-1,px=pair%8*96,py=pair/8*96;
            for(int k=0;k<96;k++){
                int start=id<138?a.getRGB(ox,oy+k):a.getRGB(ox+k,oy);
                int end=id<138?a.getRGB(ox+95,oy+k):a.getRGB(ox+k,oy+95);
                int adjacent=id<138?a.getRGB(px,py+k):a.getRGB(px+k,py);
                require(start==end&&start==adjacent,"wood joint mismatch "+id+"/"+k);
            }
        }
        require(count==(cave?179:184),"wrong occupied frames "+count);
        for(int i=0;i<6;i++){
            int changed=0;
            for(int y=0;y<96;y++)for(int x=0;x<96;x++){
                int j=i+6;
                if(a.getRGB(i%8*96+x,i/8*96+y)!=a.getRGB(j%8*96+x,j/8*96+y))changed++;
            }
            require(changed>9216/3,"facade variants too similar "+i);
        }
        System.out.println("OK "+count+" occupied relief frames (including 15 cliff profiles), opaque walls, transparent floor centres, maximum rim "+maxRim+"/9216 pixels");
    }
    public static void main(String[] args)throws Exception{
        File dir=new File(args[0],"abyss/v4");
        BufferedImage floors=ImageIO.read(new File(dir,"regions-seamless.png"));
        BufferedImage sewerWater=ImageIO.read(new File(dir,"sewers-water.png"));
        int w=11,h=9,s=72;
        BufferedImage proof=new BufferedImage(w*s,2*(h*s+42),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=proof.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setColor(new Color(0x171b1c));g.fillRect(0,0,proof.getWidth(),proof.getHeight());
        BufferedImage prev=null;
        int row=0;
        for(Region region:new Region[]{Region.SEWERS,Region.CAVES}){
            boolean cave=region==Region.CAVES;
            BufferedImage atlas=ImageIO.read(new File(dir,cave?"caves-relief.png":"sewers-relief.png"));
            check(atlas,cave);
            if(prev!=null){
                int changed=0;
                for(int y=0;y<96;y++)for(int x=0;x<576;x++)if(prev.getRGB(x,y)!=atlas.getRGB(x,y))changed++;
                require(changed>96*576/2,"regional wall art too similar");
            }
            prev=atlas;
            int[] map=new int[w*h],out=new int[map.length];Arrays.fill(map,Terrain.CHASM);
            for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++)map[y*w+x]=Terrain.EMPTY;
            for(int x=1;x<w-1;x++)map[x]=Terrain.WALL;
            for(int x:new int[]{1,2,6,7,8})map[3*w+x]=Terrain.WALL;
            for(int y=1;y<=4;y++)map[y*w]=Terrain.WALL;
            for(int y=4;y<=7;y++)map[y*w+w-1]=Terrain.WALL;
            for(int x:new int[]{1,2,3,7,8,9})map[7*w+x]=Terrain.WATER;
            for(int y=4;y<=6;y++)for(int x=4;x<=6;x++)map[y*w+x]=Terrain.CHASM;
            if(cave)for(int x=4;x<=6;x++)map[5*w+x]=Terrain.EMPTY;
            else for(int x=4;x<=6;x++)map[5*w+x]=Terrain.EMPTY_SP;
            // Keep a narrow existing walkable route along the left and right banks.
            for(int x=4;x<=6;x++)map[7*w+x]=Terrain.EMPTY;
            PrisonLayout.regionalRelief(map,w,out,cave);
            int top=row++*(h*s+42);
            g.setFont(new Font("Serif",Font.PLAIN,22));g.setColor(new Color(0xe4d3ad));
            g.drawString((cave?"GROTTES":"ÉGOUTS")+" · relief natif / montage hors moteur",12,29+top);
            RegionalRenderCache cache=new RegionalRenderCache(region);cache.refresh(map,w);
            boolean[] lit=new boolean[map.length];java.util.Arrays.fill(lit,true);
            for(int i=0;i<map.length;i++){
                int x=i%w*s,y=top+42+i/w*s;
                if(map[i]==Terrain.WATER){
                    if(cave){g.setColor(new Color(0x253d4a));g.fillRect(x,y,s,s);}
                    else PrisonProof.patch(g,sewerWater,x,y,(i%w)%4+4*((i/w)%4),4,64,s);
                }
                int id=region.patch(i,w,map[i]);
                if(id>=0)PrisonProof.patch(g,floors,x,y,id,16,64,s);
                if(cache.floorArt(i)>=0)PrisonProof.patch(g,atlas,x,y,cache.floorArt(i),8,96,s);
                if(cache.wallArt(i,lit)>=0)PrisonProof.patch(g,atlas,x,y,cache.wallArt(i,lit),8,96,s);
            }
        }
        g.dispose();ImageIO.write(proof,"png",new File(args[1]));
        System.out.println("OK regional relief preview generated");
    }
}
