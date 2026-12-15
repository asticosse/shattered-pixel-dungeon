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

    static BufferedImage combined(BufferedImage lit,BufferedImage remembered){
        validate(lit);validate(remembered);
        BufferedImage result=new BufferedImage(SIZE,SIZE*2,BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g=result.createGraphics();
        g.drawImage(lit,0,0,null);g.drawImage(remembered,0,SIZE,null);g.dispose();
        return result;
    }

    // Submerged stone, green-grey depths and sparse periodic reflection bands.
    static BufferedImage sewerWater(BufferedImage lit){
        validate(lit);
        int n=256;
        BufferedImage image=new BufferedImage(n,n,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<n;y++)for(int x=0;x<n;x++){
            double u=2*Math.PI*x/(n-1),v=2*Math.PI*y/(n-1);
            int source=lit.getRGB(x*2+(x==n-1?1:0),y*2+(y==n-1?1:0));
            double grain=(((source>>>16)&255)+2*((source>>>8)&255)+(source&255))/4.0-128;
            double depth=Math.sin(u+Math.sin(v))*Math.cos(v*2)+.55*Math.cos(u*2-v*3);
            double wave=Math.sin(v*9+1.4*Math.sin(u*2)+.7*Math.sin(u*5+v));
            double glint=Math.pow(Math.max(0,wave),16)*Math.pow(Math.max(0,Math.sin(u*3+v*2)),4);
            double value=depth*7+grain*.19+glint*39;
            int r=(int)Math.round(20+value*.64),g=(int)Math.round(55+value),b=(int)Math.round(49+value*.88);
            image.setRGB(x,y,0xff000000|(Math.max(0,Math.min(255,r))<<16)|(Math.max(0,Math.min(255,g))<<8)|Math.max(0,Math.min(255,b)));
        }
        // Copy joints exactly (the trigonometric surface is periodic).
        for(int i=0;i<n;i++){image.setRGB(n-1,i,image.getRGB(0,i));image.setRGB(i,n-1,image.getRGB(i,0));}
        image.setRGB(n-1,n-1,image.getRGB(0,0));
        return image;
    }

    public static void main(String[] args) throws IOException {
        if(args.length!=2)throw new IllegalArgumentException("source assets, generated assets");
        BufferedImage lit=seamless(ImageIO.read(new File(args[0],"abyss/v4/regions.jpg")));
        File output=new File(args[1],"abyss/v4");
        if(!output.isDirectory()&&!output.mkdirs())throw new IOException("Cannot create "+output);
        BufferedImage remembered=memory(lit);
        if(!ImageIO.write(lit,"png",new File(output,"regions-seamless.png")) ||
           !ImageIO.write(remembered,"png",new File(output,"regions-memory.png")) ||
           !ImageIO.write(combined(lit,remembered),"png",new File(output,"regions-floor.png")) ||
           !ImageIO.write(sewerWater(lit),"png",new File(output,"sewers-water.png")))
            throw new IOException("PNG encoder unavailable");
        for(boolean cave : new boolean[]{false,true}) {
            String name=cave?"caves-relief.png":"sewers-relief.png";
            if(!ImageIO.write(RegionalReliefArt.render(lit,cave),"png",new File(output,name)))
                throw new IOException("Cannot encode "+name);
        }
        System.out.println("RegionalFloorArt: two periodic floors and two sculpted relief atlases");
    }
}

