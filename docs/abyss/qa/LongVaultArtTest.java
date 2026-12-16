// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
public final class LongVaultArtTest {
    private static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static int px(BufferedImage a,int id,int x,int y){return a.getRGB(id%8*96+x,id/8*96+y);}
    static int top(BufferedImage a,int id,int x){for(int y=0;y<96;y++)if((px(a,id,x,y)>>>24)>0)return y;return 96;}
    public static void main(String[] args)throws Exception{
        for(String region:new String[]{"sewers","caves"}){
            BufferedImage a=ImageIO.read(new File(args[0],"abyss/v4/"+region+"-relief.png"));
            require(a.getWidth()==768&&a.getHeight()==2208,"missing long vault row");
            for(int[] motif:new int[][]{{160,2},{162,2},{164,3}}){
                int first=motif[0],n=motif[1],low=96,high=0;
                for(int y=0;y<96;y++){
                    require(px(a,first,0,y)==px(a,111,95,y),"left joint");
                    require(px(a,first+n-1,95,y)==px(a,111,0,y),"right joint");
                }
                for(int j=0;j<n;j++)for(int x=0;x<96;x++){
                    int t=top(a,first+j,x);low=Math.min(low,t);high=Math.max(high,t);
                    require(t>=8&&t<=48,"unsafe height");
                    require((px(a,first+j,x,95)>>>24)==255,"missing base");
                    if(j>0&&x==0)require(Math.abs(t-top(a,first+j-1,95))<=1,"broken internal silhouette");
                }
                require(high-low>=14,"insufficient long arch depth");
                require(top(a,first,95)<top(a,first,0)-5,"arch resets to grid at internal join");
            }
            if(!region.equals("sewers"))
                for(int y=0;y<96;y++)for(int x=0;x<96;x++)require(px(a,167,x,y)==0,"reserved slot");
        }
        System.out.println("OK "+checks+" long vault art assertions");
    }
}
