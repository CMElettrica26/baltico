package it.quattro.baltico;
import android.app.*;
import android.content.*;
import android.location.*;
import android.os.*;
import org.json.*;
/** Resta attivo anche a schermo spento, con una notifica sempre visibile, e segnala i posti vicini. */
public class Segui extends Service implements LocationListener {
  static Segui vivo; static Location ultima;
  @Override public IBinder onBind(Intent i) { return null; }
  @Override public int onStartCommand(Intent i, int f, int id) {
    if (i != null && "ferma".equals(i.getAction())) { U.mem(this).edit().putBoolean("segue", false).apply(); MainActivity.fermato(); stopSelf(); return START_NOT_STICKY; }
    U.canali(this);
    Notification n = U.nota(this, "segui", "Baltico vi segue", "Vi avviso quando passate vicino a un posto da vedere.", null).setOngoing(true)
        .addAction(new Notification.Action.Builder(null, "Ferma", PendingIntent.getService(this, 1, new Intent(this, Segui.class).setAction("ferma"), U.FISSO)).build()).build();
    try {
      if (Build.VERSION.SDK_INT >= 29) Service.class.getMethod("startForeground", int.class, Notification.class, int.class).invoke(this, 1, n, 8);
      else startForeground(1, n);
    } catch (Exception e) { android.util.Log.e("Baltico", "avvio", e); stopSelf(); return START_NOT_STICKY; }
    if (!U.puo(this)) { stopSelf(); return START_NOT_STICKY; }
    vivo = this;
    LocationManager m = (LocationManager) getSystemService(LOCATION_SERVICE);
    try { m.removeUpdates(this); } catch (Exception e) { }
    for (String p : new String[] {"gps", "network", "fused"}) try {
      if (!m.getAllProviders().contains(p)) continue;
      m.requestLocationUpdates(p, 20000, p.equals("gps") ? 0 : 15, this); android.util.Log.i("Baltico", "ascolto " + p);
      Location l = m.getLastKnownLocation(p);
      if (l != null && System.currentTimeMillis() - l.getTime() < 120000) onLocationChanged(l);
    } catch (Exception e) { android.util.Log.w("Baltico", p, e); }
    return START_STICKY;
  }
  @Override public void onDestroy() { vivo = null; try { ((LocationManager) getSystemService(LOCATION_SERVICE)).removeUpdates(this); } catch (Exception e) { } super.onDestroy(); }
  @Override public void onLocationChanged(Location l) {
    if (l == null) return;
    if (ultima != null && l.getTime() - ultima.getTime() < 60000 && l.getAccuracy() > ultima.getAccuracy() * 3) return;
    android.util.Log.i("Baltico", "arrivata " + l.getProvider() + " " + Math.round(l.getAccuracy())); ultima = l; MainActivity.posizione(l);
    try {
      SharedPreferences s = U.mem(this); JSONArray a = new JSONArray(s.getString("posti", "[]")); int k = a.length();
      double[] la = new double[k], lo = new double[k], r = new double[k]; boolean[] g = new boolean[k]; long ora = System.currentTimeMillis();
      for (int i = 0; i < k; i++) { JSONObject o = a.getJSONObject(i); la[i] = o.getDouble("a"); lo[i] = o.getDouble("o"); r[i] = o.getDouble("r");
        g[i] = ora - s.getLong("visto-" + o.getString("i"), 0) < (r[i] > 1000 ? 30L * 864e5 : 20 * 36e5) || MainActivity.davanti && r[i] < 1000; }
      int i = Vicini.scegli(l.getLatitude(), l.getLongitude(), l.getAccuracy(), la, lo, r, g);
      if (i < 0) return;
      JSONObject o = a.getJSONObject(i); String id = o.getString("i");
      s.edit().putLong("visto-" + id, ora).apply();
      U.manda(this, 1000 + (id.hashCode() & 0xffff), U.nota(this, "vicino", o.getString("t"), o.getString("x"), r[i] > 1000 ? null : id).setAutoCancel(true).build());
    } catch (Exception e) { android.util.Log.e("Baltico", "vicini", e); }
  }
  @Override public void onStatusChanged(String p, int s, Bundle b) { }
  @Override public void onProviderEnabled(String p) { }
  @Override public void onProviderDisabled(String p) { }
}
