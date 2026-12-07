package de.lesewerk.reader;
import android.app.*;
import java.io.*;
import java.net.*;
final class DirectorModels {
 final MainActivity a;
 static final String URL="https://huggingface.co/tensorblock/Qwen_Qwen3-0.6B-GGUF/resolve/main/Qwen3-0.6B-Q4_K_M.gguf";
 DirectorModels(MainActivity a){this.a=a;}
 File file(){return new File(a.getFilesDir(),"director-qwen3-0.6b-q4.gguf");}
 boolean installed(){return file().isFile()&&file().length()>300000000;}
 void menu(){if(a.modelBusy){a.msg("Ein Modelldownload läuft bereits");return;}AlertDialog.Builder d=new AlertDialog.Builder(a).setTitle("Regie-KI · Qwen3 0.6B").setMessage("GGUF Q4_K_M · ca. 450 MB. Nur Modelldownload; die lokale Regie-Laufzeit ist noch nicht integriert. WLAN empfohlen.").setNegativeButton("Schließen",null);if(installed())d.setPositiveButton("Löschen",(x,y)->{file().delete();a.msg("Regie-Modell gelöscht");});else d.setPositiveButton("Herunterladen",(x,y)->download());d.show();}
 void download(){a.modelBusy=true;a.msg("Regie-Modell wird geladen …");a.io.execute(()->{File tmp=new File(file().getPath()+".part");try{HttpURLConnection c=(HttpURLConnection)new java.net.URL(URL).openConnection();c.setConnectTimeout(20000);c.setReadTimeout(60000);try{if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());long size=c.getContentLengthLong(),n=0,last=0;try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[65536];int k;while((k=in.read(b))!=-1){n+=k;if(n>800000000)throw new IOException("Modell zu groß");out.write(b,0,k);if(n-last>4000000){last=n;final long got=n;a.h.post(()->a.msg("Regie-Download: "+got/1048576+" MB"));}}}if(n<300000000||(size>0&&n!=size))throw new IOException("Unvollständiger Download");}finally{c.disconnect();}try(InputStream in=new FileInputStream(tmp)){if(in.read()!='G'||in.read()!='G'||in.read()!='U'||in.read()!='F')throw new IOException("Ungültiges GGUF-Modell");}if(!tmp.renameTo(file()))throw new IOException("Installation fehlgeschlagen");a.h.post(()->a.msg("Regie-Modell installiert · Analyse noch nicht aktiv"));}catch(Exception e){a.h.post(()->a.msg("Regie-Download: "+e.getMessage()));}finally{tmp.delete();a.h.post(()->a.modelBusy=false);}});}
}
