package de.lesewerk.reader;
import java.io.*;
import java.net.*;
import java.util.zip.*;
final class HdPacks {
 static boolean valid(File root,String precision){File d=new File(root,"models");String s=precision.equals("int8")?"_int8":"";for(String n:new String[]{"mimi_encoder.onnx","text_conditioner.onnx","tokenizer.model","flow_lm_flow"+s+".onnx","flow_lm_main"+s+".onnx","mimi_decoder"+s+".onnx"})if(!new File(d,n).isFile()||new File(d,n).length()==0)return false;return true;}
 static File find(File d,String precision){if(valid(d,precision))return d;File[] fs=d.listFiles();if(fs!=null)for(File f:fs)if(f.isDirectory()){File x=find(f,precision);if(x!=null)return x;}return null;}
 static void download(File root,File dest,String precision,LocalModels.Progress p)throws Exception{
  File staging=new File(root,"staging-"+dest.getName());LocalModels.erase(staging);staging.mkdirs();File archive=new File(staging,"pack.zip"),unpacked=new File(staging,"unpacked");unpacked.mkdirs();long limit=4L*1024*1024*1024;
  try{HttpURLConnection c=(HttpURLConnection)new URL("https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/download/v0.5.5/PocketTTS-german-24L-"+precision.toUpperCase(java.util.Locale.ROOT)+".zip").openConnection();c.setConnectTimeout(20000);c.setReadTimeout(60000);try{if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());long total=c.getContentLengthLong(),n=0,last=0;try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(archive)){byte[] b=new byte[65536];int k;while((k=in.read(b))!=-1){n+=k;if(n>limit)throw new IOException("Download zu groß");out.write(b,0,k);if(n-last>4194304){last=n;p.update("24L Download: "+(total>0?100*n/total+" %":n/1048576+" MB"));}}}if(total>0&&n!=total)throw new IOException("Download unvollständig");}finally{c.disconnect();}
   p.update("Entpacke 24L …");long extracted=0;int entries=0;try(ZipInputStream in=new ZipInputStream(new BufferedInputStream(new FileInputStream(archive)))){ZipEntry e;byte[] b=new byte[65536];while((e=in.getNextEntry())!=null){if(++entries>10000)throw new IOException("Zu viele Dateien");File f=new File(unpacked,e.getName());if(!f.getCanonicalPath().startsWith(unpacked.getCanonicalPath()+File.separator))throw new IOException("Ungültiger Archivpfad");if(e.isDirectory()){f.mkdirs();continue;}f.getParentFile().mkdirs();try(OutputStream out=new FileOutputStream(f)){int n;while((n=in.read(b))!=-1){extracted+=n;if(extracted>limit)throw new IOException("Archiv zu groß");out.write(b,0,n);}}}}
   File d=find(unpacked,precision);if(d==null)throw new IOException("24L-Modellstruktur unbekannt");new File(d,".complete").createNewFile();LocalModels.erase(dest);if(!d.renameTo(dest))throw new IOException("Installation fehlgeschlagen");
  }finally{LocalModels.erase(staging);}
 }
}
