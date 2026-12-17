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

    // Broad, weathered paving in the sewer quadrant. The stone network wraps
    // over the whole eight-cell material independently of the movement grid.
    private static void paveSewers(BufferedImage floor){
        int cols=9,rows=12;
        double[][] sites=new double[cols*rows][3];
        java.util.Random rand=new java.util.Random(1326);
        for(double[] site:sites)for(int k=0;k<3;k++)site[k]=rand.nextDouble()-.5;
        for(int y=0;y<QUAD;y++)for(int x=0;x<QUAD;x++){
            double u=(x%511)/511.,v=(y%511)/511.;
            double a=2*Math.PI*u,b=2*Math.PI*v;
            int pixel=floor.getRGB(x,y);
            int r=pixel>>16&255,g=pixel>>8&255,blue=pixel&255;
            double tone=(54*r+183*g+19*blue)/256.;
            double px=u*cols+.09*Math.sin(5*b+3*a)+.035*Math.cos(21*a-9*b);
            double py=v*rows+.12*Math.cos(4*a-3*b)+.03*Math.sin(17*b+19*a);
            double nearest=10,next=10,stone=0;
            int ix=(int)Math.floor(px),iy=(int)Math.floor(py);
            for(int j=iy-2;j<=iy+2;j++)for(int i=ix-2;i<=ix+2;i++){
                double[] site=sites[Math.floorMod(j,rows)*cols+Math.floorMod(i,cols)];
                double dx=px-i-.5-site[0]*.85,dy=py-j-.5-site[1]*.85;
                double length=dx*dx+dy*dy;
                if(length<nearest){
                    next=nearest;nearest=length;stone=site[2];
                }else if(length<next)next=length;
            }
            double seam=Math.sqrt(next)-Math.sqrt(nearest);
            double grain=Math.sin((x%511)*31.71+(y%511)*48.32+Math.cos(a*57+b*18));
            double pool=Math.sin(a+Math.sin(2*b))*Math.cos(2*b+.5*Math.sin(3*a));
            double l=96+(tone-136)*.66+11*stone+12*pool+3*grain;
            if(seam<.034)l-=18*(1-seam/.034);
            else if(seam<.072)l+=6*(1-(seam-.034)/.038);
            int red=(int)(l+9+.43*(r-tone)),green=(int)(l+1+.42*(g-tone));
            int cool=(int)(l-9+.4*(blue-tone));
            floor.setRGB(x,y,(Math.max(32,red)<<16)|(Math.max(30,green)<<8)|Math.max(25,cool));
        }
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
            // Short, broken highlights on the canal, periodic on both axes.
            double drift=.75*Math.sin(v*13)+.52*Math.cos(3*u+v*7);
            double swell=Math.sin(27*v+drift+1.4*Math.cos(4*u+v));
            double pool=Math.pow(Math.max(0,Math.cos(3*u+drift+1.6*Math.sin(v+u))),6);
            pool*=.12+.88*Math.pow(Math.sin(v*2+Math.cos(u*3)+.5*Math.sin(5*v)),4);
            double fleck=Math.pow(Math.max(0,swell),10)*pool;
            double value=depth*8+grain*.21+glint*25+fleck*42;
            int r=(int)Math.round(20+value*.64),g=(int)Math.round(55+value),b=(int)Math.round(49+value*.88);
            r+=(int)(fleck*44);
            image.setRGB(x,y,0xff000000|(Math.max(0,Math.min(255,r))<<16)|(Math.max(0,Math.min(255,g))<<8)|Math.max(0,Math.min(255,b)));
        }
        // Copy joints exactly (the trigonometric surface is periodic).
        for(int i=0;i<n;i++){image.setRGB(n-1,i,image.getRGB(0,i));image.setRGB(i,n-1,image.getRGB(i,0));}
        image.setRGB(n-1,n-1,image.getRGB(0,0));
        return image;
    }

    // 3 exposure levels at each of four shared vertices, one row group per biome.
    static BufferedImage roomShade(){
        int[] dark={0x091b17,0x101324,0x061124,0x241709,0x23050c};
        // Continuous plinth profiles, defined in wall distance rather than tile pixels.
        int[] lip={0xb1975e,0x8996a2,0x73949b,0xd3af6e,0xb26147};
        double[] depth={.72,.80,.69,.65,.73};
        int[] light={0xffca79,0xc0cef1,0x77d6e0,0xffdd85,0xf46245};
        BufferedImage atlas=new BufferedImage(9*32,45*32,BufferedImage.TYPE_INT_ARGB);
        for(int region=0;region<5;region++)for(int frame=0;frame<81;frame++){
            int a=frame%3,b=frame/3%3,c=frame/9%3,d=frame/27;
            for(int y=0;y<32;y++)for(int x=0;x<32;x++){
                double u=x/31.,v=y/31.;
                u=u*u*(3-2*u);
                v=v*v*(3-2*v);
                double occlusion=((a*(1-u)+b*u)*(1-v)+(c*(1-u)+d*u)*v)*.5;
                int tint=occlusion<.12?light[region]:dark[region];
                int alpha=(int)Math.round(occlusion<.12?12*(1-occlusion/.12):112*(occlusion-.12)/.88);
                // Keep the entire walkable centre free. Follow the shared
                // vertex field around corners, including diagonal contacts.
                double edge=occlusion-depth[region];
                if(edge>-.15){
                    double foot=Math.min(1,Math.max(0,(edge+.15)/.15));
                    alpha=(int)Math.round(alpha+(178-alpha)*foot);
                    double rim=Math.max(0,1-Math.abs(edge-.046)/.066);
                    if(region==3 || region==1)
                        rim=Math.max(rim,.66*Math.max(0,1-Math.abs(edge+.085)/.035));
                    if(region==4)rim=Math.pow(rim,.65);
                    rim*=region==3?.54:.68;
                    int base=dark[region],accent=lip[region];
                    tint=0;
                    for(int shift=0;shift<24;shift+=8){
                        int lo=(base>>shift)&255,hi=(accent>>shift)&255;
                        tint|=(int)Math.round(lo+(hi-lo)*rim)<<shift;
                    }
                }
                // Both walls can touch all four vertices of a one-tile lane.
                // Cap opacity across its playable centre without changing any edge.
                double centre=Math.min(1,Math.min(u*(1-u),v*(1-v))*6);
                alpha=Math.min(alpha,(int)Math.round(178-126*centre));
                atlas.setRGB(frame%9*32+x,(region*9+frame/9)*32+y,alpha<<24|tint);
            }
        }
        return atlas;
    }

    // Work in one continuous drawing space for the crown, piers and sill.
    // Split only at export. A bay covers one, two or three columns.
    static BufferedImage arcade(BufferedImage plate){
        BufferedImage out=new BufferedImage(384,2048,BufferedImage.TYPE_INT_ARGB);
        int[] stone={0x766646,0x535363,0x475062,0x987044,0x71393c};
        int[] shine={0xd3c184,0xb7bdd0,0x98d6db,0xffdb83,0xf5a27d};
        int[] black={0x091710,0x0b0c19,0x070b16,0x200f09,0x1e060f};
        int[] source={0,0,1,2,3};
        for(int r=0;r<5;r++)for(int n=1;n<=3;n++){
            int w=64*n,ox=n==3?0:n==2?192:320;
            for(int x=0;x<w;x++){
                double u=x/(w-1.),a=Math.sin(Math.PI*u),side=Math.min(x,w-1-x);
                double crown=4+26*(1-Math.pow(a,r==1?.40:r==3?.60:.85));
                double step=65+5*(1-a)+2*Math.sin(2*Math.PI*u)*a;
                for(int y=0;y<92;y++){
                    double grain=Math.sin(x*.72+y*.22)*Math.cos(.47*y-.19*x);
                    double rise=y-crown,d=y-step;
                    double spread=3.0+Math.max(0,59-y)*.036+Math.max(0,y-52)*.28;
                    if(r==2 || r==4)spread+=1.4*Math.sin(y*.19+r)+.6*grain;
                    double pier=side-spread;
                    int c=black[r],alpha=0;
                    if(y<64){
                        // Narrow highlights and a recessed inner edge follow the whole arch.
                        if(rise<6){
                            alpha=rise<0?95:125;
                            if(Math.abs(rise)<1.1){c=shine[r];alpha=148;}
                            if(rise>2 && rise<4){c=stone[r];alpha=128;}
                        }
                        if(r==3 && Math.abs(x-(w-1)*.5)<3 && rise<9){
                            c=shine[r];alpha=165;
                        }
                    }
                    if(d>=-8 && d<19){
                        alpha=(int)(125*Math.max(0,1-Math.abs(d)/19));c=black[r];
                        if(d<5){
                            alpha=202;
                            if(d>=-2 && d<0 || d>=3 && d<4)c=shine[r];
                            else if(d>=0 && d<3)c=stone[r];
                        }else if(r==3 || r==0){
                            double pool=Math.pow(a,4)*(.55+.35*grain);
                            c=shine[r];alpha=(int)(95*pool*(19-d)/14);
                        }
                    }
                    if(y>=15 && pier<5 && d<10){
                        if(pier>=0){
                            c=black[r];alpha=Math.max(alpha,(int)(155*(1-pier/5)));
                        }else{
                            int sample=plate.getRGB((int)(side*4+32*r),source[r]*192+(y*2)%190);
                            c=RegionalReliefArt.mix(stone[r],sample,.50);
                            alpha=221;
                            if(side<1.6 || d>7)c=black[r];
                            else if(pier> -1.25 || Math.abs(d-4)<.8 || Math.abs(d+7)<1)c=shine[r];
                            else if(d>4 || d< -5 && d> -7 || Math.sin(side*2.7+.05*y)>.76)
                                c=RegionalReliefArt.mix(c,black[r],.63);
                        }
                        alpha=(int)(alpha*Math.min(1,(y-15)/8.));
                    }
                    if(y>=64)alpha=(int)(alpha*Math.min(1,(91-y)/9.));
                    if(alpha>0)out.setRGB(ox+x,r*128+y,(alpha<<24)|(c&0xffffff));
                }
            }
        }
        // Preserve the first 60 frame IDs. Each biome adds 18 corner
        // combinations and eight wall/water pairs in the same texture.
        for(int r=0;r<5;r++)for(int k=0;k<26;k++){
            int id=60+26*r+k,ox=id%6*64,oy=id/6*64;
            boolean corner=k<18;
            int mask=corner?k/6+1:k-17;
            int left=corner?mask&1:mask%3,right=corner?mask>>1:mask/3;
            if(corner){
                int[] base=out.getRGB(k%6*64,r*128+64,64,64,null,0,64);
                out.setRGB(ox,oy,64,64,base,0,64);
            }
            for(int dir=0;dir<2;dir++){
                int edge=dir==0?left:right;
                if(edge==0)continue;
                boolean wet=edge==2;
                for(int y=0;y<64;y++){
                    if(corner && y<=4)continue;
                    double t=y/63.,env=Math.sin(Math.PI*t);
                    double curve=env*env*(2.5+1.5*Math.sin(6.28*t+r));
                    double bend=corner?12*Math.pow(Math.max(0,1-y/26.),2):0;
                    double lip=(wet?4.5:7.5)+curve+bend;
                    for(int x=0;x<24;x++){
                        double d=x-lip;
                        if(d>=5)continue;
                        int px=ox+(dir==0?x:63-x);
                        double noise=env*Math.sin(1.7*x+.76*y+r);
                        int rgb=black[r],alpha=0;
                        if(d>=0){
                            alpha=(int)(117*(1-d/5));
                        }else{
                            int sample=plate.getRGB(41*r+x*2,source[r]*192+32+(int)(env*109));
                            rgb=RegionalReliefArt.mix(stone[r],sample,.36+.14*noise);
                            alpha=wet?155:200;
                            if(x==0 || d< -3 && d> -4.5)rgb=black[r];
                            else if(d>=-1.6){
                                int bevel=wet?0x86b9ae:shine[r];
                                rgb=RegionalReliefArt.mix(rgb,bevel,(dir==0?.72:.46)+.12*noise);
                            }else if(d< -5){
                                double rib=Math.cos(.91*d+env*Math.sin(.17*y+r));
                                rgb=RegionalReliefArt.mix(rgb,black[r],.36+.29*rib);
                            }
                        }
                        // Meet the original pier without covering the visible walking line.
                        if(corner && y<19){
                            int old=out.getRGB(px,oy+y);
                            double fade=Math.min(1,Math.max(0,(y-4)/15.));
                            if((old>>>24)>0){
                                rgb=RegionalReliefArt.mix(old,rgb,fade);
                                alpha=(int)Math.round((old>>>24)*(1-fade)+alpha*fade);
                            }else alpha=(int)Math.round(alpha*fade);
                        }
                        out.setRGB(px,oy+y,(alpha<<24)|(rgb&0xffffff));
                    }
                }
            }
        }
        // Preserve the original frame numbers in a wider, shorter texture.
        BufferedImage packed=new BufferedImage(960,1856,BufferedImage.TYPE_INT_ARGB);
        for(int f=0;f<190;f++){
            int[] tile=out.getRGB(f%6*64,f/6*64,64,64,null,0,64);
            packed.setRGB(f%15*64,f/15*64,64,64,tile,0,64);
        }
        for(int r=0;r<5;r++)for(int k=0;k<10;k++){
            int id=190+r*10+k;
            boolean wet=k>=8,open=k>=4&&!wet;
            int dir=wet?(k-8)*2:k%4;
            for(int u=0;u<64;u++)for(int v=0;v<22;v++){
                double a=Math.sin(Math.PI*u/63.);
                double line=wet?5+3*a+1.6*Math.sin(.28*u)*a:5+(open?3:6)*a;
                double d=v-line;
                int color=black[r],alpha=0;
                if(d<5){
                    alpha=(int)(143*Math.min(1,(5-d)/6));
                    if(d<0){
                        int grain=plate.getRGB(r*53+u,source[r]*192+42+v*3);
                        color=RegionalReliefArt.mix(stone[r],grain,.58);
                        if(d> -1.35)color=wet?0x86b9ae:shine[r];
                        else if(d> -3 || (!wet && (u+3)%14==0))color=black[r];
                        alpha=wet?166:194;
                    }
                }
                if(!wet){
                    double jamb=Math.abs(Math.min(u,63-u)-7-.22*v);
                    if(jamb<5 && v<17){
                        color=jamb<1.3?shine[r]:jamb<3?stone[r]:black[r];
                        alpha=218;
                    }
                    if(open && d>0 && Math.abs(31.5-u)<12+.4*v){
                        color=shine[r];alpha=(int)(68*(1-v/22.)*a);
                    }
                }
                int x=dir==0?u:dir==1?63-v:dir==2?63-u:v;
                int y=dir==0?v:dir==1?u:dir==2?63-v:63-u;
                if(alpha>0)packed.setRGB(id%15*64+x,id/15*64+y,(alpha<<24)|(color&0xffffff));
            }
        }
        // Draw the entire recess before dividing it into facade and floor tiles.
        for(int r=0;r<5;r++)for(int n=4;n<=6;n++){
            int start=240+r*30+(n==4?0:n==5?8:18);
            int w=n*64, panel=(r==1 || n==5 && r!=0)?576:0;
            for(int x=0;x<w;x++){
                double u=x/(w-1.),arch=Math.sin(Math.PI*u);
                double side=Math.min(x,w-1-x);
                double crest=2+10*(1-arch);
                double sill=64+10*(1-arch)+1.4*Math.sin(6*Math.PI*u)*arch;
                double focus=Math.exp(-Math.pow((u-.50)*6,2));
                int sx=panel+Math.min(575,(int)(576*(u+.022*Math.sin(2*Math.PI*u))));
                for(int y=0;y<92;y++){
                    double v=(y-crest)/(sill-crest),d=y-sill;
                    int sy=source[r]*192+Math.max(0,Math.min(191,(int)(v*191)));
                    int color=plate.getRGB(sx,sy)&0xffffff,alpha=255;
                    double shade=.11+.33*(1-arch)+.14*Math.max(0,.35-v);
                    if(r==1){
                        int gray=((color>>16&255)+2*(color>>8&255)+(color&255))/4;
                        color=RegionalReliefArt.mix(gray*0x010101,stone[r],.28);
                        int bar=(int)Math.round(x+4*(.5-u)*v)%13;
                        if(v>.28 && side>16 && bar<3)
                            color=bar==0?0x858391:black[r];
                    }
                    color=RegionalReliefArt.mix(color,black[r],shade);
                    if(v<0)color=RegionalReliefArt.mix(stone[r],black[r],.55);
                    if(Math.abs(y-crest)<1.1)color=RegionalReliefArt.mix(color,shine[r],.52);
                    if(side<5)color=RegionalReliefArt.mix(color,black[r],(5-side)/6);
                    if(r==1 && v>0 && v<1){
                        double dx=side-23,dy=y-39;
                        double glow=Math.exp(-dx*dx/480-dy*dy/315);
                        color=RegionalReliefArt.mix(color,0xf2761b,.56*glow);
                        // Paired hanging lamps leave the grille readable at phone scale.
                        if(Math.abs(dx)<1.4 && dy< -6)color=black[r];
                        if(Math.abs(dx)<5 && Math.abs(dy)<8){
                            color=Math.abs(dx)>3 || Math.abs(dy)>5?0x563317:0xffac36;
                            if(Math.abs(dx)<1.8 && Math.abs(dy)<4.4)color=0xffef99;
                        }
                    }
                    if(d>=0){
                        color=black[r];
                        if(d<2.1)color=RegionalReliefArt.mix(stone[r],shine[r],1-Math.abs(1-d)*.76);
                        else if(d<5)color=RegionalReliefArt.mix(stone[r],black[r],.43);
                        else if(d<6)color=stone[r];
                        else{
                            double fade=Math.max(0,1-(d-6)/12.);
                            alpha=(int)(175*fade);
                            if(focus>.2 && r!=1){
                                color=RegionalReliefArt.mix(black[r],shine[r],focus*.66);
                                alpha=(int)(112*fade);
                            }
                        }
                    }
                    int id=start+x/64+(y>=64?n:0);
                    packed.setRGB(id%15*64+x%64,id/15*64+y%64,(alpha<<24)|color);
                }
            }
        }
        // Worn floor inlays are painted across nine tiles. No bright centre
        // or hard outline that could be mistaken for an interactive marker.
        for(int r=0;r<5;r++)for(int x=0;x<192;x++)for(int y=0;y<192;y++){
            double dx=x-95.5,dy=(y-95.5)*1.22;
            double a=Math.atan2(dy,dx),rad=Math.hypot(dx,dy);
            double wear=.59+.22*Math.sin(.11*x+.19*y)+.15*Math.sin(.64*x-.33*y);
            double d;
            if(r==0){
                double ring=rad+1.6*Math.cos(8*a);
                d=Math.min(Math.abs(ring-68),Math.abs(ring-74));
                if(rad>39 && rad<62)d=Math.min(d,Math.abs(5*Math.sin(10*a+.022*rad)));
            }else if(r==1){
                double diagonal=Math.abs(dx)+Math.abs(dy);
                d=Math.min(Math.abs(diagonal-82),Math.abs(diagonal-74));
                if(rad>31 && rad<56)d=Math.min(d,Math.abs(Math.abs(dx)-Math.abs(dy)));
            }else if(r==2){
                double spiral=rad*.26-a;
                d=Math.abs(3.9*Math.sin(spiral));
                if(rad<16 || rad>64+10*Math.sin(3*a))continue;
                if(Math.cos(18*a-rad*.10)>.94)d*=.34;
            }else if(r==3){
                double petals=47+16*Math.cos(8*a);
                d=Math.min(Math.abs(rad-petals),Math.abs(rad-76));
                if(rad>66 && rad<78)d=Math.min(d,Math.abs(6*Math.sin(16*a)));
            }else{
                double vein=a*5+Math.sin(rad*.062)*1.2;
                d=Math.abs(Math.sin(vein)*rad*.23);
                if(rad<22)continue;
                if(Math.cos(rad*.37)>.18)d=Math.min(d,Math.abs(6*Math.sin(vein*2+.06*rad)));
            }
            if(d>2.65 || rad>90)continue;
            int id=390+9*r+3*(y/64)+x/64;
            int alpha=(int)(Math.min(1,(90-rad)/16)*wear*(d<1.1?114:69)*(1-d/3.2));
            int c=d<1.1?black[r]:shine[r];
            packed.setRGB(id%15*64+x%64,id/15*64+y%64,alpha<<24|c);
        }
        return packed;
    }

    static BufferedImage bounce(){
        BufferedImage out=new BufferedImage(144,720,BufferedImage.TYPE_INT_ARGB);
        int[] ambient={0xebc37a,0xe9aa72,0x93bcd6,0xffdb94,0xec886b};
        int[] water={0x4ab590,0x6287b7,0x28bfcf,0x36bfa6,0xb34743};
        int[] shadow={0x071811,0x0d0d1a,0x030d21,0x261815,0x1e060f};
        for(int r=0;r<5;r++)for(int f=0;f<81;f++)for(int y=0;y<16;y++)for(int x=0;x<16;x++){
            double u=x/15.,v=y/15.;
            u=u*u*(3-2*u);v=v*v*(3-2*v);
            double dark=0,wet=0;
            for(int j=0,code=f;j<4;j++,code/=3){
                double w=(j%2==0?1-u:u)*(j<2?1-v:v);
                if(code%3==0)dark+=w;
                if(code%3==2)wet+=w;
            }
            int color=RegionalReliefArt.mix(ambient[r],water[r],Math.min(1,wet*1.6));
            color=RegionalReliefArt.mix(color,shadow[r],Math.min(1,dark*2.35));
            int alpha=(int)Math.round(9+51*dark+36*wet);
            out.setRGB(f%9*16+x,(r*9+f/9)*16+y,alpha<<24|color);
        }
        return out;
    }

    private static void grade(BufferedImage lit){
        // Keep the 512px period exact, including the last sample.
        for(int q=1;q<=3;q++)for(int y=0;y<512;y++)for(int x=0;x<512;x++){
            int ix=x+(q%2)*512,iy=y+(q/2)*512;
            int rgb=lit.getRGB(ix,iy);
            double u=2*Math.PI*(x%511)/511.,v=2*Math.PI*(y%511)/511.;
            double pools=Math.cos(u+Math.sin(2*v))*Math.sin(v+.52*Math.sin(3*u));
            int shadow=q==1?0x0c1830:q==2?0x2d2624:0x240b18;
            double strength=(q==1?.17:q==2?.27:.24)+.11*pools;
            int c=RegionalReliefArt.mix(rgb,shadow,strength);
            double fracture=Math.sin(6*u+2*Math.cos(v)+Math.sin(4*v+u));
            if(q==3 && Math.abs(fracture)<.053)c=RegionalReliefArt.mix(c,0x651629,.32);
            if(q==1 && fracture>.955)c=RegionalReliefArt.mix(c,0x547686,.16);
            lit.setRGB(ix,iy,c);
        }
    }

    static BufferedImage waterFor(BufferedImage source,int r){
        BufferedImage surface=sewerWater(source);
        int[] deep={0x143731,0x132339,0x092439,0x0b413f,0x371826};
        int[] light={0xa2cbac,0xdaa36e,0x6bbccc,0xbad8a8,0xd66a48};
        for(int y=0;y<256;y++)for(int x=0;x<256;x++){
            double u=2*Math.PI*(x%255)/255.,v=2*Math.PI*(y%255)/255.;
            double current=Math.cos(5*u+Math.sin(v*3)+.68*Math.cos(u+v));
            double crest=Math.max(0,Math.sin(v*(11+r)+1.4*current+.6*Math.sin(3*u)));
            double ripple=Math.pow(crest,14)*Math.pow(Math.max(0,current),4);
            int base=surface.getRGB(x,y);
            double glint=Math.max(0,((base>>8&255)-34)/160.);
            surface.setRGB(x,y,RegionalReliefArt.mix(deep[r],light[r],glint+.24*ripple));
        }
        return surface;
    }

    public static void main(String[] args) throws IOException {
        if(args.length<2||args.length>3)throw new IllegalArgumentException("source assets, generated assets, [plate]");
        BufferedImage plate=ImageIO.read(new File(args.length==3?args[2]:"docs/abyss/art/arcades.jpg"));
        if(plate==null||plate.getWidth()!=1152||plate.getHeight()!=768)throw new IOException("Invalid architecture plate");
        BufferedImage lit=seamless(ImageIO.read(new File(args[0],"abyss/v4/regions.jpg")));
        File output=new File(args[1],"abyss/v4");
        if(!output.isDirectory()&&!output.mkdirs())throw new IOException("Cannot create "+output);
        BufferedImage source=lit;
        lit=new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_RGB);
        lit.setData(source.getRaster());
        paveSewers(lit);
        grade(lit);
        String[] channels={"sewers","prison","caves","city","halls"};
        for(int r=1;r<5;r++)if(!ImageIO.write(waterFor(source,r),"png",
                new File(output,channels[r]+"-water.png")))throw new IOException("water atlas");
        if(!ImageIO.write(bounce(),"png",new File(output,"bounce.png")))throw new IOException("light atlas");
        BufferedImage remembered=memory(lit);
        if(!ImageIO.write(arcade(plate),"png",new File(output,"arcade.png")) ||
           !ImageIO.write(roomShade(),"png",new File(output,"room-shade.png")) ||
           !ImageIO.write(lit,"png",new File(output,"regions-seamless.png")) ||
           !ImageIO.write(remembered,"png",new File(output,"regions-memory.png")) ||
           !ImageIO.write(combined(lit,remembered),"png",new File(output,"regions-floor.png")) ||
           !ImageIO.write(sewerWater(source),"png",new File(output,"sewers-water.png")))
            throw new IOException("PNG encoder unavailable");
        String[] regions={"sewers","caves","city","halls"};
        for(int region=0;region<regions.length;region++) {
            String name=regions[region]+"-relief.png";
            if(!ImageIO.write(RegionalReliefArt.render(source,plate,region),"png",new File(output,name)))
                throw new IOException("Cannot encode "+name);
        }
        System.out.println("RegionalFloorArt: two periodic floors and four painted relief atlases");
    }
}

