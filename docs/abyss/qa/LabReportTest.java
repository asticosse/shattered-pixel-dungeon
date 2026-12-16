// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.abyss;
public final class LabReportTest {
    public static void main(String[] args) {
        LabReport r = new LabReport();
        assert !r.running() && r.results().contains("Aucune");
        r.start("Égouts 1");
        r.frame(0);
        r.frame(33_000_000);
        r.frame(66_000_001);
        r.suspend();
        r.frame(1_000_000_000L);
        r.frame(1_016_000_000L);
        assert r.results().contains("3 intervalles");
        assert r.results().contains(">33 ms : 1");
        assert r.results().contains("p95 : 33000 µs");
        assert r.results().contains("82 ms");
        r.error(new IllegalStateException("privé"));
        assert r.results().contains("IllegalStateException") && !r.results().contains("privé");
        r.start("Prison 6");
        r.frame(1);
        for (int k=1;k<=4500;k++) r.frame(1+k*20_000_000L);
        assert !r.running();
        r.frame(999_999_999_999L);
        String s=r.results();
        assert s.contains("Prison 6") && s.contains("90000 ms") && s.contains("4500 intervalles");
        assert s.contains("p95 : 20000 µs") && s.contains(">33 ms : 0");
        r.start("B");
        r.frame(1);
        for (int k=1;k<=99;k++)r.frame(1+k*10_000_000L);
        r.frame(2_000_000_001L);
        assert r.results().contains("p95 : 10000 µs");
        assert r.results().contains("max : 1010000 µs");
        r.stop();
        assert !r.running();
        System.out.println("OK 90 s, pauses, seuil strict, percentiles et confidentialité");
    }
}
