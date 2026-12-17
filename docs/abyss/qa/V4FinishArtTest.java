// SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.util.Arrays;
public final class V4FinishArtTest {
    static int checks;
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);checks++;}
    static BufferedImage art(String name)throws Exception{
        return (BufferedImage)Class.forName("V4FinishArt").getMethod(name).invoke(null);
    }
    static int[] pixels(BufferedImage a){return a.getRGB(0,0,a.getWidth(),a.getHeight(),null,0,a.getWidth());}
    public static void main(String[] args)throws Exception{
        BufferedImage commands=art("commands");
        require(commands.getWidth()==768&&commands.getHeight()==128,"command dimensions");
        java.util.Set<Integer> hashes=new java.util.HashSet<>();
        for(int cell=0;cell<6;cell++){
            int detail=0;
            int[] argb=pixels(commands.getSubimage(128*cell,0,128,128));
            for(int i=0;i<argb.length;i++){
                if(i%128==0||i%128==127||i/128==0||i/128==127)require((argb[i]>>>24)==0,"bleed");
                if((argb[i]>>>24)>180&&((argb[i]>>16)&255)>155)detail++;
            }
            require(detail>450&&hashes.add(Arrays.hashCode(argb)),"command detail "+cell);
        }

        require(Arrays.equals(pixels(commands),pixels(art("commands"))),"commands nondeterministic");
        for(int[] d:new int[][]{{592,104},{186,48}}){
            BufferedImage trim=V4FinishArt.trim(d[0],d[1]);
            require(trim.getWidth()==d[0]&&trim.getHeight()==d[1],"trim dimensions");
            require(Arrays.equals(pixels(trim),pixels(V4FinishArt.trim(d[0],d[1]))),"trim nondeterministic");
            for(int y=0;y<d[1];y++)for(int x=0;x<d[0];x++)
                if(x==0||y==0||x==d[0]-1||y==d[1]-1)
                    require(trim.getRGB(x,y)>>>24==0,"trim bleed "+x+","+y);
        }

        BufferedImage e=art("equipment");
        require(e.getWidth()==512&&e.getHeight()==256,"equipment dimensions");
        require(Arrays.equals(pixels(e),pixels(art("equipment"))),"equipment nondeterministic");
        for(int i=0;i<32;i++){
            int ox=i%8*64,oy=i/8*64,count=0;
            java.util.Set<Integer> colors=new java.util.HashSet<>();
            for(int y=0;y<64;y++)for(int x=0;x<64;x++){
                int p=e.getRGB(ox+x,oy+y);
                if(p>>>24!=0){count++;colors.add(p);}
                if(x<2||y<2||x>=62||y>=62)require(p>>>24==0,"art bleeds into next cell "+i);
            }
            require(i<27?count>500&&colors.size()>30:count==0,"empty or reserved equipment cell "+i);
        }
        for(int a=0;a<27;a++)for(int b=a+1;b<27;b++){
            int changes=0;
            for(int y=0;y<64;y++)for(int x=0;x<64;x++)if(e.getRGB(a%8*64+x,a/8*64+y)!=e.getRGB(b%8*64+x,b/8*64+y))changes++;
            require(changes>180,"equipment variants identical "+a+" "+b);
        }
        BufferedImage r=art("refuge");
        require(r.getWidth()==768&&r.getHeight()==768,"refuge dimensions");
        require(Arrays.equals(pixels(r),pixels(art("refuge"))),"refuge nondeterministic");
        // A suspended gallery must remain legible on the empty right side even
        // before any building is bought. It must not move when an upgrade is drawn.
        int gallery=0;
        for(int y=52;y<109;y++)for(int x=210;x<364;x++){
            int c=r.getRGB(x,y);
            if((c>>16&255)>70 && (c>>16&255)>(c&255)+10)gallery++;
        }
        require(gallery>260,"empty backdrop behind the first island");
        for(int state=1;state<8;state++)for(int x=10;x<370;x++)for(int y=6;y<19;y++)
            require(r.getRGB(x,y)==r.getRGB(state%2*384+x,state/2*192+y),"roof shifts with purchases");
        for(int state=0;state<8;state++)for(int flag=1;flag<=4;flag*=2)if((state&flag)==0){
            int changed=0,other=state|flag;
            for(int y=0;y<192;y++)for(int x=0;x<384;x++){
                int p=r.getRGB(state%2*384+x,state/2*192+y),q=r.getRGB(other%2*384+x,other/2*192+y);
                require(p>>>24==255&&q>>>24==255,"refuge transparency");
                if(p!=q)changed++;
            }
            require(changed>600&&changed<384*192/2,"building state not visibly localized "+state+"/"+flag+": "+changed);
        }
        System.out.println("OK "+checks+" equipment and refuge assertions");
    }
}
