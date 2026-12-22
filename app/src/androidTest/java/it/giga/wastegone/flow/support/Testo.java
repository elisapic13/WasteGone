package it.giga.wastegone.flow.support;

import java.util.Locale;

/**
 * Confronto di testi che ignora maiuscole, spazi e punteggiatura, cosi' un valore del DB
 * ("IN_CORSO") e' riconosciuto anche se la schermata lo scrive in un altro modo ("In corso").
 */
public final class Testo {

  private Testo() {
  }

  public static String normalizza(String s) {
    return s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
  }

  public static boolean contiene(String testo, String valore) {
    return normalizza(testo).contains(normalizza(valore));
  }
}
