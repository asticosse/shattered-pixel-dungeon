// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public final class RegionalArchitectureTest {
    static int checks;
    static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static int pixel(BufferedImage a,int id,int x,int y){return a.getRGB(id%8*96+x,id/8*96+y);}
    static void sewerJoints(BufferedImage a){
        for(int k=0;k<96;k++){
            check(pixel(a,33,0,k)==pixel(a,33,95,k),"dry horizontal rim "+k);
            check(pixel(a,34,k,0)==pixel(a,34,k,95),"dry vertical rim "+k);
            for(int id:new int[]{16,32,79,111,160,161,162,163,164,165,166})
                for(int face:new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,112})
                    check(pixel(a,id,k,95)==pixel(a,face,k,0),"vault to facade "+id+"/"+face);
            for(int id:new int[]{12,14})check(pixel(a,id,0,k)==pixel(a,2,95,k),"recess entry");
            for(int id:new int[]{13,112})check(pixel(a,id,95,k)==pixel(a,0,0,k),"recess exit");
        }
        for(int[] pair:new int[][]{{12,9},{13,10},{14,6},{15,7},{112,8}}){
            int changes=0;
            for(int y=0;y<96;y++)for(int x=0;x<96;x++){
                int c=pixel(a,pair[0],x,y);
                check((c>>>24)==255,"missing recess");
                if(c!=pixel(a,pair[1],x,y))changes++;
            }
            check(changes>3072,"repeated grille");
        }
        for(int[] pair:new int[][]{{128,159},{167,183}}){
            boolean water=pair[0]==167;
            int painted=0;
            for(int y=0;y<96;y++)for(int x=0;x<96;x++){
                int c=pixel(a,pair[0],x,y);
                check(c==pixel(a,pair[1],95-x,y),"asymmetric support");
                if((c>>>24)>0){
                    check(water ? y<22 && x<46 : x<24 && y>0,"support extends into play area");
                    painted++;
                }
            }
            check(painted>(water?140:800),"missing support");
        }
    }
    public static void main(String[] args)throws Exception{
        BufferedImage stripe=new BufferedImage(1152,768,BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g=stripe.createGraphics();
        g.setColor(java.awt.Color.RED);g.fillRect(0,45,1152,38);g.dispose();
        BufferedImage probe=RegionalReliefArt.render(new BufferedImage(1024,1024,BufferedImage.TYPE_INT_RGB),stripe,0);
        for(int x=12;x<276;x++){
            boolean red=false;
            for(int y=20;y<48;y++)red|=((pixel(probe,x/96,x%96,y)>>>16)&255)>140;
            check(red,"lost painted band near arch "+x);
        }
        BufferedImage sheet=ImageIO.read(new File(args[0],"abyss/v4/arcade.png"));
        check(sheet.getWidth()==960 && sheet.getHeight()==1856,"arcade extent");
        BufferedImage arcade=new BufferedImage(384,2048,BufferedImage.TYPE_INT_ARGB);
        for(int f=0;f<240;f++){
            int[] tile=sheet.getRGB(f%15*64,f/15*64,64,64,null,0,64);
            if(f<190)arcade.setRGB(f%6*64,f/6*64,64,64,tile,0,64);
            else{
                int marked=0;
                for(int y=0;y<64;y++)for(int x=0;x<64;x++){
                    if((tile[y*64+x]>>>24)==0)continue;
                    marked++;
                    check(x<22||x>41||y<22||y>41,"threshold covers centre");
                }
                check(marked>250,"empty threshold");
            }
        }
        for(int r=0;r<5;r++)for(int x=0;x<384;x++){
            for(int y=63;y<=64;y++)check((arcade.getRGB(x,r*128+y)>>>24)>0,"open joint");
            for(int y=92;y<128;y++)check((arcade.getRGB(x,r*128+y)>>>24)==0,"path covered");
        }
        for(int id=60;id<190;id++){
            int ox=id%6*64,oy=id/6*64,k=(id-60)%26;
            for(int x=0;x<64;x++){
                int peer=k<18?60+(id-60)/26*26+17+new int[]{1,3,4}[k/6]:id;
                check(arcade.getRGB(ox+x,oy+63)==arcade.getRGB(peer%6*64+x,peer/6*64),"side seam");
                if(k<18)check(arcade.getRGB(ox+x,oy)==arcade.getRGB(k%6*64+x,(id-60)/26*128+64),"pier seam");
                if(x>=23 && x<=40)for(int y=28;y<64;y++)
                    check(arcade.getRGB(ox+x,oy+y)>>>24==0,"corridor covered");
            }
        }
        for(int f=240;f<390;f++){
            int j=(f-240)%30;
            boolean foot=j<8?j>=4:j<18?j>=13:j>=24;
            for(int y=0;y<64;y++)for(int x=0;x<64;x++){
                int a=sheet.getRGB(f%15*64+x,f/15*64+y)>>>24;
                if(!foot || y==0)check(a==255,"gallery gap");
                if(foot && y>=28)check(a==0,"gallery hides path");
            }
        }
        for(int r=0;r<5;r++){
            int ink=0;
            for(int f=390+9*r;f<399+9*r;f++)for(int x=0;x<64;x++)for(int y=0;y<64;y++){
                int a=sheet.getRGB(f%15*64+x,f/15*64+y)>>>24;
                check(a<=115,"overbright inlay");
                if(a>0)ink++;
            }
            check(ink>600,"missing floor ornament");
        }
        BufferedImage bounce=ImageIO.read(new File(args[0],"abyss/v4/bounce.png"));
        check(bounce.getWidth()==144 && bounce.getHeight()==720,"bounce dimensions");
        for(int r=0;r<5;r++)for(int f=0;f<81;f++)for(int j=0;j<16;j++){
            int left=f/3%3+9*(f/27),top=f/9,oy=r*144;
            check(bounce.getRGB(f%9*16+15,oy+f/9*16+j)==bounce.getRGB(left%9*16,oy+left/9*16+j),"bounce x");
            check(bounce.getRGB(f%9*16+j,oy+f/9*16+15)==bounce.getRGB(top*16+j,oy),"bounce y");
        }
        for(String name:new String[]{"sewers","prison","caves","city","halls"}){
            BufferedImage water=ImageIO.read(new File(args[0],"abyss/v4/"+name+"-water.png"));
            for(int i=0;i<256;i++){
                check(water.getRGB(i,0)==water.getRGB(i,255),"water north");
                check(water.getRGB(0,i)==water.getRGB(255,i),"water west");
            }
        }
        BufferedImage shade=ImageIO.read(new File(args[0],"abyss/v4/room-shade.png"));
        check(shade.getWidth()==288 && shade.getHeight()==1440,"lighting atlas");
        for(int region=0;region<5;region++)for(int f=0;f<81;f++){
            for(int y=13;y<=18;y++)for(int x=13;x<=18;x++)
                check((shade.getRGB(f%9*32+x,region*288+f/9*32+y)>>>24)<=52,"obscured corridor centre");
            if(f==0)check((shade.getRGB(16,region*288+16)>>>24)<=12,"open floor");
            if(f==8){
                int y=region*288;
                check((shade.getRGB(8*32+16,y)>>>24)>170,"lost wall foot");
                check((shade.getRGB(8*32+16,y+16)>>>24)<65,"blocked path centre");
            }
            int left=f/3%3+9*(f/27),top=f/9,oy=region*288;
            for(int i=0;i<32;i++){
                check(shade.getRGB(f%9*32+31,oy+f/9*32+i)==shade.getRGB(left%9*32,oy+left/9*32+i),"lateral light seam");
                check(shade.getRGB(f%9*32+i,oy+f/9*32+31)==shade.getRGB(top*32+i,oy),"vertical light seam");
            }
        }
        BufferedImage floors=ImageIO.read(new File(args[0],"abyss/v4/regions-floor.png"));
        long light=0;
        for(int y=0;y<512;y++)for(int x=0;x<512;x++){
            int day=floors.getRGB(x,y),fog=floors.getRGB(x,1024+y);
            int l=(54*(day>>16&255)+183*(day>>8&255)+19*(day&255))>>8;
            light+=l;
            check((fog>>8&255)<l,"lost memory contrast");
            if(x==0)check(day==floors.getRGB(511,y),"west floor joint");
            if(y==0)check(day==floors.getRGB(x,511),"north floor joint");
        }
        check(light/262144>=86 && light/262144<=116,"sewer exposure "+light/262144);
        int region=0;
        for(String name:new String[]{"sewers","caves","city","halls"}){
            BufferedImage a=ImageIO.read(new File(args[0],"abyss/v4/"+name+"-relief.png"));
            if(region==0){
                sewerJoints(a);
                for(int id:new int[]{130,132}){
                    int relief=0;
                    for(int d=44;d<88;d++)for(int y=9;y<87;y++)
                        if((pixel(a,id,id==130?95-d:d,y)>>8&255)>21)relief++;
                    check(relief>40,"missing projected side return "+id);
                }
                for(int[] span:new int[][]{{0,3},{3,2}}){
                    int cx=span[1]*48;
                    for(int sign:new int[]{-1,1}){
                        int glow=0,foam=0;
                        for(int dx=10;dx<80;dx++)for(int y=26;y<93;y++){
                            int x=cx+sign*dx;
                            int c=pixel(a,span[0]+x/96,x%96,y);
                            int r=c>>16&255,green=c>>8&255,b=c&255;
                            if(dx>48 && r>205 && green>105 && r>b+80)glow++;
                            if(y>70 && dx<45 && green>110 && b>92 && green>r+10)foam++;
                        }
                        check(glow>12,"missing wheel lantern "+span[1]);
                        check(foam>9,"missing discharge "+span[1]);
                    }
                    // Both arcs of the wheel must remain above the waterline.
                    for(int y:new int[]{25,79}){
                        int bronze=0;
                        for(int x=cx-13;x<=cx+13;x++)for(int dy=-3;dy<=3;dy++){
                            int c=pixel(a,span[0]+x/96,x%96,y+dy);
                            if((c>>16&255)>(c&255)+32)bronze++;
                        }
                        check(bronze>35,"incomplete rim at "+y);
                    }
                }
                // The foreground masonry continues downwards into the void.
                for(int id:new int[]{129,168,169,170,171,172}){
                    int lit=0,detail=0;
                    for(int x=8;x<88;x++)for(int y=68;y<89;y++){
                        int value=pixel(a,id,x,y)>>8&255;
                        if(value>23)lit++;
                        if(Math.abs(value-(pixel(a,id,x-1,y)>>8&255))>10)detail++;
                    }
                    check(lit>170 && detail>75,"flat foreground wall "+id+" / "+lit+" / "+detail);
                }
                for(int id:new int[]{17,18,20,24}){
                    int min=96,max=0;
                    for(int t=0;t<96;t++){
                        int thick=0;
                        for(int d=0;d<32;d++){
                            int x=id==18?95-d:id==24?d:t;
                            int y=id==17?d:id==20?95-d:t;
                            if((pixel(a,id,x,y)>>>24)>0)thick++;
                        }
                        min=Math.min(min,thick);max=Math.max(max,thick);
                    }
                    check(max-min>=6,"straight bank "+id);
                }
            }
            boolean compact=region++>=2;
            check(a.getWidth()==768&&a.getHeight()==(compact?1632:2208),"missing architectural atlas "+name);
            if(!compact){
                for(int[] edge:new int[][]{{19,78,17},{22,78,78},{28,17,78},{25,17,17}})
                    check((pixel(a,edge[0],edge[1],edge[2])>>>24)>0,"square canal bend "+edge[0]);
                for(int k=0;k<96;k++){
                    check(pixel(a,17,0,k)==pixel(a,17,95,k),"horizontal water joint");
                    check(pixel(a,18,k,0)==pixel(a,18,k,95),"vertical water joint");
                }
            }
            int start=compact?19:140;
            for(int j=0;j<4;j++){
                int min=96,max=0;
                for(int x=0;x<96;x++){
                    int height=0;
                    for(int y=0;y<96;y++)if((pixel(a,start+j,x,y)>>>24)>0)height++;
                    check(height>0&&height<=32,"unsafe crown depth "+height);
                    min=Math.min(min,height);max=Math.max(max,height);
                }
                check(max-min>=5,"rectangular crown");
                for(int y=0;y<96;y++){
                    if((j&1)!=0)check(pixel(a,start+j,0,y)==pixel(a,start+3,95,y),"left cap join");
                    if((j&2)!=0)check(pixel(a,start+j,95,y)==pixel(a,start+3,0,y),"right cap join");
                }
            }
            for(int i=0;i<38;i++){
                if(i>=19&&i<23)continue;
                int id=compact||i<12?i:i<19?i+117:i+121;
                for(int y=0;y<96;y++)for(int x=0;x<96;x++)
                    check((pixel(a,id,x,y)>>>24)==255,"missing opaque wall");
            }
            for(int y=0;y<96;y++)for(int first:new int[]{0,3,5,6,9,11})
                for(int last:new int[]{2,4,5,8,10,11})
                    check(pixel(a,first,0,y)==pixel(a,last,95,y),"facade connection");
        }
        System.out.println("OK "+checks+" regional architecture assertions");
    }
}
