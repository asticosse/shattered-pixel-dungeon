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
                if(rel.endsWith(".png")||rel.endsWith(".jpg"))manifest.add(rel+"\t"+(rel.contains("abyss_")?"existing_abyss_art":"excluded"));
                continue;
            }
            BufferedImage img=ImageIO.read(p.toFile()); if(img==null)throw new IOException("Unreadable asset: "+rel);
            Path target=dest.resolve("abyss_hd").resolve(rel+".png");Files.createDirectories(target.getParent());
            boolean original=OriginalSpriteArt.supports(rel);
            BufferedImage result=original?OriginalSpriteArt.render(img,rel):transform(img,rel);
            if(!ImageIO.write(result,"png",target.toFile()))throw new IOException("PNG encoder missing");
            if(original) originals++;
            manifest.add(rel+"\t"+(original?"original_redraw":"alpha22_derivative"));
            count++;
        }
        Files.write(dest.resolve("abyss-art-inventory.tsv"),manifest);
        System.out.println("AbyssArt: "+originals+" original redraw atlases, "+(count-originals)+" previous derivatives");
        return count;
    }
    public static void main(String[] args)throws IOException {
        if(args.length!=2)throw new IllegalArgumentException("Usage: AbyssArt <source> <output>");
        int count=generate(Paths.get(args[0]),Paths.get(args[1]));
        if(count==0)throw new IOException("No art assets found");
        System.out.println("AbyssArt: generated "+count+" replacement textures");
    }
}


/** SPDX-License-Identifier: GPL-3.0-or-later
 * New artwork, drawn from explicit geometry. Source art provides only atlas size
 * and occupied frame slots, never colors or silhouette samples.
 */
