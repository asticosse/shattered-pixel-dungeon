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
        int count=0, originals=0;
        List<String> manifest=new ArrayList<>();
        manifest.add("asset\tstatus");
        for(Path p:paths){
            String rel=source.relativize(p).toString().replace('\\','/');
            if(!eligible(rel)){
                if(rel.endsWith(".png")||rel.endsWith(".jpg"))manifest.add(rel+"\t"+(rel.startsWith("abyss_source/")?"art_source":rel.contains("abyss_")?"existing_abyss_art":"excluded"));
                continue;
            }
            BufferedImage img=ImageIO.read(p.toFile()); if(img==null)throw new IOException("Unreadable asset: "+rel);
            Path target=dest.resolve("abyss_hd").resolve(rel+".png");Files.createDirectories(target.getParent());
            boolean engraved=Set.of("sprites/warrior.png","sprites/mage.png","sprites/rogue.png").contains(rel);
            boolean fallen=Set.of("sprites/huntress.png","sprites/duelist.png","sprites/cleric.png").contains(rel);
            boolean original=engraved||fallen;
            BufferedImage result;
            if(original){
                String hero=rel.substring(8,rel.length()-4);
                BufferedImage poses=ImageIO.read(source.resolve("abyss_source/"+hero+"_poses.png").toFile());
                result=EngravedWarriorArt.render(poses,img.getWidth(),img.getHeight(),hero);
            }else result=transform(img,rel);
            if(rel.equals("sprites/items.png")&&img.getWidth()==256&&img.getHeight()==512){
                BufferedImage towers=ImageIO.read(source.resolve("sprites/abyss_towers.png").toFile());
                TrapInventoryArt.install(img,result,towers);
            }
            if(!ImageIO.write(result,"png",target.toFile()))throw new IOException("PNG encoder missing");
            if(original) originals++;
            manifest.add(rel+"\t"+(engraved?"engraved_original":fallen?"bespoke_pixel_raster":"alpha22_derivative"));
            count++;
        }
        if(Files.isRegularFile(source.resolve("abyss_source/artificer.design"))){
            ForgedHeroArt.install(dest);
            manifest.add("sprites/abyss_artificer.png\tbespoke_pixel_raster");
            manifest.add("splashes/abyss_artificer.png\tbespoke_sprite_portrait");
            manifest.add("interfaces/abyss_forge_icons.png\tbespoke_pixel_raster");
            originals+=2;count+=2;
        }
        Files.write(dest.resolve("abyss-art-inventory.tsv"),manifest);
        System.out.println("AbyssArt: "+originals+" engraved original atlases, "+(count-originals)+" previous derivatives");
        return count;
    }
    public static void main(String[] args)throws IOException {
        if(args.length!=2)throw new IllegalArgumentException("Usage: AbyssArt <source> <output>");
        int count=generate(Paths.get(args[0]),Paths.get(args[1]));
        if(count==0)throw new IOException("No art assets found");
        System.out.println("AbyssArt: generated "+count+" replacement textures");
    }
}

/* SPDX-License-Identifier: GPL-3.0-or-later */
/** Maps twelve original raster poses to the existing twenty-one animation slots.
 * No resampling of upstream sprites. Preserve atlas UVs and the transparent gutter. */
