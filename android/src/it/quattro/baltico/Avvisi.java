package it.quattro.baltico;
import android.app.*;
import android.content.*;
import java.io.*;
import org.json.*;
/** Avvisi del programma: programmati sul telefono, funzionano senza internet e dopo un riavvio. */
public class Avvisi extends BroadcastReceiver {
  static String leggi(Context c, String f) throws IOException { InputStream i = c.getAssets().open(f); ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int n; while ((n = i.read(b)) > 0) o.write(b, 0, n); i.close(); return o.toString("UTF-8"); }
  static int programma(Context c) {
    int n = 0;
    try {
      JSONArray a = new JSONArray(leggi(c, "avvisi.json")); AlarmManager m = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE); long ora = System.currentTimeMillis();
      for (int i = 0; i < a.length(); i++) {
        JSONObject o = a.getJSONObject(i); long q = o.getLong("q"); if (q <= ora) continue;
        PendingIntent p = PendingIntent.getBroadcast(c, 5000 + i, new Intent(c, Avvisi.class).setAction("avviso").putExtra("n", i).putExtra("t", o.getString("t")).putExtra("x", o.getString("x")).putExtra("p", o.optString("p", "")), U.FISSO);
        try { m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, q, p); } catch (SecurityException e) { m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, q, p); }
        n++;
      }
    } catch (Exception e) { android.util.Log.e("Baltico", "avvisi", e); }
    return n;
  }
  @Override public void onReceive(Context c, Intent i) {
    U.canali(c);
    if (!"avviso".equals(i.getAction())) { programma(c); return; }
    String p = i.getStringExtra("p");
    U.manda(c, 5000 + i.getIntExtra("n", 0), U.nota(c, "programma", i.getStringExtra("t"), i.getStringExtra("x"), p == null || p.isEmpty() ? null : p).setAutoCancel(true).build());
  }
}
