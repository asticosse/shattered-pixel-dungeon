// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.android;

import java.util.regex.Pattern;

/** Only explicit Encre test prereleases belong to this installation. */
final class EncreChannel {
    static final String APP = "fr.abyssguardians.game.indev.encre";
    static final String APK = "LesAbysses-encre.apk";
    private static final Pattern TAG = Pattern.compile("encre-v[0-9]+\\.[0-9]+\\.[0-9]+-alpha\\.[0-9]+(\\.[0-9]+)?");
    private static final Pattern SUM = Pattern.compile("[0-9a-f]{64}  " + Pattern.quote(APK));

    static boolean accepts(String tag, boolean draft, boolean prerelease) {
        return !draft && prerelease && tag != null && TAG.matcher(tag).matches();
    }

    static boolean newer(String app, int installed, int advertised, int downloaded) {
        return APP.equals(app) && advertised > installed && advertised == downloaded;
    }

    static boolean validSum(String sum) {
        return sum != null && SUM.matcher(sum).matches();
    }

    private EncreChannel() {}
}
