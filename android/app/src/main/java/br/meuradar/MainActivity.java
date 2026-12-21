package br.meuradar;
import android.app.Activity;import android.os.Bundle;import android.webkit.*;import android.speech.tts.TextToSpeech;
import android.Manifest;import android.content.pm.PackageManager;import android.view.WindowManager;import java.util.Locale;import android.app.PictureInPictureParams;import android.util.Rational;import android.content.Intent;import android.os.Build;import android.content.res.Configuration;
public class MainActivity extends Activity{
 WebView w;boolean ativo=false;TextToSpeech tts;GeolocationPermissions.Callback cb;String org;
 public class Voz{@JavascriptInterface public void speak(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"r");}
  @JavascriptInterface public void bg(boolean on){ativo=on;runOnUiThread(()->{Intent i=new Intent(MainActivity.this,BgService.class);
   try{if(on){if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);}else stopService(i);}catch(Exception e){}});}
  @JavascriptInterface public void pip(){runOnUiThread(()->entrarPip());}}
 void entrarPip(){try{enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(new Rational(3,4)).build());}catch(Exception e){}}
 @Override protected void onUserLeaveHint(){super.onUserLeaveHint();if(ativo)entrarPip();}
 @Override public void onPictureInPictureModeChanged(boolean p,Configuration c){super.onPictureInPictureModeChanged(p,c);
  w.evaluateJavascript("document.body.classList.toggle('pip',"+p+")",null);}
 @Override protected void onPause(){super.onPause();w.onResume();w.resumeTimers();}
 @Override protected void onStop(){super.onStop();if(ativo){w.onResume();w.resumeTimers();}}
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().setStatusBarColor(0xFF0B1220);
  tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS)tts.setLanguage(new Locale("pt","BR"));});
  w=new WebView(this);setContentView(w);WebSettings s=w.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setGeolocationEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);
  w.addJavascriptInterface(new Voz(),"AndroidTTS");w.setWebViewClient(new WebViewClient());
  w.setWebChromeClient(new WebChromeClient(){
   @Override public void onGeolocationPermissionsShowPrompt(String o,GeolocationPermissions.Callback c){
    if(temLoc())c.invoke(o,true,true);
    else{cb=c;org=o;requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},1);}}});
  if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)
   requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},1);
  else pedirNotif();
  w.loadUrl("https://gaby-05.github.io/meu-radar/");}
 boolean temLoc(){return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==0||checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==0;}
 void pedirNotif(){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},2);}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){if(r!=1)return;boolean ok=temLoc();
  if(cb!=null){cb.invoke(org,ok,true);cb=null;}else if(ok)w.reload();pedirNotif();}
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){stopService(new Intent(this,BgService.class));if(tts!=null)tts.shutdown();super.onDestroy();}}
