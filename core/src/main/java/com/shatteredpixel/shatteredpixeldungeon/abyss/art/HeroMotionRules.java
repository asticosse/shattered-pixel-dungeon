/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.art;

/** Render-only pacing. Does not change the actor clock or movement costs. */
public final class HeroMotionRules {
    private HeroMotionRules(){}
    public static final int RUN_FRAMERATE=12;
    public static float stepDuration(float baseInterval){return baseInterval*1.5f;}
    public static float runFrameDelay(float speed){
        if(!Float.isFinite(speed)||speed<=0f)speed=1f;
        return 1f/speed/RUN_FRAMERATE;
    }
}
