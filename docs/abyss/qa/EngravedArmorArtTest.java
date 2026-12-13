import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;
public final class EngravedArmorArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    public static void main(String[] args)throws Exception{
        for(String hero:new String[]{"warrior","mage","rogue"}){
            BufferedImage src=ImageIO.read(Paths.get(args[0],hero+"_poses.png").toFile());
            for(int pose=0;pose<12;pose++){
                int[] base=src.getRGB(pose*48,0,48,60,null,0,48);
                for(int tier=0;tier<=7;tier++){
                    int[] next=base.clone();EngravedArmorArt.apply(next,hero,pose,tier);
                    int changed=0;
                    for(int i=0;i<base.length;i++){
                        check((base[i]>>>24)==(next[i]>>>24),"alpha invariant");
                        if(base[i]!=next[i])changed++;
                        int y=FallenPalette.light(base[i]>>16&255,base[i]>>8&255,base[i]&255);
                        if(y>188)check(base[i]==next[i],"highlight preserved");
                    }
                    if(tier==0)check(changed==0,"bare unchanged");
                    else if(pose==0)check(changed>5,hero+" idle equipment "+tier);
                }
            }
            BufferedImage atlas=EngravedWarriorArt.render(src,256,128,hero);
            for(int tier=1;tier<=6;tier++)
                check(!Arrays.equals(atlas.getRGB(0,(tier-1)*60,48,60,null,0,48),atlas.getRGB(0,tier*60,48,60,null,0,48)),hero+" distinct tier");
        }
        System.out.println("EngravedArmorArtTest: "+n+" checks passed");
    }
}
