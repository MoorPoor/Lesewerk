package de.lesewerk.reader;
import android.content.Context;
import java.io.File;
import android.content.res.AssetFileDescriptor;
import android.media.*;
import android.os.*;
/** One short, non-looping sound at a time; speech remains on its own player. */
final class SoundLayer {
 private final Context context;private final Handler handler=new Handler(Looper.getMainLooper());private MediaPlayer current;private int epoch;
 SoundLayer(Context c){context=c;}
 void stop(){epoch++;if(current!=null){current.release();current=null;}}
 boolean play(int cue,int volume){return play(cue,volume,"");}
 boolean play(int cue,int volume,String book){stop();if(cue<0||cue>=SoundPlan.IDS.length||volume<=0)return false;try(AssetFileDescriptor fd=context.getAssets().openFd("sounds/"+SoundPlan.IDS[cue]+".ogg")){MediaPlayer p=new MediaPlayer();current=p;p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());File custom=SoundLibrary.path(context,book,cue);if(custom.isFile())p.setDataSource(custom.getAbsolutePath());else p.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());p.setVolume(0,0);p.setOnCompletionListener(x->{if(current==x)stop();});p.setOnErrorListener((x,a,b)->{if(current==x)stop();return true;});int token=epoch;float gain=Math.min(1,volume/100f)*0.65f;p.setOnPreparedListener(x->{if(epoch!=token||current!=p)return;try{p.start();for(int i=1;i<=5;i++){final float v=gain*i/5;handler.postDelayed(()->{if(epoch==token&&current==p)p.setVolume(v,v);},i*70L);}}catch(RuntimeException e){stop();}});p.prepareAsync();return true;}catch(Exception e){stop();return false;}}
}
