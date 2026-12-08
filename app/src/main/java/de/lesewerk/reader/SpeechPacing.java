package de.lesewerk.reader;
import java.io.*;
import java.text.BreakIterator;
import java.util.*;

/** Sentence-level synthesis without changing the saved reading position. */
final class SpeechPacing {
 static final class Part { final String text; final int pause; Part(String t,int p){text=t;pause=p;} }
 static List<Part> parts(String text,int sentence,int clause){
  List<Part> out=new ArrayList<>();
  BreakIterator it=BreakIterator.getSentenceInstance(Locale.GERMAN);it.setText(text);
  int start=it.first();
  for(int end=it.next();end!=BreakIterator.DONE;start=end,end=it.next()){
   String s=text.substring(start,end).trim();if(s.isEmpty())continue;
   if(clause>0){int from=0;for(int i=0;i+1<s.length();i++){
    char c=s.charAt(i);if((c==','||c==';'||c==':')&&Character.isWhitespace(s.charAt(i+1))&&i-from>=35&&s.length()-i>=25){out.add(new Part(s.substring(from,i+1).trim(),clause));from=i+1;}
   }s=s.substring(from).trim();}
   if(!s.isEmpty())out.add(new Part(s,sentence));
  }
  return out;
 }
 // Group complete sentences only; avoid repeated model initialization overhead per sentence.
 static List<Part> grouped(String text,int pause){return grouped(text,pause,0,240);}
 static List<Part> grouped(String text,int pause,int clause,int limit){
  List<Part> out=new ArrayList<>();StringBuilder b=new StringBuilder();
  for(Part part:parts(text,pause,clause)){
   if(b.length()>0&&(b.length()+1+part.text.length()>limit||b.toString().endsWith("?")||b.toString().endsWith("!"))){out.add(new Part(b.toString(),pause));b.setLength(0);}
   if(b.length()>0)b.append(' ');b.append(part.text);if(clause>0&&part.pause==clause&&(part.text.endsWith(",")||part.text.endsWith(";")||part.text.endsWith(":"))){out.add(new Part(b.toString(),clause));b.setLength(0);}
  }
  if(b.length()>0)out.add(new Part(b.toString(),pause));return out;
 }
 static final class Wav implements Closeable {
  final RandomAccessFile f; final int rate; long count;
  Wav(File path,int r)throws IOException{rate=r;f=new RandomAccessFile(path,"rw");f.setLength(0);f.write(new byte[44]);}
  void put16(int n)throws IOException{f.write(n&255);f.write((n>>>8)&255);}
  void put32(long n)throws IOException{put16((int)n);put16((int)(n>>>16));}
  void samples(float[] s)throws IOException{int fade=Math.min(rate/100,s.length/2);byte[] bytes=new byte[s.length*2];for(int i=0;i<s.length;i++){float gain=fade==0?1:Math.min(1f,Math.min(i,s.length-1-i)/(float)fade);float v=Float.isFinite(s[i])?s[i]*gain:0;int n=Math.round(Math.max(-1f,Math.min(1f,v))*32767);bytes[i*2]=(byte)n;bytes[i*2+1]=(byte)(n>>>8);}f.write(bytes);count+=s.length;}
  void silence(int ms)throws IOException{int n=(int)((long)rate*ms/1000);f.write(new byte[n*2]);count+=n;}
  public void close()throws IOException{try{f.seek(0);f.writeBytes("RIFF");put32(36+count*2);f.writeBytes("WAVEfmt ");put32(16);put16(1);put16(1);put32(rate);put32(rate*2L);put16(2);put16(16);f.writeBytes("data");put32(count*2);}finally{f.close();}}
 }
}
