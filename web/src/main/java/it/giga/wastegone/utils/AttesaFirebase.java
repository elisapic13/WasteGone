package it.giga.wastegone.utils;

import com.google.api.core.ApiFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Attende il risultato delle operazioni asincrone di Firebase.
 */
public final class AttesaFirebase {
  private static final long TEMPO_MASSIMO_S = 10;

  private AttesaFirebase() {
  }

  /**
   * Attende il risultato di un'operazione.
   *
   * @param future l'operazione in corso
   * @param <T> il tipo del risultato
   * @return il risultato dell'operazione
   * @throws Exception la causa del fallimento, oppure il superamento del tempo massimo
   */
  public static <T> T attendi(ApiFuture<T> future) throws Exception {
    try {
      return future.get(TEMPO_MASSIMO_S, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw e;
    } catch (ExecutionException e) {
      if (e.getCause() instanceof Exception) {
        throw (Exception) e.getCause();
      }
      throw e;
    }
  }
}
