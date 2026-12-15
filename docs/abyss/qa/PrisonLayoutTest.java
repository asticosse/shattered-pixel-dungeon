// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import java.util.Arrays;
public final class PrisonLayoutTest {
    public static void main(String[] args) {
        int count=0;
        for(int w=1;w<=47;w++) {
            int[] map=new int[23*w];
            for(int i=0;i<map.length;i++) {
                for(int t=0;t<=45;t++) {
                    map[i]=t;
                    for(int bits=0;bits<4;bits++) {
                        boolean v=(bits&1)!=0, seen=(bits&2)!=0;
                        int a=PrisonLayout.frame(0,map,w,i,v,seen);
                        int b=PrisonLayout.frame(1,map,w,i,v,seen);
                        boolean floor=t==1||t==2||t==15||t==17||t==18||t==19||t==20||t==30;
                        assert (a>=0)==(floor&&(v||!seen));
                        assert (b>=0)==(floor&&seen&&!v);
                        assert Math.max(a,b)<121;
                        count++;
                    }
                }
            }
            int[] out=new int[map.length];
            for(int start=0;start<w;start++) for(int len=1;len<=w-start;len++) {
                Arrays.fill(map,Terrain.DOOR);
                Arrays.fill(map,start,start+len,Terrain.WALL);
                for(int j=start;j<start+len;j++)
                    map[w+j]=new int[]{Terrain.WATER,Terrain.GRASS,Terrain.EMPTY,Terrain.EXIT}[j%4];
                PrisonLayout.relief(map,w,out);
                for(int j=0;j<w;j++) {
                    if(j<start || j>=start+len) assert out[j]==8;
                    else assert out[j]>=0 && out[j]<=5;
                }
                int j=start;
                while(j<start+len) {
                    int a=out[j++];
                    if(a==0) { assert out[j]==1 && out[j+1]==2; j+=2; }
                    else if(a==3) { assert out[j]==4; j++; }
                    else assert a==5 && len==1;
                }
                assert j==start+len;
                int[] before=out.clone();
                map[start]=Terrain.SECRET_DOOR;
                PrisonLayout.relief(map,w,out);
                assert Arrays.equals(before,out);
            }
        }
        int[] m=new int[9], out=new int[9];
        for(int mask=0;mask<16;mask++) for(boolean wet:new boolean[]{true,false}) {
            Arrays.fill(m,Terrain.DOOR);
            m[4]=wet?Terrain.WATER:Terrain.EMPTY;
            for(int k=0;k<4;k++) if((mask&(1<<k))!=0)
                m[new int[]{1,5,7,3}[k]]=wet?Terrain.SECRET_TRAP:Terrain.SECRET_DOOR;
            PrisonLayout.relief(m,3,out);
            assert out[4]==(mask==0?-1:(wet?16:32)+mask);
        }
        Arrays.fill(m,Terrain.DOOR);
        m[2]=Terrain.WATER; m[3]=Terrain.EMPTY;
        PrisonLayout.relief(m,3,out);
        assert out[2]==-1;
        java.util.Set<Integer> frames = new java.util.HashSet<>();
        for (int bits=0; bits<256; bits++) {
            Arrays.fill(m,Terrain.WATER);
            int[] neighbors={1,5,7,3,2,8,6,0};
            for(int d=0;d<8;d++) if((bits & (1<<d))!=0) m[neighbors[d]]=Terrain.EMPTY;
            PrisonLayout.relief(m,3,out);
            int f=out[4];
            assert f==-1 || f>=17 && f<=31 || f>=48 && f<=78;
            frames.add(f);
            for(int j=0;j<9;j++) if(m[j]==Terrain.EMPTY)m[j]=Terrain.SECRET_TRAP;
            PrisonLayout.relief(m,3,out);
            assert out[4]==f;
        }
        assert frames.size()==47 : frames.size();
        int[] specials={Terrain.EXIT,Terrain.ENTRANCE,Terrain.DOOR,Terrain.OPEN_DOOR,Terrain.LOCKED_DOOR};
        for(int k=0;k<specials.length;k++){
            m[4]=specials[k];
            PrisonLayout.relief(m,3,out);
            assert out[4]==6+k;
        }
        // Recesses must respect diagonal walls without revealing hidden doors.
        frames.clear();
        int[] around={1,5,7,3,2,8,6,0};
        for(int bits=0;bits<256;bits++){
            Arrays.fill(m,Terrain.EMPTY);
            for(int d=0;d<8;d++) if((bits&(1<<d))!=0) m[around[d]]=Terrain.WALL;
            PrisonLayout.relief(m,3,out);
            int f=out[4];
            frames.add(f);
            assert f==-1 || f>=33 && f<=47 || f>=80 && f<=110;
            for(int k:around) if(m[k]==Terrain.WALL)m[k]=Terrain.SECRET_DOOR;
            m[4]=Terrain.SECRET_TRAP;
            PrisonLayout.relief(m,3,out);
            assert out[4]==f;
        }
        assert frames.size()==47 : "wall contours "+frames.size();
        Arrays.fill(m,Terrain.EMPTY);
        m[3]=Terrain.WALL;
        PrisonLayout.relief(m,3,out);
        assert out[2]==-1 : "edge wraps to next row";
        System.out.println("OK "+count+" visibility/terrain cases, widths 1..47, secret doors, 32 edge masks, 256 shore neighborhoods, 5 thresholds, 256 wall neighborhoods");
    }
}
