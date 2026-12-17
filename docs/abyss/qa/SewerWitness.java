// Les Abysses 2026-12-16. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.Scanner;
import javax.imageio.ImageIO;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

/** Offline witness, not a game screenshot. Native doors are indicated by a dashed box. */
public final class SewerWitness {
    private static final int SIZE=96;
    private static void paint(Graphics2D g,int top,int x0,int y0,int rows,int[] map,int w,
                              RegionalRenderCache c,BufferedImage floor,BufferedImage wall,BufferedImage water,BufferedImage shade){
        boolean[] lit=new boolean[map.length];
        Arrays.fill(lit,true);
        for(int v=0;v<rows;v++)for(int u=0;u<6;u++){
            int i=(y0+v)*w+x0+u,x=u*SIZE,y=top+v*SIZE;
            if(map[i]==WATER)PrisonProof.patch(g,water,x,y,(i%w)%4+4*((i/w)%4),4,64,SIZE);
            int id=Region.SEWERS.floorFrame(i,w,map[i],true,true);
            if(id>=0)PrisonProof.patch(g,floor,x,y,id,16,64,SIZE);
            int shadow=Region.SEWERS.shade(map,w,i,lit);
            if(shadow>=0)PrisonProof.patch(g,shade,x,y,shadow,9,32,SIZE);
            int face=c.floorArt(i),detail=c.wallArt(i,lit);
            if(face>=0)PrisonProof.patch(g,wall,x,y,face,8,SIZE,SIZE);
            if(detail>=0)PrisonProof.patch(g,wall,x,y,detail,8,SIZE,SIZE);
            if(map[i]==DOOR){
                g.setColor(new Color(0x93a297));
                g.setStroke(new BasicStroke(1,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER,1,new float[]{5,6},0));
                g.drawRoundRect(x+6,y+6,SIZE-12,SIZE-12,6,6);
                g.setFont(new Font("SansSerif",Font.PLAIN,14));
                g.drawString("Porte",x+29,y+53);
            }
        }
    }

    public static void main(String[] args)throws Exception{
        int[] map;
        int w;
        try(Scanner input=new Scanner(new File(args[0]))){
            int seed=input.nextInt(),floor=input.nextInt();
            w=input.nextInt();
            int h=input.nextInt();
            if(seed!=1||floor!=1||w<6||h<4)throw new IllegalArgumentException("Expected seed 1 floor 1");
            map=new int[w*h];
            for(int i=0;i<map.length;i++)map[i]=input.nextInt();
        }
        RegionalRenderCache c=new RegionalRenderCache(Region.SEWERS);
        c.refresh(map,w);
        File root=new File(args[1],"abyss/v4");
        BufferedImage floor=ImageIO.read(new File(root,"regions-floor.png"));
        BufferedImage wall=ImageIO.read(new File(root,"sewers-relief.png"));
        BufferedImage water=ImageIO.read(new File(root,"sewers-water.png"));
        BufferedImage shade=ImageIO.read(new File(root,"room-shade.png"));
        BufferedImage out=new BufferedImage(6*SIZE,7*SIZE+12,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(new Color(0x080c0e));
        g.fillRect(0,0,out.getWidth(),out.getHeight());
        int entrance=0,wet=-1;
        for(int i=0;i<map.length;i++){
            if(map[i]==ENTRANCE)entrance=i;
            if(wet<0 && (c.floorArt(i)==0||c.floorArt(i)==3))wet=i;
        }
        if(wet<0)wet=entrance;
        for(int i=0;i<2;i++){
            int cell=i==0?entrance:wet,rows=3+i;
            int x=Math.max(0,Math.min(w-6,cell%w-2));
            int y=Math.max(0,Math.min(map.length/w-rows,cell/w-1));
            paint(g,i*(3*SIZE+12),x,y,rows,map,w,c,floor,wall,water,shade);
        }
        g.dispose();
        ImageIO.write(out,"png",new File(args[2]));
        System.out.println("OK offline sewer witness 1/1, 96 px per cell, native doors reserved");
    }
}
