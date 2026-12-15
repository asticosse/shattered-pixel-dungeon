// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public final class CompactRimArtTest {
    private static int checks;
    private static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    private static int px(BufferedImage a,int id,int x,int y){return a.getRGB(id%8*96+x,id/8*96+y);}
    public static void main(String[] args)throws Exception{
        BufferedImage previous=null;
        for(String name:new String[]{"city","halls"}){
            BufferedImage a=ImageIO.read(new File(args[0],"abyss/v4/"+name+"-relief.png"));
            require(a.getWidth()==768&&a.getHeight()==1056,"missing compact dry rim atlas "+name);
            for(int id=40;id<86;id++){
                int count=0;
                for(int y=0;y<96;y++)for(int x=0;x<96;x++){
                    int alpha=px(a,id,x,y)>>>24;
                    if(alpha>0)count++;
                    if(x>=32&&x<64&&y>=32&&y<64)require(alpha==0,"blocked central floor "+id);
                }
                require(count>0&&count<=4608,"unsafe or absent rim "+id+" "+count);
                if(previous!=null){int changed=0;for(int y=0;y<96;y++)for(int x=0;x<96;x++)if(px(a,id,x,y)!=px(previous,id,x,y))changed++;require(changed>count/2,"same regional material "+id);}
            }
            for(int k=0;k<96;k++){
                require(px(a,40,0,k)==px(a,40,95,k),"north rim seam");
                require(px(a,41,k,0)==px(a,41,k,95),"east rim seam");
            }
            for(int id:new int[]{38,39,86,87})for(int y=0;y<96;y++)for(int x=0;x<96;x++)require((px(a,id,x,y)>>>24)==0,"reserved tile occupied");
            previous=a;
        }
        System.out.println("OK "+checks+" compact rim art assertions");
    }
}
