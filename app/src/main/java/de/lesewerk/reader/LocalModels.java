package de.lesewerk.reader;
import android.content.Context;
import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.net.*;
import org.apache.commons.compress.archivers.tar.*;
import org.apache.commons.compress.compressors.bzip2.*;

final class LocalModels {
 static final String[] IDS={"thorsten-low","thorsten-high","kerstin-low","kokoro-martin"};
 static final String[] LABELS={"Thorsten – kompakt","Thorsten – hohe Qualität","Kerstin – kompakt","Kokoro · Martin (experimentell)"};
 static String archive(String id){return id.equals("kokoro-martin")?"kokoro-de-martin":"vits-piper-de_DE-"+id;}
 final File root; private OfflineTts tts; private String active="";
 LocalModels(Context c){root=new File(c.getFilesDir(),"models");root.mkdirs();}
 File dir(String id){return new File(root,archive(id));}
 boolean installed(String id){File d=dir(id);return new File(d,".complete").isFile()&&valid(d,id);}
 static boolean valid(File d,String id){return new File(d,id.equals("kokoro-martin")?"model.onnx":"de_DE-"+id+".onnx").isFile()&&new File(d,"tokens.txt").isFile()&&new File(d,"espeak-ng-data").isDirectory()&&(!id.equals("kokoro-martin")||new File(d,"voices.bin").isFile());}
 interface Progress {void update(String s);}
 void download(String id,Progress p)throws Exception{
  if(installed(id))return; File staging=new File(root,"staging-"+id);erase(staging);staging.mkdirs();
  File archive=new File(staging,"model.tar.bz2");
  try { HttpURLConnection c=(HttpURLConnection)new URL(id.equals("kokoro-martin")?"https://huggingface.co/miro-dietiker/kokoro-de-martin/resolve/main/kokoro-de-martin.tar.bz2":"https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/"+archive(id)+".tar.bz2").openConnection();c.setConnectTimeout(20000);c.setReadTimeout(30000);
   try {if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());long total=c.getContentLengthLong(),n=0;try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(archive)){byte[] b=new byte[65536];int k;long last=0;while((k=in.read(b))!=-1){n+=k;if(n>500L*1024*1024)throw new IOException("Download zu groß");out.write(b,0,k);if(n-last>1024*1024){last=n;p.update(total>0?"Download: "+(100*n/total)+" %":"Download: "+(n/1048576)+" MB");}}if(total>0&&n!=total)throw new IOException("Download unvollständig");}}finally{c.disconnect();}
   p.update("Entpacke Modell …");long extracted=0;try(TarArchiveInputStream in=new TarArchiveInputStream(new BZip2CompressorInputStream(new BufferedInputStream(new FileInputStream(archive))))){TarArchiveEntry e;while((e=in.getNextTarEntry())!=null){File f=new File(staging,e.getName());if(!f.getCanonicalPath().startsWith(staging.getCanonicalPath()+File.separator))throw new IOException("Ungültiger Archivpfad");if(e.isDirectory()){f.mkdirs();continue;}if(!e.isFile()||e.isSymbolicLink()||e.isLink())continue;extracted+=e.getSize();if(extracted>800L*1024*1024)throw new IOException("Archiv zu groß");f.getParentFile().mkdirs();try(OutputStream out=new FileOutputStream(f)){byte[] b=new byte[65536];int k;while((k=in.read(b))!=-1)out.write(b,0,k);}}}
   File d=new File(staging,archive(id));if(!valid(d,id)&&valid(staging,id))d=staging;if(!valid(d,id))throw new IOException("Modellstruktur unbekannt");archive.delete();new File(d,".complete").createNewFile();erase(dir(id));if(!d.renameTo(dir(id)))throw new IOException("Installation fehlgeschlagen");
  }finally{erase(staging);}
 }
 void synthesize(String id,String text,float rate,File out)throws Exception{if(!installed(id))throw new IOException("Modell fehlt");if(!id.equals(active)||tts==null){release();File d=dir(id);OfflineTtsModelConfig m=new OfflineTtsModelConfig();if(id.equals("kokoro-martin")){OfflineTtsKokoroModelConfig k=new OfflineTtsKokoroModelConfig();k.setModel(new File(d,"model.onnx").getPath());k.setVoices(new File(d,"voices.bin").getPath());k.setTokens(new File(d,"tokens.txt").getPath());k.setDataDir(new File(d,"espeak-ng-data").getPath());k.setLang("de");m.setKokoro(k);}else{OfflineTtsVitsModelConfig v=new OfflineTtsVitsModelConfig();v.setModel(new File(d,"de_DE-"+id+".onnx").getPath());v.setTokens(new File(d,"tokens.txt").getPath());v.setDataDir(new File(d,"espeak-ng-data").getPath());m.setVits(v);}m.setNumThreads(id.equals("kokoro-martin")?4:2);OfflineTtsConfig cfg=new OfflineTtsConfig();cfg.setModel(m);tts=new OfflineTts(null,cfg);active=id;}if(!tts.generate(text,0,rate).save(out.getAbsolutePath()))throw new IOException("WAV konnte nicht gespeichert werden");}
 void release(){if(tts!=null){tts.release();tts=null;}active="";}
 void delete(String id){if(id.equals(active))release();erase(dir(id));}
 static void erase(File f){File[] children=f.listFiles();if(children!=null)for(File c:children)erase(c);f.delete();}
}
