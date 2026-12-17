// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

public final class SewerFacadeTest {
    private static void reference(String path) throws Exception {
        try(java.util.Scanner s=new java.util.Scanner(java.nio.file.Path.of(path))) {
            int seed=s.nextInt(),floor=s.nextInt(),w=s.nextInt(),h=s.nextInt();
            assert seed==1 && floor==1 && w==30 && h==46 : "témoin à requalifier";
            int[] map=new int[w*h];
            for(int i=0;i<map.length;i++)map[i]=s.nextInt();
            assert map[17*w+23]==ENTRANCE;
            RegionalRenderCache c=new RegionalRenderCache(Region.SEWERS);
            c.refresh(map,w);
            for (int i:new int[]{18*w+7,23*w+21}) {
                for (int k=0;k<4;k++)assert c.ground(i+k)==9+k%2 : "roue sèche à "+(i+k);
            }
            assert map[9*w+19]==DOOR && c.ground(8*w+20)==3 && c.ground(8*w+21)==4;
            System.out.println("OK graine 1, entrée, deux façades sèches et passage humide");
        }
    }

    public static void main(String[] args) throws Exception {
        if(args.length>0){
            reference("docs/abyss/qa/sewer-ce46e32c.txt");
            try(java.util.Scanner s=new java.util.Scanner(java.nio.file.Path.of(args[0]))){
                assert s.nextInt()==1 && s.nextInt()==1;
                int w=s.nextInt(),h=s.nextInt(),entrances=0,exits=0;
                int[] map=new int[w*h];
                for(int i=0;i<map.length;i++)map[i]=s.nextInt();
                RegionalRenderCache c=new RegionalRenderCache(Region.SEWERS);
                c.refresh(map,w);
                for(int i=0;i<map.length;i++){
                    if(map[i]==ENTRANCE)entrances++;
                    if(map[i]==EXIT||map[i]==LOCKED_EXIT)exits++;
                    int f=c.ground(i);
                    if(f>=0 && f<=4)assert i+w<map.length && map[i+w]==WATER;
                }
                assert entrances==1 && exits==1;
            }
        }
        int[] map = new int[45];
        Arrays.fill(map, EMPTY);
        Arrays.fill(map, 11, 15, WALL);
        map[15] = DOOR;
        map[20] = WATER;
        map[21] = WATER;
        int[] before = map.clone();
        RegionalRenderCache cache = new RegionalRenderCache(Region.SEWERS);
        cache.ensureFresh(map, 9);
        int[] actual = new int[5];
        for (int i = 0; i < actual.length; i++) actual[i] = cache.ground(11 + i);
        assert Arrays.equals(before, map) : "terrain modifié";
        assert Arrays.equals(actual, new int[]{3, 4, 9, 10, -1}) : Arrays.toString(actual);
        for(int n=1;n<=42;n++) for(int x=0;x<=2;x++) for(int wet=0;wet<=n;wet++) {
            int w=n+2;
            int[] row=new int[4*w];
            Arrays.fill(row, EMPTY);
            int start=w+x;
            Arrays.fill(row,start,start+n,WALL);
            Arrays.fill(row,start+w,start+w+wet,WATER);
            if(x<2)row[start+n]=LOCKED_DOOR;
            int[] original=row.clone();
            cache.refresh(row,w);
            int[] expected=cache.frames().clone();
            assert Arrays.equals(row,original);
            int wheels=0;
            for(int i=start;i<start+n;){
                int f=expected[i], len=f%6==0?3:f%6==3?2:1;
                assert f==0||f==3||f==6||f==9||f==11 : "module "+f;
                assert i+len<=start+n;
                for(int k=1;k<len;k++)assert expected[i+k]==f+k;
                if(f<6){
                    assert len>=2 && i+len<=start+wet;
                    wheels++;
                }
                i+=len;
            }
            int firstWidth=expected[start]%6==0?3:2;
            assert wheels==(wet>=firstWidth?1:0);
            row[start+n/2]=SECRET_DOOR;
            cache.invalidate();
            cache.ensureFresh(row,w);
            RegionalRenderCache fresh=new RegionalRenderCache(Region.SEWERS);
            fresh.refresh(row,w);
            assert Arrays.equals(expected,fresh.frames());
            assert Arrays.equals(expected,cache.frames());
            for(int t:new int[]{DOOR,OPEN_DOOR,LOCKED_DOOR}){
                row[start+n/2]=t;
                cache.refresh(row,w);
                assert cache.ground(start+n/2)==-1;
                fresh=new RegionalRenderCache(Region.SEWERS);
                fresh.refresh(row,w);
                assert Arrays.equals(cache.frames(),fresh.frames());
            }
            int[] caves=new int[row.length],generic=caves.clone();
            PrisonLayout.regionalRelief(original,w,caves,true);
            PrisonLayout.regionalRelief(original,w,generic);
            assert Arrays.equals(caves,generic);
        }
        System.out.println("OK facade egouts, 1..42, seuils et secrets");
    }
}