final class OriginalSpriteArt {
    private static final String[] HEROES={"warrior","mage","rogue","huntress","duelist","cleric"};
    private static final String[] CREATURES={"rat","gnoll","crab","snake","slime","swarm","goo","skeleton","thief","bat","spinner","gnoll_guard","gnoll_sapper","gnoll_geomancer"};
    private static final int[][] CELLS={{16,15},{12,15},{16,16},{12,11},{14,12},{16,16},{20,14},{12,15},{12,13},{15,15},{16,16},{12,16},{12,15},{12,16}};
    private static final int INK=0x151a23, STEEL=0x63717b, SILVER=0xc4c9c6, GOLD=0xb99c66, LEATHER=0x554237, BONE=0xd2c6ac;
    static String name(String path) { return path.startsWith("sprites/")&&path.endsWith(".png")?path.substring(8,path.length()-4):""; }
    static boolean supports(String path) { String n=name(path);return Arrays.asList(HEROES).contains(n)||Arrays.asList(CREATURES).contains(n); }
    private static boolean occupied(BufferedImage s,int x,int y,int w,int h){
        for(int j=y;j<y+h;j++)for(int i=x;i<x+w;i++)if((s.getRGB(i,j)>>>24)>0)return true;
        return false;
    }
    static BufferedImage render(BufferedImage src,String path){
        String n=name(path);int hero=Arrays.asList(HEROES).indexOf(n), mob=Arrays.asList(CREATURES).indexOf(n);
        if(hero<0&&mob<0)throw new IllegalArgumentException(path);
        int w=hero>=0?12:CELLS[mob][0],h=hero>=0?15:CELLS[mob][1];
        BufferedImage out=new BufferedImage(src.getWidth()*3,src.getHeight()*3,BufferedImage.TYPE_INT_ARGB);
        if(src.getWidth()<w||src.getHeight()<h)throw new IllegalArgumentException("Invalid atlas: "+path);
        for(int row=0;row<src.getHeight()/h;row++){
            int top=row*h, fh=h;
            // Vault skeleton is a 16px-high row at offset 21, unlike the regular skeleton.
            if(mob==7&&row>0){top=row*16;fh=16;}
            if(top+fh>src.getHeight())break;
            for(int col=0;col<src.getWidth()/w;col++){
                int x=col*w;
                if(!occupied(src,x,top,w,fh))continue;
                java.awt.Graphics2D g=out.createGraphics();
                try{
                    g.setClip(x*3,top*3,w*3,fh*3);
                    g.translate(x*3,top*3);g.scale(w*3/48.0,fh*3/48.0);
                    g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setRenderingHint(java.awt.RenderingHints.KEY_STROKE_CONTROL,java.awt.RenderingHints.VALUE_STROKE_PURE);
                    if(hero>=0) human(g,hero,row,col);
                    else creature(g,mob,row,col);
                } finally {g.dispose();}
            }
        }
        return out;
    }
    private static java.awt.Color c(int rgb){return new java.awt.Color(rgb);}
    private static int mix(int a,int b,double t){
        int r=(int)((a>>16&255)*(1-t)+(b>>16&255)*t),g=(int)((a>>8&255)*(1-t)+(b>>8&255)*t),bl=(int)((a&255)*(1-t)+(b&255)*t);
        return (r<<16)|(g<<8)|bl;
    }
    private static java.awt.geom.Path2D path(double... p){
        java.awt.geom.Path2D.Double q=new java.awt.geom.Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);q.closePath();return q;
    }
    private static void material(java.awt.Graphics2D g,java.awt.Shape s,int base,int hi){
        java.awt.geom.Rectangle2D b=s.getBounds2D();
        g.setPaint(new java.awt.GradientPaint((float)b.getX(),(float)b.getY(),c(hi),(float)(b.getX()+b.getWidth()*.65),(float)(b.getY()+Math.max(1,b.getHeight())),c(base)));
        g.fill(s);g.setColor(c(INK));g.setStroke(new java.awt.BasicStroke(1.6f,1,1));g.draw(s);
    }
    private static void poly(java.awt.Graphics2D g,int base,int hi,double...p){material(g,path(p),base,hi);}
    private static void oval(java.awt.Graphics2D g,double x,double y,double w,double h,int base,int hi){material(g,new java.awt.geom.Ellipse2D.Double(x,y,w,h),base,hi);}
    private static void dot(java.awt.Graphics2D g,double x,double y,double size,int col){g.setColor(c(col));g.fill(new java.awt.geom.Ellipse2D.Double(x-size/2,y-size/2,size,size));}
    private static void line(java.awt.Graphics2D g,double x,double y,double xx,double yy,float width,int col){g.setColor(c(col));g.setStroke(new java.awt.BasicStroke(width,1,1));g.draw(new java.awt.geom.Line2D.Double(x,y,xx,yy));}
    private static void edged(java.awt.Graphics2D g,double x,double y,double xx,double yy,float w,int color){line(g,x,y,xx,yy,w+2,INK);line(g,x,y,xx,yy,w,color);}
    private static void weapon(java.awt.Graphics2D g,int type,double x,double y,boolean swing){
        switch(type){
            case 0: // longsword
                poly(g,STEEL,SILVER,x-2,y-2,x+4,y-20,x+7,y-23,x+7,y-16,x+1,y+1);
                line(g,x-4,y-3,x+4,y,2.4f,GOLD);edged(g,x,y,x-2,y+5,2,LEATHER);break;
            case 1: // crystal staff
                edged(g,x-2,y+12,x+3,y-17,2.7f,LEATHER);
                poly(g,0x457786,0xc0ebe1,x+3,y-23,x+8,y-16,x+3,y-10,x-2,y-16);break;
            case 2: // twin blades
                poly(g,STEEL,SILVER,x-2,y,x+8,y-8,x+6,y-1,x+1,y+3);
                poly(g,STEEL,SILVER,10,30,3,22,6,31,9,34);break;
            case 3: // recurve bow and string
                g.setColor(c(INK));g.setStroke(new java.awt.BasicStroke(4f,1,1));g.draw(new java.awt.geom.QuadCurve2D.Double(x-2,y-17,x+16,y-2,x-2,y+13));
                g.setColor(c(GOLD));g.setStroke(new java.awt.BasicStroke(2.2f,1,1));g.draw(new java.awt.geom.QuadCurve2D.Double(x-2,y-17,x+16,y-2,x-2,y+13));
                line(g,x-2,y-17,x-2,y+13,1.1f,SILVER);
                if(swing)line(g,x-12,y-2,x+12,y-2,1.5f,BONE);break;
            case 4: // narrow rapier
                edged(g,x,y,x+(swing?11:5),y-23,1.8f,SILVER);
                oval(g,x-4,y-4,9,5,GOLD,0xead6a4);break;
            case 5: // reliquary mace
                edged(g,x-2,y+10,x+3,y-12,2.7f,LEATHER);
                poly(g,STEEL,0xb6b8ad,x-3,y-18,x+3,y-22,x+9,y-18,x+9,y-12,x+3,y-8,x-3,y-12);
                line(g,x+3,y-19,x+3,y-11,1.8f,GOLD);line(g,x,y-15,x+6,y-15,1.8f,GOLD);break;
        }
    }
    private static void human(java.awt.Graphics2D g,int role,int tier,int pose){
        int[] fabric={0x763e36,0x3e536b,0x343e4b,0x425d46,0x76504c,0x55516d};
        int cloth=fabric[role], metal=tier==0?LEATHER:tier==1?0x686050:tier==2?0x53626b:tier==3?0x747e83:0x9b865d;
        if(tier>=5)metal=mix(metal,fabric[role],.3);
        boolean attack=pose>=13&&pose<=15, use=pose==16||pose==17, reading=pose>=19, dead=pose>=8&&pose<=12;
        if(dead&&pose>=10){
            g.translate(24,41);g.scale(1,.48);g.rotate(-Math.PI/2);g.translate(-24,-40);
        } else if(dead){g.translate(0,pose==9?8:3);g.rotate(-.16*(pose-7),24,43);}
        int stride=pose>=2&&pose<=7?(int)Math.round(4*Math.sin((pose-2)*Math.PI/3)):0;
        int bob=pose==1?-1:pose>=2&&pose<=7?-Math.abs(stride)/2:pose==18?-4:0;
        g.translate(0,bob);
        // Back cloth, distinctive class silhouettes, articulated boots and coat.
        if(role==1||role==2||role==3||role==5)poly(g,mix(cloth,INK,.25),cloth,16,12,29,12,35,34,29,43,21,38,10,42,12,23);
        edged(g,20,30,17+stride,43,5,metal);edged(g,27,30,30-stride,43,5,mix(metal,INK,.3));
        poly(g,INK,LEATHER,13+stride,40,20+stride,40,22+stride,45,12+stride,45);
        poly(g,INK,LEATHER,27-stride,40,33-stride,40,35-stride,45,26-stride,45);
        poly(g,cloth,mix(cloth,SILVER,.24),14,17,20,13,28,13,34,17,31,33,25,36,17,33);
        poly(g,metal,mix(metal,SILVER,.45),17,18,24,16,31,18,29,28,24,32,19,28);
        if(tier>=2){poly(g,metal,SILVER,12,16,18,13,22,17,18,22,12,21);poly(g,metal,SILVER,29,15,34,15,37,20,31,23);}
        line(g,18,25,29,25,1.1f,mix(metal,SILVER,.5));line(g,17,31,31,31,3,INK);line(g,17,30,31,30,1.2f,LEATHER);dot(g,25,31,3.8,GOLD);
        if(role==3||role==2){line(g,17,16,29,30,2.5f,LEATHER);line(g,18,16,30,30,.8f,GOLD);}
        double hx=attack?(pose==13?32:pose==14?39:34):use?37:reading?29:33;
        double hy=attack?(pose==13?16:pose==14?24:29):use?22:reading?25:29;
        edged(g,31,19,hx,hy,5,metal);edged(g,16,19,11,30,5,cloth);oval(g,hx-2,hy-2,4.5,4.5,0xa18b76,BONE);
        if(role==0&&!reading){poly(g,STEEL,0x8d999a,5,23,12,20,18,24,16,33,11,38,6,33);line(g,11,23,11,34,1.5f,GOLD);line(g,7,28,15,28,1.5f,GOLD);}
        if(reading){poly(g,0x927c54,0xe3cf9d,18,22,25,24,32,22,31,30,25,32,19,30);line(g,25,24,25,31,1,LEATHER);}
        else weapon(g,role,hx,hy,attack);
        // Head, face and headwear deliberately unique for each class.
        if(role==1||role==2||role==3||role==5){
            poly(g,cloth,mix(cloth,SILVER,.3),15,12,17,6,24,1,30,5,34,12,29,19,19,18);
            poly(g,INK,0x333944,20,7,28,7,30,12,26,17,21,15);
            if(role!=2){poly(g,0xb19a83,0xdac6a9,22,9,29,9,29,13,26,16,22,14);}
            if(role==1)poly(g,0xb1b5b1,BONE,22,14,28,14,27,20,24,22);
            if(role==5){line(g,24,3,24,8,1.6f,GOLD);line(g,21,5,27,5,1.3f,GOLD);}
            if(role==2)line(g,21,12,27,12,1.5f,0xc8d7cb);
            if(role==3)line(g,18,8,30,8,1.3f,GOLD);
        } else{
            oval(g,17,3,15,16,0x9e8069,0xd9bfa5);
            if(role==0&&tier>=2){poly(g,metal,SILVER,16,9,18,3,28,2,33,7,32,14,28,15,27,10,19,10);line(g,18,8,30,8,1.4f,INK);}
            else {poly(g,role==0?0x554033:0x352a2a,role==0?0x94734c:0x6a4d42,17,10,17,5,21,2,29,3,32,8,27,7,23,10,21,14);}
            dot(g,28,12,1.6,INK);
            if(role==4){line(g,17,6,31,6,1.8f,GOLD);poly(g,cloth,0xad8574,15,7,9,9,13,4,19,4);}
        }
    }
    private static void corpse(java.awt.Graphics2D g,int base,int p){oval(g,8,35,32,Math.max(3,8-p),INK,base);line(g,12,38,33,38,1.4f,mix(base,SILVER,.35));}
    private static void creature(java.awt.Graphics2D g,int kind,int row,int p){
        int accent=0xc4a077, dark=0x56493f, hi=0x9b8674;
        switch(kind){
            case 0: // rat and albino
                if(row%2==1){dark=0x827a76;hi=0xe0d5c7;accent=0xe1a4a4;}
                if(p>=11){corpse(g,dark,p-11);return;}
                int stretch=p>=2&&p<=5?4:0, stride=p>=6?p%3-1:0;
                g.setColor(c(INK));g.setStroke(new java.awt.BasicStroke(4,1,1));g.draw(new java.awt.geom.QuadCurve2D.Double(14,32,1,30,3,15));
                g.setColor(c(0x9a7165));g.setStroke(new java.awt.BasicStroke(2.2f,1,1));g.draw(new java.awt.geom.QuadCurve2D.Double(14,32,1,30,3,15));
                oval(g,8,19,25+stretch,20,dark,hi);oval(g,25+stretch,19,15,16,dark,hi);
                oval(g,26+stretch,12,8,9,0x825c55,hi);poly(g,dark,hi,33+stretch,26,45,30,36+stretch,35,29,32);
                dot(g,36+stretch,25,2.6,accent);dot(g,44,30,2,INK);
                edged(g,17,33,14+stride*3,41,3,hi);edged(g,29,34,31-stride*3,41,3,hi);
                for(int i=0;i<3;i++)line(g,13+i*5,25-i,18+i*5,22-i,1,mix(dark,hi,.5));break;
            case 1:case 11:case 12:case 13: // canine raiders and specialist equipment
                if(p>=8&&p<=10){corpse(g,0x786952,p-8);return;}
                int gait=p>=4&&p<=7?(p%2==0?3:-3):0;
                int fur=row%2==0?0x877151:0x8c8171, gear=kind==13?0x5c6e71:kind==12?0x7d6950:0x555c60;
                edged(g,20,30,17+gait,43,5,fur);edged(g,28,30,31-gait,43,5,fur);
                poly(g,gear,mix(gear,SILVER,.4),13,18,24,13,35,20,31,34,17,34);
                poly(g,LEATHER,GOLD,15,25,18,19,30,29,28,32);line(g,16,33,32,33,2,GOLD);
                edged(g,31,21,p==3?39:35,p==3?23:31,5,fur);
                edged(g,15,22,10,32,4,fur);
                weapon(g,kind==13?1:kind==12?5:row>=2?3:0,p==3?38:34,p==3?22:31,p==3);
                poly(g,fur,0xb8a181,15,11,16,2,21,9,28,8,32,3,34,15,39,19,32,23,20,19);
                poly(g,0x4f4136,0xb49b7b,27,14,39,18,36,22,27,20);dot(g,32,13,2.7,0xf1ba75);dot(g,38,18,2,INK);break;
            case 2: // articulated armored crustaceans
                if(p>=10){corpse(g,row==2?0x7c5c4d:0x9d5a41,p-10);return;}
                int shell=row==2?0x725952:0x914b38, shellHi=row==2?0xc0a188:0xc98656;
                for(int i=0;i<3;i++){int y=24+i*5;edged(g,15,y,5,y+(p%2==0?5:2),3,shell);edged(g,33,y,43,y+(p%2==0?2:5),3,shell);}
                oval(g,10,14,29,25,shell,shellHi);for(int i=0;i<3;i++)line(g,16+i*7,19,18+i*7,32,1.2f,mix(shell,INK,.4));
                for(int side:new int[]{-1,1}){int x=24+side*15,y=p>=7?9:17;edged(g,24+side*9,24,x,y,5,shell);poly(g,shell,shellHi,x-side*3,y+1,x-side*5,y-7,x,y-5,x+side*2,y-1,x+side*5,y-6,x+side*6,y+1,x,y+7);}
                dot(g,19,14,3,0xe5bb7d);dot(g,29,14,3,0xe5bb7d);break;
            case 3: // coiled serpent
                if(p>=11){corpse(g,0x64735a,p-11);return;}
                int sy=p==1?5:p>=8?3:10;
                g.setColor(c(INK));g.setStroke(new java.awt.BasicStroke(9,1,1));g.draw(new java.awt.geom.CubicCurve2D.Double(8,38,43,43,4,19,27,27));
                g.setColor(c(0x627950));g.setStroke(new java.awt.BasicStroke(6,1,1));g.draw(new java.awt.geom.CubicCurve2D.Double(8,38,43,43,4,19,27,27));
                edged(g,27,27,29,sy+10,7,0x80916a);poly(g,0x4d6345,0xb5b98b,23,sy+5,28,sy,36,sy+2,41,sy+8,34,sy+12,26,sy+12);
                dot(g,35,sy+5,2.8,0xe2be71);if(p==2||p==3)line(g,40,sy+8,46,sy+10,1.4f,0xc38278);
                break;
            case 4:case 6: // slime and abyssal ooze boss
                boolean boss=kind==6;int end=boss?(p>=5&&p<=7?p-5:-1):(p>=5?p-5:-1);
                if(end>=0){corpse(g,boss?0x44404e:0x5c8057,end);return;}
                int ooze=boss?0x302d40:row==1?0x8a7841:0x47755e, gl=boss?0x7b6e91:row==1?0xc4ad6d:0x91b99a;
                int height=20+(p%4)*3;if(boss)height+=4;
                java.awt.geom.Path2D.Double jelly=new java.awt.geom.Path2D.Double();
                jelly.moveTo(4,38);jelly.curveTo(3,23,10,43-height,19,42-height);jelly.curveTo(26,35-height,43,37-height,44,37);jelly.curveTo(34,45,10,46,4,38);jelly.closePath();material(g,jelly,ooze,gl);
                oval(g,12,40-height,8,5,ooze,gl);dot(g,23,31,3,0xe6d6a5);dot(g,32,31,3,0xe6d6a5);
                if(boss){poly(g,0x4d465c,0x8e829b,9,21,7,13,15,18,20,25);poly(g,0x4d465c,0x8e829b,32,23,39,10,40,26);}
                break;
            case 5: // insect swarm, individual bodies instead of one amorphous icon
                if(p>=10){for(int i=0;i<4;i++)dot(g,10+i*8,35+i%2*4,3,0x77794e);return;}
                for(int i=0;i<7;i++){double x=8+(i*13)%31+Math.sin(p+i)*3,y=7+(i*11)%30+Math.cos(p+i)*3;oval(g,x-4,y-3,6,4,0x697b7d,0xb0c3b4);oval(g,x+1,y-4,6,4,0x697b7d,0xb0c3b4);oval(g,x-1,y-1,4,7,0x62563e,GOLD);}
                break;
            case 7: // articulated skeleton and vault variant
                if(p>=10&&p<=13){corpse(g,BONE,p-10);line(g,11,39,24,36,2,BONE);line(g,26,42,39,36,2,BONE);return;}
                int step=p>=4&&p<=9?(p%2==0?3:-3):0;
                for(int k:new int[]{-1,1}){edged(g,24+k*5,29,24+k*7+k*step,42,3,BONE);edged(g,24+k*7,20,24+k*13,29,3,BONE);}
                edged(g,24,16,24,31,3,BONE);
                for(int i=0;i<4;i++){line(g,17+i*.7,19+i*2.7,31-i*.7,19+i*2.7,2.1f,BONE);}
                poly(g,LEATHER,GOLD,16,29,31,29,27,35,20,35);oval(g,16,3,16,16,0xa99c86,BONE);oval(g,18,9,5,4,INK,0x2a3036);oval(g,25,9,5,4,INK,0x2a3036);line(g,20,16,28,16,1.5f,INK);
                if(row>0)poly(g,0x9f9685,BONE,19,15,29,15,27,22,23,25);
                weapon(g,0,36,p>=14?20:30,p>=14);break;
            case 8: // cutpurse and bandit
                if(p>=5&&p<=9){corpse(g,0x63554b,p-5);return;}
                human(g,2,row+1,p>=10?13+(p-10):p>=2?p+1:p);break;
            case 9: // bat, wing membrane actually changes geometry per frame
                if(p>=4){corpse(g,0x504657,p-4);return;}
                int wing=p%2==0?3:24;
                for(int side:new int[]{-1,1}){poly(g,0x4d4156,0x917a89,24,21,24+side*9,10,24+side*20,wing,24+side*18,31,24+side*10,26,24+side*5,36);line(g,24,21,24+side*20,wing,1.5f,0x9c858e);line(g,24+side*9,10,24+side*10,26,1,0x736174);}
                oval(g,18,17,12,17,0x3c3546,0x79697a);poly(g,0x5c5263,0x948091,18,18,18,8,23,15,26,15,30,8,30,18);dot(g,21,21,2.6,0xe3ab80);dot(g,27,21,2.6,0xe3ab80);break;
            case 10: // spider
                if(p>=6){corpse(g,0x675945,p-6);return;}
                for(int i=0;i<4;i++)for(int side:new int[]{-1,1}){int y=17+i*5;double k=24+side*(14+(i%2)), tip=24+side*21;edged(g,24+side*6,y,k,y-5+(p%2)*3,2.7f,0x76664e);edged(g,k,y-5+(p%2)*3,tip,y+5,2.2f,0x8c7960);}
                oval(g,15,7,18,24,0x4e4037,0x8d775c);oval(g,17,25,14,13,0x51483e,0x9c896a);
                poly(g,0x674957,0xa18184,20,11,24,8,29,13,24,22);dot(g,20,31,2,0xe3b486);dot(g,27,31,2,0xe3b486);break;
            default: throw new IllegalArgumentException("unknown creature");
        }
    }
}
