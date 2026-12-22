package it.giga.wastegone.flow.support;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Unico punto in cui sono definiti i dati "validi" usati dai test di flusso.
 * Se le regole dei form cambiano, si aggiorna questa classe e non ogni test.
 */
public final class ValidData {

  private ValidData() {
  }

  // Utente U1: esiste in Firebase prima di ogni test.
  public static final String U1_EMAIL = "utente.test@example.com";
  public static final String U1_NOME = "Ugo";
  public static final String U1_COGNOME = "Bianchi";
  public static final String U1_INDIRIZZO = "via roma 10";
  public static final String PASSWORD = "Ciaomondo1!";

  // Password ben formata ma diversa da quella di U1.
  public static final String ALTRA_PASSWORD = "Diversa123!";
  // Conferma password ben formata ma diversa da PASSWORD.
  public static final String CONFERMA_DIVERSA = "Ciaomondo2!";

  // Email che non esiste in Firebase.
  public static final String EMAIL_SCONOSCIUTA = "sconosciuto@example.com";
  // Email di un nuovo utente, da registrare.
  public static final String NUOVA_EMAIL = "nuovo.utente@example.com";

  // Campi validi del form di registrazione.
  public static final String NOME = "Mario";
  public static final String COGNOME = "Rossi";
  public static final String INDIRIZZO = "via ciaone 20";

  // Utente fittizio proprietario delle tasse "di un altro utente".
  public static final String ALTRO_UTENTE_ID = "altro-utente-id";

  // Dati carta validi.
  public static final String CARTA_NOME = "Giovanni";
  public static final String CARTA_COGNOME = "Verdi";
  public static final String CARTA_NUMERO = "1111222233334444";
  public static final String CARTA_CVV = "123";

  /** Scadenza nel formato MM/AA, stesso mese del prossimo anno. */
  public static String scadenzaFutura() {
    return meseAnno(+1);
  }

  /** Scadenza nel formato MM/AA, stesso mese dell'anno scorso. */
  public static String scadenzaPassata() {
    return meseAnno(-1);
  }

  /** Data nel formato dd/MM/yyyy, spostata di un numero di giorni rispetto a oggi. */
  public static String data(int giorniDaOggi) {
    Calendar c = Calendar.getInstance();
    c.add(Calendar.DAY_OF_YEAR, giorniDaOggi);
    return new SimpleDateFormat("dd/MM/yyyy", Locale.ITALY).format(c.getTime());
  }

  private static String meseAnno(int anni) {
    Calendar c = Calendar.getInstance();
    c.add(Calendar.YEAR, anni);
    return String.format(Locale.ROOT, "%02d/%02d", c.get(Calendar.MONTH) + 1,
            c.get(Calendar.YEAR) % 100);
  }
}
