package de.lesewerk.reader;
import android.content.Context;
import java.io.*;
import java.nio.file.*;
import java.util.*;
final class AudioCache {
 static final long LIMIT=512L*1024*1024;
 static long limit(Context c){return Math.max(512,Math.min(10240,c.getSharedPreferences("reader",0).getInt("cacheMB",1024)))*1024L*1024L;}
 static long size(Context c){File[] all=root(c).listFiles((d,n)->n.endsWith(".wav"));long total=0;if(all!=null)for(File f:all)total+=f.length();return total;}
 static File root(Context c){return new File(c.getFilesDir(),"speech-cache-v1");}
 static File file(Context c,String book,int index,String model,float rate,int sp,int cp,int dr,boolean ai,File director,int steps)throws Exception {return file(c,book,index,model,rate,sp,cp,dr,ai,director,steps,-1);}
 static File file(Context c,String book,int index,String model,float rate,int sp,int cp,int dr,boolean ai,File director,int steps,int planned)throws Exception {File ref=ReadyVoices.reference(c,book);String key=BookMarks.id((model.startsWith("pocket-german-24l-")?("0.8.8-hd|"+new HdOptions(c.getSharedPreferences("reader",0),model,c.getSharedPreferences("reader",0).getInt("threads",2)).key()+"|"):("0.9.0-standard|"+(LocalModels.german(model)?PronunciationLexicon.cacheSuffix(c,book,index):"")+c.getSharedPreferences("reader",0).getInt("stdTemp",30)+"|"+c.getSharedPreferences("reader",0).getInt("stdTail",3)+"|"+c.getSharedPreferences("reader",0).getInt("stdExpression",50)+"|"))+(ref.getName().equals("custom-voice.wav")?"":ref.getName()+"|")+ref.length()+"|"+ref.lastModified()+"|"+steps+"|"+book+"|"+index+"|"+model+"|"+rate+"|"+sp+"|"+cp+"|"+dr+"|"+ai+"|"+(ai?director.length():0)+"|"+(ai?director.lastModified():0));return new File(root(c),key+(planned>=0?"-plan"+planned:"")+".wav");}
 static double seconds(File f){try(RandomAccessFile r=new RandomAccessFile(f,"r")){if(r.length()<44)return 0;r.seek(28);long bytesPerSecond=Integer.reverseBytes(r.readInt())&0xffffffffL;return bytesPerSecond>0?(r.length()-44)/(double)bytesPerSecond:0;}catch(IOException e){return 0;}}
 static boolean valid(File f){if(f.length()<=44)return false;try(RandomAccessFile r=new RandomAccessFile(f,"r")){return r.readInt()==0x52494646 && (r.skipBytes(4)==4) && r.readInt()==0x57415645;}catch(IOException e){return false;}}
 static boolean restore(File cached,File target){if(!valid(cached))return false;try{Files.copy(cached.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING);cached.setLastModified(System.currentTimeMillis());return true;}catch(IOException e){target.delete();return false;}}
 static boolean keep(File cached,File source){return keep(cached,source,LIMIT);}
 static boolean keep(File cached,File source,long limit){if(!valid(source)||source.length()>limit)return false;File root=cached.getParentFile();root.mkdirs();File tmp=new File(root,cached.getName()+".tmp");try{Files.copy(source.toPath(),tmp.toPath(),StandardCopyOption.REPLACE_EXISTING);if(!tmp.renameTo(cached))return false;cached.setLastModified(System.currentTimeMillis());prune(root,cached,limit);return true;}catch(IOException e){return false;}finally{tmp.delete();}}
 static void prune(File root,File preserve,long limit){File[] all=root.listFiles((d,n)->n.endsWith(".wav"));if(all==null)return;long total=0;for(File f:all)total+=f.length();Arrays.sort(all,Comparator.comparingLong(File::lastModified));for(File f:all){if(total<=limit)break;if(f.equals(preserve))continue;long n=f.length();if(f.delete())total-=n;}}
 static void clear(Context c){File[] files=root(c).listFiles();if(files!=null)for(File f:files)f.delete();}
}
