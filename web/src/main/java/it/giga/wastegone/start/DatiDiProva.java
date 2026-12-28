package it.giga.wastegone.start;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.WriteBatch;
import com.google.firebase.auth.AuthErrorCode;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import it.giga.wastegone.utils.AttesaFirebase;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Carica negli emulatori Firebase gli stessi dati usati dai test di flusso dell'app.
 * Non è attiva sul progetto vero e si disattiva con PROVA_DATI=false.
 */
@Component
@Profile("emulatore")
@ConditionalOnProperty(name = "prova.dati", havingValue = "true", matchIfMissing = true)
public class DatiDiProva implements CommandLineRunner {
  private static final Logger LOG = LoggerFactory.getLogger(DatiDiProva.class);
  private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final String EMAIL = "utente.test@example.com";
  private static final String PASSWORD = "Ciaomondo1!";

  private final Firestore db;
  private final FirebaseAuth auth;

  /**
   * Costruttore di DatiDiProva.
   *
   * @param db il client di Firestore
   * @param auth il client di Firebase Authentication
   */
  public DatiDiProva(Firestore db, FirebaseAuth auth) {
    this.db = db;
    this.auth = auth;
  }

  @Override
  public void run(String... args) throws Exception {
    String uid = uidUtente();
    WriteBatch batch = db.batch();

    batch.set(db.collection("utenti").document(uid), Map.of(
            "nome", "Ugo", "cognome", "Bianchi", "email", EMAIL, "indirizzo", "via roma 10"));

    evento(batch, "ev1", "Evento in corso", "Piazza Grande", 0, "10:00", "IN_CORSO",
            "Banchetti informativi", "Anna Verdi");
    evento(batch, "ev2", "Evento sospeso", "Parco Nord", 3, "11:00", "SOSPESO",
            "Rinviato a data da definire", "Luca Neri");
    evento(batch, "ev3", "Evento terminato", "Sala Comunale", -7, "09:30", "TERMINATO",
            "Laboratorio sul riciclo", "Sara Gialli");
    evento(batch, "ev4", "Evento in programma", "Lungomare", 7, "16:00", "IN_PROGRAMMA",
            "Raccolta sulla spiaggia", "Pio Blu");

    rifiuto(batch, "r1", "MONDAY", "PLASTICA", "Rosso", "#FF0000", "Sciacquare i contenitori");
    rifiuto(batch, "r2", "TUESDAY", "CARTA", "Giallo", "#FFFF00", "Piegare i cartoni");
    rifiuto(batch, "r3", "WEDNESDAY", "INDIFFERENZIATA", "Blu", "#0000FF",
            "Usare sacchi chiusi");
    rifiuto(batch, "r4", "THURSDAY", "UMIDO", "Verde", "#00FF00",
            "Usare sacchetti compostabili");
    rifiuto(batch, "r5", "FRIDAY", "ALLUMINIO", "Viola", "#800080", "Schiacciare le lattine");
    rifiuto(batch, "r6", "SATURDAY", "VETRO", "Arancione", "#FFA500", "Svuotare le bottiglie");

    tassa(batch, "tassa1", uid, 111.0, 30, false);
    tassa(batch, "tassa2", uid, 222.0, 60, false);
    tassa(batch, "tassa3", uid, 333.0, -30, true);
    tassa(batch, "tassa4", "altro-utente-id", 444.0, 10, false);

    AttesaFirebase.attendi(batch.commit());
    LOG.info("Dati di prova caricati negli emulatori");
  }

  private String uidUtente() throws FirebaseAuthException {
    try {
      return auth.getUserByEmail(EMAIL).getUid();
    } catch (FirebaseAuthException e) {
      if (e.getAuthErrorCode() != AuthErrorCode.USER_NOT_FOUND) {
        throw e;
      }
      return auth.createUser(new UserRecord.CreateRequest()
              .setEmail(EMAIL).setPassword(PASSWORD)).getUid();
    }
  }

  private void evento(WriteBatch batch, String id, String nome, String luogo, int giorniDaOggi,
                      String ora, String stato, String programmazione, String addetti) {
    batch.set(db.collection("Eventi").document(id), Map.of(
            "nome", nome, "luogo", luogo, "data", data(giorniDaOggi), "ora", ora,
            "stato", stato, "programmazione", programmazione, "nomiAddetti", addetti));
  }

  private void rifiuto(WriteBatch batch, String id, String giorno, String categoria,
                       String colore, String codiceColore, String istruzioni) {
    batch.set(db.collection("Rifiuti").document(id), Map.of(
            "giornoConferimento", giorno, "categoria", categoria, "colore", colore,
            "codiceColore", codiceColore, "orarioConferimento", "21:00 - 06:00",
            "istruzioni", istruzioni));
  }

  private void tassa(WriteBatch batch, String id, String userId, double importo,
                     int giorniDaOggi, boolean pagata) {
    batch.set(db.collection("Tasse").document(id), Map.of(
            "userID", userId, "importo", importo, "dataScadenza", data(giorniDaOggi),
            "isPagato", pagata));
  }

  private static String data(int giorniDaOggi) {
    return LocalDate.now().plusDays(giorniDaOggi).format(FORMATO);
  }
}
