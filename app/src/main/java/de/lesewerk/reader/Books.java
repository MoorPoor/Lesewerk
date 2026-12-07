package de.lesewerk.reader;
import android.text.Html;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.nio.charset.StandardCharsets;
import java.net.URI;
import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
final class Books {
 static String read(InputStream in,String name) throws Exception {
  String n=name.toLowerCase(Locale.ROOT);
  if(n.endsWith(".pdf")){try(PDDocument doc=PDDocument.load(in)){return new PDFTextStripper().getText(doc);}}
  if(n.endsWith(".epub")) return epub(in);
  if(n.endsWith(".txt")) return new String(bytes(in,32*1024*1024),StandardCharsets.UTF_8);
  throw new IOException("Bitte PDF, EPUB oder TXT auswählen.");
 }
 static byte[] bytes(InputStream in,int max)throws IOException { ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] b=new byte[8192]; int n; while((n=in.read(b))!=-1){if(o.size()+n>max)throw new IOException("Datei zu groß");o.write(b,0,n);}return o.toByteArray(); }
 static XmlPullParser xml(byte[] b)throws Exception {
  if(b==null)throw new IOException("EPUB-Struktur fehlt");
  XmlPullParser p=Xml.newPullParser();
  p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES,true);
  p.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL,false);
  p.setInput(new ByteArrayInputStream(b),null);return p;
 }
 static int next(XmlPullParser p)throws Exception {int t=p.nextToken();if(t==XmlPullParser.DOCDECL)throw new IOException("EPUB enthält eine nicht unterstützte XML-Dokumenttypdeklaration");return t;}
 static String attr(XmlPullParser p,String n){return p.getAttributeValue(null,n);}
 static String resolve(String opf,String href)throws Exception {
  URI base=new URI(null,null,"/"+opf,null); URI ref;
  try{ref=new URI(href);}catch(java.net.URISyntaxException e){ref=new URI(null,null,href,null);}
  if(ref.isAbsolute()||ref.getRawAuthority()!=null)throw new IOException("Externer EPUB-Kapitelpfad nicht unterstützt");
  String path=base.resolve(ref).normalize().getPath();
  if(path==null||!path.startsWith("/")||path.startsWith("/../"))throw new IOException("Ungültiger EPUB-Kapitelpfad");return path.substring(1);
 }
 static String epub(InputStream in)throws Exception {
  Map<String,byte[]> files=new HashMap<>(); int total=0;
  try(ZipInputStream z=new ZipInputStream(in)){ZipEntry e;while((e=z.getNextEntry())!=null){String n=e.getName().toLowerCase(Locale.ROOT);if(!e.isDirectory()&&(n.endsWith(".xml")||n.endsWith(".opf")||n.endsWith(".xhtml")||n.endsWith(".html")||n.endsWith(".htm"))){byte[] b=bytes(z,16*1024*1024);total+=b.length;if(total>64*1024*1024)throw new IOException("EPUB-Text zu groß");files.put(e.getName(),b);}z.closeEntry();}}
  if(files.isEmpty())throw new IOException("Keine EPUB-Textdateien gefunden. Ist die Datei ein gültiges EPUB?");
  XmlPullParser p=xml(files.get("META-INF/container.xml"));String opf=null;
  for(int t=next(p);t!=XmlPullParser.END_DOCUMENT;t=next(p))if(t==XmlPullParser.START_TAG&&"rootfile".equals(p.getName())&&opf==null)opf=attr(p,"full-path");
  if(opf==null||!files.containsKey(opf))throw new IOException("EPUB-Inhaltsverzeichnis fehlt");
  p=xml(files.get(opf));Map<String,String> manifest=new HashMap<>();List<String> spine=new ArrayList<>();
  for(int t=next(p);t!=XmlPullParser.END_DOCUMENT;t=next(p)){if(t!=XmlPullParser.START_TAG)continue;if("item".equals(p.getName()))manifest.put(attr(p,"id"),attr(p,"href"));if("itemref".equals(p.getName())&&!"no".equals(attr(p,"linear")))spine.add(attr(p,"idref"));}
  StringBuilder out=new StringBuilder();int missing=0;
  for(String id:spine){String href=manifest.get(id);if(href==null){missing++;continue;}byte[] b=files.get(resolve(opf,href));if(b==null){missing++;continue;}String s=new String(b,StandardCharsets.UTF_8).replaceAll("(?is)<(script|style|head)\\b[^>]*>.*?</\\1>","");out.append(Html.fromHtml(s,Html.FROM_HTML_MODE_LEGACY)).append("\n\n");}
  if(missing>0)throw new IOException("EPUB: "+missing+" Kapitel fehlen oder werden nicht unterstützt");
  if(out.toString().trim().isEmpty())throw new IOException("EPUB enthält keinen lesbaren Text (möglicherweise DRM-geschützt)");return out.toString();
 }
 static ArrayList<String> split(String text){ArrayList<String> a=new ArrayList<>();String s=text.replace("\r","").replace("\u00ad","").replaceAll("[\\t ]+"," ").trim();for(String p:s.split("\\n\\s*\\n")){p=p.replaceAll("\\s+"," ").trim();while(p.length()>420){int cut=-1;for(int i=419;i>=160;i--)if(".!?;".indexOf(p.charAt(i))>=0&&Character.isWhitespace(p.charAt(i+1))){cut=i+1;break;}if(cut<0)cut=p.lastIndexOf(' ',420);if(cut<1)cut=420;if(Character.isHighSurrogate(p.charAt(cut-1)))cut--;a.add(p.substring(0,cut).trim());p=p.substring(cut).trim();}if(!p.isEmpty())a.add(p);}return a;}
}
