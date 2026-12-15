// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public final class RegionalFloorArtTest {
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static BufferedImage synthetic() {
        BufferedImage a = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_RGB);
        for (int y=0;y<1024;y++) for (int x=0;x<1024;x++) {
            int q=(x/512)+2*(y/512), u=x%512, v=y%512;
            a.setRGB(x,y,((q*48+u/16)<<16)|((q*48+v/16)<<8)|(q*48+(u+v)/32));
        }
        return a;
    }

    private static long seam(BufferedImage a) {
        long n=0;
        for(int q=0;q<4;q++) {
            int ox=512*(q%2), oy=512*(q/2);
            for(int i=0;i<512;i++) {
                n+=distance(a.getRGB(ox,oy+i),a.getRGB(ox+511,oy+i));
                n+=distance(a.getRGB(ox+i,oy),a.getRGB(ox+i,oy+511));
            }
        }
        return n;
    }

    private static int distance(int a,int b) {
        int n=0;
        for(int shift:new int[]{0,8,16}) n+=Math.abs(((a>>>shift)&255)-((b>>>shift)&255));
        return n;
    }

    private static int luminance(int c) {
        return (54*((c>>>16)&255)+183*((c>>>8)&255)+19*(c&255)+128)>>8;
    }

    private static int chroma(int c) {
        int r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;
        return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
    }

    private static void verify(BufferedImage source, boolean bounded) {
        int[] before=source.getRGB(0,0,1024,1024,null,0,1024);
        BufferedImage lit=RegionalFloorArt.seamless(source);
        BufferedImage memory=RegionalFloorArt.memory(lit);
        BufferedImage combined=RegionalFloorArt.combined(lit,memory),water=RegionalFloorArt.sewerWater(lit);
        require(combined.getWidth()==1024&&combined.getHeight()==2048,"combined atlas dimensions");
        require(water.getWidth()==256&&water.getHeight()==256,"water dimensions");
        for(int i=0;i<256;i++){
            require(water.getRGB(0,i)==water.getRGB(255,i),"water horizontal seam");
            require(water.getRGB(i,0)==water.getRGB(i,255),"water vertical seam");
        }
        require(lit.getWidth()==1024&&lit.getHeight()==1024,"lit dimensions");
        require(memory.getWidth()==1024&&memory.getHeight()==1024,"memory dimensions");
        require(seam(lit)==0,"lit seam not periodic");
        require(seam(memory)==0,"memory seam not periodic");
        require(java.util.Arrays.equals(before,source.getRGB(0,0,1024,1024,null,0,1024)),"source mutated");
        for(int y=0;y<1024;y++) for(int x=0;x<1024;x++) {
            int u=x%512,v=y%512,q=x/512+2*(y/512),c=lit.getRGB(x,y),m=memory.getRGB(x,y);
            if(u>=24&&u<488&&v>=24&&v<488)require(c==source.getRGB(x,y),"interior changed");
            if(bounded)for(int shift:new int[]{0,8,16}) {
                int p=(c>>>shift)&255;
                require(p>=48*q&&p<=48*q+31,"material quadrant leaked");
            }
            require(combined.getRGB(x,y)==c&&combined.getRGB(x,y+1024)==m,"combined atlas changes source");
            require(luminance(m)<=luminance(c),"memory brighter than lit");
            require(chroma(m)<=chroma(c),"memory more saturated than lit");
            require((c>>>24)==255&&(m>>>24)==255,"floor lost opacity");
        }
        System.out.println("OK periodic seam RGB difference "+seam(source)+" -> "+seam(lit)+", memory "+seam(memory));
    }

    public static void main(String[] args) throws Exception {
        verify(synthetic(),true);
        if(args.length>0) verify(ImageIO.read(new File(args[0])),false);
        try {
            RegionalFloorArt.seamless(new BufferedImage(100,100,BufferedImage.TYPE_INT_RGB));
            throw new AssertionError("invalid dimensions accepted");
        } catch(IllegalArgumentException expected) { }
        System.out.println("OK quadrants isolated, interior preserved, memory dimmed and desaturated");
    }
}
