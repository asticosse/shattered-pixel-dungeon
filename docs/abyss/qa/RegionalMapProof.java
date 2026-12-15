// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.lang.reflect.Method;
import java.util.Scanner;
import javax.imageio.ImageIO;

/** Compile against the current OR e484345d layout, then run each on the same map.
 * Only painted layers are included. Empty pixels use a neutral dark background. */
public final class RegionalMapProof {
    private static void patch(Graphics2D g,BufferedImage image,int id,int cols,int side,int x,int y,int size){
        if(id<0)return;
        int u=id%cols*side,v=id/cols*side;
        if(v+side>image.getHeight())throw new AssertionError("atlas index "+id);
        g.drawImage(image,x,y,x+size,y+size,u,v,u+side,v+side,null);
    }

    private static String asset(Region region){
        switch(region){
            case SEWERS:return "sewers";
            case CAVES:return "caves";
            case CITY:return "city";
            case HALLS:return "halls";
            default:throw new IllegalArgumentException("Expected a regional map");
        }
    }

    public static void main(String[] args)throws Exception{
        if(args.length!=8)throw new IllegalArgumentException("assets map.txt x y cols rows size out.png");
        File dir=new File(args[0],"abyss/v4");
        int left=Integer.parseInt(args[2]),top=Integer.parseInt(args[3]);
        int cols=Integer.parseInt(args[4]),rows=Integer.parseInt(args[5]),size=Integer.parseInt(args[6]);
        try(Scanner in=new Scanner(Files.newBufferedReader(new File(args[1]).toPath()))){
            long seed=in.nextLong();
            int depth=in.nextInt(),w=in.nextInt(),h=in.nextInt();
            Region region=Region.at(depth,0);
            if(left<0||top<0||left+cols>w||top+rows>h||cols<1||rows<1||size<1)
                throw new IllegalArgumentException("Crop outside the map");
            int[] map=new int[w*h];
            for(int i=0;i<map.length;i++)map[i]=in.nextInt();
            if(in.hasNext())throw new IllegalArgumentException("Extra terrain entries");
            BufferedImage floors=ImageIO.read(new File(dir,"regions-seamless.png"));
            BufferedImage walls=ImageIO.read(new File(dir,asset(region)+"-relief.png"));
            BufferedImage water=ImageIO.read(new File(dir,"sewers-water.png"));
            RegionalRenderCache c=new RegionalRenderCache(region);c.refresh(map,w);
            // The previous renderer had no independent crown and joint layer.
            Method topLayer=null,baseLayer=null;
            try{
                topLayer=c.getClass().getDeclaredMethod("overlay",int.class);
                baseLayer=c.getClass().getDeclaredMethod("ground",int.class);
            }catch(NoSuchMethodException legacy){
                if(topLayer!=null||region==Region.CITY||region==Region.HALLS)throw legacy;
            }
            BufferedImage crop=new BufferedImage(cols*size,rows*size,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=crop.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setColor(new Color(0x080c0f));g.fillRect(0,0,crop.getWidth(),crop.getHeight());
            for(int row=0;row<rows;row++)for(int col=0;col<cols;col++){
                int cell=(row+top)*w+left+col,x=col*size,y=row*size;
                if(map[cell]==Terrain.WATER && region==Region.SEWERS)
                    patch(g,water,(cell%w)%4+4*((cell/w)%4),4,64,x,y,size);
                patch(g,floors,region.patch(cell,w,map[cell]),16,64,x,y,size);
                int ground=baseLayer==null?c.frames()[cell]:(Integer)baseLayer.invoke(c,cell);
                patch(g,walls,ground,8,96,x,y,size);
                if(topLayer!=null)patch(g,walls,(Integer)topLayer.invoke(c,cell),8,96,x,y,size);
            }
            g.dispose();
            if(!ImageIO.write(crop,"png",new File(args[7])))throw new AssertionError("PNG unavailable");
            System.out.println("seed="+seed+" depth="+depth+" crop="+left+","+top+" size="+cols+"x"+rows+" overlay="+(topLayer!=null));
        }
    }
}
