package de.lesewerk.reader;
import java.util.NavigableMap;
final class AheadWindow {
 static int end(NavigableMap<Integer,String> chapters,int pos,int size,int goal){
  if(goal==0)return pos;
  if(goal<0)return size;
  if(chapters.isEmpty())return Math.min(size,pos+goal*30);
  Integer next=pos;
  for(int i=0;i<=goal;i++){next=chapters.higherKey(next);if(next==null)return size;}
  return Math.min(size,next);
 }
}
