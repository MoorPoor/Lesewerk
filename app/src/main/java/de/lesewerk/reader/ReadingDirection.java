package de.lesewerk.reader;
import java.util.Locale;
/** Rule-based local prosody, not LLM inference. */
final class ReadingDirection {
 static float speed(String text,float base,int strength){String s=text.toLowerCase(Locale.GERMAN);float factor=1f;if(s.contains("flüster")||s.contains("langsam")||s.contains("stille")||s.contains("nachdenk"))factor=.88f;else if(s.contains("plötzlich")||s.contains("schrie")||s.contains("eilte"))factor=1.07f;else if(s.endsWith("?"))factor=.95f;return Math.max(.65f,Math.min(1.45f,base*(1+(factor-1)*strength/100f)));}
 static int pause(String text,int base,int strength){String s=text.trim().toLowerCase(Locale.GERMAN);int extra=s.endsWith("?")?220:s.endsWith("!")?140:s.contains("plötzlich")||s.contains("stille")||s.contains("flüster")?180:0;return base+extra*strength/100;}
}
