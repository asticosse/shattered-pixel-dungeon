// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
public final class SideRunArtTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static int px(BufferedImage a,int id,int t,int d,int dir){
        int x=dir==0?t:dir==1?95-d:d,y=dir==0?d:t;
        return a.getRGB(id%8*96+x,id/8*96+y);
    }
    static int delta(int a,int b){return Math.max(Math.abs((a&255)-(b&255)),Math.max(Math.abs((a>>8&255)-(b>>8&255)),Math.abs((a>>16&255)-(b>>16&255))));}
    public static void main(String[] args)throws Exception{
        for(String name:new String[]{"sewers","caves","city","halls"}){
            boolean compact=name.equals("city")||name.equals("halls");
            BufferedImage a=ImageIO.read(new File(args[0],name+"-relief.png"));
            require(a.getWidth()==768&&a.getHeight()==(compact?1632:2208),"missing side profiles");
            for(int dir=0;dir<3;dir++)for(int n=2;n<=3;n++){
                int legacy=(dir==0?129:dir==1?130:132)-(compact?117:0),first=(compact?88:168)+5*dir+(n==3?2:0),changed=0;
                for(int d=0;d<96;d++){
                    require(px(a,first,0,d,dir)==px(a,legacy,0,d,dir),"entry seam");
                    require(px(a,first+n-1,95,d,dir)==px(a,legacy,95,d,dir),"exit seam");
                    for(int j=1;j<n;j++)require(delta(px(a,first+j-1,95,d,dir),px(a,first+j,0,d,dir))<=32,"internal seam");
                }
                for(int j=0;j<n;j++)for(int t=0;t<96;t++)for(int d=0;d<96;d++){
                    int v=px(a,first+j,t,d,dir);
                    require(v>>>24==255,"nonopaque wall");
                    if(delta(v,px(a,legacy,t,d,dir))>12)changed++;
                }
                require(changed>n*96*96/5,"too little variation");
            }
            if(!name.equals("sewers"))
                for(int y=0;y<96;y++)for(int x=0;x<96;x++)require(a.getRGB(7*96+x,(compact?12:22)*96+y)==0,"reserved slot");
        }
        System.out.println("OK "+checks+" continuous side art assertions");
    }
}
