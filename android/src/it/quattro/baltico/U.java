package it.quattro.baltico;
import android.app.*;
import android.content.*;
import android.os.Build;
/** Notifiche: le parti nate dopo Android 6 passano dalla reflection. */
final class U {
  static final int FISSO = 0x04000000 | PendingIntent.FLAG_UPDATE_CURRENT; // FLAG_IMMUTABLE
  static SharedPreferences mem(Context c) { return c.getSharedPreferences("baltico", 0); }
  static void canale(Context c, String id, String nome, int peso) {
    try {
      Class<?> k = Class.forName("android.app.NotificationChannel");
      Object o = k.getConstructor(String.class, CharSequence.class, int.class).newInstance(id, nome, peso);
      NotificationManager.class.getMethod("createNotificationChannel", k).invoke(c.getSystemService(Context.NOTIFICATION_SERVICE), o);
    } catch (Exception e) { android.util.Log.e("Baltico", "canale", e); }
  }
  static void canali(Context c) {
    canale(c, "segui", "Posizione attiva", 2);
    canale(c, "vicino", "Posti vicini", 4);
    canale(c, "programma", "Programma del giorno", 4);
  }
  static Notification.Builder nota(Context c, String canale, String titolo, String testo, String posto) {
    Notification.Builder b;
    try { b = Notification.Builder.class.getConstructor(Context.class, String.class).newInstance(c, canale); }
    catch (Exception e) { b = new Notification.Builder(c); }
    Intent i = new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    if (posto != null) i.putExtra("posto", posto);
    return b.setSmallIcon(R.drawable.n).setColor(0xffa8321f).setContentTitle(titolo).setContentText(testo)
        .setStyle(new Notification.BigTextStyle().bigText(testo))
        .setContentIntent(PendingIntent.getActivity(c, posto == null ? 0 : posto.hashCode(), i, FISSO));
  }
  static void manda(Context c, int id, Notification n) {
    try { ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(id, n); } catch (Exception e) { }
  }
  static boolean puo(Context c) { return c.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") == 0 || c.checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") == 0; }
}
