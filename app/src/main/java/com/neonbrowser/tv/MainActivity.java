package com.neonbrowser.tv;
import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;

public class MainActivity extends Activity {
 private WebView web;
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  web = new WebView(this);
  web.setFocusable(true); web.setFocusableInTouchMode(true);
  WebSettings s = web.getSettings();
  s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
  s.setLoadsImagesAutomatically(true); s.setSupportZoom(true);
  s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false);
  web.setWebViewClient(new WebViewClient()); web.setWebChromeClient(new WebChromeClient());
  setContentView(web); web.loadUrl("file:///android_asset/index.html");
 }
 @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
  if (keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) { web.goBack(); return true; }
  return super.onKeyDown(keyCode,event);
 }
 @Override protected void onDestroy() { if(web!=null){web.destroy();web=null;} super.onDestroy(); }
}
