package de.lesewerk.reader;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
import java.util.regex.*;
/** Book-specific pronunciation overrides. Original text is never edited. */
final class PronunciationLexicon {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("pronunciation",0);}
 static String key(String book){return "lex."+book;}
 static String source(Context c,String book){String saved=prefs(c).getString(key(book),""); LinkedHashMap<String,String> m=parse(saved); m.entrySet().removeIf(e->LexiconGuard.badLegacy(e.getKey(),e.getValue())); if(book.equals(indexedBook))for(Map.Entry<String,String> e:known.entrySet())m.putIfAbsent(e.getKey(),e.getValue());return serialize(m);}
 private static volatile String indexedBook="";
 private static volatile Map<String,String> known=Collections.emptyMap();
 private static volatile List<String> indexedText=Collections.emptyList();
 static synchronized void index(String book,List<String> text){indexedText=text;LinkedHashMap<String,String> k=new LinkedHashMap<>();for(Map.Entry<String,String> e:LexiconGuard.known().entrySet()){Pattern pattern=Pattern.compile("(?<![\\p{L}\\p{M}\\d])"+Pattern.quote(e.getKey())+"(?![\\p{L}\\p{M}\\d])");for(String t:text)if(pattern.matcher(t).find()){k.put(e.getKey(),e.getValue());break;}}known=k;indexedBook=book;}
 static synchronized String cacheSuffix(Context c,String book,int index){String rules=source(c,book);if(rules.isEmpty())return "";if(!indexedBook.equals(book)||index<0||index>=indexedText.size())return "lex-rev:"+prefs(c).getInt("revision."+book,0)+"|";String original=indexedText.get(index),spoken=replace(original,parse(rules));if(original.equals(spoken))return "";try{return "lex:"+BookMarks.id(spoken)+"|";}catch(Exception e){return "lex-rev:"+prefs(c).getInt("revision."+book,0)+"|";}}

 static LinkedHashMap<String,String> parse(String text){LinkedHashMap<String,String> out=new LinkedHashMap<>();for(String line:text.split("\\R")){String[] p=line.split("=",2);if(p.length!=2)continue;String a=p[0].trim(),b=p[1].trim();if(a.length()>1&&a.length()<=70&&b.length()>1&&b.length()<=100&&a.matches("[\\p{L}\\p{M}][\\p{L}\\p{M} '\u2019-]*")&&b.matches("[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*")&&out.size()<200)out.put(a,b);}return out;}
 static String serialize(Map<String,String> m){StringBuilder s=new StringBuilder();for(Map.Entry<String,String> e:m.entrySet())s.append(e.getKey()).append(" = ").append(e.getValue()).append('\n');return s.toString();}
 static void save(Context c,String book,String text){String value=serialize(parse(text));if(!value.equals(prefs(c).getString(key(book),"")))prefs(c).edit().putString(key(book),value).putInt("revision."+book,prefs(c).getInt("revision."+book,0)+1).apply();}
 static boolean contains(String text,String term){return Pattern.compile("(?<![\\p{L}\\p{M}\\d])"+Pattern.quote(term)+"(?![\\p{L}\\p{M}\\d])").matcher(text).find();}
 static String apply(Context c,String book,String text){return replace(text,parse(source(c,book)));}
 static String replace(String text,Map<String,String> map){if(map.isEmpty())return text;ArrayList<String> keys=new ArrayList<>(map.keySet());keys.sort((a,b)->Integer.compare(b.length(),a.length()));StringBuilder pattern=new StringBuilder("(?<![\\p{L}\\p{M}\\d])(?:");for(String k:keys){if(pattern.charAt(pattern.length()-1)!=':')pattern.append('|');pattern.append(Pattern.quote(k));}pattern.append(")(?![\\p{L}\\p{M}\\d])");Matcher m=Pattern.compile(pattern.toString()).matcher(text);StringBuffer out=new StringBuffer();while(m.find())m.appendReplacement(out,Matcher.quoteReplacement(map.get(m.group())));m.appendTail(out);return out.toString();}
}
