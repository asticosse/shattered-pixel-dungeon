// Les Abysses 2026-12-16. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;

public final class SewerCreaturesTest {
    private static int checks;
    private static void check(boolean ok,String label){
        if(!ok)throw new AssertionError(label);
        checks++;
    }
    public static void main(String[] args)throws Exception{
        for(String name:new String[]{"snake","rat"}){
            String path="sprites/"+name+".png";
            int[] spec=CreatureArt.spec(path);
            int w=spec[0]*4,h=spec[1]*4;
            BufferedImage blank=new BufferedImage(spec[2],spec[3],BufferedImage.TYPE_INT_ARGB);
            BufferedImage sheet=CreatureArt.render(path,blank);
            if(args.length>0)ImageIO.write(sheet,"png",new File(args[0],name+".png"));
            BufferedImage repeat=CreatureArt.render(path,blank);
            int[] previous=null;
            for(int k=4;k<spec.length;k+=2){
                int y=spec[k]/(spec[2]/spec[0])*h;
                int[][] poses=new int[spec[k+1]][];
                int low=h,high=0;
                for(int f=0;f<spec[k+1];f++){
                    int[] px=sheet.getRGB(f*w,y,w,h,null,0,w);
                    check(Arrays.equals(px,repeat.getRGB(f*w,y,w,h,null,0,w)),"non-deterministic");
                    int ground=0,count=0;
                    for(int i=0;i<px.length;i++)if((px[i]>>>24)>0){
                        check(i%w>0&&i%w<w-1&&i/w>0&&i/w<h-1,"frame bleed");
                        ground=Math.max(ground,i/w);count++;
                    }
                    check(count>80,name+" missing frame "+f);
                    for(int j=0;j<f;j++)check(!Arrays.equals(px,poses[j]),name+" duplicate pose "+j+"/"+f);
                    poses[f]=px;
                    if(f<11){low=Math.min(low,ground);high=Math.max(high,ground);}
                }
                check(high-low<=1 && low>=h-5,name+" unstable contact "+low+".."+high);
                if(previous!=null)check(!Arrays.equals(previous,poses[0]),"rat variants merged");
                previous=poses[0];
            }
        }
        System.out.println("OK "+checks+" sewer creature assertions");
    }
}
