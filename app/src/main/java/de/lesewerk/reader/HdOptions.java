package de.lesewerk.reader;
import android.content.SharedPreferences;
final class HdOptions {
 final int temp,steps,threads,tail;
 static String prefix(String id){return "hd."+id+".";}
 HdOptions(SharedPreferences p,String id,int global){String k=prefix(id);temp=clamp(p.getInt(k+"temp",30),0,70);steps=clamp(p.getInt(k+"steps",1),1,5);int t=p.getInt(k+"threads",0);threads=clamp(t==0?global:t,1,4);tail=clamp(p.getInt(k+"tail",6),0,12);}
 static int clamp(int n,int min,int max){return Math.max(min,Math.min(max,n));}
 String key(){return temp+":"+steps+":"+threads+":"+tail;}
}
