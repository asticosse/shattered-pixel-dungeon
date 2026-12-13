import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.Arrays;

public final class CreatureArtTest {
    private static int n;
    private static void check(boolean b,String m){if(!b)throw new AssertionError(m);n++;}
    private static int[] pixels(BufferedImage b){return b.getRGB(0,0,b.getWidth(),b.getHeight(),null,0,b.getWidth());}
    private static int[] frame(BufferedImage b,int slot,int w,int h,int cols){
        return b.getRGB(slot%cols*w,slot/cols*h,w,h,null,0,w);
    }
    public static void main(String[] args)throws Exception{
        Path assets=Paths.get(args[0]),root=Files.createTempDirectory("abyss-creature-test"),source=root.resolve("source"),dest=root.resolve("out");
        Files.createDirectories(source.resolve("sprites"));
        String[] names={"rat","gnoll","crab","snake","slime","swarm","goo","skeleton","thief","dm100","guard","necromancer","tengu","bat","brute","shaman","spinner","dm200","dm300","ghoul","monk","warlock","golem","elemental","king","succubus","eye","scorpio","ripper","spawner","yog","yog_fists"};
        int count=0;
        for(String name:names){
            String path="sprites/"+name+".png";
            Files.copy(assets.resolve(path),source.resolve(path));
            BufferedImage original=ImageIO.read(assets.resolve(path).toFile());
            int[] before=pixels(original);
            int[] spec=CreatureArt.spec(path);
            int w=spec[0]*4,h=spec[1]*4,cols=spec[2]/spec[0];
            BufferedImage atlas=CreatureArt.render(path,original),prior=AbyssArt.transform(original,path);
            check(atlas.getWidth()==spec[2]*4&&atlas.getHeight()==spec[3]*4,name+" dimensions");
            check(Arrays.equals(before,pixels(original)),name+" immutable source");
            check(Arrays.equals(pixels(atlas),pixels(CreatureArt.render(path,original))),name+" deterministic");
            for(int y=0;y<atlas.getHeight();y++)for(int x=0;x<atlas.getWidth();x++){
                int col=x/w,row=y/h,slot=row*cols+col;
                if(col>=cols||y>=spec[3]/spec[1]*h||!CreatureArt.authored(spec,slot))
                    check(atlas.getRGB(x,y)==prior.getRGB(x*prior.getWidth()/atlas.getWidth(),y*prior.getHeight()/atlas.getHeight()),name+" unowned pixel unchanged");
            }
            for(int v=4;v<spec.length;v+=2)for(int f=0;f<spec[v+1];f++){
                int[] p=frame(atlas,spec[v]+f,w,h,cols);
                check(Arrays.stream(p).filter(c->(c>>>24)>0).count()>35,name+" populated "+f);
                for(int y=0;y<h;y++)check(p[y*w]==0&&p[y*w+w-1]==0,name+" safe frame edges");
                for(int x=0;x<w;x++)check(p[x]==0&&p[(h-1)*w+x]==0,name+" safe frame top/bottom");
                count++;
            }
            int[] idle=frame(atlas,0,w,h,cols);
            // At least three genuinely distinct animation frames, not one static replacement.
            check(java.util.stream.IntStream.range(0,spec[5]).mapToObj(f->Arrays.hashCode(frame(atlas,f,w,h,cols))).distinct().count()>=3,name+" movement/attack/death distinct");
            if(spec.length>6)check(!Arrays.equals(idle,frame(atlas,spec[6],w,h,cols)),name+" variant differs");
            int death=name.equals("thief")?9:name.equals("skeleton")?13:name.equals("monk")?10:name.equals("yog_fists")?4:spec[5]-1;
            check(!Arrays.equals(idle,frame(atlas,death,w,h,cols)),name.equals("dm300")||name.equals("spawner")?name+" final animation differs":name+" death pose differs");
        }
        check(count==657,"number of authored slots");
        check(AbyssArt.generate(source,dest)==32,"thirty-two replacement atlases");
        String manifest=Files.readString(dest.resolve("abyss-art-inventory.tsv"));
        for(String name:names){
            String p="sprites/"+name+".png";
            check(manifest.contains(p+"\tbespoke_creature_frames"),name+" manifest");
            check(Arrays.equals(pixels(CreatureArt.render(p,ImageIO.read(assets.resolve(p).toFile()))),
                pixels(ImageIO.read(dest.resolve("abyss_hd").resolve(p+".png").toFile()))),name+" generator output");
        }
        System.out.println("CreatureArtTest: "+n+" checks passed; "+count+" authored slots");
    }
}