/** New architectural modules, independent of the historical 16px wall art. */
final class RegionalReliefArt {
    static final int S=96, COLS=8, ROWS=18;
    private static int clamp(int x) {return Math.max(0,Math.min(255,x));}
    private static int mix(int a,int b,double t) {
        int c=0;
        for(int s=0;s<24;s+=8)c|=clamp((int)Math.round(((a>>>s)&255)*(1-t)+((b>>>s)&255)*t))<<s;
        return c;
    }
    private static int material(BufferedImage source,boolean cave,int x,int y,int base,double weight) {
        int c=source.getRGB((cave?512:0)+Math.floorMod(x,512),Math.floorMod(y,512));
        return mix(base,c,weight);
    }
    private static java.awt.Graphics2D pen(BufferedImage image) {
        java.awt.Graphics2D g=image.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g;
    }
    private static void stroke(java.awt.Graphics2D g,java.awt.Shape p,int rgb,float width) {
        g.setStroke(new java.awt.BasicStroke(width,java.awt.BasicStroke.CAP_ROUND,java.awt.BasicStroke.JOIN_ROUND));
        g.setColor(new java.awt.Color(rgb,true));g.draw(p);
    }
    private static java.awt.geom.Path2D arch(int w,boolean cave,int family) {
        java.awt.geom.Path2D p=new java.awt.geom.Path2D.Double();
        p.moveTo(12,86);
        if(family==1 && cave) {
            p.curveTo(w*.10,58,w*.18,17,w*.38,22);
            p.curveTo(w*.48,22,w*.47,4,w*.63,15);
            p.curveTo(w*.79,22,w*.91,48,w-12,86);
        } else if(family==1) {
            p.lineTo(12,61);
            p.curveTo(w*.12,38,w*.31,29,w*.49,9);
            p.curveTo(w*.64,27,w*.91,34,w-12,59);
            p.lineTo(w-12,86);
        } else if(cave) {
            p.curveTo(w*.08,45,w*.22,23,w*.51,12);
            p.curveTo(w*.70,21,w*.93,42,w-12,86);
        } else {
            p.lineTo(12,51);
            p.curveTo(12,10,w-12,10,w-12,51);
            p.lineTo(w-12,86);
        }
        return p;
    }
    private static void root(java.awt.Graphics2D g,java.util.Random r,double x,double y,
                             double angle,double length,int level) {
        if(level==0 || length<3)return;
        double nx=x+Math.cos(angle)*length,ny=y+Math.sin(angle)*length;
        java.awt.geom.Path2D p=new java.awt.geom.Path2D.Double();p.moveTo(x,y);
        p.quadTo((x+nx)/2+r.nextGaussian()*4,(y+ny)/2+r.nextGaussian()*3,nx,ny);
        stroke(g,p,0xdf252c23,level*1.6f);stroke(g,p,0xdd8a8864,level*.68f);
        root(g,r,nx,ny,angle+r.nextGaussian()*.36,length*.78,level-1);
        root(g,r,nx,ny,angle+(r.nextBoolean()?1:-1)*.86,length*.62,level-1);
    }
    private static BufferedImage bay(BufferedImage source,boolean cave,int n,int family) {
        int w=n*S;
        BufferedImage b=new BufferedImage(w,S,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<S;y++)for(int x=0;x<w;x++){
            int base=cave?0x29323a:0x22352f;
            int c=material(source,cave,x+29*n+family*143,y+109+family*71,base,.38);
            double shade=.20+.38*Math.sin(Math.PI*y/S);
            if(y>82)shade=.10;
            c=mix(c,0x101719,shade);
            b.setRGB(x,y,0xff000000|c);
        }
        java.awt.Graphics2D g=pen(b);
        java.util.Random r=new java.util.Random((cave?811:419)+n*31+family*997);
        java.awt.geom.Path2D opening=arch(w,cave,family);
        java.awt.geom.Path2D voidShape=(java.awt.geom.Path2D)opening.clone();
        voidShape.lineTo(w-12,93);voidShape.lineTo(12,93);voidShape.closePath();
        g.setPaint(new java.awt.GradientPaint(0,10,new java.awt.Color(cave?0x1d303d:0x122923),0,94,new java.awt.Color(0x101817)));
        g.fill(voidShape);
        java.awt.Shape old=g.getClip();g.clip(voidShape);
        if(cave) {
            // Irregular descending mineral teeth, narrow glints and a black recess.
            for(int j=0;j<w/7;j++){
                int x=r.nextInt(w),len=18+r.nextInt(50),bw=3+r.nextInt(8);
                java.awt.geom.Path2D tooth=new java.awt.geom.Path2D.Double();
                tooth.moveTo(x-bw,12);tooth.lineTo(x+bw,12);tooth.lineTo(x+r.nextInt(5)-2,len);tooth.closePath();
                g.setColor(new java.awt.Color(0xff3f4b52,true));g.fill(tooth);
                stroke(g,tooth,0x805f7071,.7f);
            }
            for(int j=0;j<w/16;j++){
                int x=4+r.nextInt(w-8),y=58+r.nextInt(22);
                java.awt.geom.Path2D quartz=new java.awt.geom.Path2D.Double();
                quartz.moveTo(x-3,y+10);quartz.lineTo(x-5,y+1);quartz.lineTo(x,y-8);quartz.lineTo(x+4,y);quartz.lineTo(x+2,y+10);quartz.closePath();
                g.setColor(new java.awt.Color(0xff5d747b,true));g.fill(quartz);stroke(g,quartz,0xe29bb4b2,.8f);
            }
        } else {
            // Recessed canal: narrow reflected lines, masonry at different depths.
            for(int j=0;j<w/10;j++){
                int x=r.nextInt(w),y=39+r.nextInt(50),len=4+r.nextInt(13);
                stroke(g,new java.awt.geom.Line2D.Double(x,y,x+len,y),0x554f8a78,1);
            }
            for(int j=1;j<w/18;j++){
                int x=j*18;
                stroke(g,new java.awt.geom.Line2D.Double(x,30,x,78),0x50374539,2);
            }
        }
        g.setClip(old);
        // Arch spans are drawn as complete pieces then cut into 1/2/3 logical cells.
        stroke(g,opening,0xff151b1c,cave?19:18);
        stroke(g,opening,cave?0xff827b68:0xff7f8570,cave?14:13);
        stroke(g,opening,cave?0xffb7aa8d:0xffb3af8c,cave?8:7);
        // Texture the carved material itself, not just its background.
        BufferedImage stone=new BufferedImage(96,96,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<96;y++)for(int x=0;x<96;x++){
            int base=cave?0xc2a98a:0xc2c0a1;
            stone.setRGB(x,y,material(source,cave,x+91+family*153,y+217,base,.55));
        }
        g.setPaint(new java.awt.TexturePaint(stone,new java.awt.Rectangle(0,0,96,96)));
        g.fill(new java.awt.BasicStroke(cave?8:7,java.awt.BasicStroke.CAP_ROUND,java.awt.BasicStroke.JOIN_ROUND).createStrokedShape(opening));
        stroke(g,opening,cave?0xb7e0cba6:0xb7d8d2ac,1.3f);
        // Hatching follows the curve rather than a rectangular tile outline.
        java.awt.geom.PathIterator it=opening.getPathIterator(null,.6);
        double[] xy=new double[6];double px=0,py=0;
        double distance=0;
        while(!it.isDone()){
            int k=it.currentSegment(xy);
            if(k==java.awt.geom.PathIterator.SEG_MOVETO){px=xy[0];py=xy[1];}
            else if(k==java.awt.geom.PathIterator.SEG_LINETO){
                double dx=xy[0]-px,dy=xy[1]-py,len=Math.hypot(dx,dy);
                if(len>0){
                    for(double t=8-distance;t<=len;t+=8){
                        double x=px+dx*t/len,y=py+dy*t/len;
                        stroke(g,new java.awt.geom.Line2D.Double(x-dy*5/len,y+dx*5/len,x+dy*5/len,y-dx*5/len),0xa63c372c,.85f);
                    }
                    distance=(distance+len)%8;
                }
                px=xy[0];py=xy[1];
            }
            it.next();
        }
        if(!cave){
            for(int x:new int[]{7,w-7,w/3})root(g,r,x,6,Math.PI*.47,family==1?22:17,5);
            if(family==1)for(int x=w/6;x<w;x+=Math.max(14,w/5)){
                root(g,r,x,10,Math.PI*.53,26,4);
                stroke(g,new java.awt.geom.Line2D.Double(x+2,28,x+1,60),0x807d9b78,1.1f);
            }
            for(int j=0;j<w/12;j++){
                int x=r.nextInt(w),y=4+r.nextInt(18);
                g.setColor(new java.awt.Color(0xb6758760,true));g.fillOval(x,y,3+r.nextInt(4),2);
            }
        } else {
            // Bone-like ribs taper into the arch, with rust-coloured concretions.
            for(int x=10;x<w-5;x+=22){
                int y=8+r.nextInt(11),len=12+r.nextInt(18);
                java.awt.geom.Path2D rib=new java.awt.geom.Path2D.Double();
                rib.moveTo(x-4,y);rib.quadTo(x+7,y+len*.5,x+2,y+len);
                stroke(g,rib,0xff343437,8);
                stroke(g,rib,0xffa4967a,5);stroke(g,rib,0xffd6c6a5,1.3f);
                g.setColor(new java.awt.Color(0xb58d5036,true));g.fillOval(x-5,y+1,7,5);
            }
            if(family==1)for(int x=17;x<w-10;x+=31){
                int y=54+r.nextInt(13),ww=12+r.nextInt(11);
                stroke(g,new java.awt.geom.Line2D.Double(x,y,x-1,y+17),0xff8a7960,3.8f);
                java.awt.geom.Ellipse2D cap=new java.awt.geom.Ellipse2D.Double(x-ww/2.0,y-5,ww,9);
                g.setPaint(new java.awt.GradientPaint(0,y-6,new java.awt.Color(0xd19a6c),0,y+6,new java.awt.Color(0x51332a)));
                g.fill(cap);stroke(g,cap,0xffd6ac80,.8f);
                stroke(g,new java.awt.geom.Line2D.Double(x-ww*.3,y,x+ww*.3,y),0x777e4932,1.1f);
            }
        }
        // Continuous sill and a thin contact shadow. Native wall cell remains solid.
        g.setPaint(new java.awt.GradientPaint(0,84,new java.awt.Color(cave?0x978c78:0x8e967c),0,95,new java.awt.Color(0x202827)));
        g.fillRect(0,84,w,12);
        stroke(g,new java.awt.geom.Line2D.Double(0,85,w,85),cave?0xffcbb996:0xffc5c7a2,1.2f);
        g.dispose();
        return b;
    }
    private static double distance(int x,int y,int mask) {
        boolean east=x>=S/2,south=y>=S/2;
        int a=east?S-1-x:x,b=south?S-1-y:y;
        boolean v=(mask&(east?2:8))!=0,h=(mask&(south?4:1))!=0;
        boolean corner=(mask&(south?(east?32:64):(east?16:128)))!=0;
        if(v&&h){
            double radius=24;
            return a<radius&&b<radius?radius-Math.hypot(radius-a,radius-b):Math.min(a,b);
        }
        if(v||h)return v?a:b;
        return corner?Math.hypot(a,b):1000;
    }
    private static void rim(BufferedImage atlas,BufferedImage source,boolean cave,int id,int mask,boolean wet) {
        int ox=(id%COLS)*S,oy=(id/COLS)*S;
        for(int y=0;y<S;y++)for(int x=0;x<S;x++){
            double d=distance(x,y,mask);
            // End before the center even on corners; keep objects and paths readable.
            if(d>=13)continue;
            double n=Math.sin(x*.31+y*.14)*.9+Math.sin(y*.39-x*.18)*.7;
            d+=n;
            int c,alpha=255;
            if(d<2)c=cave?0x33343a:0x303d33;
            else if(d<5)c=material(source,cave,x+181,y+97,cave?0x8f826c:0x879378,.45);
            else if(d<6.4)c=cave?0xc0ad8e:0xc2c5a1;
            else if(d<9)c=material(source,cave,x+181,y+97,cave?0x605a50:0x65705c,.45);
            else if(wet&&d<11)c=cave?0x639199:0x7dafa0;
            else {c=cave?0x131e29:0x152a23;alpha=(int)Math.max(0,Math.min(115,115*(13-d)/4));}
            atlas.setRGB(ox+x,oy+y,(alpha<<24)|c);
        }
    }
    // Front faces descend into non-walkable chasm cells, never onto the path.
    private static BufferedImage cliff(BufferedImage source,boolean cave,int mask) {
        BufferedImage b=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        if((mask&1)!=0) {
            for(int y=0;y<74;y++)for(int x=0;x<S;x++){
                double height=65+4*Math.sin(x*2*Math.PI/(S-1))+3*Math.sin(x*6*Math.PI/(S-1));
                if(y>=height)continue;
                double shade=.20+.58*y/height;
                int rgb=material(source,cave,x+177,y+287,cave?0x927c62:0x929783,.48);
                rgb=mix(rgb,cave?0x171b23:0x101e1c,shade);
                int alpha=(int)Math.min(255,Math.max(0,255*(height-y)/15));
                b.setRGB(x,y,(alpha<<24)|rgb);
            }
        }
        java.awt.Graphics2D g=pen(b);
        if((mask&1)!=0){
            // Two recessed arches sit below the top ledge. Dark openings remain abyss.
            for(int i=0;i<2;i++){
                double x=i*48+6;
                java.awt.geom.Path2D p=new java.awt.geom.Path2D.Double();
                p.moveTo(x,58);p.lineTo(x,29);
                if(cave){
                    p.curveTo(x+2,20,x+10,18,x+18,10);
                    p.curveTo(x+25,20,x+34,21,x+36,30);
                } else p.curveTo(x,10,x+36,10,x+36,29);
                p.lineTo(x+36,58);
                java.awt.geom.Path2D opening=(java.awt.geom.Path2D)p.clone();
                opening.closePath();
                g.setPaint(new java.awt.GradientPaint(0,12,new java.awt.Color(cave?0x29242a:0x1b342d),0,59,new java.awt.Color(cave?0x0d141c:0x101a18)));
                g.fill(opening);
                stroke(g,p,0xcb242a28,8);
                stroke(g,p,cave?0xb5b49b77:0xb5b4b28e,5);
                stroke(g,p,cave?0xa9d2b88f:0xa9d0ceab,1.4f);
                for(int y=31;y<55;y+=8)stroke(g,new java.awt.geom.Line2D.Double(x-2,y,x+2,y),0x7d352f29,.8f);
            }
            java.util.Random random=new java.util.Random(cave?149:723);
            for(int x:new int[]{7,32,55,80}){
                if(cave) {
                    int len=15+random.nextInt(18);
                    java.awt.geom.Path2D t=new java.awt.geom.Path2D.Double();
                    t.moveTo(x-3,6);t.quadTo(x+2,12,x+1,len);t.lineTo(x+6,5);t.closePath();
                    g.setColor(new java.awt.Color(0xd2a58c6d,true));g.fill(t);
                    stroke(g,t,0xb6dcc39b,.8f);
                } else root(g,random,x,5,Math.PI*.50,16,4);
            }
            g.setPaint(new java.awt.GradientPaint(0,0,new java.awt.Color(cave?0xc2af8b:0xc2c3a0),0,9,new java.awt.Color(cave?0x55493f:0x4e5e4d)));
            g.fillRect(0,0,S,9);
            stroke(g,new java.awt.geom.Line2D.Double(0,1,S,1),cave?0xffd0b998:0xffd3d0ad,1.2f);
        }
        // Side faces remain narrow and the bottom bank is a backlit edge, not a platform.
        for(int side:new int[]{2,8})if((mask&side)!=0){
            boolean east=side==2;
            for(int y=0;y<S;y++)for(int u=0;u<19;u++){
                int x=east?S-1-u:u;
                if((mask&1)!=0&&y<9)continue;
                double t=u/19.0;
                int c=material(source,cave,x+215,y+61,cave?0x82775f:0x79836a,.48);
                c=mix(c,cave?0x101823:0x14251f,t*.7);
                int alpha=u<5?255:(int)(170*(1-t));
                g.setColor(new java.awt.Color((alpha<<24)|c,true));g.fillRect(x,y,1,1);
            }
            int x=east?S-4:3;
            stroke(g,new java.awt.geom.Line2D.Double(x,0,x,S),cave?0xb4c7aa82:0xb4bdc39d,1.3f);
        }
        if((mask&4)!=0){
            for(int y=0;y<12;y++){
                int yy=S-1-y;
                int alpha=y<4?255:Math.max(0,150-17*y);
                for(int x=0;x<S;x++){
                    int c=material(source,cave,x+43,yy+191,cave?0x7d6a53:0x718069,.45);
                    g.setColor(new java.awt.Color((alpha<<24)|c,true));g.fillRect(x,yy,1,1);
                }
            }
            stroke(g,new java.awt.geom.Line2D.Double(0,S-2,S,S-2),cave?0xbac7aa82:0xbabdc39d,1.3f);
        }
        g.dispose();
        return b;
    }
    // Bone balustrades follow the existing walkable deck; leave the central
    // corridor and its interactable objects entirely to the native renderer.
    private static BufferedImage bridge(BufferedImage source,int family,boolean vertical) {
        BufferedImage b=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        // Pixel-exact joint cross-section, shared by both variants.
        for(int x=0;x<S;x++){
            double t=x/(double)(S-1),envelope=Math.pow(Math.sin(Math.PI*t),2);
            for(int side=0;side<2;side++){
                double centre=side==0?10:85;
                centre+=envelope*(side==0?1:-1)*(2.2*Math.sin(2*Math.PI*t+family)+1.4*Math.sin(5*Math.PI*t));
                for(int y=0;y<S;y++){
                    double d=Math.abs(y-centre);
                    if(d>=9)continue;
                    int c;
                    int shade=material(source,true,x+69+family*91,y+301,0xb9a686,.35);
                    int joint=side==0?0xb5a180:0x9b896e;
                    c=mix(joint,shade,envelope);
                    c=mix(c,0x211c1e,Math.min(.78,Math.max(0,(d-2)/7)));
                    if(d<1.6)c=mix(c,0xe2cdaa,.72);
                    int alpha=d<6?255:(int)(160*(9-d)/3);
                    b.setRGB(x,y,(alpha<<24)|c);
                }
            }
        }
        java.awt.Graphics2D g=pen(b);
        java.util.Random rng=new java.util.Random(712+family*13);
        for(int x=15;x<=81;x+=22)for(int side=0;side<2;side++){
            int y=side==0?10:85,dy=side==0?1:-1;
            double offset=rng.nextInt(7)-3;
            java.awt.geom.Path2D p=new java.awt.geom.Path2D.Double();
            p.moveTo(x-3,y);p.curveTo(x+2,y+dy*3,x+offset,y+dy*10,x+offset+3,y+dy*15);
            stroke(g,p,0xff3a302a,8.5f);
            stroke(g,p,0xffc7b18b,5.5f);
            stroke(g,p,0xdbe7d1aa,1.3f);
            g.setColor(new java.awt.Color(0xff9a825f,true));
            g.fillOval(x-5,y-4,9,8);
            stroke(g,new java.awt.geom.Ellipse2D.Double(x-4,y-3,7,6),0xf5dfc19b,1);
        }
        // Sparse engraved cross-joints, confined to the outer 24 px.
        for(int x=28;x<85;x+=24)for(int side=0;side<2;side++){
            int y=side==0?20:75;
            stroke(g,new java.awt.geom.Line2D.Double(x-4,y,x+2,y+(side==0?3:-3)),0x6d5f4c38,1);
        }
        g.dispose();
        if(!vertical)return b;
        BufferedImage rotated=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<S;y++)for(int x=0;x<S;x++)rotated.setRGB(S-1-y,x,b.getRGB(x,y));
        return rotated;
    }

    // Side and rear banks: carved rock occupies only the original solid wall cell.
    // Continuous contour endpoints and rough interior give a non-square silhouette.
    private static BufferedImage sideWall(BufferedImage source,boolean cave,int mask) {
        BufferedImage b=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<S;y++)for(int x=0;x<S;x++){
            double d=200;
            if((mask&1)!=0)d=Math.min(d,y);
            if((mask&2)!=0)d=Math.min(d,S-1-x);
            if((mask&4)!=0)d=Math.min(d,x);
            double bend=2.2*Math.sin(x*.17+y*.09)+1.4*Math.sin(x*.29-y*.21);
            double q=d+bend;
            int base=cave?0x353942:0x303b34;
            int rgb=material(source,cave,x+91+mask*17,y+233,base,.46);
            double shadow=.56*Math.min(1,Math.max(0,(q-13)/38));
            rgb=mix(rgb,0x15191b,shadow);
            if(q<3)rgb=mix(rgb,0x252922,.63);
            else if(q<6)rgb=mix(rgb,cave?0xc0ad8e:0xb8bb99,.78);
            else if(q<15)rgb=mix(rgb,cave?0x786952:0x78836a,.35);
            b.setRGB(x,y,0xff000000|rgb);
        }
        java.awt.Graphics2D g=pen(b);
        java.util.Random rng=new java.util.Random(891+mask*37+(cave?17:0));
        for(int i=0;i<30;i++){
            int x=4+rng.nextInt(88),y=4+rng.nextInt(88);
            boolean near=((mask&1)!=0&&y<29)||((mask&2)!=0&&x>66)||((mask&4)!=0&&x<29);
            if(!near)continue;
            double len=4+rng.nextInt(12);
            stroke(g,new java.awt.geom.Line2D.Double(x,y,x+len*.6,y+len),0x743c392f,.8f);
        }
        // Exposed edges carry carved ribs in caves and masonry joints in sewers.
        for(int side:new int[]{1,2,4})if((mask&side)!=0){
            java.awt.geom.AffineTransform old=g.getTransform();
            if(side==2){g.translate(S,0);g.rotate(Math.PI/2);}
            if(side==4){g.translate(0,S);g.rotate(-Math.PI/2);}
            for(int x=13;x<90;x+=22){
                if(cave){
                    java.awt.geom.Path2D p=new java.awt.geom.Path2D.Double();
                    p.moveTo(x-3,7);p.curveTo(x+7,16,x+6,25,x-2,36);
                    stroke(g,p,0xff29282a,9);
                    stroke(g,p,0xff9a886b,5);
                    stroke(g,p,0xbfd9c39d,1.3f);
                } else {
                    stroke(g,new java.awt.geom.Line2D.Double(x,5,x-3,21),0xff384236,2.1f);
                    if(x%2==1)root(g,rng,x,12,Math.PI*.52,12,3);
                }
            }
            g.setTransform(old);
        }
        g.dispose();
        return b;
    }

    // Hand-worked boards with a low-contrast grain, dark iron joints and damp moss.
    // The variants share identical edge sections along their longitudinal axis.
    private static BufferedImage timber(BufferedImage source,int family,boolean vertical){
        BufferedImage b=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        for(int x=0;x<S;x++)for(int y=0;y<S;y++){
            double t=x/(double)(S-1),env=Math.pow(Math.sin(Math.PI*t),2);
            double q=y+env*1.8*Math.sin(x*.11+family);
            int board=Math.min(3,Math.max(0,(int)(q/24)));
            double seam=Math.min(Math.abs(q-board*24),Math.abs((board+1)*24-q));
            int[] colors={0x8c795b,0x776b50,0x8c7758,0x6f674f};
            int base=colors[board];
            double grain=Math.sin(y*.95+env*2.3*Math.sin(x*.087+family))*.09;
            int painted=material(source,false,x+169+family*73,y+127,base,.30);
            int c=mix(base,painted,env);
            c=mix(c,0x322e28,Math.max(0,.15+grain+Math.max(0,3-seam)*.17));
            if(seam<.8)c=mix(c,0x332c23,.7);
            else if(seam<2.1)c=mix(c,0xb8a17a,.36);
            if(y<5||y>=S-5)c=mix(c,0x343d30,.34);
            b.setRGB(x,y,0xff000000|c);
        }
        java.awt.Graphics2D g=pen(b);
        java.util.Random rng=new java.util.Random(971+family);
        for(int y=12;y<96;y+=24)for(int x:new int[]{7,88}){
            g.setColor(new java.awt.Color(0xff3d3b31,true));g.fillOval(x-2,y-2,5,5);
            g.setColor(new java.awt.Color(0xffab9b78,true));g.fillOval(x-1,y-2,2,2);
        }
        for(int i=0;i<24;i++){
            int x=14+rng.nextInt(64),y=4+rng.nextInt(88),len=3+rng.nextInt(12);
            stroke(g,new java.awt.geom.Line2D.Double(x,y,Math.min(82,x+len),y+.7),0x6e45392b,.9f);
        }
        g.dispose();
        // Keep the cross-section identical at both longitudinal ends.
        for(int y=0;y<S;y++)b.setRGB(S-1,y,b.getRGB(0,y));
        if(!vertical)return b;
        BufferedImage rotated=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<S;y++)for(int x=0;x<S;x++)rotated.setRGB(S-1-y,x,b.getRGB(x,y));
        return rotated;
    }

    static BufferedImage render(BufferedImage source,boolean cave) {
        BufferedImage a=new BufferedImage(COLS*S,ROWS*S,BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g=pen(a);
        for(int family=0;family<2;family++)for(int n=1;n<=3;n++){
            int start=family*6+(n==3?0:n==2?3:5);
            BufferedImage whole=bay(source,cave,n,family);
            for(int j=0;j<n;j++){
                int id=start+j,x=id%COLS*S,y=id/COLS*S;
                g.drawImage(whole,x,y,x+S,y+S,j*S,0,(j+1)*S,S,null);
            }
        }
        if(cave)for(int id=12;id<=15;id++)
            g.drawImage(bridge(source,id%2,id>=14),id%COLS*S,id/COLS*S,null);
        g.dispose();
        int next=48;
        for(int bits=1;bits<256;bits++){
            int sides=bits&15,corners=bits>>4;
            if((corners&(sides|(sides>>1)|((sides&1)<<3)))!=0)continue;
            int id=bits<16?16+bits:next++;
            rim(a,source,cave,id,bits,true);
            rim(a,source,cave,id<32?id+16:id+32,bits,false);
        }
        if(next!=79)throw new IllegalStateException("coast index contract changed");
        g=pen(a);
        for(int mask=1;mask<16;mask++){
            int id=112+mask;
            g.drawImage(cliff(source,cave,mask),id%COLS*S,id/COLS*S,null);
        }
        for(int mask=1;mask<8;mask++){
            int id=128+mask;
            g.drawImage(sideWall(source,cave,mask),id%COLS*S,id/COLS*S,null);
        }
        if(!cave)for(int id=136;id<=139;id++)
            g.drawImage(timber(source,id%2,id>=138),id%COLS*S,id/COLS*S,null);
        g.dispose();
        return a;
    }
}
