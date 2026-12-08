package de.lesewerk.reader;
import android.content.Context;
import android.net.Uri;
import android.media.MediaMetadataRetriever;
import java.io.*;
import java.nio.file.*;
final class SoundLibrary {
 static final String[] PROMPTS={"Natural distant ocean waves against a wooden sailing ship, no voices or music","Gentle natural rainfall on wooden deck, no voices or music","Wind through sails, soft distant gusts, no voices or music","One distant rolling thunderclap, natural decay, no music","Distant seagull calls over open sea, no voices or music","Old sailing ship rigging and wooden ropes creaking irregularly, no music","Single distant whale exhalation and water spray, realistic, no music","Uneven footsteps on wooden deck, alternating wooden peg leg knock and boot, no voices or music"};
 static String prompts(){StringBuilder b=new StringBuilder();for(int i=0;i<PROMPTS.length;i++)b.append(SoundPlan.IDS[i]).append(": ").append(PROMPTS[i]).append('\n');return b.toString();}
 static File exact(Context c,String book,int cue){if(cue<0||cue>=SoundPlan.IDS.length)throw new IllegalArgumentException("Klang");String scope=book!=null&&book.matches("[a-f0-9]{64}")?book:"global";return new File(new File(new File(c.getFilesDir(),"custom-sounds"),scope),SoundPlan.IDS[cue]+".audio");}
 static File path(Context c,String book,int cue){File f=exact(c,book,cue);return f.isFile()?f:exact(c,"",cue);}
 static void install(Context c,String book,int cue,Uri uri)throws Exception{File dst=exact(c,book,cue);dst.getParentFile().mkdirs();File tmp=File.createTempFile("import-",".audio",dst.getParentFile());try{try(InputStream in=c.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(tmp)){if(in==null)throw new IOException("Datei fehlt");byte[] buf=new byte[8192];long size=0;int n;while((n=in.read(buf))!=-1){size+=n;if(size>16*1024*1024)throw new IOException("Maximal 16 MB pro Klang");out.write(buf,0,n);}}MediaMetadataRetriever r=new MediaMetadataRetriever();try{r.setDataSource(tmp.getAbsolutePath());String ms=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);String hasAudio=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO);if(!"yes".equals(hasAudio)||ms==null||Long.parseLong(ms)<100||Long.parseLong(ms)>30000)throw new IOException("Bitte eine Audiodatei von 0,1 bis 30 Sekunden wählen");}finally{r.release();}Files.move(tmp.toPath(),dst.toPath(),StandardCopyOption.REPLACE_EXISTING);}finally{tmp.delete();}}
}
