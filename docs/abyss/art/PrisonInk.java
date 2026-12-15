// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Compile transparent relief, shoreline masks and a small HUD medallion. */
public class PrisonInk {
    static final int S = 128;
    static Graphics2D pen(BufferedImage b) {
        Graphics2D g=b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g;
    }
    // Each quadrant uses its nearest two banks, or one isolated diagonal.
    static void coast(BufferedImage atlas, int id, int mask) {
        for(int y=0;y<S;y++) for(int x=0;x<S;x++){
            boolean east=x>=64, south=y>=64;
            int a=east?127-x:x, b=south?127-y:y;
            boolean v=(mask & (east?2:8))!=0, h=(mask & (south?4:1))!=0;
            boolean corner=(mask & (south?(east?32:64):(east?16:128)))!=0;
            double d;
            if(v && h){
                // Quarter circle joins two straight sections tangentially.
                d=a<46 && b<46 ? 46-Math.hypot(46-a,46-b) : Math.min(a,b);
            } else if(v || h) d=v?a:b;
            else if(corner) d=Math.hypot(a,b);
            else continue;
            double ripple=Math.sin(a*.12)*Math.sin(b*.12)*2+Math.sin(a*.33)*Math.sin(b*.33);
            d+=ripple;
            int c=d<8?0xff77716b:d<10?0xff6d5f56:d<12?0xff392f2a:
                  d<14?0xd4e7dfc8:d<16?0x94161d1b:d<22?0x45111816:
                  d<23 && ripple>0?0x869ec8b9:0;
            if(d<8 && ((x*37+y*53)%17)<3)c=0xff817b78;
            atlas.setRGB(id%8*S+x,id/8*S+y,c);
        }
    }
    static void thresholds(Graphics2D g,int id) {
        if(id<=7){
            g.setColor(new Color(0x797371));g.fillRect(0,0,S,S);
            g.setPaint(new GradientPaint(0,0,new Color(0x211c1a),0,S,new Color(0x998473)));
            g.fillRoundRect(4,4,120,120,32,32);
            g.setColor(new Color(0xdac193));g.setStroke(new BasicStroke(3));
            g.drawRoundRect(6,6,116,116,30,30);
            for(int j=0;j<8;j++){
                int k=id==6?j:7-j,y=16+j*12,x=18+k*3;
                g.setPaint(new GradientPaint(0,y,new Color(0xffdfbd),0,y+11,new Color(0x382d28)));
                g.fillRect(x,y,128-2*x,11);
                g.setColor(new Color(0,0,0,k*27));g.fillRect(x,y,128-2*x,12);
            }
            int dy=id==6?1:-1;
            g.setStroke(new BasicStroke(10,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int pass=0;pass<2;pass++){
                g.setColor(pass==0?new Color(0x291f16):new Color(0xffdb94));
                if(pass==1) g.setStroke(new BasicStroke(4));
                g.drawLine(64,64-17*dy,64,64+17*dy);
                g.drawPolyline(new int[]{51,64,77},new int[]{64+4*dy,64+17*dy,64+4*dy},3);
            }
            return;
        }
        // Keep the native leaf, lock and orientation visible.
        for(int side=0;side<2;side++){
            g.setColor(new Color(0x992d211e,true));g.fillRoundRect(1,5,11,118,6,6);
            g.setColor(new Color(id==10?0xffbd63:id==9?0xafa692:0xd9bf90));
            g.drawLine(5,9,5,119);
            for(int y:new int[]{15,64,113}) g.fillPolygon(new int[]{2,6,10,6},new int[]{y,y-6,y,y+6},4);
            g.translate(128,0);g.scale(-1,1);
        }
    }
    // Carved moulding follows the contour of accessible floor, including diagonal contacts.
    static void ledge(BufferedImage atlas, int id, int mask) {
        for(int y=0;y<S;y++) for(int x=0;x<S;x++){
            boolean east=x>=64, south=y>=64;
            int a=east?127-x:x, b=south?127-y:y;
            boolean v=(mask & (east?2:8))!=0, h=(mask & (south?4:1))!=0;
            boolean corner=(mask & (south?(east?32:64):(east?16:128)))!=0;
            double d;
            if(v && h && a<52 && b<52) d=52-Math.hypot(52-a,52-b);
            else if(v && h) d=Math.min(a,b);
            else if(v || h) d=v?a:b;
            else if(corner) d=Math.hypot(a,b);
            else continue;
            int c;
            if(d<1)c=0xff171419;
            else if(d<4)c=0xff484147;
            else if(d<5)c=0xffc7aa7b;
            else if(d<10)c=0xff302c2e;
            else if(d<12)c=0xff896745;
            else if(d<14)c=0xffd5ac71;
            else if(d<17)c=0xff392f2a;
            else if(d<20)c=0x9c140e0c;
            else if(d<54)c=((int)((54-d)*3)<<24)|0x17121b;
            else continue;
            atlas.setRGB(id%8*S+x,id/8*S+y,c);
        }
        if((mask&1)!=0){
            Graphics2D g=pen(atlas);
            int x=id%8*S,y=id/8*S;
            g.setPaint(new RadialGradientPaint(x+64,y+12,62,
                new float[]{0f,0.42f,1f},new Color[]{new Color(0x74ffa335,true),
                new Color(0x40ff8525,true),new Color(0x00ff8422,true)}));
            g.fillRect(x,y,S,S);
            g.dispose();
        }
    }

    static void memory(File in, File out) throws Exception {
        BufferedImage floor=ImageIO.read(new File(in,"floor.jpg"));
        BufferedImage dim=new BufferedImage(704,704,BufferedImage.TYPE_INT_RGB);
        if(floor.getWidth()!=704 || floor.getHeight()!=704)throw new IllegalStateException();
        for(int y=0;y<704;y++) for(int x=0;x<704;x++){
            int rgb=floor.getRGB(x,y);
            int l=(54*((rgb>>16)&255)+183*((rgb>>8)&255)+19*(rgb&255))>>8;
            dim.setRGB(x,y,((l*62/100)<<16)|((l*67/100)<<8)|(l*73/100));
        }
        ImageIO.write(dim,"jpg",new File(out,"memory.jpg"));
    }
    // The alternate bands share the same wall topology. The left and right
    // thirds form a double arch, the centre is reserved for triples.
    static void variant(Graphics2D g, BufferedImage source, int row, int first){
        for(int i=0;i<6;i++){
            int id=first+i, x=id%8*S, y=id/8*S;
            int u=(i<3?i:i==4?2:0)*256, v=row*256;
            g.drawImage(source,x,y,x+S,y+S,u,v,u+256,v+256,null);
            if(i==5)g.drawImage(source,x+S-17,y,x+S,y+S,734,v,768,v+256,null);
        }
    }

    static void vein(Graphics2D g, java.util.Random random, double x, double y,
                     double angle, double length, int order) {
        if(order<1)return;
        double nx=x+Math.cos(angle)*length, ny=y+Math.sin(angle)*length;
        Path2D p=new Path2D.Double();
        p.moveTo(x,y);
        p.quadTo((x+nx)/2+random.nextGaussian()*3,(y+ny)/2+random.nextGaussian()*3,nx,ny);
        g.setStroke(new BasicStroke(order*0.86f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x56352a24,true));g.draw(p);
        g.setStroke(new BasicStroke(order*0.44f));
        g.setColor(new Color(0x8947201e,true));g.draw(p);
        vein(g,random,nx,ny,angle+random.nextGaussian()*.32,length*.76,order-1);
        vein(g,random,nx,ny,angle+(random.nextBoolean()?1:-1)*.84,length*.56,order-1);
    }

    public static void main(String[] args) throws Exception {
        File in=new File(args[0],"abyss/v4"),out=new File(args[1],"abyss/v4");
        out.mkdirs();
        memory(in,out);
        BufferedImage bars=ImageIO.read(new File("docs/abyss/art/arcades.jpg"));
        BufferedImage atlas=new BufferedImage(8*S,16*S,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=pen(atlas);
        // Long, double and narrow bays use complete arches, never a sliced face.
        for(int n=1;n<=3;n++){
            int x=n==3?0:n==2?3*S:5*S;
            g.setColor(new Color(0x363436));g.fillRect(x,0,n*S,S);
            if(n==3) g.drawImage(bars,x,0,x+3*S,S,0,0,768,256,null);
            else if(n==2) {
                // Both halves of a single sconce meet at the central joint.
                g.drawImage(bars,x,0,x+S,S,0,0,256,256,null);
                g.drawImage(bars,x+S,0,x+2*S,S,512,0,768,256,null);
            } else {
                g.drawImage(bars,x,0,x+S,S,0,0,256,256,null);
                g.drawImage(bars,x+S-17,0,x+S,S,734,0,768,256,null);
            }
        }
        BufferedImage depths=ImageIO.read(new File("docs/abyss/art/depth.jpg"));
        if(depths.getWidth()!=768 || depths.getHeight()!=768)throw new IllegalStateException();
        variant(g,depths,0,11);
        variant(g,depths,1,112);
        variant(g,depths,2,118);
        for(int i=124;i<128;i++){
            Graphics2D h=(Graphics2D)g.create(i%8*S,i/8*S,S,S);
            java.util.Random random=new java.util.Random(9217L*i);
            for(int j=0;j<4;j++)vein(h,random,64,64,j*1.57+i,15,5);
            h.dispose();
        }
        for(int i=6;i<=10;i++){
            Graphics2D h=(Graphics2D)g.create(i%8*S,i/8*S,S,S);
            thresholds(h,i);h.dispose();
        }
        int next=48;
        for(int bits=1;bits<256;bits++){
            int sides=bits&15, corners=bits>>4;
            if((corners & (sides | (sides>>1) | ((sides&1)<<3)))!=0) continue;
            int id=bits<16?16+bits:next++;
            coast(atlas,id,bits);
            ledge(atlas,id<32?id+16:id+32,bits);
        }
        if(next!=79) throw new IllegalStateException();
        g.dispose();
        ImageIO.write(atlas,"png",new File(out,"relief.png"));
        BufferedImage actor=ImageIO.read(new File(in,"actors.png"));
        BufferedImage badge=new BufferedImage(144,180,BufferedImage.TYPE_INT_ARGB);
        g=pen(badge);
        int[] colors={0x271f1c,0xe6ca8b,0x765333,0xd5b87f,0x211e21};
        for(int i=0;i<5;i++){
            int r=i*3;
            g.setColor(new Color(colors[i]));g.fillOval(r,r,144-r*2,180-r*2);
        }
        g.clip(new Ellipse2D.Double(12,12,120,156));
        g.drawImage(actor,0,0,144,180,65,0,159,118,null);
        g.dispose();ImageIO.write(badge,"png",new File(out,"medallion.png"));
    }
}
