package it.giga.wastegone.gestioneProfiloUtente.storage.dataAccess;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import it.giga.wastegone.gestioneProfiloUtente.application.exception.EmailGiaInUsoException;
import it.giga.wastegone.gestioneProfiloUtente.application.repository.AuthRepository;
import it.giga.wastegone.gestioneProfiloUtente.storage.entity.User;
import it.giga.wastegone.utils.Callback;

/**
 * Questa classe rappresenta un oggetto per l'interazione con i dati degli utenti memorizzati
 * nel database Firebase Firestore e con l'autenticazione di Firebase.
 */
public class FirebaseUserDAO implements AuthRepository {
  //PLACEHOLDER IN USE
  private static final String TABLE_NAME = "utenti";

  FirebaseFirestore db;

  private final FirebaseAuth auth;

  /**
   * Costruttore della classe.
   * Inizializza le istanze del database e dell'autenticazione.
   */
  public FirebaseUserDAO() {
    db = FirebaseFirestore.getInstance();
    auth = FirebaseAuth.getInstance();
  }

  /**
   * Recupera il documento dell'utente tramite id.
   *
   * @param id , id del documento desiderato.
   * @return Task < DocumentSnapshot > rappresenta il risultato dell'operazione.
   */
  public Task<DocumentSnapshot> doRetrieveUserById(String id) {
    return db.collection(TABLE_NAME).document(id).get();
  }

  /**
   * Salva l'utente nel database.
   *
   * @param user , utente da salvare.
   * @param id , id del documento in cui salvare l'utente.
   * @return Task < Void > rappresenta il risultato dell'operazione.
   */
  public Task<Void> doSaveUser(User user, String id) {
    return db.collection(TABLE_NAME).document(id).set(user);
  }

  /**
   * Rimuove l'utente dal database.
   *
   * @param id , id del documento desiderato.
   * @return Task < Void > rappresenta il risultato dell'operazione.
   */
  public Task<Void> doDeleteUser(String id) {
    return db.collection(TABLE_NAME).document(id).delete();
  }

  /**
   * Aggiorna i dati dell'utente nel database.
   *
   * @param user , utente aggiornato
   * @param id , id del documento da modificare.
   * @return Task < Void > rappresenta il risultato dell'operazione.
   */
  public Task<Void> doUpdateUser(User user, String id) {
    DocumentReference doc = db.collection(TABLE_NAME).document(id);

    return doc.set(user);
  }

  /**
   * Autentica un utente su Firebase.
   *
   * @param email , l'email dell'utente.
   * @param password , la password dell'utente.
   * @param callback , riceve l'uid dell'utente autenticato oppure l'errore.
   */
  @Override
  public void login(String email, String password, Callback<String> callback) {
    auth.signInWithEmailAndPassword(email, password)
            .continueWith(task -> task.getResult().getUser().getUid())
            .addOnSuccessListener(callback::onSuccess)
            .addOnFailureListener(callback::onError);
  }

  /**
   * Crea un nuovo account su Firebase. Se l'email è già in uso, l'errore di Firebase
   * viene tradotto in {@link EmailGiaInUsoException}.
   *
   * @param email , l'email dell'utente.
   * @param password , la password dell'utente.
   * @param callback , riceve l'uid dell'utente creato oppure l'errore.
   */
  @Override
  public void createUser(String email, String password, Callback<String> callback) {
    auth.createUserWithEmailAndPassword(email, password)
            .continueWith(task -> task.getResult().getUser().getUid())
            .addOnSuccessListener(callback::onSuccess)
            .addOnFailureListener(errore -> {
              if (errore instanceof FirebaseAuthUserCollisionException) {
                callback.onError(new EmailGiaInUsoException(errore));
              } else {
                callback.onError(errore);
              }
            });
  }

  /**
   * Salva il profilo dell'utente nel database.
   *
   * @param user , utente da salvare.
   * @param userId , uid dell'utente, usato come id del documento.
   * @param callback , riceve l'esito del salvataggio.
   */
  @Override
  public void saveUser(User user, String userId, Callback<Void> callback) {
    doSaveUser(user, userId)
            .addOnSuccessListener(callback::onSuccess)
            .addOnFailureListener(callback::onError);
  }
}