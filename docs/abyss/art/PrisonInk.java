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
    static void edge(Graphics2D g, boolean water, boolean north) {
        if(water){
            Path2D p=new Path2D.Double();
            p.moveTo(-2,-2); p.lineTo(-2,9);
            p.curveTo(25,8,27,19,49,13);p.curveTo(78,5,85,22,106,13);p.lineTo(130,9);
            p.lineTo(130,-2);p.closePath();
            g.setColor(new Color(0x65362c25,true));g.setStroke(new BasicStroke(12));g.draw(p);
            g.setColor(new Color(0xb8c3b2a0,true));g.fill(p);
            g.setColor(new Color(0xdce9d5b9,true));g.setStroke(new BasicStroke(2));g.draw(p);
            g.setColor(new Color(0x9ca8d3c7,true));g.drawArc(36,6,56,18,202,105);
            g.drawArc(18,18,37,14,205,88);
            return;
        }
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
        BufferedImage atlas=new BufferedImage(8*S,6*S,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=pen(atlas);
        // Long, double and narrow bays use complete arches, never a sliced face.
        for(int n=1;n<=3;n++){
            int x=n==3?0:n==2?3*S:5*S;
            g.setColor(new Color(0x363436));g.fillRect(x,0,n*S,S);
            g.drawImage(bars,x,0,x+n*S,S,6,6,n==1?192:378,125,null);
        }
        for(int mask=1;mask<=15;mask++) for(int group=1;group<=2;group++){
            int id=16*group+mask;
            Graphics2D h=(Graphics2D)g.create(id%8*S,id/8*S,S,S);
            for(int d=0;d<4;d++){
                if((mask&(1<<d))!=0) edge(h,group==1,d==0);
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
