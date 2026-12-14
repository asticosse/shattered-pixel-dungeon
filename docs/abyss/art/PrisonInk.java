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
            int c=d<8?0xffb7a99a:d<10?0xff6d5f56:d<12?0xff392f2a:
                  d<14?0xd4e7dfc8:d<16?0x94161d1b:d<22?0x45111816:
                  d<23 && ripple>0?0x869ec8b9:0;
            if(d<8 && ((x*37+y*53)%17)<3)c=0xffac9989;
            atlas.setRGB(id%8*S+x,id/8*S+y,c);
        }
    }
    static void thresholds(Graphics2D g,int id) {
        if(id<=7){
            g.setColor(new Color(0xb9ac9f));g.fillRect(0,0,S,S);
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
    static void edge(Graphics2D g, boolean north) {
        g.setPaint(new GradientPaint(0,0,new Color(0x96281d1a,true),0,30,new Color(0x00281d1a,true)));
        g.fillRect(0,0,S,30);
        if(north) return;
        g.setColor(new Color(0x49382e));g.fillRect(0,0,S,8);
        g.setColor(new Color(0xdcc4a1));g.fillRect(0,0,S,5);
        for(int dir=0;dir<2;dir++){
            Graphics2D h=(Graphics2D)g.create();
            if(dir==1){h.translate(S,0);h.scale(-1,1);}
            Shape rib=new CubicCurve2D.Double(0,12,25,14,31,-1,64,5);
            h.setStroke(new BasicStroke(6));h.setColor(new Color(0x453731));h.draw(rib);
            h.setStroke(new BasicStroke(3));h.setColor(new Color(0xe4cfad));h.draw(rib);
            h.dispose();
        }
    }
    public static void main(String[] args) throws Exception {
        File in=new File(args[0],"abyss/v4"),out=new File(args[1],"abyss/v4");
        out.mkdirs();
        BufferedImage bars=ImageIO.read(new File(in,"bars.png"));
        BufferedImage atlas=new BufferedImage(8*S,10*S,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=pen(atlas);
        // Long, double and narrow bays use complete arches, never a sliced face.
        for(int n=1;n<=3;n++){
            int x=n==3?0:n==2?3*S:5*S;
            g.setColor(new Color(0x363436));g.fillRect(x,0,n*S,S);
            g.drawImage(bars,x,0,x+n*S,S,6,6,n==1?192:378,125,null);
        }
        for(int i=6;i<=10;i++){
            Graphics2D h=(Graphics2D)g.create(i%8*S,i/8*S,S,S);
            thresholds(h,i);h.dispose();
        }
        int next=48;
        for(int bits=1;bits<256;bits++){
            int sides=bits&15, corners=bits>>4;
            if((corners & (sides | (sides>>1) | ((sides&1)<<3)))!=0) continue;
            coast(atlas,bits<16?16+bits:next++,bits);
        }
        if(next!=79) throw new IllegalStateException();
        for(int mask=1;mask<=15;mask++){
            int id=32+mask;
            Graphics2D h=(Graphics2D)g.create(id%8*S,id/8*S,S,S);
            for(int d=0;d<4;d++){
                if((mask&(1<<d))!=0) edge(h,d==0);
                h.rotate(Math.PI/2,64,64);
            }
            h.dispose();
        }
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
