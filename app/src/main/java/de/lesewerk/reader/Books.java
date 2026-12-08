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
 static String read(InputStream in,String name) throws Exception {return read(in,name,new TreeMap<>());}
 static String read(InputStream in,String name,TreeMap<Integer,String> chapters) throws Exception {
  String n=name.toLowerCase(Locale.ROOT);
  if(n.endsWith(".pdf")){try(PDDocument doc=PDDocument.load(in)){String text=new PDFTextStripper().getText(doc);try{pdfChapters(doc,text,chapters);}catch(Exception ignored){}return text;}}
  if(n.endsWith(".epub")) return epub(in,chapters);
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
 static String epub(InputStream in,TreeMap<Integer,String> chapters)throws Exception {
  Map<String,byte[]> files=new HashMap<>(); int total=0;
  try(ZipInputStream z=new ZipInputStream(in)){ZipEntry e;while((e=z.getNextEntry())!=null){String n=e.getName().toLowerCase(Locale.ROOT);if(!e.isDirectory()&&(n.endsWith(".ncx")||n.endsWith(".xml")||n.endsWith(".opf")||n.endsWith(".xhtml")||n.endsWith(".html")||n.endsWith(".htm"))){byte[] b=bytes(z,16*1024*1024);total+=b.length;if(total>64*1024*1024)throw new IOException("EPUB-Text zu groß");files.put(e.getName(),b);}z.closeEntry();}}
  if(files.isEmpty())throw new IOException("Keine EPUB-Textdateien gefunden. Ist die Datei ein gültiges EPUB?");
  XmlPullParser p=xml(files.get("META-INF/container.xml"));String opf=null;
  for(int t=next(p);t!=XmlPullParser.END_DOCUMENT;t=next(p))if(t==XmlPullParser.START_TAG&&"rootfile".equals(p.getName())&&opf==null)opf=attr(p,"full-path");
  if(opf==null||!files.containsKey(opf))throw new IOException("EPUB-Inhaltsverzeichnis fehlt");
  p=xml(files.get(opf));Map<String,String> manifest=new HashMap<>();List<String> spine=new ArrayList<>();String nav=null,ncx=null;
  for(int t=next(p);t!=XmlPullParser.END_DOCUMENT;t=next(p)){if(t!=XmlPullParser.START_TAG)continue;if("item".equals(p.getName())){manifest.put(attr(p,"id"),attr(p,"href"));String props=attr(p,"properties");if(props!=null&&Arrays.asList(props.split("\\s+")).contains("nav"))nav=attr(p,"href");if("application/x-dtbncx+xml".equals(attr(p,"media-type")))ncx=attr(p,"href");}if("itemref".equals(p.getName())&&!"no".equals(attr(p,"linear")))spine.add(attr(p,"idref"));}
  Map<String,String> labels=new LinkedHashMap<>();try{if(nav!=null)readNav(files,resolve(opf,nav),labels);if(labels.isEmpty()&&ncx!=null)readNcx(files,resolve(opf,ncx),labels);}catch(Exception ignored){}
  StringBuilder out=new StringBuilder();int missing=0,chunkOffset=0;
  for(String id:spine){String href=manifest.get(id);if(href==null){missing++;continue;}byte[] b=files.get(resolve(opf,href));if(b==null){missing++;continue;}String s=new String(b,StandardCharsets.UTF_8).replaceAll("(?is)<(script|style|head)\\b[^>]*>.*?</\\1>","");String plain=Html.fromHtml(s,Html.FROM_HTML_MODE_LEGACY).toString();String path=resolve(opf,href);ArrayList<String> parts=split(plain);if(!parts.isEmpty()){String heading=labels.get(path);if(heading==null){java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?is)<h[1-3]\\b[^>]*>(.*?)</h[1-3]>").matcher(s);if(m.find())heading=Html.fromHtml(m.group(1),Html.FROM_HTML_MODE_LEGACY).toString().trim();}if(heading==null)heading="Abschnitt "+(chapters.size()+1);chapters.put(chunkOffset,heading);for(Map.Entry<String,String> entry:labels.entrySet()){if(!entry.getKey().startsWith(path+"#"))continue;String fragment=entry.getKey().substring(path.length()+1);java.util.regex.Matcher anchor=java.util.regex.Pattern.compile("(?is)<[^>]+(?:id|name)\\s*=\\s*[\"\']"+java.util.regex.Pattern.quote(fragment)+"[\"\'][^>]*>").matcher(s);if(anchor.find()){int relative=split(Html.fromHtml(s.substring(0,anchor.start()),Html.FROM_HTML_MODE_LEGACY).toString()).size();if(relative<parts.size())chapters.put(chunkOffset+relative,entry.getValue());}}chunkOffset+=parts.size();}out.append(plain).append("\n\n");}
  if(missing>0)throw new IOException("EPUB: "+missing+" Kapitel fehlen oder werden nicht unterstützt");
  if(out.toString().trim().isEmpty())throw new IOException("EPUB enthält keinen lesbaren Text (möglicherweise DRM-geschützt)");return out.toString();
 }
 static void pdfChapters(PDDocument doc,String text,TreeMap<Integer,String> chapters)throws Exception {
  com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline outline=doc.getDocumentCatalog().getDocumentOutline();if(outline==null)return;ArrayList<String> chunks=split(text);ArrayDeque<com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem> queue=new ArrayDeque<>();if(outline.getFirstChild()!=null)queue.add(outline.getFirstChild());Set<com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem> seen=new HashSet<>();Map<Integer,Integer> pages=new HashMap<>();while(!queue.isEmpty()&&seen.size()<2000){com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem item=queue.removeFirst();if(!seen.add(item))continue;if(item.getNextSibling()!=null)queue.add(item.getNextSibling());if(item.getFirstChild()!=null)queue.add(item.getFirstChild());try{com.tom_roush.pdfbox.pdmodel.PDPage page=item.findDestinationPage(doc);if(page==null)continue;int n=doc.getPages().indexOf(page);if(n<0)continue;Integer index=pages.get(n);if(index==null){PDFTextStripper stripper=new PDFTextStripper();stripper.setStartPage(n+1);stripper.setEndPage(n+1);String first=stripper.getText(doc).replaceAll("\\s+"," ").trim();index=-1;if(first.length()>0){String prefix=first.substring(0,Math.min(65,first.length()));for(int j=0;j<chunks.size();j++)if(chunks.get(j).contains(prefix)){index=j;break;}}pages.put(n,index);}if(index>=0&&item.getTitle()!=null&&!item.getTitle().trim().isEmpty())chapters.putIfAbsent(index,item.getTitle().trim());}catch(Exception ignored){}}
 }
 static String target(String base,String href)throws Exception {String path=resolve(base,href);int hash=href.indexOf('#');return hash<0?path:path+"#"+new URI(href.substring(hash)).getFragment();}
 static void readNav(Map<String,byte[]> files,String path,Map<String,String> labels)throws Exception {
  String html=new String(files.get(path),StandardCharsets.UTF_8);java.util.regex.Matcher nav=java.util.regex.Pattern.compile("(?is)<nav\\b[^>]*?(?:epub:type|role)\\s*=\\s*['\"](?:toc|doc-toc)['\"][^>]*>(.*?)</nav>").matcher(html);if(!nav.find())return;java.util.regex.Matcher a=java.util.regex.Pattern.compile("(?is)<a\\b[^>]*href\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>(.*?)</a>").matcher(nav.group(1));while(a.find()){try{String label=Html.fromHtml(a.group(2),Html.FROM_HTML_MODE_LEGACY).toString().trim();if(!label.isEmpty())labels.put(target(path,a.group(1).replace("&amp;","&")),label);}catch(Exception ignored){}}
 }
 static void readNcx(Map<String,byte[]> files,String path,Map<String,String> labels)throws Exception {XmlPullParser p=xml(files.get(path));String title=null;boolean inLabel=false;for(int t=next(p);t!=XmlPullParser.END_DOCUMENT;t=next(p)){if(t==XmlPullParser.START_TAG){if("navPoint".equals(p.getName()))title=null;if("navLabel".equals(p.getName()))inLabel=true;if(inLabel&&"text".equals(p.getName()))title=p.nextText();if("content".equals(p.getName())&&title!=null){try{labels.put(target(path,attr(p,"src")),title.trim());}catch(Exception ignored){}}}else if(t==XmlPullParser.END_TAG&&"navLabel".equals(p.getName()))inLabel=false;}}
 static TreeMap<Integer,String> headings(ArrayList<String> chunks){TreeMap<Integer,String> result=new TreeMap<>();for(int i=0;i<chunks.size();i++){String t=chunks.get(i);if(t.length()<150&&t.matches("(?iu)^(kapitel|chapter|buch|teil|abschnitt)\\s+(?:[0-9]+|[ivxlcdm]+|erstes|zweites|drittes|viertes|fünftes)(?:[. :–—-].*|$)"))result.put(i,t);}return result;}
 static ArrayList<String> split(String text){ArrayList<String> a=new ArrayList<>();String s=text.replace("\r","").replace("\u00ad","").replaceAll("[\\t ]+"," ").trim();for(String p:s.split("\\n\\s*\\n")){p=p.replaceAll("\\s+"," ").trim();while(p.length()>420){int cut=-1;for(int i=419;i>=160;i--)if(".!?;".indexOf(p.charAt(i))>=0&&Character.isWhitespace(p.charAt(i+1))){cut=i+1;break;}if(cut<0)cut=p.lastIndexOf(' ',420);if(cut<1)cut=420;if(Character.isHighSurrogate(p.charAt(cut-1)))cut--;a.add(p.substring(0,cut).trim());p=p.substring(cut).trim();}if(!p.isEmpty())a.add(p);}return a;}
}
