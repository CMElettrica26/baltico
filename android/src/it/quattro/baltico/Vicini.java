package it.quattro.baltico;
/** Distanza e scelta del posto da segnalare: senza Android, cosi' si prova anche al computer. */
final class Vicini {
  static double metri(double a, double b, double c, double d) {
    double r = Math.PI / 180, p = (c - a) * r, l = (d - b) * r, h = Math.pow(Math.sin(p / 2), 2) + Math.cos(a * r) * Math.cos(c * r) * Math.pow(Math.sin(l / 2), 2);
    return 12742000 * Math.asin(Math.sqrt(h));
  }
  /** Indice del posto piu' vicino entro il suo raggio e non ancora segnalato, oppure -1. */
  static int scegli(double lat, double lon, float precisione, double[] la, double[] lo, double[] raggio, boolean[] gia) {
    int m = -1; double d = 1e12;
    for (int i = 0; i < la.length; i++) {
      if (gia[i] || (raggio[i] < 1000 && precisione > 120)) continue;
      double x = metri(lat, lon, la[i], lo[i]);
      if (x <= raggio[i] && x < d) { d = x; m = i; }
    }
    return m;
  }
}
