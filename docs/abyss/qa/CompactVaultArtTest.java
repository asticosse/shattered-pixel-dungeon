// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.Arrays;
public final class CompactVaultArtTest {
    private static int checks;
    private static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
    private static int pixel(BufferedImage a,int id,int x,int y){return a.getRGB(id%8*96+x,id/8*96+y);}
    public static void main(String[] args){
        BufferedImage base=new BufferedImage(768,1248,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<1248;y++)for(int x=0;x<768;x++)base.setRGB(x,y,0xff000000|((x*31+y*47)&0xffffff));
        int[] original=base.getRGB(0,0,768,1248,null,0,768);
        BufferedImage[] regional=new BufferedImage[2];
        for(int region=2;region<=3;region++){
            BufferedImage a=CompactCliffArt.extend(base,region),b=CompactCliffArt.extend(base,region);
            regional[region-2]=a;
            require(a.getWidth()==768&&a.getHeight()==1632,"missing compact upper vaults");
            require(Arrays.equals(original,a.getRGB(0,0,768,1248,null,0,768)),"changed existing atlas");
            require(Arrays.equals(a.getRGB(0,0,768,1632,null,0,768),b.getRGB(0,0,768,1632,null,0,768)),"non-deterministic art");
            for(int id=120;id<=130;id++){
                int visible=0;
                for(int y=0;y<96;y++)for(int x=0;x<96;x++)if((pixel(a,id,x,y)>>>24)>0)visible++;
                require(visible>2000&&visible<9216,"empty or opaque vault "+id);
                for(int x=0;x<96;x++){require(pixel(a,id,x,0)==0,"covered upper void");require(pixel(a,id,x,95)>>>24==255,"open lower join");}
            }
            for(int[] module:new int[][]{{124,2},{126,2},{128,3}}){
                int first=module[0],n=module[1];
                for(int y=0;y<96;y++){
                    require(pixel(a,122,95,y)==pixel(a,first,0,y),"left endpoint");
                    require(pixel(a,first+n-1,95,y)==pixel(a,121,0,y),"right endpoint");
                    for(int j=0;j<n-1;j++)require(pixel(a,first+j,95,y)==pixel(a,first+j+1,0,y),"broken internal joint");
                }
            }
            for(int id=131;id<136;id++)for(int y=0;y<96;y++)for(int x=0;x<96;x++)require(pixel(a,id,x,y)==0,"reserved slot changed");
        }
        for(int id=120;id<=130;id++){
            int shapes=0;
            for(int y=0;y<96;y++)for(int x=0;x<96;x++)if((pixel(regional[0],id,x,y)>>>24)!=(pixel(regional[1],id,x,y)>>>24))shapes++;
            require(shapes>100,"regions use same silhouette "+id);
        }
        require(Arrays.equals(original,base.getRGB(0,0,768,1248,null,0,768)),"mutated input");
        System.out.println("OK "+checks+" compact vault art assertions");
    }
}