final class EngravedWarriorArt {
    private static final int W=48,H=60;
    private static final int[] POSES={0,1,2,3,4,3,2,4,10,7,11,11,11,5,6,7,8,8,7,9,9};
    private static final int[] NEW_POSES={0,1,2,3,4,3,2,4,10,10,11,11,11,5,6,7,8,8,7,9,9};
    static java.awt.image.BufferedImage render(java.awt.image.BufferedImage sheet,int originalW,int originalH){
        return render(sheet,originalW,originalH,true);
    }
    static java.awt.image.BufferedImage render(java.awt.image.BufferedImage sheet,int originalW,int originalH,boolean warrior){
        return render(sheet,originalW,originalH,warrior?"warrior":"rogue");
    }
    private static final int[] FALLEN_POSES={0,1,2,3,4,3,2,4,10,10,11,11,11,5,6,7,8,8,0,9,9};
    static java.awt.image.BufferedImage render(java.awt.image.BufferedImage sheet,int originalW,int originalH,String hero){
        boolean draft=Set.of("huntress","duelist","cleric").contains(hero);
        int[] poses=hero.equals("warrior")?POSES:draft?FALLEN_POSES:NEW_POSES;
        if(sheet==null||sheet.getWidth()!=W*12||sheet.getHeight()!=H||originalW!=256||originalH!=128)throw new IllegalArgumentException("Expected 12 original poses and 256x128 logical atlas");
        java.awt.image.BufferedImage out=new java.awt.image.BufferedImage(originalW*4,originalH*4,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for(int row=0;row<originalH/15;row++)for(int col=0;col<poses.length;col++){
            int[] p=sheet.getRGB(poses[col]*W,0,W,H,null,0,W);
            for(int i=0;i<p.length;i++){p[i]=material(p[i],row);if(!draft)p[i]=FallenPalette.shade(p[i],hero); }
            out.setRGB(col*W,row*H,W,H,p,0,W);
        }
        return out;
    }
    private static int clamp(int x){return Math.min(255,Math.max(0,x));}
    private static int material(int p,int tier){
        int a=p>>>24;if(a==0)return 0;
        int r=p>>16&255,g=p>>8&255,b=p&255;
        // Cool down neutral metal highlights; keep the wine cloak and skin readable.
        int chroma=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
        if(chroma<72&&g>=r*.73&&b>=g*.66){
            int light=(r+g+b)/3;
            int shift=Math.min(18,light/9);
            r=clamp(r-shift);g=clamp(g+shift/4);b=clamp(b+shift);
            // Interim palette variants only; tier-specific armor shapes are a separate art task.
            int lift=Math.min(tier,5)*2;
            r=clamp(r+lift/2);g=clamp(g+lift);b=clamp(b+lift);
        }
        return a<<24|r<<16|g<<8|b;
    }
}

/** Three hand-drawn closed mechanisms and three existing deployed trap miniatures.
 * Logical inventory slots 503..508, 32x32 physical pixels at 2x. */
final class TrapInventoryArt {
    private static final String[] CASE={
        "................",
        "................",
        ".....oooooo.....",
        "....ohhhhho.....",
        "...oohssshoo....",
        "..ohsssssssho...",
        "..ohsdooodsho...",
        "..ohsodldosho...",
        "..ohsodddosho...",
        "..ohsdooodsho...",
        "..ohsssssssho...",
        "...oddssddo.....",
        "....ohdhoo......",
        ".....oooo.......",
        "................",
        "................"
    };
    private static final int[][] PALETTES={
        {0xff211c25,0xffdb9c65,0xff8a563e,0xff4b3031,0xffffdd9f},
        {0xff18202c,0xffb5c5ce,0xff6a7b88,0xff334450,0xffe6f4f3},
        {0xff27232e,0xffd9d4b8,0xff93907c,0xff55514e,0xfffff2cc}
    };
    static void install(BufferedImage source,BufferedImage out,BufferedImage towers){
        if(source.getWidth()!=256||source.getHeight()!=512||out.getWidth()!=512||out.getHeight()!=1024)
            throw new IllegalArgumentException("Expected 2x item atlas");
        if(towers==null||towers.getWidth()%48!=0||towers.getHeight()%48!=0||(towers.getWidth()/48)*(towers.getHeight()/48)<6)
            throw new IllegalArgumentException("Invalid trap atlas");
        for(int k=0;k<8;k++){
            int slot=503+k,x=(slot%16)*16,y=(slot/16)*16;
            for(int j=0;j<16;j++)for(int i=0;i<16;i++)
                if((source.getRGB(x+i,y+j)>>>24)!=0)throw new IllegalArgumentException("Reserved item slot occupied: "+slot);
            if(k<3){
                int[] palette=PALETTES[k];
                for(int j=0;j<16;j++)for(int i=0;i<16;i++){
                    int idx="ohsdl".indexOf(CASE[j].charAt(i));
                    int c=idx<0?0:palette[idx];
                    for(int v=0;v<2;v++)for(int u=0;u<2;u++)out.setRGB(2*(x+i)+u,2*(y+j)+v,c);
                }
            }else if(k<6){
                int frame=2*(k-3),cols=towers.getWidth()/48,tx=(frame%cols)*48,ty=(frame/cols)*48;
                for(int j=0;j<32;j++)for(int i=0;i<32;i++)
                    out.setRGB(2*x+i,2*y+j,towers.getRGB(tx+i*48/32,ty+j*48/32));
            }else{
                BufferedImage icon=ForgeIconArt.item(k-6);
                out.setRGB(2*x,2*y,32,32,icon.getRGB(0,0,32,32,null,0,32),0,32);
            }
        }
    }
}

/** Artificer: original pixel silhouettes, articulated hammer arm, leather apron,
 * brass respirator and individually added plates by tier. The logical atlas is
 * emitted along with its HD companion; no other class texture is borrowed. */
final class ForgedHeroArt {
    private static final int W=24,H=30;
    private static final String KEYS="odlsbhkmrgca";
    private static final int[] COLORS={0xff161922,0xff34323b,0xff594943,0xff8a6c58,
        0xffb49264,0xffe2c89b,0xff455760,0xff778b91,0xffbbc6c0,0xff4c7a80,
        0xff92d0c8,0xff702f37};
    private static final String[] HEAD={
        ".....oooo....",
        "...ooddddoo..",
        "..odlssllldo.",
        ".odssbbssldo.",
        ".odshhbhsldo.",
        ".odokkokoobo.",
        ".odkcococmbo.",
        ".odokmkmokbo.",
        "..odmkkmmdo..",
        "...odbbbdo...",
        "....ooooo...."
    };
    private static final String[] BODY={
        "..ooobbooo...",
        ".osbbssbbso..",
        "odsssoosssdo.",
        "olbbdaldsblo.",
        "odlbbaalsldo.",
        ".oldaaasldo..",
        ".olsbbbsldo..",
        ".olbosobldo..",
        ".oldblssldo..",
        ".oldllbsldo..",
        "odldslbsldo..",
        "odldblbsldo..",
        "odddlllsldo..",
        ".ooooooooo..."
    };
    private static final String[] LEG={"odddo","odlso","odlso","odddo","okmko","okmko","okmmo","ooooo"};
    private static final String[] ARM={"obbo","osso","olso","odlo","okmo","omro","oooo"};
    private static final String[] HAMMER={"ooooooo","okmmmko","omrrmko","ommkmko","ooooooo","..oso..","..odo..","..odo..","..odo..","..odo.."};
    private static final String[] BOOK={"oooooo","obbbbo","ohsbao","obsbao","obbbbo","oooooo"};
    private static final String[] PLATE={"oooo","omro","okmo","oooo"};
    private static final String[] GAUNTLET={"oooo","omro","omko","oooo"};
    private static final int[] POSE={0,1,2,3,4,5,4,3,10,10,11,11,11,6,7,8,9,12,13,14,15};
    private static int[] raster(){return new int[W*H];}
    private static void stamp(int[] dst,String[] glyph,int x,int y,int tier){
        for(int j=0;j<glyph.length;j++)for(int i=0;i<glyph[j].length();i++){
            int index=KEYS.indexOf(glyph[j].charAt(i)),px=x+i,py=y+j;
            if(index<0||px<1||px>=W-1||py<0||py>=H)continue;
            int c=COLORS[index];
            if(tier>=3&&(index==6||index==7||index==8)){
                int r=c>>16&255,g=c>>8&255,b=c&255,boost=(tier-2)*4;
                c=0xff000000|Math.min(255,r+boost)<<16|Math.min(255,g+boost)<<8|Math.min(255,b+boost);
            }
            dst[py*W+px]=c;
        }
    }
    private static int[] standing(int pose,int tier){
        int[] dst=raster();
        int bob=pose==1||pose==3||pose==5?-1:0;
        int left=pose==2||pose==4?1:0,right=pose==3||pose==5?1:0;
        if(pose==13){bob=-2;left=1;right=1;}
        stamp(dst,LEG,6-left,21+bob,tier);
        stamp(dst,LEG,12+right,21+bob,tier);
        stamp(dst,ARM,3,11+bob,tier);
        stamp(dst,BODY,5,9+bob,tier);
        if(tier>=1)stamp(dst,PLATE,5,10+bob,tier);
        if(tier>=2)stamp(dst,PLATE,13,10+bob,tier);
        if(tier>=3){stamp(dst,PLATE,8,14+bob,tier);stamp(dst,PLATE,11,14+bob,tier);}
        if(tier>=4){stamp(dst,GAUNTLET,3,15+bob,tier);stamp(dst,PLATE,7,21+bob,tier);}
        if(tier>=5){stamp(dst,PLATE,12,21+bob,tier);stamp(dst,GAUNTLET,16,15+bob,tier);}
        if(tier>=6){stamp(dst,new String[]{"ooo","oro","oko"},10,11+bob,tier);}
        stamp(dst,HEAD,5,1+bob,tier);
        if(tier>=7)stamp(dst,new String[]{"..ooo..",".omrmo.","ommmmmo"},8,1+bob,tier);
        if(pose==6){stamp(dst,ARM,16,8+bob,tier);stamp(dst,HAMMER,16,0,tier);}
        else if(pose==7){stamp(dst,new String[]{"oooooo","ommrmo","okmkoo","oosdoo","..oo.."},16,13+bob,tier);}
        else if(pose==8){stamp(dst,ARM,16,16+bob,tier);stamp(dst,HAMMER,16,19,tier);}
        else if(pose==9||pose==12){stamp(dst,ARM,16,12+bob,tier);stamp(dst,pose==9?PLATE:GAUNTLET,17,17+bob,tier);}
        else if(pose==14||pose==15){stamp(dst,BOOK,15,12+(pose==15?1:0),tier);stamp(dst,ARM,16,17+bob,tier);}
        else {stamp(dst,ARM,16,11+bob,tier);stamp(dst,HAMMER,16,6+bob,tier);}
        return dst;
    }
    private static int[] fallen(int pose,int tier){
        int[] src=standing(0,tier),dst=raster();
        if(pose==10){
            for(int y=0;y<H;y++)for(int x=1;x<W-1;x++){int c=src[y*W+x];if(c!=0){int yy=9+y*2/3;if(yy<H)dst[yy*W+x]=c;}}
        }else{
            // The final pose is horizontal, not a return to the idle silhouette.
            for(int y=0;y<H;y++)for(int x=1;x<W-1;x++){int c=src[y*W+x];if(c!=0){int xx=1+(H-1-y)*21/H,yy=15+x*13/W;if(xx<W-1&&yy<H)dst[yy*W+xx]=c;}}
        }
        return dst;
    }
    static BufferedImage frame(int slot,int tier){
        if(slot<0||slot>=POSE.length||tier<0||tier>=8)throw new IllegalArgumentException("Invalid artificer frame");
        int pose=POSE[slot];int[] pixels=pose==10||pose==11?fallen(pose,tier):standing(pose,tier);
        BufferedImage out=new BufferedImage(48,60,BufferedImage.TYPE_INT_ARGB);
        // Keep the hard pixel clusters but soften just exposed corner subpixels.
        // Fine diagonal etching in metal/bronze clusters is authored at 48x60.
        for(int y=0;y<H;y++)for(int x=0;x<W;x++){
            int c=pixels[y*W+x];if(c==0)continue;
            for(int v=0;v<2;v++)for(int u=0;u<2;u++){
                int dx=u==0?-1:1,dy=v==0?-1:1;
                boolean emptyX=x+dx<0||x+dx>=W||pixels[y*W+x+dx]==0;
                boolean emptyY=y+dy<0||y+dy>=H||pixels[(y+dy)*W+x]==0;
                int q=c;
                if(emptyX&&emptyY)q=(c&0xffffff)|0xbf000000;
                else if(u!=v&&(c==COLORS[4]||c==COLORS[7])&&(x+y)%3==0)
                    q=0xff000000|((c>>16&255)*4/5)<<16|((c>>8&255)*4/5)<<8|(c&255)*4/5;
                out.setRGB(2*x+u,2*y+v,q);
            }
        }
        return out;
    }
    static BufferedImage atlas(){
        BufferedImage out=new BufferedImage(1024,512,BufferedImage.TYPE_INT_ARGB);
        for(int row=0;row<8;row++)for(int col=0;col<21;col++)
            out.setRGB(col*48,row*60,48,60,frame(col,row).getRGB(0,0,48,60,null,0,48),0,48);
        return out;
    }
    static BufferedImage logical(BufferedImage hd){
        BufferedImage out=new BufferedImage(256,128,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<128;y++)for(int x=0;x<256;x++){
            int best=0;
            for(int v=0;v<4;v++)for(int u=0;u<4;u++){
                int c=hd.getRGB(x*4+u,y*4+v);if((c>>>24)>(best>>>24))best=c;
            }
            out.setRGB(x,y,best);
        }
        return out;
    }
    static BufferedImage portrait(){
        BufferedImage out=new BufferedImage(800,450,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<450;y++)for(int x=0;x<800;x++){
            int d=(int)Math.sqrt((x-470)*(x-470)+(y-230)*(y-230));
            int l=Math.max(16,49-d/13);
            if((x+y)%19==0)l-=3;
            out.setRGB(x,y,0xff000000|l<<16|(l+2)<<8|(l+5));
        }
        java.awt.Graphics2D g=out.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(frame(0,5),340,27,336,420,null);g.dispose();
        return out;
    }
    static void install(Path dest)throws IOException{
        Path base=dest.resolve("sprites/abyss_artificer.png"),hd=dest.resolve("abyss_hd/sprites/abyss_artificer.png.png"),portrait=dest.resolve("splashes/abyss_artificer.png");
        Files.createDirectories(base.getParent());Files.createDirectories(hd.getParent());Files.createDirectories(portrait.getParent());
        BufferedImage atlas=atlas();
        if(!ImageIO.write(logical(atlas),"png",base.toFile())||!ImageIO.write(atlas,"png",hd.toFile())||!ImageIO.write(portrait(),"png",portrait.toFile()))throw new IOException("Artificer asset encoding failed");
        ForgeIconArt.install(dest);
    }
}

/** Dedicated icon raster atlas. No icon aliases to upstream classes. */
final class ForgeIconArt {
    private static final String[] GLYPHS={
        "...#####.../...#++*#.../...#+::#.../...#####.../.....##..../.....+#..../.....+#..../.....+#..../.....##....", // percussion
        "....###..../..##@@@##../.##@...@##./.#@.***.@#./.#@.*@*.@#./.#@.***.@#./.##@...@##./..##@@@##../....###....", // optique
        "...##.##.../..#+##+#.../.##+#+##.../.#+#+++#.../.#+++++#.../.#++::+#.../..#::::#.../...####....", // main de fer
        "..#####..../..#:::#+.../..#:::+#.../..#:::+#.../..#:::+##../..#::::+##./..#++++++#./..########.", // pas d'acier
        ".....#...../....#+#..../...#+*+#.../..#++*++#../.####*####./.....#...../..########./..#::::::#./..########.", // déploiement
        "....###..../...#+*+#.../..#++*++#../.####*####./.....#...../.....#...../..##...##../..#+++++#../..#######..", // récupération
        ".....@...../.@...@...@./..@..@..@../...@.@.@.../@@@@@*@@@@@/...@.@.@.../..@..@..@../.@...@...@./.....@.....", // givre
        "..@@....@@./.@@....@@../.@@...@@.../..@@@@@..../.....@@..../....@@...../...@@....../..@@......./..@........", // arc double
        "..#######../..#+*+++#../..#:::::#../..#:###:#../..#:#*#:#../..#:::::#../...#:::#.../....#:#..../.....#.....", // blindage
        "..#######../..#+#*#+#../..#######../.##:::::##./.#:###:::#./.#:###+::#./.#:::::::#./.#########.", // inventaire tactique
        "....###..../...#+*+#.../..#+++++#../.#++###++#./.#++#*#++#./.#++###+*#./..#+++++#../...#####...", // cadence
        ".......##../.....##*#../...##*+#.../.##*++#..../.#+*+#...../..#+#....../...#......./..##......./.##........", // charge perforante
        "..###.###../.#+##.##+#./.#++###++#./..#++#++#../...#+*+#.../..#++#++#../.#++###++#./.#+##.##+#./..###.###..", // entrave
        "....###..../..##...##../.#...@...#./.#..@@@..#./#..@@*@@..#/.#..@@@..#./.#...@...#./..##...##../....###....", // couverture
        "...#####.../..#::+::#../.#:::*:::#./.#::###::#./.#::#@#::#./..#:::::#../...#:::#.../....#:#..../.....#.....", // acier trempé
        "..#..#..#../..#######../.#+*+*+*+#./.#++###++#./##++#@#++##/.#++###++#./.#+*+*+*+#./..#######../..#..#..#..", // transmission
        "..##...##../..#++#+#.../...#++#..../....##...../....+#...../...+#....../..+#......./.+#......../##.........", // démontage rapide
        "....@@@..../..@@...@@../.@...*...@./.@..***..@./@..**@**..@/.@..***..@./.@...*...@./..@@...@@../....@@@....", // rayonnement
        "..###.###../.#++###++#./.#+*+#+*+#./..#++#++#../...#*+#..../..#++#++#../.#+*+#+*+#./.#++###++#./..###.###..", // mécanique renforcée
        "..#######../..#@@*@@#../..#@:::@@../..#@:@:@#../..#@:::@@../...#@@@#.../....#@#..../.....#.....", // protection
        ".....#...../....#@#..../...#@@@#.../..#@@*@@#../.###***###./...#***#.../..#@@@#..../.#@@@#...../..###......", // énergie héroïque
        "...#####.../..#++*++#../.#++###++#./.#++#@#++#./.#+##@##+#./..#@***@#../...#####.../..#:::::#../..#######..", // sapeur
        "..#..#..#../..#######../.#+*+*+*+#./.#++###++#./##++#*#++##/.#++###++#./.#+*+*+*+#./..#######../.....#.....", // mécaniste
        "..#####..../..#++*#..../..#####..../....+#...../....+#...../....+#...../..#@*@@@#../..#@@@@@#../..#######..", // reforge
        "...@...@.../..@.....@../.@..@@@..@./.@.@...@.@./@.@..*..@.@/.@.@...@.@./.@..@@@..@./..@.....@../...@...@...", // impulsion
        "..#######../..#@@*@@#../..#@#:#@#../..#@#@#@#../..#@#:#@#../..#@@*@@#../...#@@@#.../....#@#..../.....#.....", // blindage runique
    };
    private static final String[] ITEMS={"..##.....##./.#+##...##+#/.#++#####++#/##+:::*:::+#/#::+::+::+:#/#::+::+::+:#/.#::#@#:::#./.#::###:::#./.#::+::+::#./.#::+::+::#./.##+++++###./..########..","...###....../..#+*#....../.#+##+##..../.#++##++#.../..##+##++#../...#@@#++#../...#@@#++#../..##+##+##../.#++#..##.../.###......../............"};
    private static final String KEY="#+*:@~";
    private static final int[] COLOR={0xff161c25,0xff9f845c,0xffe6d9ac,0xff667c8b,0xff8ad1ce,0xff9e4a4b};
    static BufferedImage draw(String glyph,int scale){
        String[] rows=glyph.split("/");
        int width=0;for(String r:rows)width=Math.max(width,r.length());
        if(width>16||rows.length>16)throw new IllegalArgumentException("Invalid icon grid");
        int x0=(16-width)/2,y0=(16-rows.length)/2;
        BufferedImage out=new BufferedImage(16*scale,16*scale,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<rows.length;y++)for(int x=0;x<rows[y].length();x++){
            int key=KEY.indexOf(rows[y].charAt(x));if(key<0)continue;
            int c=COLOR[key];
            for(int v=0;v<scale;v++)for(int u=0;u<scale;u++){
                int q=c;
                if(scale==2&&key==1&&u==v&&(x+y)%3==0)q=0xffbea171;
                out.setRGB((x0+x)*scale+u,(y0+y)*scale+v,q);
            }
        }
        return out;
    }
    static BufferedImage icon(int id,int scale){return draw(GLYPHS[id],scale);}
    static BufferedImage item(int id){return draw(ITEMS[id],2);}
    static BufferedImage atlas(int scale){
        BufferedImage out=new BufferedImage(96*scale,80*scale,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<GLYPHS.length;i++){
            int size=16*scale;
            out.setRGB(i%6*size,i/6*size,size,size,icon(i,scale).getRGB(0,0,size,size,null,0,size),0,size);
        }
        return out;
    }
    static void install(Path dest)throws IOException{
        Path base=dest.resolve("interfaces/abyss_forge_icons.png"),hd=dest.resolve("abyss_hd/interfaces/abyss_forge_icons.png.png");
        Files.createDirectories(base.getParent());Files.createDirectories(hd.getParent());
        if(!ImageIO.write(atlas(1),"png",base.toFile())||!ImageIO.write(atlas(2),"png",hd.toFile()))throw new IOException("Forge icons encoding failed");
    }
}

/** Retouch of existing engraved drawings, not a new sprite or a global darkness filter.
 * Preserve the original alpha and the brightest weapon/magic highlights.
 * Lower middle tones, slightly mute warm materials, keep class-specific cool accents. */
final class FallenPalette {
    private static int clamp(int n){return Math.max(0,Math.min(255,n));}
    static int light(int r,int g,int b){return (54*r+183*g+19*b)/256;}
    static int shade(int c,String hero){
        int a=c>>>24;if(a==0)return 0;
        int r=c>>16&255,g=c>>8&255,b=c&255,y=light(r,g,b);
        int gain=y<64?84:y<128?84+(y-64)*6/64:y<208?90+(y-128)*9/80:99;
        int chroma=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));
        boolean energy=b>r+22&&g>r+12&&y>115;
        if(energy)gain=Math.max(gain,97);
        int saturation=energy?100:hero.equals("rogue")?94:91;
        int cool=y>=208||energy?0:Math.min(7,(208-y)/20);
        r=clamp((y+(r-y)*saturation/100)*gain/100-cool);
        g=clamp((y+(g-y)*saturation/100)*gain/100);
        b=clamp((y+(b-y)*saturation/100)*gain/100+cool);
        return a<<24|r<<16|g<<8|b;
    }
}
