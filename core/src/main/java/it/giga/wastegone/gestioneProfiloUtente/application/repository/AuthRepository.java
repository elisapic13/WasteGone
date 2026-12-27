package it.giga.wastegone.gestioneProfiloUtente.application.repository;

import it.giga.wastegone.gestioneProfiloUtente.application.exception.EmailGiaInUsoException;
import it.giga.wastegone.gestioneProfiloUtente.storage.entity.User;
import it.giga.wastegone.utils.Callback;

/**
 * Operazioni di autenticazione e di salvataggio del profilo utente richieste dalla logica,
 * indipendenti dalla piattaforma che le realizza.
 */
public interface AuthRepository {

  /**
   * Autentica un utente con email e password.
   *
   * @param email l'email dell'utente
   * @param password la password dell'utente
   * @param callback riceve l'uid dell'utente autenticato oppure l'errore
   */
  void login(String email, String password, Callback<String> callback);

  /**
   * Crea un nuovo account con email e password. Se l'email è già associata a un account,
   * l'errore ricevuto dal callback è una {@link EmailGiaInUsoException}.
   *
   * @param email l'email dell'utente
   * @param password la password dell'utente
   * @param callback riceve l'uid dell'utente creato oppure l'errore
   */
  void createUser(String email, String password, Callback<String> callback);

  /**
   * Salva il profilo dell'utente.
   *
   * @param user l'utente da salvare
   * @param userId l'uid dell'utente
   * @param callback riceve l'esito del salvataggio
   */
  void saveUser(User user, String userId, Callback<Void> callback);
}
