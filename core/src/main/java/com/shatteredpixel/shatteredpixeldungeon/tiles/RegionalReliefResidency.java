// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import java.util.function.Consumer;

/** Only the four exclusive regional relief atlases are owned by this policy.
 * Call on the render thread after the previous GameScene has been destroyed. */
public final class RegionalReliefResidency {
    private RegionalReliefResidency(){}
    static String atlas(Region region){
        switch(region){
            case SEWERS:return "abyss/v4/sewers-relief.png";
            case CAVES:return "abyss/v4/caves-relief.png";
            case CITY:return "abyss/v4/city-relief.png";
            case HALLS:return "abyss/v4/halls-relief.png";
            default:return null;
        }
    }
    public static void prune(Region current,Consumer<String> remove){
        for(Region region:Region.values()){
            String key=atlas(region);
            if(key!=null&&region!=current)remove.accept(key);
        }
    }
}
