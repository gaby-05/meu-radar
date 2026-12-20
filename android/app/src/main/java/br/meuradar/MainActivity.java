package br.meuradar;
import android.app.Activity;import android.os.Bundle;import android.webkit.*;import android.speech.tts.TextToSpeech;
import android.Manifest;import android.content.pm.PackageManager;import android.view.WindowManager;import java.util.Locale;
public class MainActivity extends Activity{
 WebView w;TextToSpeech tts;GeolocationPermissions.Callback cb;String org;
 public class Voz{@JavascriptInterface public void speak(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"r");}}
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().setStatusBarColor(0xFF0B1220);
  tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS)tts.setLanguage(new Locale("pt","BR"));});
  w=new WebView(this);setContentView(w);WebSettings s=w.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setGeolocationEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);
  w.addJavascriptInterface(new Voz(),"AndroidTTS");w.setWebViewClient(new WebViewClient());
  w.setWebChromeClient(new WebChromeClient(){
   @Override public void onGeolocationPermissionsShowPrompt(String o,GeolocationPermissions.Callback c){
    if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)c.invoke(o,true,true);
    else{cb=c;org=o;requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},1);}}});
  if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)
   requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},1);
  w.loadUrl("https://gaby-05.github.io/meu-radar/");}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){if(cb!=null){cb.invoke(org,g.length>0&&g[0]==0,true);cb=null;}}
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){if(tts!=null)tts.shutdown();super.onDestroy();}}
