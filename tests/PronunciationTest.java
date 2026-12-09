package de.lesewerk.reader;
public class PronunciationTest {
 public static void main(String[] args) {
  String original="Nantucket und New Bedford. Nantucketer.";
  String result=GermanSpeech.normalize(original);
  if(!result.contains("Nän-tack-it")||!result.contains("Nju Bed-ford")||!result.contains("Nantucketer"))throw new AssertionError(result);
  if(!GermanSpeech.normalize("Das Meer ist ruhig.").equals("Das Meer ist ruhig."))throw new AssertionError("Ordinary text altered");
  System.out.println("Pronunciation dictionary OK");
 }
}
