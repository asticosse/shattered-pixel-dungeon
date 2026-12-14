/* SPDX-License-Identifier: GPL-3.0-or-later */
// 2026-12-14: isolate V4 and retain Android confirmation.
package com.shatteredpixel.shatteredpixeldungeon.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/** Explicit, user-confirmed updates. No token, no silent install, no arbitrary release URLs. */
final class AbyssUpdater {
    private static final String REPO="https://github.com/asticosse/shattered-pixel-dungeon";
    private static final String API="https://api.github.com/repos/asticosse/shattered-pixel-dungeon/releases?per_page=20";
    private static final String APK=EncreChannel.APK;
    private static final String PIN="d6209398ee26f1f7e230b7000fc09212fde75319dd5c980eac30f8ff72705f9b";
    private static final long MAX_APK=100L*1024*1024;
    private static final AtomicBoolean BUSY=new AtomicBoolean();
    private AbyssUpdater() {}

    static void open(Activity a) {
        a.runOnUiThread(() -> {
            if (!alive(a) || !BUSY.compareAndSet(false,true)) return;
            ProgressDialog p=progress(a,"Recherche d'une mise à jour...");
            new Thread(() -> {
                try {
                    if (!EncreChannel.APP.equals(a.getPackageName())) throw new IOException("Canal réservé aux tests Encre.");
                    PackageInfo installed=installed(a);
                    if (!PIN.equals(cert(installed))) throw new IOException("Signature de test incompatible. Utilisez la version signée du canal Encre.");
                    Release r=latest();
                    int current=code(installed);
                    a.runOnUiThread(() -> {
                        finish(a,p);
                        if (!alive(a)) return;
                        if (r==null) message(a,"Aucune version de test Encre publiée parmi les versions récentes.");
                        else if (r.code<=current) message(a,"Vous utilisez déjà la dernière version disponible.");
                        else new AlertDialog.Builder(a).setTitle("Mise à jour disponible")
                            .setMessage(r.tag+" — "+String.format(Locale.FRANCE,"%.1f Mo",r.size/1000000.0)+". Pour les tests, commencez une nouvelle partie.")
                            .setNegativeButton("Plus tard",null).setPositiveButton("Télécharger",(d,w)->download(a,r)).show();
                    });
                } catch(Exception e) { fail(a,p,e); }
            },"abyss-update-check").start();
        });
    }

    private static final class Release {
        String tag, digest;
        int code;
        long size;
        String url(String asset) { return REPO+"/releases/download/"+tag+"/"+asset; }
    }

    private static Release latest() throws Exception {
        JSONArray releases=new JSONArray(read(API,2*1024*1024));
        Release best=null;
        for(int i=0;i<releases.length();i++) {
            JSONObject o=releases.getJSONObject(i);
            String tag=o.optString("tag_name");
            if(!EncreChannel.accepts(tag,o.optBoolean("draft"),o.optBoolean("prerelease"))) continue;
            JSONArray assets=o.optJSONArray("assets");
            if(assets==null) continue;
            Release r=new Release(); r.tag=tag;
            boolean hasCode=false, hasHash=false;
            for(int j=0;j<assets.length();j++) {
                JSONObject asset=assets.getJSONObject(j);
                String name=asset.optString("name");
                if(!r.url(name).equals(asset.optString("browser_download_url"))) continue;
                if(APK.equals(name)) { r.size=asset.optLong("size"); r.digest=asset.optString("digest"); }
                else if("VERSION-CODE.txt".equals(name)) hasCode=true;
                else if("SHA256SUMS.txt".equals(name)) hasHash=true;
            }
            if(r.size<=0 || r.size>MAX_APK || !hasCode || !hasHash) continue;
            String value=read(r.url("VERSION-CODE.txt"),128).trim();
            if(!value.matches("[0-9]{1,9}")) continue;
            r.code=Integer.parseInt(value);
            if(best==null || r.code>best.code) best=r;
        }
        if(best!=null) {
            String sums=read(best.url("SHA256SUMS.txt"),512).trim();
            if(!EncreChannel.validSum(sums)) throw new IOException("Empreinte de téléchargement invalide.");
            String sha=sums.substring(0,64);
            if(best.digest!=null && best.digest.startsWith("sha256:") && !best.digest.equals("sha256:"+sha))
                throw new IOException("Empreintes GitHub incohérentes.");
            best.digest=sha;
        }
        return best;
    }

