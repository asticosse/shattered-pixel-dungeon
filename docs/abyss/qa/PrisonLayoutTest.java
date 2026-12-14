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
                        boolean floor=t==1||t==17||t==20;
                        assert (a>=0)==(floor&&(v||!seen));
                        assert (b>=0)==(floor&&seen&&!v);
                        assert Math.max(a,b)<121;
                        assert PrisonLayout.frame(2,map,w,i,v,seen)==-1;
                        count++;
                    }
                }
            }
            Arrays.fill(map,Terrain.EMPTY);
            Arrays.fill(map,0,w,Terrain.WALL);
            for(int i=0;i<w;i++){
                int f=PrisonLayout.frame(2,map,w,i,true,true);
                assert f==(i<w-w%3?i%3:-1);
                map[i]=Terrain.SECRET_DOOR;
                assert PrisonLayout.frame(2,map,w,i,true,true)==f;
                map[i]=Terrain.DOOR;
                assert PrisonLayout.frame(2,map,w,i,true,true)==-1;
                map[i]=Terrain.WALL;
            }
        }
        System.out.println("OK "+count+" visibility/terrain cases + 47 wall widths");
    }
}
