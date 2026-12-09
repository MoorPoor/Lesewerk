package de.lesewerk.reader;
import java.util.*;
final class LexiconGuard {
 private static final Set<String> COMMON=new HashSet<>(Arrays.asList("meer meere meeres menschen mann männer frauen schiff schiffe wal wale walfisch walfische kapitel wasser wind regen sturm nacht tage tag welt land länder stadt städte worte wort seite see augen hand hände kopf herz licht schatten himmel erde zeit jahre jahr leute leben tod liebe angst stimme stimmen richtung geschichte buch bücher herr frau kinder kind deck boote boot holz segel segelschiff jäger jagd walfischjäger".split(" ")));
 static boolean accept(String term,String replacement){String t=term.toLowerCase(Locale.ROOT);if(term.equalsIgnoreCase(replacement)||term.length()<3||!Character.isUpperCase(term.codePointAt(0))||COMMON.contains(t))return false; if(t.matches(".*[äöüß].*"))return false;return true;}
}
