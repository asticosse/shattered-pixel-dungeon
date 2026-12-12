/* SPDX-License-Identifier: GPL-3.0-or-later */
import com.shatteredpixel.shatteredpixeldungeon.abyss.defense.PlacementRules;
import java.util.Arrays;

public final class PlacementRulesTest {
    private static int passed;
    private static void check(boolean value, String name) {
        if (!value) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }
    public static void main(String[] args) {
        boolean[] floor = new boolean[15]; Arrays.fill(floor, true);
        boolean[] blocked = new boolean[15];
        int[] spawns = {0, 10}; int relay = 9;
        check(PlacementRules.canPlace(5, 3, floor, blocked, blocked, spawns, relay, 6, true), "alternate route");
        check(!PlacementRules.canPlace(5, 3, floor, blocked, blocked, spawns, relay, 0, true), "reserved spawn");
        check(!PlacementRules.canPlace(5, 3, floor, blocked, blocked, spawns, relay, 9, false), "reserved relay");
        blocked[7] = true;
        check(!PlacementRules.canPlace(5, 3, floor, blocked, blocked, spawns, relay, 7, false), "occupied cell");
        floor[12] = false;
        check(!PlacementRules.canPlace(5, 3, floor, blocked, blocked, spawns, relay, 12, true), "wall");
        boolean[] corridor = {true,true,true,true,true};
        check(!PlacementRules.canPlace(5,1,corridor,new boolean[5],new boolean[5],new int[]{0,1},4,2,true), "last route blocked");
        check(PlacementRules.canPlace(5,1,corridor,new boolean[5],new boolean[5],new int[]{0,1},4,2,false), "nonblocking rune");
        boolean[] isolated = {true,true,false,true,true,true,true,true,true};
        boolean[] barriers = {false,false,false,false,true,false,false,false,false};
        check(!PlacementRules.canPlace(3,3,isolated,barriers,barriers,new int[]{0,7},8,3,true), "one spawn isolated");
        check(!PlacementRules.canPlace(3,2,new boolean[6],new boolean[6],new boolean[6],new int[]{0},5,6,true), "out of bounds");
        check(!PlacementRules.canPlace(3,2,new boolean[5],new boolean[6],new boolean[6],new int[]{0},5,1,true), "invalid dimensions");
        check(!PlacementRules.canPlace(5,1,corridor,new boolean[5],new boolean[5],new int[]{0,9},4,2,false), "invalid spawn");
        check(!PlacementRules.canPlace(5,1,corridor,new boolean[5],new boolean[5],new int[]{},4,2,true), "missing spawns");
        check(PlacementRules.canPlace(5,3,floor,blocked,blocked,spawns,relay,6,true) && !blocked[6], "preview has no mutation");
        boolean[] rune = {false,false,true,false,false};
        check(PlacementRules.canPlace(5,1,corridor,rune,new boolean[5],new int[]{0,1},4,3,false), "existing rune remains traversable");
        check(!PlacementRules.canPlace(5,1,corridor,rune,new boolean[5],new int[]{0,1},4,2,false), "cannot stack on rune");
        System.out.println(passed + " placement checks passed");
    }
}
