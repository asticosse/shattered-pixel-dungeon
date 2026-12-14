// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.android;

public final class EncreChannelTest {
    public static void main(String[] args) {
        String tag = "encre-v0.1.0-alpha.34";
        String app = "fr.abyssguardians.game.indev.encre";
        assert EncreChannel.accepts(tag, false, true);
        assert EncreChannel.accepts(tag+".1", false, true);
        assert !EncreChannel.accepts(tag, true, true);
        assert !EncreChannel.accepts(tag, false, false);
        assert !EncreChannel.accepts("v0.1.0-alpha.99", false, true);
        assert !EncreChannel.accepts(tag+"/other", false, true);
        assert !EncreChannel.accepts(null, false, true);
        assert EncreChannel.newer(app,971,972,972);
        assert !EncreChannel.newer(app,971,971,971);
        assert !EncreChannel.newer(app,971,970,970);
        assert !EncreChannel.newer(app,971,972,973);
        assert !EncreChannel.newer("fr.abyssguardians.game.indev.prison",970,971,971);
        assert !EncreChannel.newer("fr.abyssguardians.game.indev",970,971,971);
        String hash = "a".repeat(64);
        assert EncreChannel.validSum(hash+"  LesAbysses-encre.apk");
        assert !EncreChannel.validSum(hash+"  AbyssGuardians-debug.apk");
        assert !EncreChannel.validSum(hash+"  LesAbysses-encreXapk");
        assert !EncreChannel.validSum(hash.substring(1)+"  LesAbysses-encre.apk");
        System.out.println("Encre: 17 assertions OK");
    }
}
