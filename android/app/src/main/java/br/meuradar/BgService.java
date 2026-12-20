package br.meuradar;
import android.app.*;import android.content.Intent;import android.os.*;
public class BgService extends Service{PowerManager.WakeLock wl;
 @Override public int onStartCommand(Intent i,int f,int id){
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("radar","Monitoramento",NotificationManager.IMPORTANCE_LOW));
  PendingIntent pi=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"radar"):new Notification.Builder(this);
  Notification n=b.setContentTitle("Meu Radar").setContentText("Monitorando radares").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentIntent(pi).setOngoing(true).build();
  if(Build.VERSION.SDK_INT>=29)startForeground(1,n,8);else startForeground(1,n);
  if(wl==null){wl=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"meuradar:bg");wl.acquire(6*60*60*1000L);}
  return START_STICKY;}
 @Override public void onDestroy(){if(wl!=null&&wl.isHeld())wl.release();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}}