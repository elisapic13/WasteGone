package it.giga.wastegone.start;

import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.cloud.FirestoreClient;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

/**
 * Collega il client web a Firebase: agli emulatori locali con il profilo "emulatore",
 * altrimenti al progetto vero.
 */
@Configuration
public class FirebaseConfig {

  /**
   * Inizializza Firebase.
   *
   * @param projectId l'id del progetto Firebase
   * @param ambiente l'ambiente di Spring, da cui si legge il profilo attivo
   * @return l'applicazione Firebase
   * @throws IOException se le credenziali non sono disponibili
   */
  @Bean
  public FirebaseApp firebaseApp(@Value("${firebase.project-id}") String projectId,
                                 Environment ambiente) throws IOException {
    GoogleCredentials credenziali;
    if (ambiente.acceptsProfiles(Profiles.of("emulatore"))) {
      // Senza queste variabili l'SDK userebbe il progetto vero
      richiediVariabile("FIRESTORE_EMULATOR_HOST");
      richiediVariabile("FIREBASE_AUTH_EMULATOR_HOST");
      credenziali = GoogleCredentials.create(new AccessToken("owner", null));
    } else {
      credenziali = GoogleCredentials.getApplicationDefault();
    }
    return FirebaseApp.initializeApp(FirebaseOptions.builder()
            .setProjectId(projectId)
            .setCredentials(credenziali)
            .build());
  }

  /**
   * Accesso a Firestore.
   *
   * @param app l'applicazione Firebase
   * @return il client di Firestore
   */
  @Bean
  public Firestore firestore(FirebaseApp app) {
    return FirestoreClient.getFirestore(app);
  }

  /**
   * Accesso a Firebase Authentication.
   *
   * @param app l'applicazione Firebase
   * @return il client di Firebase Authentication
   */
  @Bean
  public FirebaseAuth firebaseAuth(FirebaseApp app) {
    return FirebaseAuth.getInstance(app);
  }

  private static void richiediVariabile(String nome) {
    String valore = System.getenv(nome);
    if (valore == null || valore.isEmpty()) {
      throw new IllegalStateException("Il profilo emulatore richiede la variabile " + nome
              + ": avviare con ./gradlew :web:bootRun -Pemulatore");
    }
  }
}
