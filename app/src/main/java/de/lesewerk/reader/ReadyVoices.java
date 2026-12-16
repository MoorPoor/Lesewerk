package de.lesewerk.reader;
import android.content.Context;
import java.io.*;
import java.net.*;

final class ReadyVoices {
 static final String[] IDS={"juergen","alba-casual","alba-moment","alba-announcer","estelle","fabien"};
 static final String[] NAMES={"Jürgen · Standard","Alba · Casual","Alba · A Moment By","Alba · Announcer","Estelle","Fabien"};
 static final String[] PATHS={"","alba-mackenna/casual.wav","alba-mackenna/a-moment-by.wav","alba-mackenna/announcer.wav","unmute-prod-website/developpeuse-3.wav","unmute-prod-website/fabieng-enhanced-v2.wav"};
 static File ownFile(Context c,String id){return new File(new File(c.getFilesDir(),"own-voices"),id+".wav");}
 static String[] ownIds(Context c){String[] files=new File(c.getFilesDir(),"own-voices").list((d,n)->n.matches("own-[a-f0-9-]+\\.wav"));if(files==null)return new String[0];java.util.Arrays.sort(files);for(int i=0;i<files.length;i++)files[i]=files[i].substring(0,files[i].length()-4);return files;}
 static String ownName(Context c,String id){return c.getSharedPreferences("reader",0).getString("voiceName."+id,id);}
 static String name(Context c,String book,String model){if(selected(c,book).startsWith("own-"))return ownName(c,selected(c,book));int i=index(selected(c,book));return i==0?LocalModels.defaultName(model)+" · Standard":NAMES[i];}
 static int index(String id){for(int i=0;i<IDS.length;i++)if(IDS[i].equals(id))return i;return 0;}
 static File file(Context c,int i){return new File(new File(c.getFilesDir(),"ready-voices"),IDS[i]+".wav");}
 static String selected(Context c,String book){return c.getSharedPreferences("reader",0).getString("readyVoice."+book, c.getSharedPreferences("reader",0).getString("defaultReadyVoice","juergen"));}
 static File reference(Context c,String book){String id=selected(c,book);if(id.matches("own-[a-f0-9-]+")&&ownFile(c,id).isFile())return ownFile(c,id);int i=index(selected(c,book));if(i>0&&file(c,i).isFile())return file(c,i);if(c.getSharedPreferences("reader",0).contains("readyVoice."+book)||c.getSharedPreferences("reader",0).contains("defaultReadyVoice"))return new File(c.getFilesDir(),"default-reference.wav");return new File(c.getFilesDir(),"custom-voice.wav");}
 static void download(Context c,int i)throws IOException {if(i<=0||i>=IDS.length)throw new IOException("Unbekannte Stimme");File dest=file(c,i);if(dest.isFile()){WavReference.read(dest);return;}dest.getParentFile().mkdirs();File tmp=new File(dest.getParentFile(),dest.getName()+".tmp");HttpURLConnection conn=(HttpURLConnection)new URL("https://huggingface.co/kyutai/tts-voices/resolve/main/"+PATHS[i]).openConnection();conn.setConnectTimeout(20000);conn.setReadTimeout(30000);try{if(conn.getResponseCode()!=200)throw new IOException("HTTP "+conn.getResponseCode());try(InputStream in=conn.getInputStream();OutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[16384];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>8*1024*1024)throw new IOException("Stimme zu groß");out.write(b,0,n);}}WavReference w=WavReference.read(tmp);if(w.samples.length<w.rate*3)throw new IOException("Referenz zu kurz");if(!tmp.renameTo(dest))throw new IOException("Speichern fehlgeschlagen");}finally{conn.disconnect();tmp.delete();}}
}
