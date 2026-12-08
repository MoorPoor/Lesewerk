package de.lesewerk.reader;
import android.content.Context;
import java.io.*;
import java.util.*;
final class ChapterStore {
 static File file(Context c,String id){return new File(new File(c.getFilesDir(),"library"),id+".chapters");}
 static void store(Context c,String id,TreeMap<Integer,String> map)throws IOException {File f=file(c,id),tmp=new File(f.getPath()+".tmp");try(DataOutputStream out=new DataOutputStream(new FileOutputStream(tmp))){out.writeInt(map.size());for(Map.Entry<Integer,String> e:map.entrySet()){out.writeInt(e.getKey());String v=e.getValue();out.writeUTF(v.substring(0,Math.min(1000,v.length())));}}if(!tmp.renameTo(f))throw new IOException("Kapitel konnten nicht gespeichert werden");}
 static TreeMap<Integer,String> load(Context c,String id,ArrayList<String> chunks){TreeMap<Integer,String> result=new TreeMap<>();try(DataInputStream in=new DataInputStream(new FileInputStream(file(c,id)))){int n=in.readInt();if(n<0||n>chunks.size())throw new IOException();for(int i=0;i<n;i++){int x=in.readInt();String label=in.readUTF();if(x>=0&&x<chunks.size())result.put(x,label);}}catch(IOException e){return Books.headings(chunks);}return result;}
}
