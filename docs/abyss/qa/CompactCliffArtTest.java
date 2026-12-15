// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
public final class CompactCliffArtTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static int pixel(BufferedImage a,int id,int x,int y){return a.getRGB(id%8*96+x,id/8*96+y);}
    public static void main(String[] args)throws Exception{
        BufferedImage previous=null;
        for(String name:new String[]{"city","halls"}){
            BufferedImage a=ImageIO.read(new File(args[0],"abyss/v4/"+name+"-relief.png"));
            require(a.getWidth()==768&&a.getHeight()==1440,"compact cliff atlas missing: "+name);
            for(int mask=1;mask<16;mask++){
                int id=103+mask,visible=0,distinct=0;
                for(int y=0;y<96;y++)for(int x=0;x<96;x++){
                    int p=pixel(a,id,x,y),alpha=p>>>24;
                    if(alpha>0)visible++;
                    if(previous!=null&&p!=pixel(previous,id,x,y))distinct++;
                    if((mask&1)==0&&y<80&&x>=24&&x<72)require(alpha==0,"unexpected north face");
                    if((mask&4)==0&&y>=78&&x>=24&&x<72)require(alpha==0,"closed void");
                }
                require(visible>0&&visible<8000,"empty or closed cliff "+mask);
                if(previous!=null)require(distinct>visible/2,"same regional cliff "+mask);
                if((mask&1)!=0){require(pixel(a,id,48,1)>>>24==255,"missing north rim");require(pixel(a,id,48,35)>>>24>0,"no vertical face");}
                if((mask&2)!=0)require(pixel(a,id,95,48)>>>24==255,"east rim absent");
                if((mask&8)!=0)require(pixel(a,id,0,48)>>>24==255,"west rim absent");
                if((mask&4)!=0)require(pixel(a,id,48,95)>>>24==255,"south rim absent");
            }
            for(int k=0;k<96;k++){
                require(pixel(a,104,0,k)==pixel(a,104,95,k),"north profile horizontal seam");
                require(pixel(a,105,k,0)==pixel(a,105,k,95),"east profile vertical seam");
                require(pixel(a,107,0,k)==pixel(a,107,95,k),"south profile horizontal seam");
                require(pixel(a,111,k,0)==pixel(a,111,k,95),"west profile vertical seam");
            }
            for(int y=0;y<96;y++)for(int x=0;x<96;x++)require(pixel(a,119,x,y)==0,"reserved cliff slot");
            previous=a;
        }
        System.out.println("OK "+checks+" compact cliff art assertions");
    }
}