    private static void download(Activity a,Release r) {
        if(!alive(a)) return;
        if(Build.VERSION.SDK_INT>=26 && !a.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(a).setTitle("Autorisation Android")
                .setMessage("Autorisez les installations depuis Les Abysses, puis revenez dans le menu Mises à jour.")
                .setNegativeButton("Annuler",null).setPositiveButton("Paramètres",(d,w)->{
                    try { a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName()))); }
                    catch(Exception e) { message(a,"Autorisation indisponible. Utilisez GitHub Releases."); }
                }).show();
            return;
        }
        if(!BUSY.compareAndSet(false,true)) return;
        ProgressDialog p=progress(a,"Téléchargement et vérification...");
        new Thread(() -> {
            File dir=new File(a.getCacheDir(),"abyss-updates");
            File tmp=new File(dir,"update.part"), apk=new File(dir,APK);
            boolean valid=false;
            try {
                if(!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Cache inaccessible.");
                if(apk.exists() && !apk.delete()) throw new IOException("Ancien téléchargement inaccessible.");
                MessageDigest md=MessageDigest.getInstance("SHA-256");
                HttpURLConnection c=connect(r.url(APK));
                long count=0, deadline=System.nanoTime()+300_000_000_000L;
                try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(tmp)) {
                    byte[] buf=new byte[32768]; int n;
                    while((n=in.read(buf))!=-1) {
                        count+=n;
                        if(count>r.size || count>MAX_APK || System.nanoTime()>deadline) throw new IOException("Téléchargement incomplet ou trop volumineux.");
                        md.update(buf,0,n); out.write(buf,0,n);
                    }
                    out.getFD().sync();
                } finally { c.disconnect(); }
                if(count!=r.size || !hex(md.digest()).equals(r.digest)) throw new IOException("Le fichier téléchargé ne correspond pas à son empreinte.");
                if(!tmp.renameTo(apk)) throw new IOException("Impossible de préparer l'APK.");
                PackageInfo old=installed(a), next=a.getPackageManager().getPackageArchiveInfo(apk.getAbsolutePath(),flags());
                if(next==null || !a.getPackageName().equals(next.packageName) || !EncreChannel.newer(next.packageName,code(old),r.code,code(next))
                        || !PIN.equals(cert(old)) || !PIN.equals(cert(next))) throw new IOException("APK incompatible : paquet, version ou signature incorrecte.");
                valid=true;
                a.runOnUiThread(() -> {
                    finish(a,p);
                    if(!alive(a)) return;
                    new AlertDialog.Builder(a).setTitle("APK vérifié")
                        .setMessage("Android va vous demander de confirmer l'installation. Aucune désinstallation n'est nécessaire.")
                        .setNegativeButton("Annuler",null).setPositiveButton("Installer",(d,w)->{
                            try {
                                Uri uri=FileProvider.getUriForFile(a,a.getPackageName()+".abyss.updates",apk);
                                Intent intent=new Intent(Intent.ACTION_VIEW);
                                intent.setDataAndType(uri,"application/vnd.android.package-archive");
                                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                a.startActivity(intent);
                            } catch(Exception e) { message(a,"Installation indisponible. Ouvrez GitHub Releases."); }
                        }).show();
                });
            } catch(Exception e) { fail(a,p,e); }
            finally { tmp.delete(); if(!valid) apk.delete(); }
        },"abyss-update-download").start();
    }

    private static int flags() { return Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES; }
    private static PackageInfo installed(Activity a) throws Exception { return a.getPackageManager().getPackageInfo(a.getPackageName(),flags()); }
    private static int code(PackageInfo p) { return p.versionCode; }
    private static String cert(PackageInfo p) throws Exception {
        Signature[] sig=Build.VERSION.SDK_INT>=28?(p.signingInfo==null?null:p.signingInfo.getApkContentsSigners()):p.signatures;
        if(sig==null || sig.length!=1) throw new IOException("Certificat inaccessible.");
        return hex(MessageDigest.getInstance("SHA-256").digest(sig[0].toByteArray()));
    }
    private static String hex(byte[] b) {
        StringBuilder s=new StringBuilder(); for(byte v:b) s.append(String.format(Locale.ROOT,"%02x",v&255)); return s.toString();
    }
    private static boolean allowed(URL u) {
        String h=u.getHost();
        return "https".equals(u.getProtocol()) && u.getUserInfo()==null && (u.getPort()==-1 || u.getPort()==443)
            && ("github.com".equals(h)||"api.github.com".equals(h)||"release-assets.githubusercontent.com".equals(h)||"objects.githubusercontent.com".equals(h)||"github-releases.githubusercontent.com".equals(h));
    }
    private static HttpURLConnection connect(String path) throws Exception {
        URL u=new URL(path);
        for(int i=0;i<6;i++) {
            if(!allowed(u)) throw new IOException("Adresse de téléchargement refusée.");
            HttpURLConnection c=(HttpURLConnection)u.openConnection();
            c.setInstanceFollowRedirects(false); c.setConnectTimeout(15000); c.setReadTimeout(30000);
            c.setRequestProperty("User-Agent","AbyssGuardians-Updater");
            c.setRequestProperty("Accept","api.github.com".equals(u.getHost())?"application/vnd.github+json":"application/octet-stream");
            int status=c.getResponseCode();
            if(status>=300 && status<400) {
                String location=c.getHeaderField("Location"); c.disconnect();
                if(location==null) throw new IOException("Redirection incomplète.");
                u=new URL(u,location); continue;
            }
            if(status!=200) { c.disconnect(); throw new IOException("GitHub indisponible (HTTP "+status+")."); }
            return c;
        }
        throw new IOException("Trop de redirections.");
    }
    private static String read(String url,int limit) throws Exception {
        HttpURLConnection c=connect(url);
        try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            byte[] buf=new byte[8192]; int n;
            while((n=in.read(buf))!=-1) {
                if(out.size()+n>limit) throw new IOException("Métadonnées trop volumineuses.");
                out.write(buf,0,n);
            }
            return new String(out.toByteArray(),StandardCharsets.UTF_8);
        } finally { c.disconnect(); }
    }
    private static boolean alive(Activity a) { return !a.isFinishing() && !a.isDestroyed(); }
    private static ProgressDialog progress(Activity a,String msg) {
        ProgressDialog p=new ProgressDialog(a); p.setMessage(msg); p.setCancelable(false); p.show(); return p;
    }
    private static void finish(Activity a,ProgressDialog p) {
        BUSY.set(false);
        if(alive(a) && p.isShowing()) p.dismiss();
    }
    private static void fail(Activity a,ProgressDialog p,Exception e) {
        a.runOnUiThread(()->{
            finish(a,p);
            if(alive(a)) message(a,"Mise à jour impossible. "+(e instanceof IOException?e.getMessage():"Vérification ou connexion échouée."));
        });
    }
    private static void message(Activity a,String text) {
        if(!alive(a)) return;
        new AlertDialog.Builder(a).setTitle("Mises à jour").setMessage(text)
            .setNegativeButton("Fermer",null).setPositiveButton("Versions GitHub",(d,w)->{
                try { a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(REPO+"/releases"))); } catch(Exception ignored) {}
            }).show();
    }
}
