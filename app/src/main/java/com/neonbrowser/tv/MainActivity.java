package com.neonbrowser.tv;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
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
 private DownloadManager downloads;
 private long apkDownloadId = -1L;
 private Uri pendingApkUri;
 private boolean receiverRegistered = false;

 private final BroadcastReceiver downloadReceiver = new BroadcastReceiver() {
  @Override public void onReceive(Context context, Intent intent) {
   if (!DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) return;
   long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L);
   if (id != apkDownloadId) return;
   DownloadManager.Query query = new DownloadManager.Query().setFilterById(id);
   try (Cursor cursor = downloads.query(query)) {
    if (cursor == null || !cursor.moveToFirst()) {
     toast("Could not find the completed APK download.");
     return;
    }
    int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
    if (status != DownloadManager.STATUS_SUCCESSFUL) {
     int reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
     toast("APK download failed (code " + reason + ").");
     return;
    }
    String uriText = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI));
    if (uriText == null || uriText.isEmpty()) {
     toast("The downloaded APK location is unavailable.");
     return;
    }
    pendingApkUri = Uri.parse(uriText);
    launchApkInstallerWhenAllowed();
   } catch (Exception e) {
    toast("Could not open the downloaded APK: " + e.getMessage());
   } finally {
    apkDownloadId = -1L;
   }
  }
 };

 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  downloads = (DownloadManager)getSystemService(Context.DOWNLOAD_SERVICE);
  IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
  if (Build.VERSION.SDK_INT >= 33) registerReceiver(downloadReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
  else registerReceiver(downloadReceiver, filter);
  receiverRegistered = true;

  web = new WebView(this);
  web.setFocusable(true);
  web.setFocusableInTouchMode(true);
  WebSettings s = web.getSettings();
  s.setJavaScriptEnabled(true);
  s.setDomStorageEnabled(true);
  s.setLoadsImagesAutomatically(true);
  s.setAllowFileAccess(true);
  s.setSupportZoom(true);
  s.setBuiltInZoomControls(true);
  s.setDisplayZoomControls(false);
  web.setWebViewClient(new WebViewClient());
  web.setWebChromeClient(new WebChromeClient());
  web.setDownloadListener(new DownloadListener() {
   @Override public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
    try {
     String fileName = URLUtil.guessFileName(url, contentDisposition, mimeType);
     boolean isApk = fileName.toLowerCase().endsWith(".apk") ||
       (mimeType != null && mimeType.toLowerCase().contains("vnd.android.package-archive"));
     DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
     req.setMimeType(isApk ? "application/vnd.android.package-archive" : mimeType);
     String cookies = CookieManager.getInstance().getCookie(url);
     if (cookies != null) req.addRequestHeader("Cookie", cookies);
     if (userAgent != null && !userAgent.isEmpty()) req.addRequestHeader("User-Agent", userAgent);
     req.setTitle(fileName);
     req.setDescription(isApk ? "APK download · Neon Browser" : "Download · Neon Browser");
     req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
     req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
     long id = downloads.enqueue(req);
     if (isApk) {
      apkDownloadId = id;
      toast("APK download started. Android will ask before installing.");
     } else toast("Download started.");
    } catch (Exception e) {
     toast("Unable to start download: " + e.getMessage());
    }
   }
  });
  setContentView(web);
  web.loadUrl("file:///android_asset/index.html");
 }

 private void launchApkInstallerWhenAllowed() {
  if (pendingApkUri == null) return;
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !getPackageManager().canRequestPackageInstalls()) {
   toast("Allow Neon Browser to install apps, then return here to continue.");
   try {
    Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()));
    startActivity(settings);
   } catch (Exception e) {
    toast("Open Android Settings and allow installs for Neon Browser.");
   }
   return;
  }
  try {
   Intent install = new Intent(Intent.ACTION_VIEW);
   install.setDataAndType(pendingApkUri, "application/vnd.android.package-archive");
   install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
   install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   startActivity(install);
   pendingApkUri = null;
  } catch (Exception e) {
   toast("Android could not open this APK: " + e.getMessage());
  }
 }

 @Override protected void onResume() {
  super.onResume();
  if (pendingApkUri != null) launchApkInstallerWhenAllowed();
 }

 private void toast(String message) {
  runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show());
 }

 @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
  if (keyCode == KeyEvent.KEYCODE_BACK && web != null && web.canGoBack()) {
   web.goBack();
   return true;
  }
  return super.onKeyDown(keyCode, event);
 }

 @Override protected void onDestroy() {
  if (receiverRegistered) {
   try { unregisterReceiver(downloadReceiver); } catch (Exception ignored) {}
  }
  if (web != null) { web.destroy(); web = null; }
  super.onDestroy();
 }
}