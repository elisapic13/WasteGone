package it.giga.wastegone.gestioneProfiloUtente.application.logic;

import it.giga.wastegone.gestioneProfiloUtente.application.repository.AuthRepository;
import it.giga.wastegone.gestioneProfiloUtente.storage.entity.User;
import it.giga.wastegone.utils.Callback;

/**
 * Logica di login e registrazione degli utenti.
 */
public class LoginRegisterLogic {
    private final AuthRepository authRepository;

    /**
     * Costruttore di LoginRegisterLogic.
     *
     * @param authRepository il repository usato per autenticare e salvare gli utenti
     */
    public LoginRegisterLogic(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    /**
     * Crea un utente nuovo con l'email e la password fornite.
     *
     * @param email l'email dell'utente
     * @param password la password dell'utente
     * @param callback riceve l'uid dell'utente creato oppure l'errore
     */
    public void createUser(String email, String password, Callback<String> callback) {
        authRepository.createUser(email, password, callback);
    }

    /**
     * Salva l'utente nel database.
     *
     * @param user l'utente da salvare
     * @param userId l'id dell'utente
     * @param callback riceve l'esito del salvataggio
     */
    public void saveUser(User user, String userId, Callback<Void> callback) {
        authRepository.saveUser(user, userId, callback);
    }

    /**
     * Autentica un utente con l'email e la password fornite.
     *
     * @param email l'email dell'utente
     * @param password la password dell'utente
     * @param callback riceve l'uid dell'utente autenticato oppure l'errore
     */
    public void loginUser(String email, String password, Callback<String> callback) {
        authRepository.login(email, password, callback);
    }
}

