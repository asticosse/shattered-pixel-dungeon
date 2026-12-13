import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;
public final class FallenArmorArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    public static void main(String[] args)throws Exception{
        for(String hero:new String[]{"huntress","duelist","cleric"}){
            BufferedImage src=ImageIO.read(Paths.get(args[0],hero+"_poses.png").toFile());
            for(int pose=0;pose<12;pose++){
                int[] base=src.getRGB(pose*48,0,48,60,null,0,48);
                int[] previous=base;
                for(int tier=0;tier<=7;tier++){
                    int[] next=base.clone();
                    FallenArmorArt.apply(next,hero,pose,tier);
                    int changed=0,distinct=0;
                    for(int i=0;i<next.length;i++){
                        check((base[i]>>>24)==(next[i]>>>24),"silhouette preserved");
                        if(base[i]!=next[i])changed++;
                        if(previous[i]!=next[i])distinct++;
                    }
                    if(tier==0)check(changed==0,"bare unchanged");
                    else{
                        check(changed>=3,hero+" visible equipment "+pose+":"+tier);
                        // tier 6 emblem does not appear on all death poses, test standing and active poses
                        if(pose!=11&&tier>=2)check(distinct>=3,hero+" tier differs "+pose+":"+tier);
                    }
                    previous=next;
                }
            }
            BufferedImage atlas=EngravedWarriorArt.render(src,256,128,hero);
            for(int tier=1;tier<=6;tier++){
                int[] a=atlas.getRGB(0,(tier-1)*60,48,60,null,0,48),b=atlas.getRGB(0,tier*60,48,60,null,0,48);
                check(!Arrays.equals(a,b),hero+" installed distinct tier "+tier);
            }
        }
        System.out.println("FallenArmorArtTest: "+n+" checks passed");
    }
}
