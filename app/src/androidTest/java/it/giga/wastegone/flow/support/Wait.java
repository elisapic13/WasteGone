package it.giga.wastegone.flow.support;

import android.os.SystemClock;

/**
 * Attese a polling con timeout. Non ci sono pause fisse: si esce appena la condizione e' vera.
 * Le attese servono per il codice dell'app che risponde in modo asincrono a Firebase e che
 * Espresso non puo' vedere.
 */
public final class Wait {

  /** Condizione da controllare. Un'eccezione conta come "non ancora vera". */
  public interface Check {
    boolean ok() throws Exception;
  }

  private static final long POLL_MS = 100;
  public static final long TIMEOUT_MS = 15_000;
  /** Durata dell'osservazione per gli esiti che NON devono succedere. */
  public static final long QUIET_MS = 4_000;

  private Wait() {
  }

  /** Attende che la condizione diventi vera, altrimenti fa fallire il test. */
  public static void until(String cosa, Check check) {
    until(cosa, TIMEOUT_MS, check);
  }

  public static void until(String cosa, long timeoutMs, Check check) {
    long end = SystemClock.uptimeMillis() + timeoutMs;
    Exception ultima = null;
    while (SystemClock.uptimeMillis() < end) {
      try {
        if (check.ok()) {
          return;
        }
        ultima = null;
      } catch (Exception e) {
        ultima = e;
      }
      SystemClock.sleep(POLL_MS);
    }
    throw new AssertionError("Timeout in attesa di: " + cosa
            + (ultima == null ? "" : " (ultimo errore: " + ultima + ")"));
  }

  /**
   * Verifica che la condizione resti vera per tutta la durata dell'osservazione. Serve per gli
   * esiti negativi (nessuna autenticazione, nessun account): l'app non cambia stato, quindi
   * non c'e' un evento da attendere.
   */
  public static void staysTrue(String cosa, Check check) {
    staysTrue(cosa, QUIET_MS, check);
  }

  public static void staysTrue(String cosa, long durataMs, Check check) {
    long end = SystemClock.uptimeMillis() + durataMs;
    do {
      boolean vera;
      try {
        vera = check.ok();
      } catch (Exception e) {
        throw new AssertionError("Errore nel controllo di: " + cosa, e);
      }
      if (!vera) {
        throw new AssertionError("Condizione non rispettata: " + cosa);
      }
      SystemClock.sleep(POLL_MS);
    } while (SystemClock.uptimeMillis() < end);
  }
}
