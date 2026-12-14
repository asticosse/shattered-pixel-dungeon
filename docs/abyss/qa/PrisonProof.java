// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// A static composition from production terrain codes. No simulation of the GPU or fog.
public class PrisonProof {
    public static void main(String[] args) throws Exception {
        File dir = new File(args[0],"abyss/v4");
        BufferedImage floor=ImageIO.read(new File(dir,"floor.jpg"));
        BufferedImage relief=ImageIO.read(new File(dir,"relief.png"));
        BufferedImage actors=ImageIO.read(new File(dir,"actors.png"));
        int w=7, s=128;
        int[] map=new int[35], frames=new int[35];
        java.util.Arrays.fill(map,Terrain.EMPTY);
        java.util.Arrays.fill(map,0,w,Terrain.WALL);
        for(int i:new int[]{19,20,25,26,27,32,33,34}) map[i]=Terrain.WATER;
        map[29]=Terrain.EXIT;
        PrisonLayout.relief(map,w,frames);
        BufferedImage b=new BufferedImage(s*w,s*5,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(new Color(0x293838)); g.fillRect(0,0,b.getWidth(),b.getHeight());
        for(int i=0;i<map.length;i++){
            int x=i%w*s,y=i/w*s;
            int a=PrisonLayout.frame(0,map,w,i,true,true);
            if(a>=0) patch(g,floor,x,y,a,11,64,s);
            if(frames[i]>=0) patch(g,relief,x,y,frames[i],8,128,s);
        }
        g.setColor(new Color(0x650f0c09,true));
        g.fillOval(209,354,119,27);g.fillOval(418,355,96,23);
        g.drawImage(actors,170,198,350,378,1,1,191,191,null);
        g.drawImage(actors,537,223,382,378,1,193,191,383,null);
        BufferedImage relics=ImageIO.read(new File(dir,"relics.png"));
        patch(g,relics,555,172,0,8,64,78);
        patch(g,relics,280,519,14,8,64,76);
        patch(g,relics,526,302,26,8,64,70);
        g.dispose();
        ImageIO.write(b,"png",new File(args[1]));
    }
    static void patch(Graphics2D g,BufferedImage im,int x,int y,int frame,int cols,int side,int s){
        int u=frame%cols*side,v=frame/cols*side;
        g.drawImage(im,x,y,x+s,y+s,u,v,u+side,v+side,null);
    }
}
