package de.lesewerk.reader;
import android.content.Context;
import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.net.*;
import org.apache.commons.compress.archivers.tar.*;
import org.apache.commons.compress.compressors.bzip2.*;

final class LocalModels {
 static final String[] IDS={"pocket-german-int8","pocket-german-24l-int8","pocket-german-24l-fp32","pocket-english-int8","pocket-french-int8","pocket-spanish-int8"};
 static final String[] LABELS={"STANDARD · Pocket TTS INT8 (empfohlen)","HD · 24L INT8 (experimentell)","STUDIO · 24L FP32 (experimentell)"};
 static final String[] PUBLIC_IDS={IDS[0],IDS[3],IDS[4],IDS[5]};
 static boolean german(String id){return id.equals(IDS[0])||hd(id);}
 static String label(String id){if(id.equals(IDS[3]))return "English · Pocket TTS INT8";if(id.equals(IDS[4]))return "Français · Pocket TTS INT8";if(id.equals(IDS[5]))return "Español · Pocket TTS INT8";return LABELS[0];}
 static String defaultName(String id){return id.equals(IDS[3])?"Alba":id.equals(IDS[4])?"Estelle":id.equals(IDS[5])?"Lola":"Jürgen";}
 static String defaultVoice(String id){return "voices/"+(id.equals(IDS[3])?"alba":id.equals(IDS[4])?"estelle":id.equals(IDS[5])?"lola":"juergen")+".wav";}
 static String sample(String id){return id.equals(IDS[4])?"Le vent soufflait dans les arbres. Soudain, elle s’arrêta. Quelqu’un était-il là ? Non, ce n’était que le vent.":id.equals(IDS[5])?"El viento soplaba entre los árboles. De repente, se detuvo. ¿Había alguien allí? No, era solo el viento.":"The wind whispered through the old trees. Suddenly she stopped. Was someone there? No, she thought. It was only the wind.";}
 static String normalize(String id,String text){return german(id)?GermanSpeech.normalize(text):text.trim();}
 static boolean hd(String id){return id.equals(IDS[1])||id.equals(IDS[2]);}
 static String precision(String id){return id.equals(IDS[1])?"int8":"fp32";}
 static String archive(String id){return id;}
 final Context context; String referenceBook=""; String activeReference=""; final File root; final File custom; private OfflineTts tts; private String active="";
 LocalModels(Context c){context=c;root=new File(c.getFilesDir(),"models");root.mkdirs();custom=new File(c.getFilesDir(),"custom-voice.wav");}
 File dir(String id){return new File(root,archive(id));}
 boolean installed(String id){File d=dir(id);return new File(d,".complete").isFile()&&valid(d,id);}
 static boolean valid(File d,String id){if(hd(id))return HdPacks.valid(d,precision(id));if(!java.util.Arrays.asList(PUBLIC_IDS).contains(id))return false;for(String n:new String[]{"lm_main.int8.onnx","lm_flow.int8.onnx","encoder.onnx","decoder.onnx","text_conditioner.onnx","vocab.json","token_scores.json",defaultVoice(id)})if(!new File(d,n).isFile())return false;return true;}
 interface Progress {void update(String s);}
 void download(String id,Progress p)throws Exception{
  if(installed(id))return; if(hd(id)){HdPacks.download(root,dir(id),precision(id),p);return;} File staging=new File(root,"staging-"+id);erase(staging);staging.mkdirs();
  File archive=new File(staging,"model.tar.bz2");
  try { HttpURLConnection c=(HttpURLConnection)new URL("https://huggingface.co/Duf-1/pocket-tts-sherpa-onnx/resolve/main/"+id+".tar.bz2").openConnection();c.setConnectTimeout(20000);c.setReadTimeout(30000);
   try {if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());long total=c.getContentLengthLong(),n=0;try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(archive)){byte[] b=new byte[65536];int k;long last=0;while((k=in.read(b))!=-1){n+=k;if(n>500L*1024*1024)throw new IOException("Download zu groß");out.write(b,0,k);if(n-last>1024*1024){last=n;p.update(total>0?"Download: "+(100*n/total)+" %":"Download: "+(n/1048576)+" MB");}}if(total>0&&n!=total)throw new IOException("Download unvollständig");}}finally{c.disconnect();}
   p.update("Entpacke Modell …");long extracted=0;try(TarArchiveInputStream in=new TarArchiveInputStream(new BZip2CompressorInputStream(new BufferedInputStream(new FileInputStream(archive))))){TarArchiveEntry e;while((e=in.getNextTarEntry())!=null){File f=new File(staging,e.getName());if(!f.getCanonicalPath().startsWith(staging.getCanonicalPath()+File.separator))throw new IOException("Ungültiger Archivpfad");if(e.isDirectory()){f.mkdirs();continue;}if(!e.isFile()||e.isSymbolicLink()||e.isLink())continue;extracted+=e.getSize();if(extracted>800L*1024*1024)throw new IOException("Archiv zu groß");f.getParentFile().mkdirs();try(OutputStream out=new FileOutputStream(f)){byte[] b=new byte[65536];int k;while((k=in.read(b))!=-1)out.write(b,0,k);}}}
   File d=findModel(staging,id);if(d==null)throw new IOException("Modellstruktur unbekannt");if(!valid(d,id))throw new IOException("Modellstruktur unbekannt");archive.delete();new File(d,".complete").createNewFile();erase(dir(id));if(!d.renameTo(dir(id)))throw new IOException("Installation fehlgeschlagen");
  }finally{erase(staging);}
 }
 static File findModel(File d,String id){if(valid(d,id))return d;File[] fs=d.listFiles();if(fs!=null)for(File f:fs)if(f.isDirectory()){File hit=findModel(f,id);if(hit!=null)return hit;}return null;}
 private NativePocketTts hdEngine; private int activeSteps;
 private float[] reference; private int referenceRate; private int threads=4,activeThreads=0,steps=2;
 void setThreads(int n){threads=n;}
 void setSteps(int n){steps=n==1||n==2||n==5?n:2;}
 void synthesize(String id,String text,float rate,File out,int sentence,int clause,int direction)throws Exception{
  synthesize(id,text,rate,out,sentence,clause,direction,-1);
 }
 void synthesize(String id,String text,float rate,File out,int sentence,int clause,int direction,int mood)throws Exception{
  if(!installed(id))throw new IOException("Modell fehlt");
  if(hd(id)){synthesizeHd(id,text,out,sentence,clause,direction,mood);return;}
  if(german(id))text=PronunciationLexicon.apply(context,referenceBook,text);
  File ref=ReadyVoices.reference(context,referenceBook); String refKey=ref.getPath()+"|"+ref.lastModified()+"|"+ref.length();
  if(!id.equals(active)||tts==null||threads!=activeThreads||!refKey.equals(activeReference)){release();File d=dir(id);OfflineTtsPocketModelConfig p=new OfflineTtsPocketModelConfig();
  p.setVoiceEmbeddingCacheCapacity(8);p.setLmMain(new File(d,"lm_main.int8.onnx").getPath());p.setLmFlow(new File(d,"lm_flow.int8.onnx").getPath());p.setEncoder(new File(d,"encoder.onnx").getPath());p.setDecoder(new File(d,"decoder.onnx").getPath());p.setTextConditioner(new File(d,"text_conditioner.onnx").getPath());p.setVocabJson(new File(d,"vocab.json").getPath());p.setTokenScoresJson(new File(d,"token_scores.json").getPath());
  WavReference w=WavReference.read(ref.isFile()?ref:new File(d,defaultVoice(id)));reference=ref.getParentFile().getName().equals("ready-voices")?java.util.Arrays.copyOf(w.samples,Math.min(w.samples.length,w.rate*20)):w.samples;referenceRate=w.rate;activeReference=refKey;
  OfflineTtsModelConfig m=new OfflineTtsModelConfig();m.setPocket(p);m.setNumThreads(threads);OfflineTtsConfig cfg=new OfflineTtsConfig();cfg.setModel(m);tts=new OfflineTts(null,cfg);active=id;activeThreads=threads;}
  GenerationConfig g=new GenerationConfig();g.setReferenceAudio(reference);g.setReferenceSampleRate(referenceRate);g.setSpeed(1f);g.setNumSteps(steps);android.content.SharedPreferences settings=context.getSharedPreferences("reader",0);int temp=settings.getInt("stdTemp",30),tail=settings.getInt("stdTail",3),expression=settings.getInt("stdExpression",50);java.util.Map<String,String> extra=new java.util.HashMap<>();extra.put("temperature",Float.toString(DramaticStyle.temperature(temp,mood,direction,expression)));extra.put("frames_after_eos",Integer.toString(tail));g.setExtra(extra);
  java.util.List<SpeechPacing.Part> parts=sentence<0?SpeechPacing.grouped(normalize(id,text),-sentence-1,clause,Math.max(65,(direction>0?160:240)-Math.max(0,(-sentence-1)-450)/4)):SpeechPacing.parts(normalize(id,text),sentence,clause);
  if(parts.isEmpty()||!normalize(id,text).matches("(?s).*\\p{L}.*")){try(SpeechPacing.Wav silent=new SpeechPacing.Wav(out,24000)){silent.silence(150);}return;}
  SpeechPacing.Wav wav=null;
  try {for(int i=0;i<parts.size();i++){SpeechPacing.Part part=parts.get(i);g.setSpeed(mood<0?ReadingDirection.speed(part.text,1f,direction):DirectorRuntime.speed(mood,1f,direction));GeneratedAudio audio=tts.generateWithConfig(part.text,g);float[] samples=audio.getSamples();if(samples.length==0)throw new IOException("Leere Audioausgabe");if(wav==null)wav=new SpeechPacing.Wav(out,audio.getSampleRate());if(wav.rate!=audio.getSampleRate())throw new IOException("Abweichende Abtastrate");DramaticStyle.gain(samples,audio.getSampleRate(),mood,direction,expression);wav.samples(samples);if(i+1<parts.size())wav.silence(mood<0?ReadingDirection.pause(part.text,part.pause,direction):DirectorRuntime.pause(mood,part.pause,direction));}}finally{if(wav!=null)wav.close();}

 }
 void synthesizeHd(String id,String text,File out,int sentence,int clause,int direction,int mood)throws Exception{
  File d=dir(id),voices=new File(d,"voices-cache-0.8.7");voices.mkdirs();File ref=ReadyVoices.reference(context,referenceBook);if(!ref.isFile())ref=new File(dir(IDS[0]),"voices/juergen.wav");if(!ref.isFile())throw new IOException("Bitte zuerst STANDARD oder eine Erzählerstimme installieren");
  HdOptions opts=new HdOptions(context.getSharedPreferences("reader",0),id,threads); int hdThreads=opts.threads; String refKey=opts.key()+"|"+ref.getPath()+"|"+ref.lastModified()+"|"+ref.length();
  if(hdEngine==null||!id.equals(active)||hdThreads!=activeThreads||!refKey.equals(activeReference)){release();hdEngine=new NativePocketTts(new File(d,"models").getPath(),voices.getPath(),precision(id),opts.steps,hdThreads,opts.temp/100f,opts.tail);active=id;activeThreads=hdThreads;activeSteps=1;activeReference=refKey;}
  java.util.List<SpeechPacing.Part> parts=sentence<0?SpeechPacing.grouped(normalize(id,text),-sentence-1,clause,160):SpeechPacing.parts(normalize(id,text),sentence,clause);
  final String voicePath=ref.getAbsolutePath();try(SpeechPacing.Wav wav=new SpeechPacing.Wav(out,24000)){if(parts.isEmpty()||!normalize(id,text).matches("(?s).*\\p{L}.*")){wav.silence(150);return;}for(int i=0;i<parts.size();i++){SpeechPacing.Part part=parts.get(i);long before=wav.count;java.util.ArrayList<float[]> chunks=new java.util.ArrayList<>();boolean ok=hdEngine.synthesize(part.text,voicePath,a->{chunks.add(a);return true;});if(!ok)throw new IOException("24L-Synthese fehlgeschlagen");int n=0;for(float[] a:chunks)n+=a.length;float[] all=new float[n];int offset=0;for(float[] a:chunks){System.arraycopy(a,0,all,offset,a.length);offset+=a.length;}wav.samples(all);if(wav.count==before)throw new IOException("Leere 24L-Ausgabe");if(i+1<parts.size())wav.silence(mood<0?ReadingDirection.pause(part.text,part.pause,direction):DirectorRuntime.pause(mood,part.pause,direction));}}
 }
 void release(){if(hdEngine!=null){hdEngine.close();hdEngine=null;}if(tts!=null){tts.release();tts=null;}active="";}
 void delete(String id){if(id.equals(active))release();erase(dir(id));}
 static void erase(File f){File[] children=f.listFiles();if(children!=null)for(File c:children)erase(c);f.delete();}
}
