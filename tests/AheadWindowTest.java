package de.lesewerk.reader;
import java.util.TreeMap;
class AheadWindowTest {public static void main(String[] a){TreeMap<Integer,String> m=new TreeMap<>();for(int i=0;i<100;i+=10)m.put(i,"chapter");if(AheadWindow.end(m,5,100,3)!=40||AheadWindow.end(m,95,100,3)!=100||AheadWindow.end(m,5,100,0)!=5||AheadWindow.end(m,5,100,-1)!=100||AheadWindow.end(new TreeMap<>(),5,100,1)!=35)throw new AssertionError();System.out.println("AheadWindow OK");}}
