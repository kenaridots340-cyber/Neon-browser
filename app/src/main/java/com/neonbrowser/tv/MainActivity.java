package com.neonbrowser.tv;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.KeyEvent;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.DownloadListener;
import android.webkit.WebSettings;
import android.widget.Toast;
public class MainActivity extends Activity {
 private WebView web;
 @Override public void onCreate(Bundle state){super.onCreate(state);web=new WebView(this);web.setFocusable(true);web.setFocusableInTouchMode(true);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setLoadsImagesAutomatically(true);s.setAllowFileAccess(true);s.setSupportZoom(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);web.setWebViewClient(new WebViewClient());web.setWebChromeClient(new WebChromeClient());web.setDownloadListener(new DownloadListener(){public void onDownloadStart(String url,String userAgent,String contentDisposition,String mimeType,long contentLength){try{DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url));req.setMimeType(mimeType);String cookies=CookieManager.getInstance().getCookie(url);if(cookies!=null)req.addRequestHeader("Cookie",cookies);req.addRequestHeader("User-Agent",userAgent);req.setTitle(URLUtil.guessFileName(url,contentDisposition,mimeType));req.setDescription("Downloading with Neon Browser");req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(url,contentDisposition,mimeType));((DownloadManager)getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(req);Toast.makeText(MainActivity.this,"Download started",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(MainActivity.this,"Unable to start download",Toast.LENGTH_LONG).show();}}});setContentView(web);web.loadUrl("file:///android_asset/index.html");}
 @Override public boolean onKeyDown(int keyCode,KeyEvent event){if(keyCode==KeyEvent.KEYCODE_BACK&&web!=null&&web.canGoBack()){web.goBack();return true;}return super.onKeyDown(keyCode,event);}
 @Override protected void onDestroy(){if(web!=null){web.destroy();web=null;}super.onDestroy();}
}