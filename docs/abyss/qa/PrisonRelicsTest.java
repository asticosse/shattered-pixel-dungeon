// Les Abysses 2026-12-14. SPDX-License-Identifier: GPL-3.0-or-later
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import javax.imageio.ImageIO;

public class PrisonRelicsTest {
    public static void main(String[] args) throws Exception {
        BufferedImage atlas = ImageIO.read(new File(args[0]));
        assert atlas.getWidth() == 512 && atlas.getHeight() == 256;
        HashSet<Integer> signatures = new HashSet<>();
        HashSet<Integer> dyes = new HashSet<>();
        for (int i = 0; i < 32; i++) {
            int[] pixels = atlas.getRGB(i%8*64, i/8*64, 64, 64, null, 0, 64);
            int visible = 0;
            for (int j = 0; j < pixels.length; j++) {
                if (pixels[j] >>> 24 == 0) continue;
                assert j%64 > 0 && j%64 < 63 && j/64 > 0 && j/64 < 63 : "edge " + i;
                if (pixels[j] >>> 24 >= 128) visible++;
            }
            if (i >= 28) {
                assert visible == 0;
                continue;
            }
            assert visible > 700 : i;
            assert signatures.add(Arrays.hashCode(pixels)) : i;
            if (i < 12) assert dyes.add(pixels[44*64+32]) : i;
        }
        System.out.println("28 distinct cells, 12 dyes, clear edges and four reserved cells");
    }
}
