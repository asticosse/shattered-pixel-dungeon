// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

/** Authored V4 equipment and refuge illustrations. No game state is changed. */
public final class V4FinishArt {
    private static final Color INK=new Color(0x302724), LIGHT=new Color(0xffe6b2);
    private static final int[] GEMS={0x8e3542,0xd35843,0xe4b35a,0x4e8d64,0x3c4148,0xd7d3b6,0x438f85,0x4a72ac,0x815e9d,0xc3b3a5,0xa77b55,0xdce9e2};
    private static final int[] ARMOR={0x6d6154,0x9a6f45,0x8c9391,0x949977,0xb7a388,0xb18a52,0x607f8e,0x75616a,0x668769,0xa56c67,0xc0ad86};
    private static Color c(int v){return new Color(v);}
    private static Graphics2D pen(BufferedImage a){Graphics2D g=a.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);return g;}
    private static Path2D poly(double... p){Path2D s=new Path2D.Double();s.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)s.lineTo(p[i],p[i+1]);s.closePath();return s;}
    private static void line(Graphics2D g,Color col,float width,double... p){Path2D s=new Path2D.Double();s.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)s.lineTo(p[i],p[i+1]);g.setColor(col);g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(s);}
    private static void paint(Graphics2D g,Shape s,Color top,Color bottom,float width){Rectangle r=s.getBounds();g.setPaint(new GradientPaint(r.x,r.y,top,r.x+r.width*.65f,r.y+Math.max(1,r.height),bottom));g.fill(s);if(width>0){g.setColor(INK);g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(s);}}
    private static void grain(Graphics2D g,Shape s,long seed,int count){Graphics2D h=(Graphics2D)g.create();h.clip(s);Rectangle b=s.getBounds();Random rng=new Random(seed);for(int i=0;i<count;i++){int x=b.x+rng.nextInt(Math.max(1,b.width)),y=b.y+rng.nextInt(Math.max(1,b.height));h.setColor(i%4==0?new Color(255,230,174,38):new Color(35,25,24,36));h.drawLine(x,y,x+rng.nextInt(4),y-rng.nextInt(3));}h.dispose();}
    private static void metal(Graphics2D g,Shape s,Color metal,int seed){paint(g,s,metal.brighter(),metal.darker().darker(),1.7f);grain(g,s,seed,65);}
    private static void ring(Graphics2D g,int id){
        g.rotate(-.30,32,32);Color metal=c(id%3==0?0xc0a270:id%3==1?0xaca7a0:0xb98c58);
        Area band=new Area(new Ellipse2D.Double(10,18,44,40));band.subtract(new Area(new Ellipse2D.Double(19,26,26,24)));metal(g,band,metal,71+id);
        g.setColor(LIGHT);g.setStroke(new BasicStroke(1.7f));g.drawArc(13,20,38,35,200,120);
        for(int side:new int[]{-1,1}){Path2D shoulder=poly(32+side*7,20,32+side*16,15,32+side*21,29,32+side*13,34);metal(g,shoulder,metal,108+id+side);}
        Shape mount=poly(21,10,27,5,39,5,45,11,45,23,37,29,26,28,19,21);metal(g,mount,metal,300+id);
        Shape gem=id%3==0?new Ellipse2D.Double(24,8,16,16):id%3==1?poly(32,7,41,16,32,25,23,16):new RoundRectangle2D.Double(23,9,18,15,4,4);
        Color jewel=c(GEMS[id]);paint(g,gem,jewel.brighter(),jewel.darker().darker(),1.2f);
        line(g,LIGHT,1.3f,27,13,31,10,35,11);line(g,jewel.brighter(),1,26,20,31,22,37,18);
        for(int j=0;j<3;j++){g.setColor(INK);g.fillOval(13+j*2,36+j*3,2,2);g.fillOval(46-j*2,36+j*3,2,2);}
    }
    private static void armor(Graphics2D g,int id){
        Color m=c(ARMOR[id]);Path2D body=poly(20,7,27,10,32,16,37,10,44,7,57,20,53,36,45,33,45,47,50,56,35,60,29,60,14,56,19,47,19,33,11,36,7,20);
        metal(g,body,m,500+id);Shape chest=poly(22,15,32,20,42,15,45,28,39,40,32,46,25,40,19,28);
        paint(g,chest,m.brighter(),m.darker(),1.3f);grain(g,chest,600+id,90);
        for(int side:new int[]{-1,1}){int x=32+side*17;Shape shoulder=poly(x-side*7,11,x+side*7,15,x+side*9,25,x+side*3,32,x-side*5,27);metal(g,shoulder,m,800+id+side);line(g,LIGHT,1,x-side*4,15,x+side*5,20);}
        if(id<=1){for(int y=25;y<53;y+=5)line(g,m.darker().darker(),.8f,22,y,32,y+3,42,y);}
        else if(id==2||id==3){for(int y=26;y<50;y+=5)for(int x=23;x<43;x+=6){g.setColor(INK);g.drawArc(x,y,5,4,180,180);g.setColor(m.brighter());g.drawArc(x,y,5,4,0,180);}}
        else {for(int y=30;y<=49;y+=6)line(g,LIGHT,1.1f,22,y,32,y+3,42,y);}
        if(id>=5){Shape emblem=poly(32,22,37,29,32,36,27,29);paint(g,emblem,LIGHT,m.darker(),1);line(g,INK,1,32,25,32,33);}
        line(g,INK,2.4f,19,46,32,49,45,46);line(g,LIGHT,1.1f,20,45,32,47,44,45);
    }
    private static void boots(Graphics2D g,int id){
        Color m=c(new int[]{0x947f5f,0x82674c,0xa38766,0xb5a481}[id]);
        for(int k=0;k<2;k++){
            Graphics2D b=(Graphics2D)g.create();b.translate(k*24, k==0?3:0);double top=22-id*5;
            Shape shoe=poly(10,top,27,top+2,29,36,25,45,31,49,29,56,6,56,4,50,12,43,12,31);
            metal(b,shoe,m,901+id*13+k);line(b,LIGHT,1.4f,12,top+2,25,top+4,25,34);
            for(int y=(int)top+7;y<43;y+=7){line(b,INK,1.7f,12,y,27,y+2);line(b,LIGHT,1,13,y-1,25,y+1);}
            if(id>=2)for(int y=21;y<42;y+=6)line(b,m.brighter(),1.2f,15,y,20,y+4,26,y);
            line(b,INK,2,6,52,29,52);b.dispose();
        }
    }
    public static BufferedImage equipment(){
        BufferedImage a=new BufferedImage(512,256,BufferedImage.TYPE_INT_ARGB);
        for(int id=0;id<27;id++){Graphics2D g=pen(a);g.translate(id%8*64,id/8*64);g.clipRect(2,2,60,60);
            if(id<12)ring(g,id);else if(id<23)armor(g,id-12);else boots(g,id-23);g.dispose();}
        return a;
    }
    private static void island(Graphics2D g,int x,int y,int w,int h,long seed){
        Random r=new Random(seed);Path2D top=new Path2D.Double();top.moveTo(x,y);top.curveTo(x+w*.16,y-h*.4,x+w*.63,y-h*.38,x+w,y+2);top.curveTo(x+w*.92,y+h*.32,x+w*.34,y+h*.36,x,y);top.closePath();
        Shape side=poly(x,y,x+w*.17,y+h*.22,x+w*.42,y+h*.23,x+w*.69,y+h*.18,x+w,y+2,x+w*.91,y+h*.52,x+w*.79,y+h*.44,x+w*.70,y+h*.83,x+w*.57,y+h*.56,x+w*.45,y+h,x+w*.35,y+h*.49,x+w*.20,y+h*.66,x+w*.08,y+h*.30);
        paint(g,side,c(0xa58b6a),c(0x3a3431),1.2f);grain(g,side,seed,240);
        for(int i=0;i<14;i++){double px=x+6+r.nextDouble()*(w-12),py=y+h*.17,len=h*(.12+r.nextDouble()*.35);Path2D drip=poly(px-3,py,px+5,py,px+1,py+len);Graphics2D cut=(Graphics2D)g.create();cut.clip(side);paint(cut,drip,c(0xc9ae87),c(0x605144),0);cut.dispose();}
        paint(g,top,c(0xe4cf9e),c(0x9b805b),1.4f);grain(g,top,seed+7,200);
    }
    private static void branch(Graphics2D g,Random r,double x,double y,double angle,double len,int depth){
        if(depth<1||len<3)return;double nx=x+Math.cos(angle)*len,ny=y+Math.sin(angle)*len;
        Path2D p=new Path2D.Double();p.moveTo(x,y);p.quadTo((x+nx)/2+r.nextDouble()*6-3,(y+ny)/2+r.nextDouble()*6-3,nx,ny);
        g.setStroke(new BasicStroke(depth*1.6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(INK);g.draw(p);g.setStroke(new BasicStroke(Math.max(.7f,depth*.8f),BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(c(0xc7ac7c));g.draw(p);
        branch(g,r,nx,ny,angle-.43-r.nextDouble()*.5,len*.70,depth-1);branch(g,r,nx,ny,angle+.36+r.nextDouble()*.5,len*.67,depth-1);
    }
    private static void fire(Graphics2D g,int x,int y){
        g.setPaint(new RadialGradientPaint(x,y-5,24,new float[]{0,.4f,1},new Color[]{new Color(255,181,64,100),new Color(255,142,40,35),new Color(255,142,40,0)}));g.fillOval(x-24,y-29,48,48);
        for(int k=0;k<7;k++){double a=k*Math.PI*2/7;g.setColor(c(0x71604c));g.fillOval(x+(int)(11*Math.cos(a))-3,y+(int)(4*Math.sin(a))-2,7,5);}
        paint(g,poly(x-7,y,x-9,y-7,x-2,y-14,x-3,y-5,x+4,y-22,x+4,y-8,x+9,y-13,x+9,y-4,x+5,y+1),c(0xffe8a4),c(0xc25023),.9f);
    }
    private static void bridge(Graphics2D g){
        Path2D deck=new Path2D.Double();deck.moveTo(166,109);deck.quadTo(202,77,244,99);deck.lineTo(244,111);deck.quadTo(202,91,166,121);deck.closePath();paint(g,deck,c(0xd0b687),c(0x77614e),1.4f);
        for(int i=0;i<9;i++){int x=170+i*9;double u=i/8.0,y=109-18*Math.sin(Math.PI*u);line(g,INK,.9f,x,y,x,y+9);line(g,LIGHT,1,x+1,y,x+1,y+7);}
    }
    private static void workshop(Graphics2D g){
        Shape roof=poly(237,88,237,62,256,42,278,34,299,45,311,66,312,87,301,91,298,67,279,49,258,64,251,90);
        paint(g,roof,c(0xcfb181),c(0x765540),1.6f);grain(g,roof,633,150);
        for(int i=0;i<5;i++)line(g,c(0xe3c99a),1.1f,242+i*12,68-(i==2?10:0),246+i*12,88);
        paint(g,poly(256,86,286,86,291,93,252,93),c(0x928478),c(0x453b37),1.2f);fire(g,290,83);
    }
    private static void shrine(Graphics2D g){
        paint(g,poly(283,139,287,125,307,115,323,123,329,139,322,145,291,145),c(0xdbc69e),c(0x847057),1.4f);
        paint(g,poly(299,132,294,117,306,96,317,116,312,132,306,139),c(0xfff0ac),c(0xb87537),1.2f);
        line(g,LIGHT,1.6f,306,98,303,116,306,135);for(int x:new int[]{285,327})fire(g,x,139);
    }
    private static void stores(Graphics2D g){
        for(int i=0;i<3;i++){int x=116+i*13,y=99+(i%2)*6;Shape chest=new RoundRectangle2D.Double(x,y,20,14,3,3);paint(g,chest,c(0xb29362),c(0x5d4535),1.1f);line(g,LIGHT,1,x+2,y+5,x+18,y+5);line(g,INK,1.4f,x+10,y+5,x+10,y+13);}
    }
    private static void refugeScene(Graphics2D g,int state){
        g.setPaint(new GradientPaint(0,0,c(0x2d3030),0,192,c(0x0e171c)));g.fillRect(0,0,384,192);
        Random rng=new Random(826);for(int i=0;i<46;i++){int x=rng.nextInt(384),l=7+rng.nextInt(42),w=3+rng.nextInt(12);paint(g,poly(x-w,0,x+w,0,x+rng.nextInt(5),l),c(0x756654),c(0x3a3834),0);}
        island(g,19,112,166,61,841);branch(g,new Random(441),67,109,-1.67,36,5);for(int i=0;i<4;i++)line(g,c(0xbca479),1.6f,67,109,55+i*7,118+(i%2)*3);fire(g,103,116);
        if(state!=0){bridge(g);island(g,240,97,104,48,842);}
        else {paint(g,poly(184,115,197,113,193,118,186,119),c(0xb9a17b),c(0x52463d),.8f);}
        if((state&1)!=0)workshop(g);if((state&2)!=0){island(g,264,145,83,37,843);shrine(g);}if((state&4)!=0)stores(g);
        g.setColor(c(0x8d7558));g.setStroke(new BasicStroke(1.5f));g.drawRoundRect(2,2,379,187,12,12);
        g.setColor(c(0xc1a478));g.drawRoundRect(5,5,373,181,9,9);
    }
    public static BufferedImage refuge(){
        BufferedImage a=new BufferedImage(768,768,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<8;i++){Graphics2D g=pen(a);g.translate(i%2*384,i/2*192);g.clipRect(0,0,384,192);refugeScene(g,i);g.dispose();}return a;
    }
    /** Transparent level-two additions, composited over the eight base scenes. */
    public static BufferedImage refugeUpgrades(){
        BufferedImage a=new BufferedImage(384,576,BufferedImage.TYPE_INT_ARGB);
        for(int i=0;i<3;i++){
            Graphics2D g=pen(a);g.translate(0,i*192);g.clipRect(0,0,384,192);
            switch(i){
                case 0: // Forge chimney and articulated copper hood.
                    Shape chimney=poly(287,51,288,23,302,17,309,21,306,56,299,63);
                    paint(g,chimney,c(0xc5a477),c(0x58463a),1.2f);grain(g,chimney,443,80);
                    line(g,LIGHT,1.4f,290,25,301,20,305,23);line(g,INK,1.5f,288,36,307,32);
                    paint(g,poly(264,69,279,55,296,66,300,77,260,77),c(0xcba16c),c(0x5b4535),1.2f);
                    line(g,LIGHT,1.1f,266,68,279,59,291,67);fire(g,278,86);break;
                case 1: // Second-tier sanctuary: carved halo and twin crystal spires.
                    g.setColor(new Color(233,189,102,110));g.setStroke(new BasicStroke(1.7f));g.drawOval(286,88,40,40);
                    for(int side:new int[]{-1,1}){
                        int x=306+side*22;Shape spire=poly(x-6,139,x-8,115,x,99,x+6,115,x+5,139);
                        paint(g,spire,c(0xe8c98c),c(0x795b43),1.1f);line(g,LIGHT,1.2f,x,102,x-3,115,x,133);
                        grain(g,spire,611+side,40);
                    }
                    break;
                default: // Stockroom upgrade: covered racks and provisions.
                    Shape canopy=poly(111,91,117,77,147,70,169,79,179,93,167,90,151,84,132,89,120,95);
                    paint(g,canopy,c(0xb78f59),c(0x5e4439),1.2f);grain(g,canopy,883,90);
                    line(g,LIGHT,1.1f,117,78,147,73,170,82);line(g,c(0xc4a06a),3,120,94,120,116);line(g,c(0xc4a06a),3,171,94,171,115);
                    for(int k=0;k<2;k++){
                        Shape sack=new Ellipse2D.Double(139+k*14,94-k*5,12,16);
                        paint(g,sack,c(0xd0b482),c(0x716044),1);line(g,INK,.8f,142+k*14,97-k*5,147+k*14,98-k*5);
                    }
            }
            g.dispose();
        }
        return a;
    }
    public static void main(String[] args)throws IOException{
        File output=new File(args[0],"abyss/v4");if(!output.isDirectory()&&!output.mkdirs())throw new IOException("Cannot create "+output);
        if(!ImageIO.write(equipment(),"png",new File(output,"relics-equipment.png"))||!ImageIO.write(refuge(),"png",new File(output,"refuge.png"))||!ImageIO.write(refugeUpgrades(),"png",new File(output,"refuge-upgrades.png")))throw new IOException("PNG encoder unavailable");
        V4TitleArt.write(output);
    }
}

/** Original ink-and-wash backdrop, no baked labels or interactive controls. */
final class V4TitleArt {
    private static Color c(int rgb){return new Color(rgb);}
    private static Path2D p(double... xy){Path2D a=new Path2D.Double();a.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)a.lineTo(xy[i],xy[i+1]);a.closePath();return a;}
    private static void stroke(Graphics2D g,Shape s,Color c,float w){g.setColor(c);g.setStroke(new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(s);}
    private static void wash(Graphics2D g,Shape s,int top,int bottom,float line){Rectangle r=s.getBounds();g.setPaint(new GradientPaint(r.x,r.y,c(top),r.x+r.width*.5f,r.y+Math.max(1,r.height),c(bottom)));g.fill(s);if(line>0)stroke(g,s,c(0x28272a),line);}
    private static void hatch(Graphics2D g,Shape s,Random r,int n){Graphics2D h=(Graphics2D)g.create();h.clip(s);Rectangle b=s.getBounds();for(int i=0;i<n;i++){int x=b.x+r.nextInt(Math.max(1,b.width)),y=b.y+r.nextInt(Math.max(1,b.height));h.setColor(i%4==0?new Color(244,223,174,70):new Color(31,32,34,65));h.drawLine(x,y,x+r.nextInt(3)-1,y+2+r.nextInt(9));}h.dispose();}
    private static Shape lancet(double x,double y,double w,double h){Path2D a=new Path2D.Double();a.moveTo(x,y+h);a.lineTo(x,y+h*.34);a.quadTo(x+w*.08,y+h*.13,x+w*.5,y);a.quadTo(x+w*.92,y+h*.13,x+w,y+h*.34);a.lineTo(x+w,y+h);a.closePath();return a;}
    private static void tower(Graphics2D g,Random r,double x,double y,double w,double h,boolean near){
        int top=near?0xd9c4a0:0x786f63,low=near?0x655a4b:0x353a3a,lit=near?0xeed8ac:0x9a8b72;
        Shape s=p(x-w*.53,y,x+w*.49,y-5,x+w*.44,y+h*.36,x+w*.34,y+h*.40,x+w*.37,y+h*.62,x+w*.13,y+h*.73,x+w*.04,y+h,x-w*.09,y+h*.79,x-w*.25,y+h*.66,x-w*.29,y+h*.48,x-w*.51,y+h*.42);
        wash(g,s,top,low,1.3f);hatch(g,s,r,(int)(w*h/29));
        for(int i=0;i<3;i++){
            double cx=x-w*.36+i*w*.25,yy=y+h*.10;
            Shape opening=lancet(cx,yy,w*.19,h*.34);wash(g,opening,near?0x51483e:0x343b3c,0x151d22,.8f);stroke(g,opening,c(lit),near?1.5f:.8f);
            Shape base=p(cx-w*.018,yy+h*.34,cx+w*.21,yy+h*.34,cx+w*.16,yy+h*.37,cx,yy+h*.37);wash(g,base,lit,low,.5f);
        }
        for(int i=-1;i<=1;i++){
            double cx=x+i*w*.33;Path2D rib=new Path2D.Double();rib.moveTo(cx,y);rib.curveTo(cx+w*.05,y+h*.3,x+i*w*.23,y+h*.56,x+i*w*.06,y+h*.85);
            stroke(g,rib,c(low),near?4:2);stroke(g,rib,c(lit),near?1.5f:.75f);
        }
        stroke(g,new Line2D.Double(x-w*.47,y+h*.06,x+w*.43,y+h*.06),c(lit),1.5f);
        stroke(g,new Line2D.Double(x-w*.43,y+h*.45,x+w*.34,y+h*.45),c(low),2);
    }
    private static void arch(Graphics2D g,double x,double y,double w,double h,boolean near){
        Path2D a=new Path2D.Double();a.moveTo(x,y+h);a.curveTo(x+w*.04,y+h*.23,x+w*.26,y+h*.17,x+w*.5,y);a.curveTo(x+w*.74,y+h*.17,x+w*.96,y+h*.23,x+w,y+h);
        stroke(g,a,c(0x292c2d),near?12:6);stroke(g,a,c(near?0x91806a:0x545754),near?8:4);stroke(g,a,c(near?0xd9c39b:0x817969),near?2:1);
    }
    private static void roots(Graphics2D g,Random r,int x,int y,int length){
        for(int j=0;j<3;j++){Path2D a=new Path2D.Double();a.moveTo(x,y);double end=x+r.nextInt(25)-12;int len=length/2+r.nextInt(Math.max(1,length/2));a.curveTo(x+15-r.nextInt(30),y+len*.25,end+8-r.nextInt(16),y+len*.6,end,y+len);stroke(g,a,new Color(199,181,145,130),.8f);}
    }
    static BufferedImage render(boolean land){
        int w=land?800:480,h=land?480:800;BufferedImage a=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);Graphics2D g=a.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0,0,c(0x303a3d),0,h,c(0x11181d)));g.fillRect(0,0,w,h);
        int sceneW=land?430:w;Graphics2D art=(Graphics2D)g.create();art.clipRect(0,0,sceneW,h);art.scale(sceneW/480.,h/800.);
        Random r=new Random(6143);
        // Distant suspended architecture, then brighter foreground vaults.
        for(int i=0;i<14;i++){double x=12+i*36+r.nextInt(12),y=-8+r.nextInt(26);tower(art,r,x,y,40+r.nextInt(16),103+r.nextInt(166),false);}
        for(int i=0;i<5;i++)arch(art,i*100-20,15,114,128,false);
        for(int i=0;i<5;i++){
            double x=18+i*112;arch(art,x-24,2,128,112,true);
            tower(art,r,x,0,65+r.nextInt(22),127+r.nextInt(88),true);roots(art,r,(int)x,147+r.nextInt(38),80);
        }
        tower(art,r,237,-2,104,235,true);roots(art,r,234,189,92);
        // A central rose window, carved into the suspended front.
        int cx=237,cy=65,rad=24;art.setColor(c(0x303239));art.fillOval(cx-rad,cy-rad,2*rad,2*rad);stroke(art,new Ellipse2D.Double(cx-rad,cy-rad,2*rad,2*rad),c(0xdac6a0),2.6f);
        for(int j=0;j<8;j++){double q=j*Math.PI/4;stroke(art,new Line2D.Double(cx,cy,cx+rad*Math.cos(q),cy+rad*Math.sin(q)),c(0xb7a381),1.3f);}
        // Faint ink wisps at the outside, never an animated full-screen effect.
        for(int side:new int[]{-1,1})for(int j=0;j<5;j++){
            int x=side<0?0:480,y=274+j*81;Path2D a1=new Path2D.Double();a1.moveTo(x,y);a1.curveTo(x-side*78,y+24,x+side*14,y+64,x-side*37,y+105);stroke(art,a1,new Color(148,151,143,32),2+j*.25f);
        }
        // Foreground suspended terrace at the bottom, kept subdued behind controls.
        Shape island=p(37,747,112,715,210,719,300,692,399,719,452,744,359,758,329,787,269,772,221,800,189,771,119,788,94,764);
        wash(art,island,0x5b594f,0x191e20,1.4f);hatch(art,island,r,600);
        Shape surface=p(37,747,112,715,210,719,300,692,399,719,452,744,350,751,240,743,147,755);wash(art,surface,0x766c57,0x3e403a,1.2f);hatch(art,surface,r,310);
        for(int i=0;i<5;i++)roots(art,r,80+i*72,750,50);
        art.dispose();
        // Keep the action area calm, without baking any text into the image.
        if(land){g.setPaint(new GradientPaint(w*.38f,0,new Color(12,18,23,0),w*.58f,0,new Color(12,18,23,235)));g.fillRect((int)(w*.38),0,w,h);}
        else{g.setPaint(new GradientPaint(0,h*.36f,new Color(10,15,20,0),0,h*.59f,new Color(10,15,20,190)));g.fillRect(0,(int)(h*.36),w,h);}
        g.dispose();return a;
    }
    static void write(File output)throws IOException{
        if(!ImageIO.write(render(false),"png",new File(output,"title-portrait.png"))||!ImageIO.write(render(true),"png",new File(output,"title-landscape.png")))throw new IOException("title PNG encoder unavailable");
    }
    public static void main(String[] args)throws IOException{write(new File(args[0]));}
}
