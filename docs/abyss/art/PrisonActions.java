// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
// java docs/abyss/art/PrisonActions.java [output.png]
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

/** Four independent transparent cells. Glyph opacity follows Tool.enable(). */
public class PrisonActions {
    static final int CELL = 128, SCALE = 4;
    static final int INK=0x1e1009, RUST=0x693b1c, GOLD=0xd59753, LIGHT=0xffe6af;
    static Graphics2D g;

    static Color c(int rgb) { return new Color(rgb); }
    static Paint metal(int left, int right) {
        return new LinearGradientPaint(left,0,right,0,
                new float[]{0,.12f,.29f,.58f,.78f,1},
                new Color[]{c(RUST),c(GOLD),c(LIGHT),c(0xb5793e),c(0xf4ca89),c(RUST)});
    }
    static Shape oval(int x,int y,int w,int h) {return new Ellipse2D.Double(x,y,w,h);}
    static void stroke(Shape shape, Paint color, float width) {
        g.setPaint(color);
        g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }
    static void fill(Shape shape, Paint color) {
        g.setPaint(color);
        g.fill(shape);
    }
    static void line(Paint p, float w, int... xy) {
        Path2D path=new Path2D.Double();
        path.moveTo(xy[0],xy[1]);
        for(int i=2;i<xy.length;i+=2) path.lineTo(xy[i],xy[i+1]);
        stroke(path,p,w);
    }
    static void plate(Shape s,Paint p) {
        stroke(s,c(INK),6);
        fill(s,p);
        stroke(s,c(0xf0c284),1.6f);
    }

    static void bezel() {
        Shape disc=oval(6,6,116,116);
        stroke(disc,c(0x100b08),9);
        fill(disc,new GradientPaint(40,0,c(0x342b21),74,111,c(0x0d0b0c)));
        Paint brass=new LinearGradientPaint(35,0,85,128,
                new float[]{0,.09f,.34f,.65f,.92f,1},
                new Color[]{c(0x794625),c(LIGHT),c(0x95623c),c(0x5b3820),c(LIGHT),c(GOLD)});
        stroke(disc,brass,5);
        stroke(oval(10,10,108,108),c(INK),3);
        stroke(oval(12,12,104,104),brass,1);
        for(int i=0;i<80;i++) {
            line(c(0x674320),.9f,64,5,65,7);
            if(i%20==0) {
                Polygon jewel=new Polygon(new int[]{64,68,64,60},new int[]{2,7,14,7},4);
                fill(jewel,c(0xaa6932));
                stroke(jewel,c(LIGHT),1);
            }
            g.rotate(Math.PI/40,64,64);
        }
    }

    static void satchel() {
        stroke(oval(45,12,38,38),c(INK),12);
        stroke(oval(45,12,38,38),metal(45,83),7);
        plate(new RoundRectangle2D.Double(10,49,108,58,18,18),metal(10,118));
        plate(new RoundRectangle2D.Double(21,27,86,87,20,20),
                new GradientPaint(29,48,c(0xf0bb77),63,114,c(0x814821)));
        for(int x:new int[]{32,88}){
            line(c(RUST),8,x,58,x,104);
            line(c(GOLD),2,x,64,x,104);
            for(int y=75;y<103;y+=7) line(c(LIGHT),1.6f,x+6,y,x+6,y+2);
        }
        Path2D flap=new Path2D.Double();
        flap.moveTo(20,37);flap.curveTo(20,19,108,19,108,37);
        flap.lineTo(102,61);flap.quadTo(64,78,26,61);flap.closePath();
        plate(flap,new GradientPaint(65,23,c(0xffda95),65,65,c(0x945326)));
        stroke(new QuadCurve2D.Double(27,54,64,71,101,54),c(LIGHT),1.7f);
        plate(new RoundRectangle2D.Double(55,51,18,45,6,6),metal(55,73));
        plate(new Rectangle(51,64,26,17),c(RUST));
        stroke(new Rectangle(51,64,26,17),metal(51,77),4);
        line(c(LIGHT),3,64,71,64,82);
        fill(oval(60,52,8,8),c(LIGHT));
    }

    static void hourglass() {
        for(int x:new int[]{29,99}){
            line(c(INK),10,x,24,x,103);
            line(c(GOLD),5,x,24,x,103);
            line(c(LIGHT),2,x-1,24,x-1,103);
            plate(oval(x-5,59,10,10),metal(x-5,x+5));
        }
        for(int i=0;i<2;i++){
            Path2D bowl=new Path2D.Double();
            bowl.moveTo(38,25);bowl.curveTo(35,50,54,55,61,65);
            bowl.lineTo(67,65);bowl.curveTo(74,55,93,50,90,25);bowl.closePath();
            plate(bowl,new GradientPaint(38,20,c(0x452a15),86,60,c(0xc08d50)));
            fill(i==0?new Polygon(new int[]{43,85,64},new int[]{39,39,65},3):
                    new Polygon(new int[]{39,89,64},new int[]{28,28,47},3),c(LIGHT));
            line(c(0xfff9df),3,43,29,44,37,48,44);
            plate(new RoundRectangle2D.Double(19,13,90,13,10,10),metal(19,109));
            line(c(LIGHT),2,24,16,101,16);
            g.rotate(Math.PI,64,64);
        }
        line(c(LIGHT),2.6f,64,61,64,84);
    }

    static void lens() {
        g.rotate(-Math.PI/4,64,64);
        plate(new RoundRectangle2D.Double(56,74,16,53,12,12),metal(56,72));
        for(int y:new int[]{82,89,116})plate(new Rectangle(53,y,22,4),metal(53,75));
        Shape glass=oval(30,8,68,68);
        stroke(glass,c(INK),17);
        fill(glass,new GradientPaint(54,16,c(0x907c60),76,63,c(0x251f19)));
        stroke(glass,metal(30,98),10);
        stroke(oval(36,14,56,56),c(INK),2);
        stroke(new Arc2D.Float(42,20,44,44,61,74,Arc2D.OPEN),c(0xffefcc),5);
        fill(oval(41,36,6,6),c(LIGHT));
        g.rotate(Math.PI/4,64,64);
    }

    public static void main(String[] args) throws Exception {
        BufferedImage hi=new BufferedImage(CELL*4*SCALE,CELL*SCALE,BufferedImage.TYPE_INT_ARGB);
        g=hi.createGraphics();
        g.scale(SCALE,SCALE);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        bezel();g.translate(CELL,0);satchel();g.translate(CELL,0);hourglass();g.translate(CELL,0);lens();
        g.dispose();
        BufferedImage out=new BufferedImage(CELL*4,CELL,BufferedImage.TYPE_INT_ARGB);
        g=out.createGraphics();
        g.drawImage(hi.getScaledInstance(CELL*4,CELL,Image.SCALE_AREA_AVERAGING),0,0,null);
        g.dispose();
        Random random=new Random(971);
        for(int y=0;y<CELL;y++) for(int x=0;x<CELL*4;x++){
            int rgb=out.getRGB(x,y);
            if((rgb>>>24)==0)continue;
            int k=random.nextInt(21)-10;
            int result=rgb&0xff000000;
            for(int b=0;b<=16;b+=8)result|=Math.min(255,Math.max(0,((rgb>>b)&255)+k))<<b;
            out.setRGB(x,y,result);
        }
        ImageIO.write(out,"PNG",new File(args.length==0?"core/src/main/assets/abyss/v4/actions.png":args[0]));
    }
}
