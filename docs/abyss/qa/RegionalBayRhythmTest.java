// Les Abysses 2026-12-15. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.Arrays;
import static com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.*;

/** Complete atlas bays, bounded runs, irregular rhythm and no secret leakage. */
public final class RegionalBayRhythmTest {
    private static int checks;
    private static void require(boolean value,String msg){
        if(!value)throw new AssertionError(msg);
        checks++;
    }
    private static int[] compose(int[] m,int w){
        int[] before=m.clone(),out=new int[m.length];
        PrisonLayout.regionalRelief(m,w,out);
        require(Arrays.equals(before,m),"visual composition changed terrain");
        return out;
    }
    public static void main(String[] args){
        int variedLength=0, nonAlternating=0, variants=0;
        for(int w=1;w<=64;w++)for(int start=0;start<w;start++)for(int len=1;len<=w-start;len++){
            int[] map=new int[3*w];Arrays.fill(map,EMPTY);
            Arrays.fill(map,start,start+len,WALL);
            int[] out=compose(map,w);
            int prevFamily=-1, same=0, pairs=0, triples=0, families=0;
            boolean adjacentSame=false;
            for(int i=start;i<start+len;){
                int frame=out[i],family=frame/6,part=frame%6;
                require(frame>=0&&frame<12,"invalid facade frame");
                families|=1<<family;
                same=family==prevFamily?same+1:1;
                require(same<=2,"three consecutive identical bay families");
                adjacentSame|=same==2;prevFamily=family;
                if(part==0){require(i+2<start+len&&out[i+1]==frame+1&&out[i+2]==frame+2,"broken triple");i+=3;triples++;}
                else if(part==3){require(i+1<start+len&&out[i+1]==frame+1,"broken pair");i+=2;pairs++;}
                else{require(part==5&&len==1,"isolated single fragment");i++;}
            }
            for(int i=0;i<w;i++)if(i<start||i>=start+len)require(out[i]<0||out[i]>=12,"facade spills across run");
            if(len>=24){
                require(families==3,"long run lacks both material families");
                variants++;
                if(pairs>0&&triples>0)variedLength++;
                if(adjacentSame)nonAlternating++;
            }
            require(Arrays.equals(out,compose(map,w)),"nondeterministic art rhythm");
            Arrays.fill(map,start,start+len,SECRET_DOOR);
            require(Arrays.equals(out,compose(map,w)),"secret door revealed by rhythm");
        }
        require(variedLength*10>=variants*9,"long facades still use a fixed bay width");
        require(nonAlternating*10>=variants*9,"long facades still follow a strict alternating pattern");
        System.out.println("OK "+checks+" facade rhythm assertions; long runs="+variants+", mixed widths="+variedLength+", non-alternating="+nonAlternating);
    }
}
