package de.lesewerk.reader;
import java.io.*;
final class WavReference {
 final float[] samples; final int rate;
 WavReference(float[] s,int r){samples=s;rate=r;}
 static int le16(RandomAccessFile f)throws IOException{return f.readUnsignedByte()|f.readUnsignedByte()<<8;}
 static long le32(RandomAccessFile f)throws IOException{return (long)le16(f)|((long)le16(f)<<16);}
 static String tag(RandomAccessFile f)throws IOException{byte[] b=new byte[4];f.readFully(b);return new String(b,java.nio.charset.StandardCharsets.US_ASCII);}
 static WavReference read(File file)throws IOException{try(RandomAccessFile f=new RandomAccessFile(file,"r")){if(!tag(f).equals("RIFF"))throw new IOException("Referenz kein WAV");le32(f);if(!tag(f).equals("WAVE"))throw new IOException("Referenz kein WAVE");int format=0,channels=0,rate=0,bits=0;long start=-1,size=0;while(f.getFilePointer()+8<=f.length()){String t=tag(f);long n=le32(f),at=f.getFilePointer();if(n>f.length()-at)throw new IOException("WAV unvollständig");if(t.equals("fmt ")&&n>=16){format=le16(f);channels=le16(f);rate=(int)le32(f);le32(f);le16(f);bits=le16(f);}else if(t.equals("data")){start=at;size=n;}f.seek(at+n+(n&1));}if(start<0||channels!=1||rate<8000||rate>96000||size>16*1024*1024||!((format==1&&bits==16)||(format==3&&bits==32)))throw new IOException("Referenzformat nicht unterstützt");f.seek(start);float[] s=new float[(int)(size/(bits/8))];for(int i=0;i<s.length;i++)s[i]=format==1?(short)le16(f)/32768f:Float.intBitsToFloat((int)le32(f));return new WavReference(s,rate);}}
}
