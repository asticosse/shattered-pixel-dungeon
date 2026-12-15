// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.Arrays;

/** Static texture checks. No GPU, camera, Android UI or fog simulation. */
public class PrisonDepthProof {
    public static void main(String[] args) throws Exception {
        File dir = new File(args[0],"abyss/v4");
        BufferedImage floor=ImageIO.read(new File(dir,"floor.jpg"));
        BufferedImage atlas=ImageIO.read(new File(dir,"relief.png"));
        assert atlas.getWidth()==1024 && atlas.getHeight()==2048;
        for(int i=0;i<128;i++) {
            if(i==32||i==79||i==111)continue;
            int count=0;
            for(int y=0;y<128;y++) for(int x=0;x<128;x++)
                if((atlas.getRGB(i%8*128+x,i/8*128+y)>>>24)>0) count++;
            assert count>0 : i;
            if(i<=5 || i>=11 && i<=16 || i>=112 && i<=123) assert count==16384;
        }
        File regionalDir=args.length>2 ? new File(args[2],"abyss/v4") : dir;
        BufferedImage regions=ImageIO.read(new File(regionalDir,args.length>2?"regions-seamless.png":"regions.jpg"));
        if(args.length<=2)System.out.println("Reference source atlas only, not the generated seamless atlas");
        assert regions.getWidth()==1024 && regions.getHeight()==1024;
        int w=9,s=106;
        BufferedImage proof=new BufferedImage(w*s,5*(2*s+50),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=proof.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x171514));g.fillRect(0,0,proof.getWidth(),proof.getHeight());
        int index=0;
        String[] names={"ÉGOUTS","PRISON","GROTTES","CITÉ","SALLES DÉMONIAQUES"};
        for(int depth:new int[]{1,6,7,16,21}){
            Region region=Region.at(depth,0);
            int[] map=new int[3*w],out=new int[map.length];
            Arrays.fill(map,Terrain.EMPTY);Arrays.fill(map,0,w,Terrain.WALL);
            if (region==Region.PRISON) PrisonLayout.decorate(map,w,out);
            else { Arrays.fill(map,Terrain.EMPTY); Arrays.fill(out,-1); }
            int top=index*(2*s+50);
            g.setFont(new Font("Serif",Font.PLAIN,25));g.setColor(new Color(0xe4c498));
            g.drawString(names[index++]+"    /    matières au sol",16,top+34);
            for(int i=0;i<2*w;i++){
                int x=i%w*s,y=top+50+i/w*s;
                int a=PrisonLayout.frame(0,map,w,i,true,true);
                if(region!=Region.PRISON)PrisonProof.patch(g,regions,x,y,region.patch(i,w,map[i]),16,64,s);
                else if(a>=0)PrisonProof.patch(g,floor,x,y,a,11,64,s);
                if(out[i]>=0)PrisonProof.patch(g,atlas,x,y,out[i],8,128,s);
            }
        }
        g.dispose();
        ImageIO.write(proof,"jpg",new File(args[1]));
        System.out.println("OK 125 occupied atlas cells");
    }
}
