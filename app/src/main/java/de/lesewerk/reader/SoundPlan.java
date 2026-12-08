package de.lesewerk.reader;
import java.util.*;
/** Deterministic sparse cues, independent of the language model and audio cache. */
final class SoundPlan {
 static final String[] IDS={"sea","rain","wind","thunder","gulls","rigging","whale","steps"};
 static final String[] LABELS={"Meeresrauschen","Regen","Wind","Ferner Donner","Möwen (stilisiert)","Knarrende Takelage","Walbläser (stilisiert)","Schritte auf Holz"};
 static int detect(String text){String t=text.toLowerCase(Locale.GERMAN);if(t.contains("wal")&&(t.contains("blas")||t.contains("bläs")||t.contains("fontäne")))return 6;if(t.contains("holzbein")&&t.contains("schritt"))return 7;if(t.contains("takelage")||t.contains("tauwerk"))return 5;if(t.contains("möwe"))return 4;if(t.contains("gewitter")||t.contains("donner"))return 3;if(t.contains("regen")&&(t.contains("fiel")||t.contains("prassel")||t.contains("regnete")||t.contains("rausch")))return 1;if(t.contains("meeresrauschen")||t.contains("brandung"))return 0;if(t.contains("wind")&&(t.contains("pfiff")||t.contains("wehte")||t.contains("rausch")||t.contains("stürm")))return 2;return -1;}
 static int[] build(List<String> texts,int density){int[] result=new int[texts.size()];Arrays.fill(result,-1);if(density<=0)return result;int gap=density==1?18:density==2?10:5;int last=-gap;for(int i=0;i<texts.size();i++){if(i-last<gap)continue;int cue=detect(texts.get(i));if(cue>=0){result[i]=cue;last=i;}}return result;}
}