/** New architectural modules, independent of the historical 16px wall art. */
final class RegionalReliefArt {
    static final int S=96, COLS=8, ROWS=23;
    private static int clamp(int x) {return Math.max(0,Math.min(255,x));}
    static int mix(int a,int b,double t) {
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
    // All pixels are baked once at build time. The only source in addition to the
    // floor materials is a four-band plate of original painted wall elevations.
    private static final int[] STONE={0x878268,0x6a6770,0x948267,0x773b38};
    private static final int[] LIGHT={0xd8c697,0xc0ad8e,0xffdfac,0xe3aa80};
    private static final int[] SHADE={0x0c1814,0x0b121e,0x201c1a,0x220e15};
    private static int patina(BufferedImage source,int region,int x,int y) {
        return source.getRGB(512*(region%2)+Math.floorMod(x,512),512*(region/2)+Math.floorMod(y,512));
    }

    private static BufferedImage bay(BufferedImage plate,int region,int n,int family){
        int w=n*S, left=family*576, top=region*192;
        // Narrow cells use a single detail, never a squeezed three-cell arch.
        int from=0,to=576;
        if(n==1){
            from=new int[][]{{0,193},{215,310},{107,187},{2,186}}[region][family];
            to=from+191;
        }else if(n==2){
            from=family==0?80:63;to=from+432;
        }
        BufferedImage b=new BufferedImage(w,S,BufferedImage.TYPE_INT_RGB);
        BufferedImage ink=new BufferedImage(w,S,BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g=pen(ink);
        g.drawImage(plate,0,0,w,S,left+from,top+3,left+to,top+188,null);
        g.dispose();
        for(int x=0;x<w;x++){
            double t=x/(double)(w-1), arch=Math.sin(Math.PI*t);
            double rise=arch*(9+family*3+2*Math.cos(4*Math.PI*t));
            double crest=14-rise;
            double sill=87+arch*(6+1.6*Math.sin(13*t+family));
            for(int y=0;y<S;y++){
                double v=(y-crest)/(sill-crest);
                int c=ink.getRGB(x,Math.max(0,Math.min(95,(int)(v*96))));
                // Darken the recessed surfaces. Preserve local contrast in the painted glass.
                c=mix(c,SHADE[region],(region==2?.21:.12)+.19*(1-arch));
                if(v<0)c=mix(SHADE[region],STONE[region],Math.max(0,.35+(y-crest)*.03));
                if(v>1)c=mix(STONE[region],SHADE[region],Math.min(.94,.46+(y-sill)*.13));
                if(Math.abs(y-crest)<1.2)c=mix(c,LIGHT[region],.48);
                if(Math.abs(y-sill)<.9)c=mix(c,LIGHT[region],.37);
                double margin=Math.min(x,w-1-x);
                int edge=mix(STONE[region],SHADE[region],.7+.22*Math.cos(y*.11));
                b.setRGB(x,y,mix(edge,c,Math.min(1,margin/7.)));
            }
        }
        return b;
    }

    // One winding profile at each exposed edge. It returns to the same section at
    // the tile boundary. A radial continuation connects diagonal-only neighbours.
    private static double profile(double along,int region){
        double t=along/(S-1),e=Math.sin(Math.PI*t);
        return 23+e*e*(11+5*Math.sin(7*t+region)+1.4*Math.cos(31*t));
    }
    private static BufferedImage stone(BufferedImage source,int region,int sides,int corners){
        BufferedImage b=new BufferedImage(S,S,BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<S;y++)for(int x=0;x<S;x++){
            int u=Math.min(x,95-x),v=Math.min(y,95-y);
            double d=-100;
            if((sides&1)!=0)d=profile(x,region)-y;
            if((sides&2)!=0)d=Math.max(d,profile(y,region)-(95-x));
            if((sides&4)!=0)d=Math.max(d,profile(y,region)-x);
            int bit=y<48?(x<48?1:2):(x<48?8:4);
            if((corners&bit)!=0)d=Math.max(d,23-Math.hypot(u,v));
            // Fillet the inside of a bend instead of intersecting two straight strips.
            if(region==0 && (sides&1)!=0 && (sides&6)!=0){
                double a=profile(x,0)-y;
                double flank=profile(y,0)-((sides&6)==6?u:(sides&2)!=0?95-x:x);
                double k=Math.max(0,1-Math.abs(a-flank)/32.);
                d+=8*k*k*Math.min(1,Math.min(u,v)/9.);
            }
            // Local stone grain recedes into the surrounding void.
            double blend=Math.min(1,Math.min(u,v)/6.);
            double rough=blend*(Math.sin(.19*x+.12*y)+.55*Math.cos(.41*y-.13*x));
            d+=rough;
            int c=mix(STONE[region],patina(source,region,x+117,y+165),blend*.45);
            c=mix(c,SHADE[region],.14+.62*Math.min(1,Math.abs(d-9)/22));
            if(d<0)c=mix(c,0x06080a,Math.min(1,.25-d/12));
            else if(d<1.6)c=mix(c,LIGHT[region],.32);
            else if(d<5)c=mix(c,SHADE[region],.74);
            else if(d<7)c=mix(c,LIGHT[region],.74);
            else if(d>10&&d<13)c=mix(c,SHADE[region],.41);
            if(d>0&&d<21){
                double vein=Math.sin((x+y)*.17+d*.16+rough*.25);
                if(vein>.96)c=mix(c,SHADE[region],blend*.63);
                if(region==3&&vein<-.89)c=mix(c,0x9c3224,blend*.61);
            }
            if(region==0 && d>0){
                double grain=Math.sin(x*63.1+y*39.4+Math.sin(x*y))*Math.sin(17.2*x-5.3*y);
                int oldStone=material(source,false,x+178,y+94,0x423921,.34+.30*grain);
                double worn=blend*Math.min(1,d/6)*Math.min(1,Math.max(0,(22-d)/6));
                c=mix(c,oldStone,.62*worn);
            }
            b.setRGB(x,y,c);
        }
        return b;
    }
    // A lip at the foot of the screen. The upper two thirds are always transparent.
    private static BufferedImage crown(BufferedImage source,int region,int mask){
        BufferedImage b=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        for(int x=0;x<S;x++){
            int edge=Math.min(x,95-x);
            double t=x/95.,e=Math.sin(Math.PI*t);
            double lift=16+e*e*(7+2*Math.cos(t*10+region));
            if((mask&(x<48?1:2))==0)lift-=12*Math.pow(Math.max(0,1-edge/26.),2);
            for(int y=64;y<S;y++){
                double d=lift-(95-y);
                if(d < -5)continue;
                int a=255;
                int c=mix(STONE[region],patina(source,region,x+180,y+49),Math.min(1,edge/7.)*.43);
                if(d<0){a=(int)((d+5)*32);c=SHADE[region];}
                else if(d<2)c=SHADE[region];
                else if(d<3.6)c=mix(c,LIGHT[region],.76);
                else if(d<6)c=mix(c,SHADE[region],.38);
                else c=mix(c,SHADE[region],Math.min(.85,(d-6)/18));
                if(d>2&&edge>3&&Math.sin(.21*x+.25*d)>.94)c=mix(c,SHADE[region],.53);
                if(region==0 && d>2){
                    double grain=Math.sin(12.318*x+7.418*y+Math.sin(x*y))*Math.cos(17.2*y-5.3*x);
                    double w=Math.min(1,edge/7.)*Math.min(1,(d-2)/4);
                    c=mix(c,material(source,false,x+25,y+154,0x272317,.31+.29*grain),.56*w);
                }
                b.setRGB(x,y,(a<<24)|(c&0xffffff));
            }
        }
        return b;
    }

    private static double distance(int x,int y,int mask,boolean wet) {
        boolean east=x>=S/2,south=y>=S/2;
        int a=east?S-1-x:x,b=south?S-1-y:y;
        boolean v=(mask&(east?2:8))!=0,h=(mask&(south?4:1))!=0;
        boolean corner=(mask&(south?(east?32:64):(east?16:128)))!=0;
        if(v&&h){
            double radius=wet?45:24;
            return a<radius&&b<radius?radius-Math.hypot(radius-a,radius-b):Math.min(a,b);
        }
        if(v||h)return v?a:b;
        return corner?Math.hypot(a,b):1000;
    }
    private static void rim(BufferedImage atlas,BufferedImage source,boolean cave,int id,int mask,boolean wet) {
        int ox=(id%COLS)*S,oy=(id/COLS)*S;
        for(int y=0;y<S;y++)for(int x=0;x<S;x++){
            double d=distance(x,y,mask,wet);
            if(wet){
                // Only the water cell changes. Match cross-sections at tile seams,
                // and use the local limestone or shale for the outside of each arc.
                int u=Math.min(x,95-x),v=Math.min(y,95-y);
                double envelope=Math.min(1,Math.min(u,v)/6.);
                double ripple=Math.sin(x*.17+y*.09)+.53*Math.cos(x*.43-y*.32);
                double wave=Math.sin((u>v?u:v)*Math.PI/95.);
                d-=envelope*(ripple*.85+wave*wave*.84);
                if(!cave && Integer.bitCount(mask&15)==1){
                    // Wrap a single exposed shore back to its section at each seam.
                    int t=(mask&5)!=0?x:y;
                    double amp=Math.sin(Math.PI*t/95);
                    d-=envelope*amp*amp*(7.5+2*Math.sin(.094*t));
                }
                if(d>=8.4)continue;
                int c,alpha=255;
                int stone=material(source,cave,x+127,y+229,cave?0x8c8275:0x938f70,.72*envelope);
                if(d< -2)c=mix(stone,SHADE[cave?1:0],.17);
                else if(d<0)c=mix(stone,LIGHT[cave?1:0],.68);
                else if(d<2.1)c=mix(STONE[cave?1:0],stone,.55);
                else if(d<3.6)c=mix(stone,LIGHT[cave?1:0],.78);
                else if(d<5.4)c=mix(stone,SHADE[cave?1:0],.69);
                else if(d<6.4)c=cave?0x6293a0:0x74a694;
                else {c=cave?0x132732:0x10332c;alpha=(int)((8.4-d)*80);}
                atlas.setRGB(ox+x,oy+y,(alpha<<24)|c);
                continue;
            }
            // End before the center even on corners; keep objects and paths readable.
            if(d>=13)continue;
            double n=Math.sin(x*.31+y*.14)*.9+Math.sin(y*.39-x*.18)*.7;
            double taper=cave?1:Math.min(1,Math.min(Math.min(x,95-x),Math.min(y,95-y))/6.);
            d+=n*taper;
            int c,alpha=255;
            if(d<2)c=cave?0x33343a:0x303d33;
            else if(d<5)c=material(source,cave,x+181,y+97,cave?0x8f826c:0x879378,.45*taper);
            else if(d<6.4)c=cave?0xc0ad8e:0xc2c5a1;
            else if(d<9)c=material(source,cave,x+181,y+97,cave?0x605a50:0x65705c,.45*taper);
            else {c=cave?0x131e29:0x152a23;alpha=(int)Math.max(0,Math.min(115,115*(13-d)/4));}
            if(!cave){
                // Broken highlights, moss and a cast shadow at the foot of the wall.
                double grain=Math.sin(x*63.1+y*39.4)*Math.sin(17.2*x-5.3*y);
                int moss=material(source,false,x+215,y+107,0x312f1a,.27+.22*grain);
                c=mix(c,moss,taper*(.48+.24*grain));
                if(d<5)c=mix(c,0x151d17,taper*.39);
            }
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

    private static void put(java.awt.Graphics2D g,int id,BufferedImage tile){
        g.drawImage(tile,id%COLS*S,id/COLS*S,null);
    }

    // The recess is painted as a single elevation before slicing. Stone voussoirs
    // converge toward the same spring line, even across a three-cell module.
    private static BufferedImage recess(BufferedImage source,BufferedImage plate,int n){
        BufferedImage b=bay(plate,0,n,1);
        int width=b.getWidth(),cx=width/2;
        java.util.Random rand=new java.util.Random(4719+n);
        for(int x=0;x<width;x++)for(int y=0;y<S;y++){
            double dx=(x+.5-cx)/(cx-13.),dy=Math.max(0,77-y)/65.;
            double radius=Math.hypot(dx,dy),depth=(1-radius)*65;
            double angle=Math.atan2(dy,dx);
            double block=angle*(n==2?17:23)/Math.PI;
            // Keep the side stones staggered below the spring line.
            if(y>=77)block+=(dx<0?1:-1)*(.5+(y-77)/8.);
            double seam=block-Math.floor(block);
            int grain=patina(source,0,x+137,y+292);
            double grainNoise=rand.nextGaussian();
            int rgb;
            if(depth< -5 || y>88+3*Math.sin(Math.PI*x/width)){
                // Blend the buttresses back into the existing cut-stone surround.
                rgb=mix(b.getRGB(x,y),SHADE[0],.17);
            }else if(depth<10){
                double light=.36+.14*Math.sin(16*Math.floor(block))+.13*grainNoise;
                rgb=mix(0x282821,0xb7a783,light);
                int stone=plate.getRGB(190+(x*2+71)%192,5+(y*3+13)%20);
                rgb=mix(rgb,mix(stone,grain,.12),.51);
                if(seam<.065 || depth< -3 || depth>8)rgb=mix(rgb,0x151710,.79);
                else if(seam<.14 || depth< -2 || depth>6.8)rgb=mix(rgb,0xf2cc81,.41);
                if(y>70)rgb=mix(rgb,0x141d13,(y-70)*.032);
                if(depth<0 && Math.sin(x*.31+y*.12)>.65)rgb=mix(rgb,0x353c11,.55);
            }else{
                double band=Math.exp(-Math.pow((depth-14)/3,2))+.4*Math.exp(-Math.pow((depth-22)/2,2));
                double glow=Math.exp(-5*dx*dx-Math.pow((y-81)/22.,2));
                int inner=plate.getRGB(118+Math.floorMod(x*2,311),61+y);
                rgb=mix(0x05100f,0x246057,glow*.76);
                rgb=mix(rgb,0x876432,band*(.63+.08*grainNoise));
                rgb=mix(rgb,inner,.15+.12*band);
                if(depth<12)rgb=mix(rgb,0x071010,.84);
                if(y>82 && Math.sin(.8*y+.13*x+grainNoise)>0)
                    rgb=mix(rgb,0x83a789,glow*rand.nextDouble()*.74);
                rgb=mix(rgb,grain,.05+.025*grainNoise);
            }
            double fade=Math.min(1,Math.min(x,width-1-x)/9.);
            b.setRGB(x,y,mix(b.getRGB(x,y),rgb,fade));
        }
        java.awt.Graphics2D g=pen(b);
        g.clipRect(2,2,width-4,S-5);
        for(int side:new int[]{-1,1}){
            for(int j=0;j<12;j++){
                double x=cx+side*(.36+rand.nextDouble()*.57)*(cx-13);
                root(g,rand,x,4+rand.nextInt(8),1.58+side*.55,4+rand.nextInt(6),2+j%2);
            }
            for(int j=0;j<20;j++){
                double dx=side*(.20+rand.nextDouble()*.66);
                double x=cx+dx*(cx-13),y=76-59*Math.sqrt(1-dx*dx);
                double len=5+rand.nextDouble()*Math.min(32,78-y);
                if(j%6==0)root(g,rand,x,y,1.56,len*.42,3);
                else stroke(g,new java.awt.geom.QuadCurve2D.Double(x,y,x+2,y+len*.5,x-1,y+len),
                        j%2==0?0xaf667044:0xb4243d30,.85f);
            }
        }
        // A suspended bronze reliquary and a broken reflection in the channel.
        int cy=n==2?51:45;
        g.setPaint(new java.awt.RadialGradientPaint(cx,cy,32,new float[]{0,.32f,1},
                new java.awt.Color[]{new java.awt.Color(0xe6ffac43,true),new java.awt.Color(0x599a5523,true),new java.awt.Color(0x00964b24,true)}));
        g.fillOval(cx-32,cy-32,64,64);
        for(int y=4;y<cy-9;y+=4)stroke(g,new java.awt.geom.Ellipse2D.Double(cx-1,y,2,5),0xffb79a5f,.8f);
        java.awt.Polygon lamp=new java.awt.Polygon(new int[]{cx,cx+6,cx+4,cx,cx-4,cx-6},
                new int[]{cy-10,cy-4,cy+6,cy+10,cy+6,cy-4},6);
        g.setColor(new java.awt.Color(0xffc460));g.fill(lamp);
        stroke(g,lamp,0xff3e2e1b,2.4f);
        stroke(g,new java.awt.geom.Line2D.Double(cx,cy-4,cx,cy+4),0xfffff1ae,2.4f);
        for(int j=0;j<15;j++){
            int y=81+rand.nextInt(10),x=cx-10+rand.nextInt(17);
            g.setColor(new java.awt.Color(255,195,95,60+rand.nextInt(130)));
            g.drawLine(x,y,x+rand.nextInt(6),y);
        }
        g.dispose();
        return b;
    }

    private static BufferedImage support(BufferedImage source,BufferedImage plate,boolean water){
        BufferedImage b=new BufferedImage(S,S,BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g=pen(b);
        java.util.Random rand=new java.util.Random(239);
        if(water){
            g.clipRect(0,0,46,22);
            // A broken reflection under the two end piers. Fade out before
            // the next cell, even when only one pier is visible through fog.
            for(int y=0;y<22;y++){
                double drift=3*Math.sin(.63*y)+rand.nextGaussian()*1.8;
                double opacity=(.64+.32*rand.nextDouble())*Math.pow(1-y/22.,.85);
                for(int x=1;x<46;x++){
                    double fade=Math.min(1,Math.min(x,46-x)/6.);
                    int u=(int)(78+2.25*x+drift+2*Math.sin(.17*x+.52*y));
                    int v=(int)(181-6.7*y+2*Math.cos(.22*x+y));
                    int c=mix(plate.getRGB(u,v),0x10554e,.29+y*.006);
                    b.setRGB(x,y,((int)(255*opacity*fade)<<24)|c);
                }
            }
            // Short submerged spur and thin ripples. Leave the water centre clear.
            for(int y=0;y<13;y++)for(int x=1;x<22-y*.54;x++){
                int c=material(source,false,x+161,y+195,0x35443b,.23);
                c=mix(c,0x102d27,.2+.6*y/13.);
                b.setRGB(x,y,((248-y*11)<<24)|c);
            }
            for(int j=0;j<31;j++){
                int x=rand.nextInt(28)+1,y=1+rand.nextInt(19);
                stroke(g,new java.awt.geom.Line2D.Float(x,y,x+2+rand.nextInt(14),y-.7f),
                        j%4==0?0x97e6c782:0x7971bdaf,.75f);
            }
        }else{
            // The return stands on the wall cell. Even the capital stops at its edge.
            for(int y=4;y<S;y++){
                boolean cap=y<22 || y>80;
                int width=cap?20+(int)Math.round(1.7*Math.cos(y*1.6)):15;
                for(int x=0;x<width;x++){
                    double rib=(Math.sin(x*.91)+1)/2;
                    double v=cap?.37+.34*Math.cos(y*1.6):.17+.59*rib;
                    int c=mix(0x17231e,0xbda577,v+.08*rand.nextGaussian());
                    c=material(source,false,x+124,y+298,c,.19);
                    int stone=plate.getRGB(830+x*2,Math.min(190,y*2+1));
                    c=mix(c,stone,.68);
                    if(y==10||y==19||y==82||y==88)c=mix(c,0xc9ae71,.56);
                    if(x<2||x==width-1)c=mix(c,0x0a100f,.70);
                    b.setRGB(x,y,0xff000000|c);
                }
            }
            g.clipRect(0,3,23,92);
            root(g,rand,16,6,1.7,16,4);
            root(g,rand,20,91,-1.92,12,3);
        }
        g.dispose();
        return b;
    }

    // Follow the existing roof contour across the complete span. Sample
    // the arch masonry by angle so joints bend with the load-bearing ribs.
    private static void sewerRoof(BufferedImage atlas,BufferedImage plate,int first,int count){
        int width=S*count;
        BufferedImage span=atlas.getSubimage(first%COLS*S,first/COLS*S,width,S);
        int[] crest=new int[width];
        for(int x=0;x<width;x++){
            int top=0;
            while(top<S && (span.getRGB(x,top)>>>24)==0)top++;
            crest[x]=top;
            double t=x/(double)(width-1);
            double edge=Math.min(1,Math.min(x,width-1-x)/9.);
            double angle=.31+2.51*t;
            for(int y=top;y<90;y++){
                int old=span.getRGB(x,y);
                double d=y-top,depth=d/(90-top);
                double rib=d-7*Math.sin(Math.PI*t)-2*Math.sin(13*t);
                double r=148+24*Math.sin(1.7*depth)+3*Math.sin(.16*x)+5*Math.sin(.24*d+t);
                double sweep=angle+.045*Math.sin(.15*d+first)+.13*depth;
                int u=(int)(300-r*1.35*Math.cos(sweep)),v=(int)(173-r*Math.sin(sweep));
                int stone=plate.getRGB(u,Math.max(0,v));
                int facing=plate.getRGB(810+(int)(20*Math.cos(sweep*4)+.24*d),12+(int)(depth*150));
                stone=mix(stone,facing,.43);
                double wet=.3+.17*Math.sin(.15*x+.11*y+first);
                int c=mix(stone,0x0b201a,wet+.35*depth);
                if(rib>3 && rib<6)c=mix(c,0xd3be84,.54);
                if(rib>6 && rib<10)c=mix(c,0x070f0e,.73);
                double a=edge*Math.min(1,d/3)*Math.min(1,(90-y)/13.);
                span.setRGB(x,y,(old&0xff000000)|mix(old,c,.86*a));
            }
        }
        java.awt.Graphics2D g=pen(span);
        java.util.Random rand=new java.util.Random(7129+first);
        java.awt.Polygon clip=new java.awt.Polygon();
        for(int x=4;x<width-4;x++)clip.addPoint(x,crest[x]+3);
        clip.addPoint(width-5,86);clip.addPoint(4,86);
        g.clip(clip);
        g.setComposite(java.awt.AlphaComposite.SrcAtop.derive(.72f));
        for(int j=0;j<count+1;j++){
            int x=12+rand.nextInt(width-24);
            root(g,rand,x,crest[x]+4,1.1+rand.nextDouble(),17+rand.nextInt(13),4);
        }
        g.dispose();
    }

    // Extrude the near bank into its own wall cells. All arcades are sampled
    // from the existing painted stonework, with no change to the map or atlas size.
    private static void lowerGallery(BufferedImage atlas,BufferedImage plate,int first,int count,int sides){
        for(int j=0;j<count;j++)for(int x=0;x<S;x++){
            int id=first+j,ox=id%COLS*S,oy=id/COLS*S;
            double u=(j*95+x)/(count*95.);
            double env=Math.pow(Math.sin(Math.PI*u),2);
            double ledge=profile(95*u,0);
            if(count>1)ledge+=env*(18+10*Math.sin(2*Math.PI*u)+3*Math.cos(5*Math.PI*u));
            // Return to the same pilaster at every outer join. Internal joins
            // share both the arch coordinate and the projected base height.
            double phase=u*(count+1);
            double arch=phase-Math.floor(phase);
            double distance=Math.min(arch,1-arch);
            for(int y=0;y<S;y++){
                double depth=y-ledge;
                if(depth<0)continue;
                double v=depth/(95-ledge);
                double taper=Math.min(1,Math.min(depth/7,(95-y)/10.));
                if((sides&2)!=0)taper*=Math.min(1,Math.max(0,(95-x-profile(y,0)-2)/12));
                if((sides&4)!=0)taper*=Math.min(1,Math.max(0,(x-profile(y,0)-2)/12));
                if(taper<=0)continue;
                int sx=620+(int)(arch*239);
                int sy=Math.min(191,(int)(v*192));
                int stone=plate.getRGB(sx,sy);
                if(distance<.08){
                    int pier=plate.getRGB(835+(int)(distance*230),sy);
                    stone=mix(pier,stone,distance/.08);
                }
                int color=mix(stone,0x071614,.15+.46*v);
                if(depth<6)color=mix(color,0x0b1614,.64);
                int old=atlas.getRGB(ox+x,oy+y);
                atlas.setRGB(ox+x,oy+y,0xff000000|mix(old,color,taper));
            }
        }
    }

    // Build the mill across the whole wet span before it is split into atlas cells.
    private static void mill(BufferedImage b,BufferedImage plate){
        int cx=b.getWidth()/2,cy=52;
        java.util.Random rand=new java.util.Random(8127+cx);
        java.awt.Graphics2D g=pen(b);
        g.clipRect(6,7,b.getWidth()-12,87);
        // Keep the original stone arch, recess the grille and clear the old half-wheel.
        for(int x=7;x<b.getWidth()-7;x++)for(int y=16;y<92;y++){
            double dx=(x-cx)/(cx*.74),dy=(86-y)/69.;
            double radius=Math.hypot(dx,dy);
            if(radius>=1)continue;
            double rib=Math.pow(.5+.5*Math.cos((x-cx)*.54),9);
            int iron=mix(0x061112,0x405043,.09+rib*.56+rand.nextDouble()*.1);
            // The inner arch is backed by the painted stone course, returning
            // to the long vertical bars at the springing of the vault.
            double course=y-22-20*dx*dx;
            if(course>=0 && course<8){
                int stone=plate.getRGB(100+Math.floorMod(x,41),48+(int)(course*4));
                iron=mix(iron,stone,course<6?.77:.32);
            }
            double shade=Math.min(1,(1-radius)*14)*Math.min(1,(92-y)/6.);
            b.setRGB(x,y,0xff000000|mix(b.getRGB(x,y),iron,shade));
        }
        // The two halves share a single axle. Preserve the painted bolts and spokes.
        BufferedImage rotor=new BufferedImage(68,62,BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D r=pen(rotor);
        r.drawImage(plate,0,0,68,31,144,31,468,169,null);
        r.drawImage(plate,68,62,0,31,144,31,468,169,null);
        r.dispose();
        g.setColor(new java.awt.Color(0x99050908,true));
        g.fillOval(cx-36,cy-30,72,65);
        java.awt.Shape clip=g.getClip();
        g.clip(new java.awt.geom.Ellipse2D.Double(cx-34,cy-31,68,62));
        g.drawImage(rotor,cx-34,cy-31,null);
        g.setClip(clip);
        stroke(g,new java.awt.geom.Ellipse2D.Double(cx-33,cy-30,66,60),0xb8c19856,1.15f);
        for(int sign:new int[]{-1,1}){
            int lamp=cx+sign*(cx==96?62:72);
            // The wide frame already has small lanterns at the outer edges.
            if(cx==144){
                int anchor=sign<0?22:270;
                g.drawImage(plate,anchor-13,15,anchor+13,81,827,2,878,176,null);
            }
            g.drawImage(plate,lamp-12,31,lamp+12,88,10,7,78,170,null);
            g.setPaint(new java.awt.RadialGradientPaint(lamp,56,28,new float[]{0,.35f,1},
                    new java.awt.Color[]{new java.awt.Color(0xfff0a3),new java.awt.Color(0x88fa8f29,true),new java.awt.Color(0x00d6741c,true)}));
            g.fillOval(lamp-28,28,56,56);
            // Falling water is confined to the facade, even if the adjacent bank is hidden.
            int outlet=cx+sign*25;
            for(int j=0;j<20;j++){
                int x=outlet+rand.nextInt(13)-6;
                int y=66+rand.nextInt(8);
                stroke(g,new java.awt.geom.QuadCurve2D.Double(x,y,x+sign*2,76,x+sign*3,87),
                        j%4==0?0x9ac1e4c9:0x6944958b,.55f+rand.nextFloat());
            }
            for(int j=0;j<42;j++){
                int x=outlet+rand.nextInt(25)-12,y=84+rand.nextInt(9);
                stroke(g,new java.awt.geom.Line2D.Double(x,y,x+rand.nextInt(7),y-.4),
                        j%4==0?0xcec9edde:0xaf5baca5,.8f);
            }
        }
        g.dispose();
    }

    // One winding buttress per bank. A common parameter spans every internal seam.
    private static void sideArcade(BufferedImage atlas,BufferedImage plate,int first,int count,int dir){
        for(int j=0;j<count;j++)for(int y=0;y<S;y++){
            int id=first+j;
            double u=(95*j+y)/(95.*count), envelope=Math.pow(Math.sin(Math.PI*u),2);
            double width=profile(95*u,0);
            if(count>1)width+=envelope*(18+10*Math.sin(2*Math.PI*u+dir*.6)+3*Math.cos(5*Math.PI*u));
            double phase=u*(count+1);
            double t=phase-Math.floor(phase);
            double angle=Math.sin(t*Math.PI);
            for(int d=1;d<90;d++){
                int x=dir==1?95-d:d,ax=id%8*S+x,ay=id/8*S+y;
                double z=d-width,reach=9+11*angle;
                double opacity=Math.min(1,Math.min(u,1-u)*count*10);
                if((first==131||first==133||first==135)&&y<48)opacity*=Math.max(0,(y-25)/23.);
                if(first==134||first==135)opacity*=Math.max(0,Math.min(1,(48-d)/8.));
                if(opacity<=0||z>reach)continue;
                int c=atlas.getRGB(ax,ay);
                if(z>0){
                    double depth=z/reach;
                    int vault=plate.getRGB(620+(int)(238*t),Math.min(189,(int)(depth*184)));
                    int shadow=mix(vault,0x081414,.18+.61*depth);
                    c=mix(c,shadow,opacity*Math.min(1,Math.min(z/4,(reach-z)/6)));
                }else if(d>3){
                    double pos=d/width;
                    int stone=plate.getRGB(820+(int)(44*pos),4+(int)(178*t));
                    double band=Math.min(1,Math.max(0,(-z-3)/6.))*Math.min(1,(d-3)/6.);
                    c=mix(c,mix(stone,0x142824,dir==1?.24:.42),opacity*band*.82);
                }
                atlas.setRGB(ax,ay,0xff000000|c);
            }
        }
    }

    private static void sewerArt(BufferedImage atlas,BufferedImage source,BufferedImage plate){
        java.awt.Graphics2D g=pen(atlas);
        for(int[] ids:new int[][]{{12,13},{14,15,112}}){
            BufferedImage whole=recess(source,plate,ids.length);
            for(int j=0;j<ids.length;j++)put(g,ids[j],whole.getSubimage(j*S,0,S,S));
        }
        for(int[] ids:new int[][]{{128,159},{167,183}}){
            BufferedImage left=support(source,plate,ids[0]==167);
            put(g,ids[0],left);
            int x=ids[1]%COLS*S,y=ids[1]/COLS*S;
            g.drawImage(left,x+S,y,x,y+S,0,0,S,S,null);
        }
        g.dispose();
        mill(atlas.getSubimage(0,0,288,96),plate);
        mill(atlas.getSubimage(288,0,192,96),plate);
        for(int sides:new int[]{1,3,5,7})lowerGallery(atlas,plate,128+sides,1,sides);
        lowerGallery(atlas,plate,168,2,1);
        lowerGallery(atlas,plate,170,3,1);
        for(int dir=1;dir<=2;dir++){
            for(int id=129;id<=135;id++)if(((id-128)&(1<<dir))!=0)
                sideArcade(atlas,plate,id,1,dir);
            sideArcade(atlas,plate,168+5*dir,2,dir);
            sideArcade(atlas,plate,170+5*dir,3,dir);
        }
        for(int id:new int[]{16,32,79,111})sewerRoof(atlas,plate,id,1);
        sewerRoof(atlas,plate,160,2);
        sewerRoof(atlas,plate,162,2);
        sewerRoof(atlas,plate,164,3);
        // One ink shadow across the joint, including the ends of long vaults.
        for(int id:new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,112,16,32,79,111,160,161,162,163,164,165,166}){
            boolean lower=id<=15 || id==112;
            for(int x=0;x<S;x++)for(int k=0;k<6;k++){
                int u=id%COLS*S+x,v=id/COLS*S+(lower?k:S-1-k);
                // Shared weathered joint, independent of the bay directly below.
                int mortar=plate.getRGB(810+(int)(32*Math.sin(Math.PI*x/95)),16+2*k);
                int joint=mix(0x0d1916,mortar,.19+.21*Math.sin(.13*x)*Math.sin(Math.PI*x/95));
                int rgb=mix(joint,atlas.getRGB(u,v),k/6.);
                atlas.setRGB(u,v,0xff000000|rgb);
            }
        }
    }

    static BufferedImage render(BufferedImage source,BufferedImage plate,int region) {
        boolean cave=region==1,compact=region>=2;
        BufferedImage a=new BufferedImage(COLS*S,(compact?5:ROWS)*S,BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g=pen(a);
        for(int family=0;family<2;family++)for(int n=1;n<=3;n++){
            int start=family*6+(n==3?0:n==2?3:5);
            BufferedImage whole=bay(plate,region,n,family);
            for(int j=0;j<n;j++){
                int id=start+j,x=id%COLS*S,y=id/COLS*S;
                g.drawImage(whole,x,y,x+S,y+S,j*S,0,(j+1)*S,S,null);
            }
        }
        for(int mask=1;mask<8;mask++)put(g,(compact?11:128)+mask,stone(source,region,mask,0));
        for(int mask=0;mask<4;mask++)put(g,(compact?19:140)+mask,crown(source,region,mask));
        for(int mask=1;mask<16;mask++)put(g,(compact?22:143)+mask,stone(source,region,0,mask));
        if(compact){
            g.dispose();
            BufferedImage rims=CompactRimArt.extend(a,region);
            BufferedImage extended=new BufferedImage(768,1248,BufferedImage.TYPE_INT_ARGB);
            extended.setRGB(0,0,768,1056,rims.getRGB(0,0,768,1056,null,0,768),0,768);
            SideRunArt.install(extended,region,plate);
            return CompactCliffArt.extend(extended,region);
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
        for(int id=136;id<=139;id++){
            BufferedImage deck=timber(source,id%2,id>=138);
            if(cave){
                java.awt.Graphics2D deckPen=pen(deck);
                deckPen.setColor(new java.awt.Color(0x65314056,true));
                deckPen.fillRect(0,0,S,S);
                deckPen.drawImage(bridge(source,id%2,id>=138),0,0,null);
                deckPen.dispose();
            }
            put(g,id,deck);
        }
        g.dispose();
        VaultArt.install(a,region);
        LongVaultArt.install(a,region);
        SideRunArt.install(a,region,plate);
        if(region==0)sewerArt(a,source,plate);
        return a;
    }
}

// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
final class CompactRimArt {
    private static final int S=96;
    private static int mix(int a,int b,double t){
        t=Math.max(0,Math.min(1,t));int out=0;
        for(int shift=0;shift<24;shift+=8)out|=(int)Math.round(((a>>>shift)&255)*(1-t)+((b>>>shift)&255)*t)<<shift;
        return out;
    }
    private static double distance(int x,int y,int mask){
        boolean east=x>=48,south=y>=48;
        int a=east?95-x:x,b=south?95-y:y;
        boolean v=(mask&(east?2:8))!=0,h=(mask&(south?4:1))!=0;
        if(v&&h){double r=25;return a<r&&b<r?r-Math.hypot(r-a,r-b):Math.min(a,b);}
        if(v||h)return v?a:b;
        return (mask&(south?(east?32:64):(east?16:128)))!=0?Math.hypot(a,b):1000;
    }
    static java.awt.image.BufferedImage extend(java.awt.image.BufferedImage walls,int region){
        if(walls.getWidth()!=768||walls.getHeight()!=480||(region!=2&&region!=3))throw new IllegalArgumentException("compact rim input");
        java.awt.image.BufferedImage out=new java.awt.image.BufferedImage(768,1056,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0,0,768,480,walls.getRGB(0,0,768,480,null,0,768),0,768);
        int next=55;
        boolean halls=region==3;
        int base=halls?0x643a37:0x81725c,light=halls?0xc38d71:0xc9ae83,shadow=halls?0x210f19:0x231e21;
        for(int bits=1;bits<256;bits++){
            int sides=bits&15,corners=bits>>4;
            if((corners&(sides|(sides>>1)|((sides&1)<<3)))!=0)continue;
            int id=bits<16?39+bits:next++;
            for(int y=0;y<S;y++)for(int x=0;x<S;x++){
                int edge=Math.min(Math.min(x,95-x),Math.min(y,95-y));
                double envelope=Math.min(1,edge/7.);
                double rough=envelope*(Math.sin(.19*x+.12*y)+.55*Math.cos(.41*y-.13*x));
                double d=distance(x,y,bits)+rough;
                if(d>=12.0)continue;
                int material=mix(base,walls.getRGB((x+47)%288,(y+23)%96),.32*envelope);
                int color,alpha=255;
                if(d<1.6)color=mix(material,shadow,.65);
                else if(d<3.1)color=mix(material,light,.66);
                else if(d<6.4)color=mix(material,shadow,.21+.12*Math.cos(d));
                else {color=shadow;alpha=(int)(125*(12-d)/5.6);}
                if(d>=2&&d<6.4&&envelope>.5&&Math.sin(.23*x+.17*y+rough)>.93)color=mix(color,shadow,.36);
                if(alpha>0)out.setRGB(id%8*S+x,id/8*S+y,(alpha<<24)|color);
            }
        }
        if(next!=86)throw new IllegalStateException("compact dry rim atlas index");
        return out;
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
final class VaultArt {
    private static final int S=96;
    private static int mix(int a,int b,double t){
        t=Math.max(0,Math.min(1,t));int out=0;
        for(int shift=0;shift<24;shift+=8)out|=(int)Math.round(((a>>>shift)&255)*(1-t)+((b>>>shift)&255)*t)<<shift;
        return out;
    }
    static void install(java.awt.image.BufferedImage a,int region){
        if(a.getWidth()!=768||a.getHeight()!=2208||region<0||region>1)throw new IllegalArgumentException("upper vault atlas");
        boolean cave=region==1;
        int shadow=cave?0x141923:0x101b17,stone=cave?0x746e70:0x777960,light=cave?0xc6b399:0xc9c39c;
        int[] ids={16,32,79,111};
        for(int mask=0;mask<4;mask++){
            int id=ids[mask],ox=id%8*S,oy=id/8*S;
            for(int x=0;x<S;x++){
                double t=x/95.,env=Math.pow(Math.sin(Math.PI*t),2);
                // Ends return to the same section wherever another upper wall joins.
                double crest=37-env*(17+5*Math.sin(10*t+region)+3*Math.cos(23*t));
                // End bays slope into one vault instead of repeating its apex.
                if(!cave && (mask==1||mask==2)){
                    double u=mask==2?t:1-t;
                    crest=37+env*(4+2*Math.cos(8*u))-3*Math.sin(Math.PI*u);
                }
                if((mask&1)==0)crest+=32*Math.pow(Math.max(0,1-x/33.),2);
                if((mask&2)==0)crest+=32*Math.pow(Math.max(0,1-(95-x)/33.),2);
                for(int y=0;y<S;y++){
                    double d=y-crest;
                    if(d<-1.5)continue;
                    int alpha=(int)Math.min(255,Math.max(0,(d+1.5)*170));
                    if(alpha==0)continue;
                    int grain=a.getRGB((x+region*53+29)%288,(y*2+37)%96);
                    int c=mix(stone,grain,.58*env);
                    c=mix(c,shadow,.19+.62*Math.min(1,Math.max(0,d)/57));
                    if(d<1)c=mix(c,shadow,.60);
                    else if(d<3.2)c=mix(c,light,.76);
                    else if(d<6.4)c=mix(c,shadow,.50);
                    else if(d<10)c=mix(c,light,.31);
                    // Interlaced ribs in the sewers, descending mineral folds in caves.
                    double rib=cave?Math.sin(.19*x+.046*y+1.6*Math.sin(.071*y))
                            :Math.cos(.17*x+1.7*Math.sin(d*.063));
                    if(d>9&&d<54&&rib>.84)c=mix(c,light,env*.45*(1-(d-9)/45));
                    if(d>9&&d<54&&rib<-.89)c=mix(c,shadow,env*.62);
                    if(d>12&&d<45&&Math.sin(.39*x+.31*y+rib)>.94)c=mix(c,shadow,.32*env);
                    // A soft contact shadow meets the top edge of the painted facade below.
                    if(y>=80)c=mix(c,shadow,(y-80)/15.0*.84);
                    a.setRGB(ox+x,oy+y,(alpha<<24)|c);
                }
            }
        }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
final class LongVaultArt {
    private static final int S=96;
    private static int mix(int a,int b,double t){
        t=Math.max(0,Math.min(1,t));int out=0;
        for(int shift=0;shift<24;shift+=8)out|=(int)Math.round(((a>>>shift)&255)*(1-t)+((b>>>shift)&255)*t)<<shift;
        return out;
    }
    static void install(java.awt.image.BufferedImage a,int region){
        if(a.getWidth()!=768||a.getHeight()!=2208||region<0||region>1)throw new IllegalArgumentException("long vault atlas");
        boolean cave=region==1;
        int shadow=cave?0x141923:0x101b17,stone=cave?0x746e70:0x777960,light=cave?0xc6b399:0xc9c39c;
        for(int family=0;family<3;family++){
            int first=160+2*family,n=family==2?3:2,w=n*S;
            for(int x=0;x<w;x++){
                double t=x/(double)(w-1),env=Math.pow(Math.sin(Math.PI*t),2);
                double crest=37-env*(19+4*Math.sin(2*Math.PI*t+family*1.6)+2*Math.cos(5*Math.PI*t+region));
                int id=first+x/S,ox=id%8*S+x%S,oy=id/8*S;
                for(int y=0;y<S;y++){
                    if(x==0||x==w-1){a.setRGB(ox,oy+y,a.getRGB(111%8*S+(x==0?95:0),111/8*S+y));continue;}
                    double d=y-crest;
                    if(d<-1.5)continue;
                    int alpha=(int)Math.min(255,Math.max(0,(d+1.5)*170));
                    if(alpha==0)continue;
                    int grain=a.getRGB((x+region*53+29+family*37)%288,(y*2+37)%96);
                    int c=mix(stone,grain,.58*env);
                    c=mix(c,shadow,.19+.62*Math.min(1,Math.max(0,d)/57));
                    if(d<1)c=mix(c,shadow,.60);
                    else if(d<3.2)c=mix(c,light,.76);
                    else if(d<6.4)c=mix(c,shadow,.50);
                    else if(d<10)c=mix(c,light,.31);
                    double rib=cave?Math.sin(.13*x+.047*y+2*Math.sin(.071*y+family))
                            :Math.cos(.12*x+2.2*Math.sin(d*.067+family));
                    if(d>9&&d<58&&rib>.78)c=mix(c,light,env*.55*(1-(d-9)/49));
                    if(d>9&&d<58&&rib<-.87)c=mix(c,shadow,env*.64);
                    if(d>12&&d<45&&Math.sin(.39*x+.31*y+rib)>.94)c=mix(c,shadow,.32*env);
                    if(y>=80)c=mix(c,shadow,(y-80)/15.0*.84);
                    a.setRGB(ox,oy+y,(alpha<<24)|c);
                }
            }
        }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
final class SideRunArt {
    private static final int S=96;
    private static int mix(int a,int b,double t){
        t=Math.max(0,Math.min(1,t));int out=0xff000000;
        for(int shift=0;shift<24;shift+=8)out|=(int)Math.round(((a>>>shift)&255)*(1-t)+((b>>>shift)&255)*t)<<shift;
        return out;
    }
    private static int px(java.awt.image.BufferedImage a,int id,int t,int d,int dir){
        int x=dir==0?t:dir==1?95-d:d,y=dir==0?d:t;
        return a.getRGB(id%8*S+x,id/8*S+y);
    }
    private static int sample(java.awt.image.BufferedImage a,int id,double t,double d,int dir){
        t=Math.max(0,Math.min(95,t));d=Math.max(0,Math.min(95,d));
        int x=(int)t,y=(int)d,x1=Math.min(95,x+1),y1=Math.min(95,y+1);
        return mix(mix(px(a,id,x,y,dir),px(a,id,x1,y,dir),t-x),mix(px(a,id,x,y1,dir),px(a,id,x1,y1,dir),t-x),d-y);
    }
    static void install(java.awt.image.BufferedImage a,int region,BufferedImage plate){
        boolean compact=region>=2;
        if(a.getWidth()!=768||a.getHeight()!=(compact?1248:2208)||region<0||region>3)throw new IllegalArgumentException("side run atlas");
        int shade=new int[]{0x101b17,0x151924,0x271f1d,0x280f19}[region],light=new int[]{0xc6bd93,0xbdb29e,0xe5cc9d,0xd18c6f}[region];
        for(int dir=0;dir<3;dir++)for(int n=2;n<=3;n++){
            int legacy=(dir==0?129:dir==1?130:132)-(compact?117:0),first=(compact?88:168)+5*dir+(n==3?2:0);
            for(int j=0;j<n;j++)for(int t=0;t<S;t++){
                double u=(j*95+t)/(double)(n*95),env=Math.pow(Math.sin(Math.PI*u),2);
                // A shared, slow curve across the entire module, not a scallop per tile.
                double swell=env*(18+10*Math.sin(2*Math.PI*u+dir*.6)+3*Math.cos(5*Math.PI*u+region));
                double sourceT=u*95,oldWidth=23+env*(11+5*Math.sin(7*u+region)+1.4*Math.cos(31*u));
                double width=oldWidth+swell;
                for(int d=0;d<S;d++){
                    int x=dir==0?t:dir==1?95-d:d,y=dir==0?d:t,id=first+j;
                    int color;
                    if(u==0||u==1)color=px(a,legacy,u==0?0:95,d,dir);
                    else{
                        double sourceD=d<=width?d*oldWidth/width:oldWidth+(d-width)*(95-oldWidth)/(95-width);
                        color=sample(a,legacy,sourceT,sourceD,dir);
                        if(region==0){
                            // The bank has a lit upper lip and a recessed lower face.
                            // Use the same longitudinal coordinate on either side of a joint.
                            double z=d/width;
                            double rake=(dir==0?.58:dir==1?.38:.73);
                            double reveal=Math.min(1,Math.max(0,(z-.14)*5));
                            double lip=Math.max(0,1-Math.abs(z-.16)*19);
                            color=mix(color,shade,env*reveal*rake);
                            color=mix(color,light,env*lip*(1-rake*.6));
                        }
                        // An entire painted recess spans the run. The two
                        // endpoints retain the old turning profile exactly.
                        if(region!=0 && d>2 && d<86){
                            double rise=Math.sin(Math.PI*u);
                            double depth=13+rise*(region==1?47:54);
                            double z=(d-4)/depth;
                            if(z>=0 && z<1){
                                // Different subjects for a short bay and a long gallery.
                                int panel=((dir==1) != (n==3))?576:0;
                                int sx=panel+13+(int)(548*(dir==1?1-u:u));
                                int sy=region*192+4+(int)((1-z)*180);
                                int tex=plate.getRGB(sx,sy);
                                double fade=Math.min(1,env*4)*Math.min(1,Math.min(z,1-z)*9);
                                double rake=dir==0?.33:dir==1?.18:.38;
                                int recess=mix(tex,shade,rake+.15*z);
                                if(Math.abs(z-.88)<.022)recess=mix(recess,light,.57);
                                if(Math.abs(z-.80)<.024)recess=mix(recess,shade,.64);
                                color=mix(color,recess,fade*.9);
                            }
                        }
                        double fold=Math.sin(.085*(j*95+t)+.14*d+2.3*Math.sin(.046*d+region));
                        double weight=env*Math.max(0,1-Math.abs(d-width*.56)/(width*.62));
                        // Fine ink folds are concentrated in the solid face, not the dark void.
                        if(fold>.82)color=mix(color,light,weight*.28*(fold-.82)/.18);
                        if(fold<-.83)color=mix(color,shade,weight*.42*(-fold-.83)/.17);
                        color=mix(color,shade,env*.28*Math.max(0,(d-width)/(95-width)));
                    }
                    a.setRGB(id%8*S+x,id/8*S+y,color);
                }
            }
        }
    }
}

// SPDX-License-Identifier: GPL-3.0-or-later
final class CompactCliffArt {
    private static final int S=96;
    private static int mix(int a,int b,double t){
        t=Math.max(0,Math.min(1,t));int rgb=0;
        for(int shift=0;shift<24;shift+=8)rgb|=(int)Math.round(((a>>>shift)&255)*(1-t)+((b>>>shift)&255)*t)<<shift;
        return rgb;
    }
    private static int rgba(int color,int alpha){return (Math.max(0,Math.min(255,alpha))<<24)|(color&0xffffff);}
    private static int over(int under,int top){
        int a=top>>>24,b=under>>>24;
        if(a==0)return under;if(a==255||b==0)return top;
        double residual=b*(1-a/255.0),sum=a+residual;
        return rgba(mix(under,top,a/sum),(int)Math.round(sum));
    }
    private static int face(int x,int y,int region){
        boolean halls=region==3;
        int stone=halls?0x9b655c:0xb5a180,light=halls?0xe0b29b:0xe5d2ab,shadow=halls?0x210f19:0x171b26;
        // Both profiles are periodic across the horizontal joint.
        double u=2*Math.PI*x/95,env=Math.sin(u),v=y/95.;
        double height=65+5*Math.cos(u)+3*Math.cos(3*u);
        if(y>=height)return 0;
        double depth=y/height;
        int c=mix(stone,shadow,.20+.67*depth);
        // Pointed lancets in the city; a continuous curved rib cage in the halls.
        double t=(x%48)/47.;
        double d=halls?Math.abs(Math.cos(u*2+Math.sin(v*4)*1.3)):
                Math.min(Math.abs(t-.12),Math.abs(t-.88));
        double arch=12+24*Math.pow(Math.abs(2*t-1),1.25);
        boolean recess=halls?d<.62:y>arch&&t>.16&&t<.84;
        if(recess)c=mix(c,shadow,.58);
        if(halls){
            if(d>.87)c=mix(c,light,.47*(1-depth));
            else if(d>.73)c=mix(c,shadow,.44);
            if(Math.sin(u*7+v*13)>.97&&y>9)c=mix(c,shadow,.32);
        }else{
            if(Math.abs(y-arch)<2||y>arch&&d<.045)c=mix(c,light,.65*(1-depth));
            if(recess&&Math.abs(t-.50)<.028)c=mix(c,light,.25*(1-depth));
            if(recess&&y>32&&y<48&&Math.abs(t-.5)>.06)c=mix(c,0x6d424b,.30);
            if(!recess&&Math.cos(y*.60+env)>.94)c=mix(c,shadow,.36);
        }
        if(y<3)c=mix(stone,light,.78);
        else if(y<8)c=mix(stone,shadow,.22);
        else if(y<11)c=mix(c,shadow,.50);
        if(y>11&&Math.sin(u*19+v*43)>.94)c=mix(c,shadow,.16);
        return rgba(c,(int)Math.min(255,(height-y)*255/16));
    }
    private static int edge(int t,int d,int region,boolean south){
        boolean halls=region==3;
        int stone=halls?0x9b655c:0xb5a180,light=halls?0xe0b29b:0xe5d2ab,shadow=halls?0x210f19:0x171b26;
        double u=t*2*Math.PI/95.;
        double width=south?9+2*Math.cos(u*2):17+3*Math.cos(u)+2*Math.cos(u*3);
        if(d>=width)return 0;
        int c=mix(stone,shadow,.18+.66*d/width);
        if(d<3)c=mix(stone,light,.68);else if(d<6)c=mix(c,shadow,.39);
        if(d>=6&&Math.cos(u*6+d*.20)>.85)c=mix(c,light,.22);
        return rgba(c,d<4?255:(int)Math.min(255,210*(width-d)/(width-4)));
    }
    // Upper wall silhouettes are composed in a single coordinate system across
    // two or three cells. Shared boundary samples prevent visible atlas seams.
    private static int vaultPixel(int region,int family,int mask,double u,int y){
        boolean halls=region==3;
        int stone=halls?0x986557:0xa99a81,light=halls?0xe2a58c:0xe9d5af,shadow=halls?0x24101b:0x151923;
        double envelope=(u==0||u==1)?0:Math.sin(Math.PI*u);
        double crest=halls?48-27*envelope+5*envelope*Math.sin(6*Math.PI*u+family):
                41-28*Math.pow(envelope,.72)+3*envelope*Math.sin(2*Math.PI*u+family);
        if((mask&1)==0)crest+=20*Math.pow(Math.max(0,1-3*u),2);
        if((mask&2)==0)crest+=20*Math.pow(Math.max(0,3*u-2),2);
        double d=y-crest;
        if(d<=-1)return 0;
        int alpha=(int)Math.min(255,(d+1)*170);
        double depth=Math.max(0,d)/(95-crest);
        int c=mix(stone,shadow,.19+.76*depth);
        if(d<1)c=mix(c,shadow,.60);
        else if(d<4)c=mix(c,light,.77);
        else if(d<7)c=mix(c,shadow,.49);
        else if(d<10)c=mix(c,light,.36);
        if(d>=10){
            // City: pointed interlaced stone ribs; halls: swollen curved tendons.
            double rib=halls?Math.cos(6*Math.PI*u+1.6*Math.sin(depth*5+family)+depth*2):
                    Math.cos(8*Math.PI*u+2.7*Math.abs(depth-.52)+family*.6);
            double strength=envelope*(1-depth);
            if(rib>.68)c=mix(c,light,strength*.70*(rib-.68)/.32);
            if(rib<-.64)c=mix(c,shadow,strength*.72*(-rib-.64)/.36);
            double inner=halls?Math.sin(17*Math.PI*u+depth*18):Math.sin(depth*24+2*Math.cos(u*14));
            if(inner>.90)c=mix(c,shadow,strength*.45);
            if(Math.sin(u*147+depth*43+family)>.92)c=mix(c,light,strength*.18);
        }
        if(y>=84)c=mix(c,shadow,(y-84)/11.0*.83);
        return rgba(c,alpha);
    }
    private static void upperVaults(java.awt.image.BufferedImage out,int region){
        for(int mask=0;mask<4;mask++)for(int x=0;x<S;x++)for(int y=0;y<S;y++){
            int id=120+mask;
            out.setRGB(id%8*S+x,id/8*S+y,vaultPixel(region,0,mask,x/95.,y));
        }
        for(int family=0;family<3;family++){
            int first=124+2*family,n=family==2?3:2;
            for(int j=0;j<n;j++)for(int x=0;x<S;x++)for(int y=0;y<S;y++){
                int id=first+j;
                double u=(j*95+x)/(double)(n*95);
                out.setRGB(id%8*S+x,id/8*S+y,vaultPixel(region,family,3,u,y));
            }
        }
    }
    static java.awt.image.BufferedImage extend(java.awt.image.BufferedImage src,int region){
        if(src.getWidth()!=768||src.getHeight()!=1248||region<2||region>3)throw new IllegalArgumentException("compact cliff input");
        java.awt.image.BufferedImage out=new java.awt.image.BufferedImage(768,1632,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        out.setRGB(0,0,768,1248,src.getRGB(0,0,768,1248,null,0,768),0,768);
        for(int mask=1;mask<16;mask++)for(int y=0;y<S;y++)for(int x=0;x<S;x++){
            int c=0,xx=x==95?0:x,yy=y==95?0:y;
            if((mask&1)!=0)c=face(xx,y,region);
            if((mask&2)!=0)c=over(c,edge(yy,95-x,region,false));
            if((mask&8)!=0)c=over(c,edge(yy,x,region,false));
            if((mask&4)!=0)c=over(c,edge(xx,95-y,region,true));
            int id=103+mask;out.setRGB(id%8*S+x,id/8*S+y,c);
        }
        upperVaults(out,region);
        return out;
    }
}
