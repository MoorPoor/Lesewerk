package de.lesewerk.reader;
import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
final class BookMarks {
 static String id(String text)throws Exception{byte[] hash=MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));StringBuilder s=new StringBuilder();for(byte b:hash)s.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return s.toString();}
 static File file(Context c,String id){return new File(new File(c.getFilesDir(),"library"),id+".txt");}
 static void store(Context c,String id,String text)throws IOException{File f=file(c,id);if(f.isFile())return;f.getParentFile().mkdirs();File tmp=new File(f.getPath()+".tmp");try(FileOutputStream out=new FileOutputStream(tmp)){out.write(text.getBytes(StandardCharsets.UTF_8));}if(!tmp.renameTo(f))throw new IOException("Bibliothek konnte nicht gespeichert werden");}
}
