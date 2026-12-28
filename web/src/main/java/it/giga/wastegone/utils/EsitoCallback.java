package it.giga.wastegone.utils;

/**
 * Callback che conserva l'esito dell'operazione. I repository del web attendono Firebase prima
 * di invocare il callback, quindi l'esito è disponibile appena la chiamata alla logica termina.
 *
 * @param <T> il tipo del risultato
 */
public class EsitoCallback<T> implements Callback<T> {
  private boolean riuscito;
  private T risultato;
  private Throwable errore;

  @Override
  public void onSuccess(T risultato) {
    this.riuscito = true;
    this.risultato = risultato;
  }

  @Override
  public void onError(Throwable errore) {
    this.riuscito = false;
    this.errore = errore;
  }

  /**
   * Indica se l'operazione è riuscita.
   *
   * @return true se è riuscita, false se è fallita o se non è arrivato alcun esito
   */
  public boolean isRiuscito() {
    return riuscito;
  }

  /**
   * Restituisce il risultato dell'operazione.
   *
   * @return il risultato, null se l'operazione non è riuscita
   */
  public T getRisultato() {
    return risultato;
  }

  /**
   * Restituisce la causa del fallimento.
   *
   * @return l'errore, null se l'operazione è riuscita
   */
  public Throwable getErrore() {
    return errore;
  }
}
