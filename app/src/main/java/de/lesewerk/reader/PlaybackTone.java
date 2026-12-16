package de.lesewerk.reader;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.util.Log;
final class PlaybackTone {
 private Equalizer eq; private android.media.audiofx.LoudnessEnhancer boost;
 void attach(MediaPlayer p,SharedPreferences prefs){close();try{eq=new Equalizer(0,p.getAudioSessionId());}catch(RuntimeException e){Log.w("LesewerkEQ","EQ unavailable",e);}try{boost=new android.media.audiofx.LoudnessEnhancer(p.getAudioSessionId());}catch(RuntimeException e){Log.w("LesewerkEQ","Boost unavailable",e);}apply(prefs);}
 void apply(SharedPreferences p){if(boost!=null)try{int db=Math.max(0,Math.min(12,p.getInt("toneBoost",0)));boost.setTargetGain(db*100);boost.setEnabled(db>0);}catch(RuntimeException e){Log.w("LesewerkEQ","Boost unavailable",e);}if(eq==null)return;try{short[] limits=eq.getBandLevelRange();int cut=p.getInt("toneCut",0),bass=p.getInt("toneBass",12)-12,mid=p.getInt("toneMid",12)-12,high=p.getInt("toneHigh",12)-12;eq.setEnabled(true);for(short i=0;i<eq.getNumberOfBands();i++){double hz=eq.getCenterFreq(i)/1000.0;double gain=gain(p,hz);eq.setBandLevel(i,(short)Math.max(limits[0],Math.min(limits[1],Math.round(gain*100))));}}catch(RuntimeException e){Log.w("LesewerkEQ","EQ settings unavailable",e);}}
 static double gain(SharedPreferences p,double hz){int cut=p.getInt("toneCut",0),bass=p.getInt("toneBass",12)-12,mid=p.getInt("toneMid",12)-12,high=p.getInt("toneHigh",12)-12;double gain=hz<250?bass-cut*Math.max(0,Math.min(1,Math.log(250/Math.max(1,hz))/Math.log(4))):hz<500?-cut*.2:hz<5000?mid:high;gain+=(p.getInt("toneTilt",12)-12)*Math.max(-1,Math.min(1,Math.log(hz/1000)/Math.log(8)))+p.getInt("toneBand."+(int)hz,12)-12;return gain;}
 static int[] probe(android.content.Context c){Equalizer e=null;try{android.media.AudioManager am=(android.media.AudioManager)c.getSystemService(android.content.Context.AUDIO_SERVICE);int session=am.generateAudioSessionId();if(session<=0)return new int[0];e=new Equalizer(0,session);int[] out=new int[e.getNumberOfBands()];for(short i=0;i<out.length;i++)out[i]=e.getCenterFreq(i)/1000;return out;}catch(RuntimeException ex){return new int[0];}finally{if(e!=null)e.release();}}
 int[] bands(){if(eq==null)return new int[0];try{int[] out=new int[eq.getNumberOfBands()];for(short i=0;i<out.length;i++)out[i]=eq.getCenterFreq(i)/1000;return out;}catch(RuntimeException e){return new int[0];}}
 void close(){if(boost!=null){try{boost.release();}catch(RuntimeException ignored){}boost=null;}if(eq!=null){try{eq.release();}catch(RuntimeException ignored){}eq=null;}}
}
