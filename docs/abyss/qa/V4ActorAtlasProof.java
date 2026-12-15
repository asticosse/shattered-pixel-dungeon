// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import javax.imageio.ImageIO;
/** Verify Gradle's emitted creature atlases and the seven actual portrait crops. */
public final class V4ActorAtlasProof {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    static BufferedImage load(Path p)throws Exception{
        BufferedImage b=ImageIO.read(p.toFile());if(b==null)throw new AssertionError("unreadable "+p);return b;
    }
    public static void main(String[] args)throws Exception{
        Path source=Path.of(args[0]),output=Path.of(args[1]);
        int slots=0;
        for(String name:new String[]{"crab","spinner","eye","yog","yog_fists"}){
            String path="sprites/"+name+".png";
            BufferedImage raw=load(source.resolve(path)),atlas=load(output.resolve("abyss_hd/"+path+".png"));
            int[] spec=CreatureArt.spec(path);
            int w=spec[0]*4,h=spec[1]*4,cols=spec[2]/spec[0];
            require(atlas.getWidth()==spec[2]*4&&atlas.getHeight()==spec[3]*4,"atlas dimensions "+name);
            require(Arrays.equals(pixels(atlas),pixels(CreatureArt.render(path,raw))),"generated atlas differs "+name);
            BufferedImage prior=AbyssArt.transform(raw,path);
            for(int y=0;y<atlas.getHeight();y++)for(int x=0;x<atlas.getWidth();x++){
                int col=x/w,row=y/h;
                if(col>=cols||y>=spec[3]/spec[1]*h||!CreatureArt.authored(spec,row*cols+col))
                    require(atlas.getRGB(x,y)==prior.getRGB(x*prior.getWidth()/atlas.getWidth(),y*prior.getHeight()/atlas.getHeight()),"unowned frame changed");
            }
            for(int v=4;v<spec.length;v+=2)for(int f=0;f<spec[v+1];f++){
                int slot=spec[v]+f,ox=slot%cols*w,oy=slot/cols*h,count=0;
                for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                    int a=atlas.getRGB(ox+x,oy+y)>>>24;if(a!=0)count++;
                    if(x==0||x==w-1||y==0||y==h-1)require(a==0,"frame spills "+name+" "+slot);
                }
                require(count>35,"empty pose "+name+" "+slot);slots++;
            }
        }
        require(slots==100,"incomplete rewritten poses");
        BufferedImage[] portraits=new BufferedImage[7];
        for(int i=0;i<6;i++)portraits[i]=load(output.resolve("abyss_hd/splashes/"+HeroPortraitArt.NAMES[i]+".jpg.png"));
        portraits[6]=load(output.resolve("splashes/abyss_artificer.png"));
        BufferedImage atlas=load(output.resolve("abyss/v4/hero-medallions.png"));
        require(Arrays.equals(pixels(atlas),pixels(V4HeroMedallions.compose(portraits))),"portrait atlas differs from emitted portraits");
        HashSet<Integer> signatures=new HashSet<>();
        for(int i=0;i<7;i++){
            int[] p=atlas.getRGB(i%4*128,i/4*128,128,128,null,0,128);
            require(signatures.add(Arrays.hashCode(p)),"class portrait duplicated");
            require(Arrays.stream(p).filter(c->c>>>24>0).count()>9000,"portrait missing");
        }
        System.out.println("OK "+checks+" generated actor atlas assertions; "+slots+" slots and seven portraits");
    }
}
