/* SPDX-License-Identifier: GPL-3.0-or-later */
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import java.io.IOException;

/** Deterministic asset derivative, preserving original atlas coordinates. */
public final class AbyssArt {
    private static final Set<String> MASKS = Set.of("environment/visual_grid.png", "environment/wall_blocking.png", "environment/occlusion_shadows.png", "interfaces/shadow.png");
    public static boolean eligible(String path) {
        return !MASKS.contains(path) && !path.startsWith("sprites/abyss_")
                && !path.startsWith("environment/abyss_") && !path.startsWith("effects/abyss_")
                && (path.endsWith(".png") || path.endsWith(".jpg"))
                && (path.startsWith("sprites/") || path.startsWith("environment/") || path.startsWith("interfaces/") || path.startsWith("effects/") || path.startsWith("splashes/"));
    }
    private static int clamp(int n) { return Math.max(0, Math.min(255,n)); }
    private static int channel(int c,int shift) { return (c>>>shift)&255; }
    private static int color(int a,int r,int g,int b) { return a<<24 | clamp(r)<<16 | clamp(g)<<8 | clamp(b); }
    private static int grade(int c,String path) {
        int a=c>>>24; if(a==0) return 0;
        int r=channel(c,16),g=channel(c,8),b=channel(c,0), y=(54*r+183*g+19*b)/256;
        int chroma=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
        boolean world=path.startsWith("environment/"), ui=path.startsWith("interfaces/");
        int sat=chroma>110?96:world?75:ui?88:86;
        int light=world?94:98;
        int bias=(255-y)*Math.min(100,255-chroma)/255;
        int br=-3,bg=0,bb=5;
        if(path.contains("sewers")||path.endsWith("water0.png")){br=-4;bg=3;bb=3;}
        if(path.contains("city")||path.endsWith("water3.png")){br=5;bg=1;bb=-4;}
        if(path.contains("halls")||path.endsWith("water4.png")){br=3;bg=-3;bb=6;}
        return color(a,((y+(r-y)*sat/100)*light/100)+br*bias/100,((y+(g-y)*sat/100)*light/100)+bg*bias/100,((y+(b-y)*sat/100)*light/100)+bb*bias/100);
    }
    private static int near(int center,int neighbor) {
        if((center>>>24)!=(neighbor>>>24)) return center;
        int r=channel(center,16),g=channel(center,8),b=channel(center,0);
        int nr=channel(neighbor,16),ng=channel(neighbor,8),nb=channel(neighbor,0);
        if(Math.max(Math.abs(r-nr),Math.max(Math.abs(g-ng),Math.abs(b-nb)))>48) return center;
        return color(center>>>24,(3*r+nr)/4,(3*g+ng)/4,(3*b+nb)/4);
    }
    private static int neighbor(int[] p,int w,int h,int x,int y,int dx,int dy,boolean tiled) {
        int nx=x+dx,ny=y+dy;
        if(nx<0||ny<0||nx>=w||ny>=h||(tiled&&(x/16!=nx/16||y/16!=ny/16))) return p[y*w+x];
        return p[ny*w+nx];
    }
    public static BufferedImage transform(BufferedImage source,String path) {
        int w=source.getWidth(),h=source.getHeight();
        int scale=w<=1024&&h<=1024&&(long)w*h<=262144?2:1;
        int[] p=source.getRGB(0,0,w,h,null,0,w);
        for(int i=0;i<p.length;i++) p[i]=grade(p[i],path);
        BufferedImage out=new BufferedImage(w*scale,h*scale,BufferedImage.TYPE_INT_ARGB);
        boolean tiled=path.startsWith("environment/"), silhouette=path.startsWith("sprites/");
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) {
            int c=p[y*w+x],a=c>>>24;
            if(scale==1){out.setRGB(x,y,c);continue;}
            for(int v=0;v<2;v++) for(int u=0;u<2;u++) {
                int dx=u==0?-1:1,dy=v==0?-1:1;
                int n1=neighbor(p,w,h,x,y,dx,0,tiled),n2=neighbor(p,w,h,x,y,0,dy,tiled),q=c;
                if(a!=0) {
                    q=near(near(c,n1),n2);
                    // Round only existing opaque corners, never create pixels beyond an original frame.
                    if(silhouette&&a==255&&(n1>>>24)==0&&(n2>>>24)==0
                            &&(neighbor(p,w,h,x,y,-dx,0,tiled)>>>24)==255
                            &&(neighbor(p,w,h,x,y,0,-dy,tiled)>>>24)==255) q=(q&0xffffff)|0xbf000000;
                }
                out.setRGB(2*x+u,2*y+v,q);
            }
        }
        return out;
    }
    public static int generate(Path source,Path dest) throws IOException {
        source=source.toAbsolutePath().normalize();dest=dest.toAbsolutePath().normalize();
        if(dest.startsWith(source)||source.startsWith(dest)) throw new IOException("Asset output must be separate from source");
        List<Path> paths;
        try(var stream=Files.walk(source)){paths=stream.filter(Files::isRegularFile).sorted().collect(Collectors.toList());}
        int count=0;
        for(Path p:paths){
            String rel=source.relativize(p).toString().replace('\\','/');
            if(!eligible(rel))continue;
            BufferedImage img=ImageIO.read(p.toFile()); if(img==null)throw new IOException("Unreadable asset: "+rel);
            Path target=dest.resolve("abyss_hd").resolve(rel+".png");Files.createDirectories(target.getParent());
            if(!ImageIO.write(transform(img,rel),"png",target.toFile()))throw new IOException("PNG encoder missing");
            count++;
        }
        return count;
    }
    public static void main(String[] args)throws IOException {
        if(args.length!=2)throw new IllegalArgumentException("Usage: AbyssArt <source> <output>");
        int count=generate(Paths.get(args[0]),Paths.get(args[1]));
        if(count==0)throw new IOException("No art assets found");
        System.out.println("AbyssArt: generated "+count+" replacement textures");
    }
}
