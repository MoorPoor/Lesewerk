package de.lesewerk.reader;
import java.util.*;
final class LexiconGuard {
 private static final Set<String> COMMON=new HashSet<>(Arrays.asList("meer meere meeres menschen mann männer frauen schiff schiffe wal wale walfisch walfische kapitel wasser wind regen sturm nacht tage tag welt land länder stadt städte worte wort seite see augen hand hände kopf herz licht schatten himmel erde zeit jahre jahr leute leben tod liebe angst stimme stimmen richtung geschichte buch bücher herr frau kinder kind deck boote boot holz segel segelschiff jäger jagd walfischjäger".split(" ")));
 static boolean badLegacy(String t,String r){return t.equalsIgnoreCase("Meere")&&r.replace(" ","").equalsIgnoreCase("MeeRe");}
 static Map<String,String> known(){LinkedHashMap<String,String> m=new LinkedHashMap<>();m.put("Nantucket","Nän tack it");m.put("Nentucket","Nän tack it");m.put("New Bedford","Nju Bedford");m.put("Cape Cod","Keip Kodd");m.put("Massachusetts","Mässa tschussetts");m.put("Pequod","Pii Kwodd");m.put("Starbuck","Starback");m.put("New York","Nju Jork");return m;}
 static String candidates(String text){java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?<![\\p{L}])\\p{Lu}[\\p{L}]{2,}(?![\\p{L}])").matcher(text);LinkedHashSet<String> out=new LinkedHashSet<>();while(m.find()&&out.size()<12){String t=m.group();if(!COMMON.contains(t.toLowerCase(Locale.ROOT))&&!t.matches(".*[äöüß].*"))out.add(t);}return String.join(", ",out);}
 static boolean accept(String term,String replacement){String t=term.toLowerCase(Locale.ROOT);if(term.equalsIgnoreCase(replacement)||term.length()<3||!Character.isUpperCase(term.codePointAt(0))||COMMON.contains(t))return false; if(t.matches(".*[äöüß].*"))return false;return true;}
}
