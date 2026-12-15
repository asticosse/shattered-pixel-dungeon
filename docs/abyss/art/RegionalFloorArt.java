// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Preserve each original painted material while making its eight-tile wrap periodic. */
public final class RegionalFloorArt {
    private static final int SIZE=1024, QUAD=512, BAND=24;

    private static void validate(BufferedImage source) {
        if(source==null || source.getWidth()!=SIZE || source.getHeight()!=SIZE)
            throw new IllegalArgumentException("Expected four 512x512 regional materials");
    }

    private static int blend(int a,int b,int distance) {
        if(distance>=BAND)return a;
        double t=(BAND-distance)/(double)BAND;
        int weight=(int)Math.round(512*t*t*(3-2*t));
        int rgb=0xff000000;
        for(int shift=0;shift<=16;shift+=8) {
            int v=((((a>>>shift)&255)*(1024-weight)+((b>>>shift)&255)*weight+512)>>10);
            rgb|=v<<shift;
        }
        return rgb;
    }

    static BufferedImage seamless(BufferedImage source) {
        validate(source);
        BufferedImage result=new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_RGB);
        for(int q=0;q<4;q++) {
            int ox=QUAD*(q%2),oy=QUAD*(q/2);
            int[] horizontal=new int[QUAD*QUAD];
            for(int y=0;y<QUAD;y++)for(int x=0;x<QUAD;x++)
                horizontal[y*QUAD+x]=blend(source.getRGB(ox+x,oy+y),
                        source.getRGB(ox+QUAD-1-x,oy+y),Math.min(x,QUAD-1-x));
            for(int y=0;y<QUAD;y++)for(int x=0;x<QUAD;x++)
                result.setRGB(ox+x,oy+y,blend(horizontal[y*QUAD+x],
                        horizontal[(QUAD-1-y)*QUAD+x],Math.min(y,QUAD-1-y)));
        }
        return result;
    }

    static BufferedImage memory(BufferedImage lit) {
        validate(lit);
        BufferedImage result=new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<SIZE;y++)for(int x=0;x<SIZE;x++) {
            int c=lit.getRGB(x,y),l=(54*((c>>>16)&255)+183*((c>>>8)&255)+19*(c&255)+128)>>8;
            int rgb=0xff000000;
            for(int shift=0;shift<=16;shift+=8) {
                int v=(3*l+((c>>>shift)&255))/4;
                rgb|=(v*66/100)<<shift;
            }
            result.setRGB(x,y,rgb);
        }
        return result;
    }

    public static void main(String[] args) throws IOException {
        if(args.length!=2)throw new IllegalArgumentException("source assets, generated assets");
        BufferedImage lit=seamless(ImageIO.read(new File(args[0],"abyss/v4/regions.jpg")));
        File output=new File(args[1],"abyss/v4");
        if(!output.isDirectory()&&!output.mkdirs())throw new IOException("Cannot create "+output);
        if(!ImageIO.write(lit,"png",new File(output,"regions-seamless.png")) ||
           !ImageIO.write(memory(lit),"png",new File(output,"regions-memory.png")))
            throw new IOException("PNG encoder unavailable");
        System.out.println("RegionalFloorArt: two periodic regional atlases, 1024x1024");
    }
}
