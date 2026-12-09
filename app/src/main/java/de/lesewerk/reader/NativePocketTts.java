package de.lesewerk.reader;
final class NativePocketTts implements AutoCloseable {
 private long handle;
 NativePocketTts(String models,String voices,String precision,int steps,int threads,float temp,int tail){
  System.loadLibrary("lesewerk_pocket_hd");
  handle=nativeCreate(models,voices,precision,temp,steps,threads,0,50,tail);
  if(handle==0)throw new IllegalStateException("24L-Modell konnte nicht geladen werden");
 }
 interface AudioSink {boolean onAudio(float[] samples);}
 boolean synthesize(String text,String voice,AudioSink sink){return nativeSynthesize(handle,text,voice,sink);}
 public void close(){if(handle!=0){nativeDestroy(handle);handle=0;}}
 private native long nativeCreate(String models,String voices,String precision,float temperature,int steps,int threads,int pause,int tokens,int tail);
 private native boolean nativeSynthesize(long h,String text,String voice,AudioSink sink);
 private native void nativeDestroy(long h);
}
