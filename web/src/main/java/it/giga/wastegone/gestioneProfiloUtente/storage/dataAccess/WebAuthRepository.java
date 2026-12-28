package it.giga.wastegone.gestioneProfiloUtente.storage.dataAccess;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import it.giga.wastegone.gestioneProfiloUtente.application.exception.EmailGiaInUsoException;
import it.giga.wastegone.gestioneProfiloUtente.application.repository.AuthRepository;
import it.giga.wastegone.gestioneProfiloUtente.storage.entity.User;
import it.giga.wastegone.utils.AttesaFirebase;
import it.giga.wastegone.utils.Callback;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

/**
 * Autenticazione e salvataggio degli utenti per il client web. Il login usa l'API REST di
 * Firebase Authentication, perché l'Admin SDK non verifica le password.
 */
@Repository
public class WebAuthRepository implements AuthRepository {
  private static final String COLLEZIONE_UTENTI = "utenti";
  private static final Duration TEMPO_MASSIMO = Duration.ofSeconds(10);
  private static final ParameterizedTypeReference<Map<String, Object>> TIPO_RISPOSTA =
          new ParameterizedTypeReference<>() { };

  private final FirebaseAuth auth;
  private final Firestore db;
  private final RestClient restClient;
  private final String urlLogin;
  private final String chiaveApi;

  /**
   * Costruttore della classe.
   *
   * @param auth il client di Firebase Authentication
   * @param db il client di Firestore
   * @param urlAuth l'indirizzo dell'API REST di Firebase Authentication
   * @param chiaveApi la chiave web del progetto Firebase
   */
  public WebAuthRepository(FirebaseAuth auth, Firestore db,
                           @Value("${firebase.auth-url}") String urlAuth,
                           @Value("${firebase.web-api-key}") String chiaveApi) {
    SimpleClientHttpRequestFactory richieste = new SimpleClientHttpRequestFactory();
    richieste.setConnectTimeout(TEMPO_MASSIMO);
    richieste.setReadTimeout(TEMPO_MASSIMO);
    this.auth = auth;
    this.db = db;
    this.restClient = RestClient.builder().requestFactory(richieste).build();
    this.urlLogin = urlAuth + "/v1/accounts:signInWithPassword?key={chiave}";
    this.chiaveApi = chiaveApi;
  }

  /**
   * Autentica un utente su Firebase.
   *
   * @param email l'email dell'utente
   * @param password la password dell'utente
   * @param callback riceve l'uid dell'utente autenticato oppure l'errore
   */
  @Override
  public void login(String email, String password, Callback<String> callback) {
    String uid;
    try {
      uid = verificaCredenziali(email, password);
    } catch (Exception e) {
      callback.onError(e);
      return;
    }
    callback.onSuccess(uid);
  }

  /**
   * Crea un nuovo account su Firebase. Se l'email è già in uso, l'errore di Firebase
   * viene tradotto in {@link EmailGiaInUsoException}.
   *
   * @param email l'email dell'utente
   * @param password la password dell'utente
   * @param callback riceve l'uid dell'utente creato oppure l'errore
   */
  @Override
  public void createUser(String email, String password, Callback<String> callback) {
    String uid;
    try {
      UserRecord.CreateRequest richiesta = new UserRecord.CreateRequest()
              .setEmail(email)
              .setPassword(password);
      uid = AttesaFirebase.attendi(auth.createUserAsync(richiesta)).getUid();
    } catch (Exception e) {
      callback.onError(isEmailGiaInUso(e) ? new EmailGiaInUsoException(e) : e);
      return;
    }
    callback.onSuccess(uid);
  }

  /**
   * Salva il profilo dell'utente nel database.
   *
   * @param user l'utente da salvare
   * @param userId l'uid dell'utente, usato come id del documento
   * @param callback riceve l'esito del salvataggio
   */
  @Override
  public void saveUser(User user, String userId, Callback<Void> callback) {
    try {
      AttesaFirebase.attendi(db.collection(COLLEZIONE_UTENTI).document(userId).set(user));
    } catch (Exception e) {
      callback.onError(e);
      return;
    }
    callback.onSuccess(null);
  }

  private static boolean isEmailGiaInUso(Exception errore) {
    return errore instanceof FirebaseAuthException
            && ((FirebaseAuthException) errore).getAuthErrorCode()
            == AuthErrorCode.EMAIL_ALREADY_EXISTS;
  }

  private String verificaCredenziali(String email, String password) {
    // Le risposte di errore e i problemi di rete diventano eccezioni di RestClient
    Map<String, Object> risposta = restClient.post()
            .uri(urlLogin, chiaveApi)
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("email", email, "password", password, "returnSecureToken", true))
            .retrieve()
            .body(TIPO_RISPOSTA);
    Object uid = risposta == null ? null : risposta.get("localId");
    if (!(uid instanceof String) || ((String) uid).isEmpty()) {
      throw new IllegalStateException("Risposta di Firebase Authentication senza uid");
    }
    return (String) uid;
  }
}
