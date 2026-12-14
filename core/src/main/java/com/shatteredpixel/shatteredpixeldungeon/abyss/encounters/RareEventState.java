/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.abyss.encounters;

import java.util.Random;

/** Persistent, independent event stream. One roll per completed paid hero action. */
public final class RareEventState {
 private long ordinal;
 private int depth=-1;
 private float paid;
 private int pending=-1;
 public long ordinal(){return ordinal;}
 public int depth(){return depth;}
 public float paid(){return paid;}
 public int pendingId(){return pending;}
 public EncounterRules.Event pending(){return pending<0?null:EncounterRules.Event.values()[pending];}
 public void restore(long count,int floor,float time,int offer){
  ordinal=Math.max(0,count);depth=floor;paid=Float.isFinite(time)?time:0;
  pending=offer>=0&&offer<EncounterRules.Event.values().length?offer:-1;
 }
 public void spend(int floor,float amount,boolean eligible){
  if(!Float.isFinite(amount))return;
  if(depth!=floor){depth=floor;paid=0;pending=-1;}
  if(pending>=0)return;
  if(!eligible){paid=0;return;}
  paid+=amount;
 }
 public EncounterRules.Event boundary(String run,int floor,boolean eligible){
  if(depth!=floor){depth=floor;paid=0;pending=-1;return null;}
  if(!eligible){paid=0;return null;}
  if(pending>=0)return pending();
  boolean action=paid>0.0001f;paid=0;
  if(!action)return null;
  long seed=0xcbf29ce484222325L;
  if(run!=null)for(int i=0;i<run.length();i++)seed=(seed^run.charAt(i))*0x100000001b3L;
  Random rng=new Random(seed^(++ordinal*0x9E3779B97F4A7C15L));
  EncounterRules.Event event=EncounterRules.event(rng.nextInt(100000),rng.nextInt(4));
  if(event!=null)pending=event.ordinal();
  return event;
 }
 public boolean forceForTest(int floor,EncounterRules.Event event){
  if(event==null||floor<1||pending>=0)return false;
  depth=floor;paid=0;pending=event.ordinal();return true;
 }
 public boolean resolve(EncounterRules.Event event){
  if(event==null||pending!=event.ordinal())return false;
  pending=-1;paid=0;return true;
 }
}
