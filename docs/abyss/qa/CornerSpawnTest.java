/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.CornerSpawn;
import java.util.*;
public class CornerSpawnTest{
    static int n;
    static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
    public static void main(String[] args){
        int[] c=CornerSpawn.corners(22,28,75,10,10);
        check(Arrays.equals(c,new int[]{22,28,82,88}));
        boolean[] all={true,true,true,true};Set<Integer> seen=new HashSet<>();
        for(int i=0;i<100;i++){int p=CornerSpawn.choose(c,all,1234,3,i);seen.add(p);check(p==CornerSpawn.choose(c,all,1234,3,i));}
        check(seen.size()==4);
        for(int i=0;i<4;i++){boolean[] free=new boolean[4];free[i]=true;check(CornerSpawn.choose(c,free,123,1,1)==c[i]);}
        check(CornerSpawn.choose(c,new boolean[4],123,1,1)==-1);
        check(CornerSpawn.corners(22,38,75,10,10).length==0);
        check(CornerSpawn.corners(22,28,95,10,10).length==0);
        System.out.println(n+" corner spawn checks passed");
    }
}
