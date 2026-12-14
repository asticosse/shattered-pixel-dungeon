// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Cells in ItemSpriteSheet order within each family, independent of item identity. */
public class PrisonRelics {
    static final Color INK = new Color(0x30201f), LIGHT = new Color(0xffefd0);
    static final int[] DYES = {0xc62340,0xe47522,0xf6c223,0x299147,0x21c9ae,0x2785de,
            0x5d44bb,0xd441a7,0x89502d,0x36333b,0x9eaabe,0xffedc4};
    static final int[] METALS = {0xa09d9a,0xeaaa36,0x65dce5,0xa45b36};
    static final int[][] RUNES = {
        {39,21,24,31,39,41}, {40,20,24,29,39,33,23,42},
        {25,43,25,20,40,30}, {32,19,42,31,32,43,22,31,32,19},
        {23,20,41,42,-1,41,20,23,42}, {25,43,25,20,40,26,25,32,41,42},
        {32,19,32,43}, {23,43,23,20,41,34,-1,41,43,41,20,23,34},
        {32,19,32,43,-1,21,26,43,36}, {25,43,25,19,39,25,25,31,39,37,25,43},
        {22,43,41,28,32,19,23,28,42,43}, {22,29,32,19,42,29,-1,32,19,32,43}
    };

    static void outline(Graphics2D g, Shape s, Paint fill, float width) {
        g.setPaint(fill);
        g.fill(s);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(INK);
        g.draw(s);
    }

    static void flask(Graphics2D g, int index) {
        Color dye = new Color(DYES[index]);
        Path2D jar = new Path2D.Double();
        jar.moveTo(24,12); jar.lineTo(24,21);
        jar.curveTo(-1,34,8,61,32,60);
        jar.curveTo(57,61,65,33,40,21);
        jar.lineTo(40,12); jar.closePath();
        outline(g, jar, new GradientPaint(14,32,LIGHT,49,32,new Color(0x647577)),3);
        Path2D liquid = new Path2D.Double();
        liquid.moveTo(14,34); liquid.curveTo(27,30,34,38,50,33);
        liquid.curveTo(63,62,2,68,14,34);
        outline(g, liquid, new GradientPaint(22,35,dye.brighter(),40,57,dye.darker()),1.5f);
        g.setColor(LIGHT); g.drawArc(15,27,34,9,198,130);
        g.fillOval(17,34,5,10); g.fillOval(24,28,4,4);
        g.drawArc(15,32,34,22,230,51);
        g.setColor(INK);
        for(int x=36;x<46;x+=3) g.drawLine(x,53-(x-36)/2,x+4,46-(x-36)/2);
        outline(g,new RoundRectangle2D.Double(22,3,20,11,5,5),
                new GradientPaint(22,3,new Color(0xebbc79),42,11,new Color(0x6c3823)),3);
        outline(g,new RoundRectangle2D.Double(19,11,26,8,6,6),LIGHT,3);
        g.drawLine(23,22,41,19);
        g.drawLine(23,19,41,23);
        outline(g,new Ellipse2D.Double(36,20,9,10),new Color(0xa55131),2);
    }

    static void scroll(Graphics2D g, int index) {
        g.rotate(0.13,32,32);
        Paint vellum = new GradientPaint(13,20,new Color(0xcc9d61),34,43,LIGHT,true);
        outline(g,new Polygon(new int[]{10,50,53,49,51,14,10,14},
                new int[]{11,9,23,40,54,55,36,23},8),vellum,3);
        for(int y : new int[]{6,47}) {
            outline(g,new RoundRectangle2D.Double(7,y,49,11,9,9),
                    new GradientPaint(8,y,LIGHT,8,y+11,new Color(0xae6d35)),3);
            outline(g,new Ellipse2D.Double(47,y,9,11),LIGHT,2);
            g.fillOval(50,y+3,4,6);
        }
        g.drawLine(18,20,17,38); g.drawLine(46,27,45,43);
        for(int y=34;y<45;y+=3) g.drawLine(14,y,19,y-3);
        Path2D mark = new Path2D.Double();
        boolean start = true;
        int[] points = RUNES[index];
        for(int j=0;j<points.length;) {
            int x = points[j++];
            if(x<0) { start=true; continue; }
            int y = points[j++];
            if(start) mark.moveTo(x,y); else mark.lineTo(x,y);
            start=false;
        }
        g.setStroke(new BasicStroke(4,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x74281d)); g.draw(mark);
    }

    static void key(Graphics2D g, int index) {
        Color metal = new Color(METALS[index]);
        Paint gleam = new GradientPaint(12,9,LIGHT,43,18,metal.darker(),true);
        outline(g,new Polygon(new int[]{24,36,36,54,54,45,45,51,51,36,36,24},
                new int[]{25,25,38,38,46,46,50,50,56,56,60,60},12),gleam,3);
        Shape bow = index==2 ? new Polygon(new int[]{30,55,30,5},new int[]{2,17,33,17},4)
                : new Ellipse2D.Double(8,3,44,28);
        Area ring = new Area(bow);
        ring.subtract(new Area(new Ellipse2D.Double(20,11,20,12)));
        outline(g,ring,new GradientPaint(16,6,metal.brighter(),44,25,metal.darker()),3);
        outline(g,new RoundRectangle2D.Double(19,29,22,6,4,4),metal,2);
        g.setColor(LIGHT); g.drawLine(27,37,27,56);
        g.drawLine(12,16,24,7); g.drawLine(39,41,50,41);
        if(index==3) {
            g.setColor(INK);
            for(int y=39;y<55;y+=5) g.drawLine(25,y,31,y-3);
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedImage atlas = new BufferedImage(512,256,BufferedImage.TYPE_INT_ARGB);
        for (int i=0;i<28;i++) {
            Graphics2D g = atlas.createGraphics();
            g.translate(i%8*64,i/8*64);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            if(i<12) flask(g,i);
            else if(i<24) scroll(g,i-12);
            else key(g,i-24);
            g.dispose();
        }
        ImageIO.write(atlas,"png",new File(args[0]));
    }
}
