package it.giga.wastegone.gestioneProfiloUtente.storage.dataAccess;

import it.giga.wastegone.gestioneProfiloUtente.application.repository.AuthRepository;
import it.giga.wastegone.gestioneProfiloUtente.storage.entity.User;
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
  private static final Duration TEMPO_MASSIMO = Duration.ofSeconds(10);
  private static final ParameterizedTypeReference<Map<String, Object>> TIPO_RISPOSTA =
          new ParameterizedTypeReference<>() { };

  private final RestClient restClient;
  private final String urlLogin;
  private final String chiaveApi;

  /**
   * Costruttore della classe.
   *
   * @param urlAuth l'indirizzo dell'API REST di Firebase Authentication
   * @param chiaveApi la chiave web del progetto Firebase
   */
  public WebAuthRepository(@Value("${firebase.auth-url}") String urlAuth,
                           @Value("${firebase.web-api-key}") String chiaveApi) {
    SimpleClientHttpRequestFactory richieste = new SimpleClientHttpRequestFactory();
    richieste.setConnectTimeout(TEMPO_MASSIMO);
    richieste.setReadTimeout(TEMPO_MASSIMO);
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

  @Override
  public void createUser(String email, String password, Callback<String> callback) {
    callback.onError(new UnsupportedOperationException("Registrazione non ancora disponibile"));
  }

  @Override
  public void saveUser(User user, String userId, Callback<Void> callback) {
    callback.onError(new UnsupportedOperationException("Registrazione non ancora disponibile"));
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
