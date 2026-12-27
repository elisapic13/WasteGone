package it.giga.wastegone.utils;

/**
 * Riceve l'esito di un'operazione asincrona, senza dipendere dalla piattaforma.
 *
 * @param <T> il tipo del risultato
 */
public interface Callback<T> {

  /**
   * Chiamato quando l'operazione riesce.
   *
   * @param risultato il risultato dell'operazione
   */
  void onSuccess(T risultato);

  /**
   * Chiamato quando l'operazione fallisce.
   *
   * @param errore la causa del fallimento
   */
  void onError(Throwable errore);
}
