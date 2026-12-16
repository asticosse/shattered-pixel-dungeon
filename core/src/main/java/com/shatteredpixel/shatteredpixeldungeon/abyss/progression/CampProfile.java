/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.progression;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import java.io.IOException;

/** Two alternating profile files; separate from every dungeon save. */
public final class CampProfile {
    private static final String A="abyss-camp-a.dat", B="abyss-camp-b.dat";
    private CampProfile() {}
    private static CampState read(String file) {
        try {
            Bundle b=FileUtils.bundleFromFile(file);
            int schema=b.getInt("schema");
            if(schema<1||schema>7)return null;
            CampState s=schema==1?CampState.restore(b.getStringArray("claims"),b.getBoolean("reserve"))
                :CampState.restore(b.getStringArray("claims"),b.getIntArray("levels"),schema>=3?b.getInt("bastion"):0,schema>=4?b.getInt("scout"):0,schema>=5?b.getInt("test_grants"):0,schema>=6?b.getInt("revision_offset"):0,schema>=7?b.getInt("guardian"):0);
            return b.getInt("revision")==s.revision()?s:null;
        } catch(Exception e) { return null; }
    }
    public static synchronized CampState load() throws IOException {
        CampState a=read(A), b=read(B);
        if(a==null && b==null) {
            if(FileUtils.getFileHandle(A).exists()||FileUtils.getFileHandle(B).exists()) throw new IOException("camp unreadable");
            return new CampState();
        }
        if(a==null) return b;
        if(b==null) return a;
        return a.revision()>=b.revision()?a:b;
    }
    private static void write(CampState s) throws IOException {
        Bundle b=new Bundle();
        b.put("schema",7); b.put("guardian",s.guardian()); b.put("revision_offset",s.revisionOffset()); b.put("test_grants",s.testGrants()); b.put("scout",s.scout()); b.put("bastion",s.bastion()); b.put("revision",s.revision()); b.put("claims",s.claims()); b.put("levels",s.levels());
        String file=s.revision()%2==0?A:B;
        FileUtils.bundleToFile(file,b);
        CampState verified=read(file);
        if(verified==null || verified.revision()!=s.revision() || verified.bastion()!=s.bastion() || verified.scout()!=s.scout() || verified.guardian()!=s.guardian() || verified.testGrants()!=s.testGrants() || verified.revisionOffset()!=s.revisionOffset() || !java.util.Arrays.equals(verified.levels(),s.levels())
                || !java.util.Arrays.equals(verified.claims(),s.claims())) throw new IOException("camp write verification");
    }
    public static synchronized boolean claim(String run,int depth) throws IOException {
        CampState s=load();
        if(!s.claim(run,depth)) return false;
        write(s); return true;
    }
    public static synchronized boolean buyReserve() throws IOException {
        CampState s=load();
        if(!s.buyReserve()) return false;
        write(s); return true;
    }
    public static synchronized boolean buy(CampState.Building building) throws IOException {
        CampState s=load();
        if(!s.buy(building))return false;
        write(s);return true;
    }
    /** Reject a second confirmation or a price computed from a stale profile. */
    public static synchronized boolean buyIfCurrent(CampState.Building building,int revision) throws IOException {
        CampState s=load();
        if(s.revision()!=revision || !s.buy(building))return false;
        write(s);return true;
    }
    public static synchronized boolean buyIfCurrent(BastionTalents.Node node,int revision) throws IOException {
        CampState s=load();
        if(s.revision()!=revision || !s.buyTalent(node))return false;
        write(s);return true;
    }
    public static synchronized boolean buyIfCurrent(ScoutTalents.Node node,int revision) throws IOException {
        CampState s=load();
        if(s.revision()!=revision || !s.buyScout(node))return false;
        write(s);return true;
    }
    public static synchronized boolean buyIfCurrent(GuardianTalents.Node node,int revision) throws IOException {
        CampState s=load();
        if(s.revision()!=revision || !s.buyGuardian(node))return false;
        write(s);return true;
    }
    public static synchronized boolean changeTestFragments(int revision,boolean reset) throws IOException {
        CampState s=load();
        if(s.revision()!=revision)return false;
        if(!(reset?s.resetTestFragments():s.grantTestFragments()))return false;
        write(s);return true;
    }
    public static synchronized boolean buyTalent(BastionTalents.Node node) throws IOException {
        CampState s=load();
        if(!s.buyTalent(node))return false;
        write(s);return true;
    }
    public static synchronized boolean buyScout(ScoutTalents.Node node) throws IOException {
        CampState s=load();
        if(!s.buyScout(node))return false;
        write(s);return true;
    }
    public static synchronized boolean grantTestFragments() throws IOException {
        CampState s=load();if(!s.grantTestFragments())return false;write(s);return true;
    }
    public static synchronized boolean resetTestFragments() throws IOException{
        CampState s=load();if(!s.resetTestFragments())return false;write(s);return true;
    }
    public static synchronized boolean buyGuardian(GuardianTalents.Node node) throws IOException{
        CampState s=load();if(!s.buyGuardian(node))return false;write(s);return true;
    }
    public static boolean startingReserve() {
        try { return load().reserve(); } catch(IOException e) { return false; }
    }
}
