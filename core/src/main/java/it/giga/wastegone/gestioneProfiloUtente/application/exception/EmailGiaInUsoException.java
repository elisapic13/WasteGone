package it.giga.wastegone.gestioneProfiloUtente.application.exception;

/**
 * Eccezione lanciata quando si tenta di registrare un utente con un indirizzo email
 * già associato a un altro account.
 */
public class EmailGiaInUsoException extends Exception {

  /**
   * Costruttore dell'eccezione.
   *
   * @param causa l'errore originale che ha segnalato l'email già in uso.
   */
  public EmailGiaInUsoException(Throwable causa) {
    super("Indirizzo email già in uso", causa);
  }
}
