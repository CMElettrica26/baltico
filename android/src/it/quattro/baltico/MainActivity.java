package it.quattro.baltico;
import android.app.Activity;
import android.content.*;
import android.location.Location;
import android.net.Uri;
import android.os.*;
import android.webkit.*;
import java.io.*;
import java.util.*;
public class MainActivity extends Activity {
  static final String CASA = "https://quattro.invalid/";
  static MainActivity io; static boolean davanti;
  WebView w; boolean pronta; String daAprire;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b); io = this; U.canali(this); daAprire = getIntent().getStringExtra("posto");
    w = new WebView(this); w.setBackgroundColor(0xffffffff); setContentView(w);
    WebSettings s = w.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setTextZoom(100); s.setAllowFileAccess(false); s.setAllowContentAccess(false);
    w.addJavascriptInterface(new Ponte(), "Nativo");
    w.setWebChromeClient(new WebChromeClient());
    w.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl(); if (!"quattro.invalid".equals(u.getHost())) return null;
        if ("/".equals(u.getPath())) try { return new WebResourceResponse("text/html", "utf-8", getAssets().open("index.html")); } catch (IOException e) { }
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not found", new HashMap<String, String>(), new ByteArrayInputStream(new byte[0]));
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v, String u) {
        if (u.startsWith(CASA)) return false;
        try { startActivity(new Intent(u.startsWith("tel:") ? Intent.ACTION_DIAL : Intent.ACTION_VIEW, Uri.parse(u)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception e) { js("Pagina.avviso('Nessuna app può aprire questo collegamento.')"); }
        return true;
      }
      @Override public void onPageFinished(WebView v, String u) { pronta = true; if (Segui.ultima != null && Segui.vivo != null) posizione(Segui.ultima); apri(); }
    });
    w.loadUrl(CASA);
    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) requestPermissions(new String[] {"android.permission.POST_NOTIFICATIONS"}, 2);
    Avvisi.programma(this);
  }
  void apri() { if (pronta && daAprire != null) { js("T.place(" + org.json.JSONObject.quote(daAprire) + ")"); daAprire = null; } }
  @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); daAprire = i.getStringExtra("posto"); apri(); }
  @Override protected void onResume() { super.onResume(); davanti = true; w.onResume(); }
  @Override protected void onPause() { davanti = false; super.onPause(); }
  @Override protected void onDestroy() { if (io == this) io = null; w.destroy(); super.onDestroy(); }
  @Override public void onBackPressed() { w.evaluateJavascript("Pagina.indietro()", new ValueCallback<String>() { @Override public void onReceiveValue(String r) { if (!"true".equals(r)) moveTaskToBack(true); } }); }
  void js(final String c) { runOnUiThread(new Runnable() { @Override public void run() { if (pronta) w.evaluateJavascript(c, null); } }); }
  static void posizione(Location l) { MainActivity m = io; if (m != null) m.js(String.format(Locale.US, "Pagina.posizione(%.6f,%.6f,%.0f)", l.getLatitude(), l.getLongitude(), l.getAccuracy())); }
  static void fermato() { MainActivity m = io; if (m != null) m.js("Pagina.fermato()"); }
  void avvia() {
    U.mem(this).edit().putBoolean("segue", true).apply();
    try { Context.class.getMethod("startForegroundService", Intent.class).invoke(this, new Intent(this, Segui.class)); } catch (Exception e) { android.util.Log.e("Baltico", "servizio", e); js("Pagina.negata()"); }
  }
  @Override public void onRequestPermissionsResult(int c, String[] p, int[] r) { if (c == 1) { if (U.puo(this)) avvia(); else js("Pagina.negata()"); } }
  class Ponte {
    @JavascriptInterface public void segui() { runOnUiThread(new Runnable() { @Override public void run() { if (U.puo(MainActivity.this)) avvia(); else requestPermissions(new String[] {"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 1); } }); }
    @JavascriptInterface public void ferma() { U.mem(MainActivity.this).edit().putBoolean("segue", false).apply(); stopService(new Intent(MainActivity.this, Segui.class)); }
    @JavascriptInterface public void posti(String j) { if (j != null && j.length() < 200000) U.mem(MainActivity.this).edit().putString("posti", j).apply(); }
    @JavascriptInterface public void condividi(String t) { startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, t), "Invia agli amici")); }
  }
}
