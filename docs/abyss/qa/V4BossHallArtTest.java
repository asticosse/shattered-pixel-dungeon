// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import java.util.Arrays;
public final class V4BossHallArtTest {
    private static final int[] NATIVE={8,9,10,11,11,11,12,13,14,16,17,18,27,19,27,20,21,22,24,25,26,19,19,19,28,29,30,24,25,26,19,19,19,28,29,30,24,25,26,19,19,19,28,29,30,24,25,34,35,35,35,34,29,30,40,41,36,36,36,36,36,40,41,48,49,36,36,36,36,36,48,49,19,31,31};
    private static int checks;
    static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
    static int[] pixels(BufferedImage a){return a.getRGB(0,0,a.getWidth(),a.getHeight(),null,0,a.getWidth());}
    static BufferedImage render(BufferedImage a,int size)throws Exception{
        Class<?> c;try{c=Class.forName("V4BossHallArt");}catch(ClassNotFoundException e){throw new AssertionError("missing room-scale boss composition",e);}
        var method=c.getDeclaredMethod("compose",BufferedImage.class,int.class);return (BufferedImage)method.invoke(null,a,size);
    }
    static void verify(BufferedImage src,BufferedImage out,int size,boolean painted){
        require(out.getWidth()==9*size&&out.getHeight()==9*size,"atlas extent");
        int changed=0;
        for(int i=0;i<81;i++)for(int y=0;y<size;y++)for(int x=0;x<size;x++){
            int p=out.getRGB(i%9*size+x,i/9*size+y);
            if(i>=75){require(p==0,"reserved tile changed");continue;}
            int j=NATIVE[i],s=src.getRGB(j%8*size+x,j/8*size+y);
            require((p>>>24)==(s>>>24),"alpha changed "+i);
            boolean protectedArea=i>=72||i%9>=3&&i%9<=5||i/9==0||i/9==7;
            if(protectedArea||!painted)require(p==s,"central route, state marker or logical pixels changed "+i);
            else if(p!=s)changed++;
        }
        if(painted)require(changed>size*size,"no visible room composition");
    }
    public static void main(String[] args)throws Exception{
        if(args.length==2){Path source=Path.of(args[0]),out=Path.of(args[1]);
            BufferedImage raw=ImageIO.read(source.resolve("environment/custom_tiles/halls_special.png").toFile());
            BufferedImage hd=ImageIO.read(out.resolve("abyss_hd/environment/custom_tiles/halls_special.png.png").toFile());
            BufferedImage logical=ImageIO.read(out.resolve("abyss/v4/yog-hall.png").toFile());
            BufferedImage art=ImageIO.read(out.resolve("abyss_hd/abyss/v4/yog-hall.png.png").toFile());
            verify(raw,logical,16,false);verify(hd,art,64,true);
            require(Arrays.equals(pixels(art),pixels(render(hd,64))),"generated art differs from generator");
        }else for(int size:new int[]{16,64}){
            BufferedImage src=new BufferedImage(8*size,8*size,BufferedImage.TYPE_INT_ARGB);
            for(int y=0;y<src.getHeight();y++)for(int x=0;x<src.getWidth();x++){
                int tile=x/size+8*(y/size),alpha=x%size<2?0:y%size<2?128:255;
                src.setRGB(x,y,alpha<<24|0x704b40|(tile<<8));
            }
            int[] before=pixels(src);BufferedImage a=render(src,size),b=render(src,size);
            verify(src,a,size,size==64);
            require(Arrays.equals(before,pixels(src)),"source mutated");
            require(Arrays.equals(pixels(a),pixels(b)),"nondeterministic art");
        }
        System.out.println("OK "+checks+" boss hall assertions");
    }
}
