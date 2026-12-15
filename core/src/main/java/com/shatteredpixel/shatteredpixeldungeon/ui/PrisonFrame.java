// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.watabou.noosa.Image;

/** Painted inventory materials, with logical bounds independent of texture density. */
public final class PrisonFrame extends Image {
    public static final int PAPER=0, NORMAL=1, EQUIPPED=2, HEADER=3;
    private static final int CELL=384;

    public PrisonFrame(int material, float w, float h) {
        super("abyss/v4/bag.jpg");
        material(material,w,h);
    }

    public void material(int id, float w, float h) {
        // Inset the UVs to keep adjacent quadrants out of linear sampling.
        frame((id%2)*CELL+2,(id/2)*CELL+2,CELL-4,CELL-4);
        resize(w,h);
    }

    public void resize(float w, float h) {
        width=w;
        height=h;
        updateVertices();
    }
}
