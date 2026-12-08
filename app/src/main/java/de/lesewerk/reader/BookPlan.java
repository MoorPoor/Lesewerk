package de.lesewerk.reader;
import android.content.Context;
import java.io.*;
import java.util.*;
import java.nio.file.*;
final class BookPlan {
 static File path(Context c,String b){return new File(c.getFilesDir(),"regie-"+b+".dat");}
 static int[] load(Context c,String b,int size,File model){int[] a=new int[size];Arrays.fill(a,-1);try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(path(c,b))))){if(in.readInt()!=1||in.readLong()!=model.length()||in.readLong()!=model.lastModified()||in.readInt()!=size)return a;for(int i=0;i<size;i++){int v=in.readByte();a[i]=v>=0&&v<=4?v:-1;}}catch(IOException e){}return a;}
 static int mood(Context c,String b,int i,File model){try(RandomAccessFile in=new RandomAccessFile(path(c,b),"r")){if(in.readInt()!=1||in.readLong()!=model.length()||in.readLong()!=model.lastModified()||i<0||i>=in.readInt())return -1;in.seek(24L+i);int v=in.readByte();return v>=0&&v<=4?v:-1;}catch(IOException e){return -1;}}
 static void save(Context c,String b,int[] a,File model)throws IOException{File f=path(c,b),tmp=new File(f.getPath()+".tmp");try(DataOutputStream out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))){out.writeInt(1);out.writeLong(model.length());out.writeLong(model.lastModified());out.writeInt(a.length);for(int v:a)out.writeByte(v);}Files.move(tmp.toPath(),f.toPath(),StandardCopyOption.REPLACE_EXISTING);}
 static void erase(Context c,String b){path(c,b).delete();}
 static String ideas(List<String> texts,int[] plan){StringBuilder s=new StringBuilder();int last=-12,count=0;for(int i=0;i<texts.size()&&count<60;i++){if(plan[i]<0||i-last<12)continue;String t=texts.get(i).toLowerCase(Locale.GERMAN),sound=null;if(t.contains("wal")&&(t.contains("blas")||t.contains("bläs")||t.contains("fontäne")))sound="Walbläser, entfernt";else if(t.contains("holzbein")&&t.contains("schritt"))sound="Unregelmäßige Schritte auf Holzdeck";else if(t.contains("takelage")||t.contains("tauwerk"))sound="Knarrendes Tauwerk";else if(t.contains("möwe"))sound="Möwen, entfernt";else if(t.contains("gewitter")||t.contains("donner"))sound="Ferner Donner";else if(t.contains("regen"))sound="Leiser Regen";else if(t.contains("meeresrauschen")||t.contains("brandung"))sound="Meeresrauschen";if(sound!=null){s.append(i+1).append(" · ").append(sound).append('\n');last=i;count++;}}return s.length()==0?"Noch keine passenden Geräuschideen in analysierten Abschnitten.":s.toString();}
}
