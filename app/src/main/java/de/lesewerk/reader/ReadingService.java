package de.lesewerk.reader;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import java.lang.ref.WeakReference;

/** Keeps the current activity-owned reading session awake while the UI is hidden.
 * Does not recreate playback after process or activity destruction. */
public final class ReadingService extends Service {
 private static final String CHANNEL="lesewerk-reading";
 private static final int ID=69;
 private static final String STOP="de.lesewerk.reader.STOP_READING";
 private static WeakReference<MainActivity> owner=new WeakReference<>(null);
 private PowerManager.WakeLock wake;
 static void setOwner(MainActivity a){owner=new WeakReference<>(a);}
 static void clearOwner(MainActivity a){if(owner.get()==a)owner.clear();}
 @Override public IBinder onBind(Intent intent){return null;}
 @Override public int onStartCommand(Intent intent,int flags,int startId){
  if(intent==null||STOP.equals(intent.getAction())){MainActivity a=owner.get();if(a!=null)a.stop();stopSelf();return START_NOT_STICKY;}
  boolean prep=intent.getBooleanExtra("preparation",false);
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel(CHANNEL,"LESEWERK Wiedergabe",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,ReadingService.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("LESEWERK").setContentText((prep?"Kapitel vorberechnen · ":"Lesung · ")+intent.getStringExtra("title")).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_media_pause,"Stop",stop).build()).build();
  try{
   if(Build.VERSION.SDK_INT>=29)startForeground(ID,n,prep?ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC:ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);else startForeground(ID,n);
   if(wake==null){wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Lesewerk:reading");wake.setReferenceCounted(false);}
   if(!wake.isHeld())wake.acquire();
  }catch(RuntimeException e){MainActivity a=owner.get();if(a!=null){a.stop();a.msg("Hintergrunddienst: "+e.getMessage());}stopSelf();}
  return START_NOT_STICKY;
 }
 @Override public void onTaskRemoved(Intent root){MainActivity a=owner.get();if(a!=null)a.stop();stopSelf();super.onTaskRemoved(root);}
 @Override public void onDestroy(){if(wake!=null&&wake.isHeld())wake.release();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
