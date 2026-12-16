// Les Abysses · 2026-12-16 · SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.abyss;

import java.util.Arrays;

/** Intervals between visible scene draws. Excludes dialogs, level changes and background time. */
public final class LabReport {
    private static final String[] LABELS = {
        "Installation sans désinstallation", "Menu et sélection du héros", "Environnements",
        "Perspective et profondeur", "Continuité des murs et volumes", "Héros et bestiaire",
        "Interfaces et refuge", "Fluidité générale", "Fidélité aux planches"
    };

    public static int criteria() { return LABELS.length; }
    public static String criterion(int i) { return LABELS[i]; }

    public static String withFeedback(String details, int[] marks, String comment) {
        StringBuilder out = new StringBuilder(details);
        for (int i=0;i<marks.length;i++) if (marks[i]>0)
            out.append('\n').append(LABELS[i]).append(" : ").append(marks[i]).append("/5");
        String note = comment.trim();
        if (!note.isEmpty()) out.append("\nCommentaire : ").append(note);
        return out.toString();
    }

    private static final long TARGET = 90_000_000_000L;
    private long[] samples = new long[8192];
    private int count, slow;
    private long previous, elapsed;
    private boolean running, anchored;
    private String origin;
    private volatile String lastError = "aucune signalée";

    public void start(String scene) {
        count = slow = 0;
        elapsed = 0;
        origin = scene;
        anchored = false;
        running = true;
    }

    public void error(Throwable e) {
        // Never copy the message, filesystem paths, stack or system logs.
        if (e != null) lastError = e.getClass().getSimpleName();
    }

    public boolean running() { return running; }
    public void suspend() { anchored = false; }
    public void stop() { running = false; suspend(); }

    public void frame(long now) {
        if (!running) return;
        long dt = now - previous;
        previous = now;
        if (!anchored) { anchored = true; return; }
        if (dt <= 0) return;
        if (count == samples.length) samples = Arrays.copyOf(samples, count*2);
        samples[count++] = dt;
        elapsed += dt;
        if (dt > 33_000_000L) slow++;
        if (elapsed >= TARGET) stop();
    }

    public String results() {
        String errors = "\nDernière erreur de la session : " + lastError;
        if (count == 0) return (running ? "Mesure en attente." : "Aucune mesure.") + errors;
        long[] sorted = Arrays.copyOf(samples, count);
        Arrays.sort(sorted);
        return "Intervalles entre dessins · " + (elapsed >= TARGET ? "terminé" : running ? "en cours" : "partiel")
            + "\nDépart : " + origin + "\n" + elapsed/1_000_000 + " ms · " + count + " intervalles"
            + "\nMédiane : " + sorted[(count-1)/2]/1000 + " µs · p95 : " + sorted[(count*95-1)/100]/1000
            + " µs\nmax : " + sorted[count-1]/1000 + " µs · >33 ms : " + slow + errors;
    }
}
