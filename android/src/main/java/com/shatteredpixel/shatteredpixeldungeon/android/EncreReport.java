// Les Abysses · 2026-12-16 · SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.InputFilter;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** On-device form. No network, log reader, persistent draft or automatic send. */
final class EncreReport {
    private static final String[] LABELS = {
        "Installation sans désinstallation", "Menu et sélection du héros", "Environnements",
        "Perspective et profondeur", "Continuité des murs et volumes", "Héros et bestiaire",
        "Interfaces et refuge", "Fluidité générale", "Fidélité aux planches"
    };

    private EncreReport() {}

    static void preview(Activity owner, String details, byte[] rgba, int w, int h) {
        if (rgba == null) {
            owner.runOnUiThread(() -> form(owner, details, null));
            return;
        }
        new Thread(() -> {
            try {
                Bitmap image = bitmap(rgba, w, h);
                owner.runOnUiThread(() -> form(owner, details, image));
            } catch (RuntimeException | OutOfMemoryError failure) {
                owner.runOnUiThread(() -> form(owner, details+"\nCapture indisponible.", null));
            }
        }, "EncrePreview").start();
    }

    private static Bitmap bitmap(byte[] rgba, int w, int h) {
        // The GL thread already flipped rows. Interpret components explicitly, without device endianness.
        Bitmap image = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        int[] row = new int[w];
        for (int y=0;y<h;y++) {
            for (int x=0;x<w;x++) {
                int i = 4*(y*w+x);
                row[x] = 0xff000000 | (rgba[i]&255)<<16 | (rgba[i+1]&255)<<8 | (rgba[i+2]&255);
            }
            image.setPixels(row, 0, w, 0, y, w, 1);
        }
        return image;
    }

    private static void form(Activity a, String details, Bitmap image) {
        if (a.isFinishing() || a.isDestroyed()) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(a);
        Context ctx = builder.getContext();
        ScrollView scroll = new ScrollView(ctx);
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16*a.getResources().getDisplayMetrics().density);
        body.setPadding(pad, pad/2, pad, pad/2);
        scroll.addView(body);
        TextView info = new TextView(ctx);
        info.setText(details);
        info.setTextIsSelectable(true);
        body.addView(info);
        CheckBox attach = new CheckBox(ctx);
        if (image != null) {
            ImageView thumb = new ImageView(ctx);
            thumb.setImageBitmap(image);
            thumb.setAdjustViewBounds(true);
            thumb.setMaxHeight(15*pad);
            thumb.setContentDescription("Aperçu de la capture du jeu");
            body.addView(thumb, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            attach.setText("Joindre cette capture");
            attach.setChecked(true);
            body.addView(attach);
        }
        TextView instructions = new TextView(ctx);
        instructions.setText("\nNotes facultatives de 1 à 5. À gauche, le critère reste sans note.");
        body.addView(instructions);
        int[] marks = new int[LABELS.length];
        for (int n=0;n<marks.length;n++) {
            final int i = n;
            TextView label = new TextView(ctx);
            label.setText(LABELS[i] + " · —");
            body.addView(label);
            SeekBar rating = new SeekBar(ctx);
            rating.setMax(5);
            rating.setContentDescription(LABELS[i]);
            rating.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar bar, int value, boolean user) {
                    marks[i] = value;
                    label.setText(LABELS[i] + " · " + (value == 0 ? "—" : value+"/5"));
                }
                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            });
            body.addView(rating, ViewGroup.LayoutParams.MATCH_PARENT, 3*pad);
        }
        EditText comment = new EditText(ctx);
        comment.setHint("Ce que tu as fait et ce qui s’est passé…");
        comment.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1200)});
        comment.setMinLines(2);
        body.addView(comment);
        body.setFocusableInTouchMode(true);
        body.requestFocus();
        AlertDialog dialog = builder.setTitle("Rapport de test").setView(scroll)
            .setNegativeButton("Fermer", null).setNeutralButton("Copier", null)
            .setPositiveButton("Partager", null).create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Les Abysses", text(details, marks, comment)));
            Toast.makeText(a, "Texte copié", Toast.LENGTH_SHORT).show();
        });
        Button send = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        send.setOnClickListener(v -> {
            String message = text(details, marks, comment);
            if (!attach.isChecked()) { share(a, message, null); return; }
            send.setEnabled(false);
            new Thread(() -> {
                Uri uri = null;
                try { uri = write(a, image); } catch (IOException | RuntimeException ignored) {}
                final Uri result = uri;
                a.runOnUiThread(() -> {
                    if (a.isFinishing() || a.isDestroyed() || !dialog.isShowing()) return;
                    send.setEnabled(true);
                    if (result != null && attach.isChecked()) share(a, message, result);
                    else Toast.makeText(a, "Capture indisponible. Tu peux partager le texte seul.", Toast.LENGTH_LONG).show();
                });
            }, "EncrePNG").start();
        });
    }

    private static String text(String details, int[] marks, EditText comment) {
        StringBuilder out = new StringBuilder(details);
        for (int i=0;i<marks.length;i++) if (marks[i]>0)
            out.append('\n').append(LABELS[i]).append(" : ").append(marks[i]).append("/5");
        String note = comment.getText().toString().trim();
        if (!note.isEmpty()) out.append("\nCommentaire : ").append(note);
        return out.toString();
    }

    private static Uri write(Activity a, Bitmap image) throws IOException {
        File dir = new File(a.getCacheDir(), "encre-reports");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException();
        File[] old = dir.listFiles();
        if (old != null) for (File file : old) {
            if (file.getName().startsWith("essai-") && file.lastModified() < System.currentTimeMillis()-86400000L)
                file.delete();
        }
        File png = File.createTempFile("essai-", ".png", dir);
        try (FileOutputStream stream = new FileOutputStream(png)) {
            if (!image.compress(Bitmap.CompressFormat.PNG, 100, stream)) throw new IOException();
        }
        return FileProvider.getUriForFile(a, a.getPackageName()+".abyss.updates", png);
    }

    private static void share(Activity a, String text, Uri image) {
        Intent send = new Intent(Intent.ACTION_SEND).setType(image == null ? "text/plain" : "image/png");
        send.putExtra(Intent.EXTRA_TEXT, text);
        if (image != null) {
            send.putExtra(Intent.EXTRA_STREAM, image);
            send.setClipData(ClipData.newRawUri("Capture du jeu", image));
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        try { a.startActivity(Intent.createChooser(send, "Partager le rapport")); }
        catch (RuntimeException e) {
            Toast.makeText(a, "Partage indisponible. Utilise Copier.", Toast.LENGTH_LONG).show();
        }
    }
}
