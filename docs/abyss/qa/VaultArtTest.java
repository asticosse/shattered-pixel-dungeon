// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
public final class VaultArtTest {
    private static int checks;
    private static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    private static int px(BufferedImage a,int id,int x,int y){return a.getRGB(id%8*96+x,id/8*96+y);}
    public static void main(String[] args)throws Exception{
        int[] ids={16,32,79,111};BufferedImage prev=null;
        for(String name:new String[]{"sewers","caves"}){
            BufferedImage a=ImageIO.read(new File(args[0],"abyss/v4/"+name+"-relief.png"));
            require(a.getWidth()==768&&a.getHeight()==1920,"changed atlas allocation");
            for(int id:ids){
                int min=96,max=0,changed=0;
                for(int x=0;x<96;x++){
                    int count=0;
                    for(int y=0;y<96;y++){
                        if((px(a,id,x,y)>>>24)>0)count++;
                        if(y<8)require((px(a,id,x,y)>>>24)==0,"roof touches top boundary");
                        if(prev!=null&&px(a,id,x,y)!=px(prev,id,x,y))changed++;
                    }
                    require(count>=22&&count<=86,"missing or rectangular upper wall "+id);
                    require((px(a,id,x,95)>>>24)==255,"vault does not reach lower facade");
                    min=Math.min(min,count);max=Math.max(max,count);
                }
                require(max-min>=10,"upper silhouette too straight "+id);
                if(prev!=null)require(changed>3000,"biome relief identical");
            }
            for(int y=0;y<96;y++)for(int l:new int[]{32,111})for(int r:new int[]{79,111})
                require(px(a,l,0,y)==px(a,r,95,y),"upper wall horizontal seam");
            prev=a;
        }
        System.out.println("OK "+checks+" upper vault art assertions");
    }
}
