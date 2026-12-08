package de.lesewerk.reader;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.provider.Settings;
import androidx.core.content.FileProvider;
import java.io.*;
import java.net.*;
import org.json.*;

final class Updates {
 private static final String REPO="MoorPoor/Lesewerk";
 private static final String ASSET="Lesewerk.apk";
 private final MainActivity a;
 Updates(MainActivity a){this.a=a;}
 private void ui(Runnable r){a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())r.run();});}
 private void error(Throwable e){ui(()->{a.msg("Update: "+e.getMessage());new AlertDialog.Builder(a).setTitle("Software-Update").setMessage(e.getMessage()).setPositiveButton("OK",null).show();});}
 private HttpURLConnection connect(String url)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(20000);c.setReadTimeout(30000);c.setRequestProperty("User-Agent","Lesewerk-Android");return c;}
 void check(){check(false);}
 void check(boolean silent){if(!silent)a.msg("Suche nach Updates …");a.io.execute(()->{try{
  HttpURLConnection c=connect("https://api.github.com/repos/"+REPO+"/releases/latest"); JSONObject release;
  try{int status=c.getResponseCode();if(status==404)throw new IOException("Keine öffentliche Version gefunden. Repository privat oder noch kein Release.");if(status!=200)throw new IOException("GitHub HTTP "+status);try(InputStream in=c.getInputStream()){release=new JSONObject(new String(Books.bytes(in,2*1024*1024),java.nio.charset.StandardCharsets.UTF_8));}}finally{c.disconnect();}
  String tag=release.getString("tag_name");String current=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;
  if(compare(tag,current)<=0){if(!silent)ui(()->a.msg("LESEWERK "+current+" ist aktuell."));return;}
  JSONArray assets=release.getJSONArray("assets");String url=null;for(int i=0;i<assets.length();i++){JSONObject asset=assets.getJSONObject(i);if(ASSET.equals(asset.getString("name")))url=asset.getString("browser_download_url");}
  if(url==null||!url.startsWith("https://github.com/"+REPO+"/releases/download/"))throw new IOException("Keine passende APK im Release");final String download=url;
  ui(()->new AlertDialog.Builder(a).setTitle("LESEWERK "+tag).setMessage(release.optString("body","Neue Version verfügbar.")).setNegativeButton("Abbrechen",null).setPositiveButton("Herunterladen",(d,w)->download(download)).show());
 }catch(Exception e){if(!silent)error(e);}});}
 static int compare(String a,String b){String[] x=a.replaceFirst("^v","").split("\\."),y=b.replaceFirst("^v","").split("\\.");if(x.length!=3||y.length!=3)throw new IllegalArgumentException("Unbekanntes Versionsformat");for(int i=0;i<3;i++){int c=Integer.compare(Integer.parseInt(x[i]),Integer.parseInt(y[i]));if(c!=0)return c;}return 0;}
 void download(String url){a.msg("APK wird heruntergeladen …");a.io.execute(()->{File dir=new File(a.getCacheDir(),"updates");dir.mkdirs();File apk=new File(dir,"Lesewerk.apk");try{HttpURLConnection c=connect(url);try{if(c.getResponseCode()!=200)throw new IOException("Download HTTP "+c.getResponseCode());long total=c.getContentLengthLong(),n=0,last=0;try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(apk)){byte[] buf=new byte[65536];int k;while((k=in.read(buf))!=-1){n+=k;if(n>500L*1024*1024)throw new IOException("APK zu groß");out.write(buf,0,k);if(n-last>1024*1024){last=n;final long got=n;ui(()->a.msg(total>0?"Update: "+100*got/total+" %":"Update: "+got/1048576+" MB"));}}}if(total>0&&n!=total)throw new IOException("Download unvollständig");}finally{c.disconnect();}
 PackageManager pm=a.getPackageManager();PackageInfo info=pm.getPackageArchiveInfo(apk.getPath(),PackageManager.GET_SIGNATURES),installed=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNATURES);if(info==null||!a.getPackageName().equals(info.packageName)||info.versionCode<=installed.versionCode||!java.util.Arrays.equals(info.signatures,installed.signatures))throw new IOException("APK-Version oder Signatur stimmt nicht. Erstmalig stabil signierte APK manuell installieren.");ui(()->install(apk));
 }catch(Exception e){apk.delete();error(e);}});}
 void importApk(Uri uri){a.msg("Prüfe APK-Datei …");a.io.execute(()->{File dir=new File(a.getCacheDir(),"updates");dir.mkdirs();File apk=new File(dir,"import.apk");try(InputStream in=a.getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(apk)){byte[] b=new byte[65536];int k;long n=0;while((k=in.read(b))!=-1){n+=k;if(n>500L*1024*1024)throw new IOException("APK zu groß");out.write(b,0,k);}}catch(Exception e){apk.delete();error(e);return;}try{PackageManager pm=a.getPackageManager();PackageInfo info=pm.getPackageArchiveInfo(apk.getPath(),PackageManager.GET_SIGNATURES),installed=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNATURES);if(info==null||!a.getPackageName().equals(info.packageName)||info.versionCode<=installed.versionCode||!java.util.Arrays.equals(info.signatures,installed.signatures))throw new IOException("APK-Version oder Signatur stimmt nicht");ui(()->install(apk));}catch(Exception e){apk.delete();error(e);}});}
 void install(File apk){if(!a.getPackageManager().canRequestPackageInstalls()){new AlertDialog.Builder(a).setTitle("Installation erlauben").setMessage("Erlaube LESEWERK die Installation unbekannter Apps. Danach Software-Update erneut öffnen und herunterladen.").setNegativeButton("Abbrechen",null).setPositiveButton("Einstellungen",(d,w)->a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())))).show();return;}Uri u=FileProvider.getUriForFile(a,a.getPackageName()+".updates",apk);Intent i=new Intent(Intent.ACTION_VIEW).setDataAndType(u,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);try{a.startActivity(i);}catch(Exception e){error(e);}}
}
