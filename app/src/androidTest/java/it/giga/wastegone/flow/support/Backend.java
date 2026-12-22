package it.giga.wastegone.flow.support;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Accesso di test a Firebase. Tutto passa dall'emulator: se l'emulator non e' acceso i test
 * falliscono, non toccano mai il progetto vero.
 */
public final class Backend {

  // 10.0.2.2 e' l'indirizzo del computer visto dall'emulatore Android.
  private static final String HOST = "10.0.2.2";
  private static final int PORTA_AUTH = 9099;
  private static final int PORTA_FIRESTORE = 8080;
  private static final long TIMEOUT_S = 30;

  public static final String UTENTI = "utenti";
  public static final String EVENTI = "Eventi";
  public static final String RIFIUTI = "Rifiuti";
  public static final String TASSE = "Tasse";
  public static final String PRENOTAZIONI = "Prenotazioni";
  private static final String[] COLLEZIONI = {UTENTI, EVENTI, RIFIUTI, TASSE, PRENOTAZIONI};

  private static boolean pronto;

  private Backend() {
  }

  /**
   * Collega Auth e Firestore all'emulator. Va chiamato prima che l'app usi Firebase, quindi
   * prima di avviare qualsiasi activity.
   */
  public static synchronized void collegaEmulator() {
    if (pronto) {
      return;
    }
    try {
      FirebaseFirestore db = FirebaseFirestore.getInstance();
      db.setFirestoreSettings(new FirebaseFirestoreSettings.Builder()
              .setPersistenceEnabled(false).build());
      db.useEmulator(HOST, PORTA_FIRESTORE);
      FirebaseAuth.getInstance().useEmulator(HOST, PORTA_AUTH);
    } catch (IllegalStateException e) {
      throw new AssertionError("Firebase e' gia' stato usato in questo processo prima del "
              + "collegamento all'emulator. Esegui solo i test del package flow, senza i "
              + "vecchi test strumentati.", e);
    }
    pronto = true;
    // Riscaldamento: apre la connessione a Firestore prima che parta il primo test.
    try {
      Tasks.await(FirebaseFirestore.getInstance().collection(UTENTI).limit(1).get(),
              60, TimeUnit.SECONDS);
    } catch (Exception e) {
      throw new AssertionError("Emulator Firestore non raggiungibile su "
              + HOST + ":" + PORTA_FIRESTORE, e);
    }
  }

  /** Riporta Firebase allo stato vuoto: nessuna sessione, nessun utente di test, nessun dato. */
  public static void azzera() throws Exception {
    FirebaseAuth auth = FirebaseAuth.getInstance();
    auth.signOut();
    eliminaUtente(ValidData.U1_EMAIL);
    eliminaUtente(ValidData.NUOVA_EMAIL);
    for (String collezione : COLLEZIONI) {
      svuota(collezione);
    }
  }

  private static void eliminaUtente(String email) throws Exception {
    FirebaseAuth auth = FirebaseAuth.getInstance();
    try {
      attendi(auth.signInWithEmailAndPassword(email, ValidData.PASSWORD));
      FirebaseUser utente = auth.getCurrentUser();
      if (utente != null) {
        attendi(utente.delete());
      }
    } catch (java.util.concurrent.ExecutionException e) {
      // L'utente non esiste: va bene cosi'.
    } finally {
      auth.signOut();
    }
  }

  private static void svuota(String collezione) throws Exception {
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    QuerySnapshot tutti = attendi(db.collection(collezione).get());
    if (tutti.isEmpty()) {
      return;
    }
    WriteBatch batch = db.batch();
    for (DocumentSnapshot d : tutti.getDocuments()) {
      batch.delete(d.getReference());
    }
    attendi(batch.commit());
  }

  /** Crea l'utente su Auth e il suo profilo su Firestore, poi chiude la sessione. */
  public static String creaUtente(String email, String password, String nome, String cognome,
                                  String indirizzo) throws Exception {
    FirebaseAuth auth = FirebaseAuth.getInstance();
    attendi(auth.createUserWithEmailAndPassword(email, password));
    String uid = auth.getCurrentUser().getUid();
    Map<String, Object> profilo = new HashMap<>();
    profilo.put("nome", nome);
    profilo.put("cognome", cognome);
    profilo.put("email", email);
    profilo.put("indirizzo", indirizzo);
    attendi(FirebaseFirestore.getInstance().collection(UTENTI).document(uid).set(profilo));
    auth.signOut();
    return uid;
  }

  /** Apre la sessione di un utente come impostazione del test (il login e' coperto da LG-1). */
  public static String apriSessione(String email, String password) throws Exception {
    attendi(FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password));
    return FirebaseAuth.getInstance().getCurrentUser().getUid();
  }

  public static void seminaEvento(String id, String nome, String luogo, String data, String ora,
                                  String stato, String programmazione, String addetti)
          throws Exception {
    Map<String, Object> m = new HashMap<>();
    m.put("nome", nome);
    m.put("luogo", luogo);
    m.put("data", data);
    m.put("ora", ora);
    m.put("stato", stato);
    m.put("programmazione", programmazione);
    m.put("nomiAddetti", addetti);
    attendi(FirebaseFirestore.getInstance().collection(EVENTI).document(id).set(m));
  }

  public static void seminaRifiuto(String id, String categoria, String istruzioni, String giorno,
                                   String orario, String colore, String codiceColore)
          throws Exception {
    Map<String, Object> m = new HashMap<>();
    m.put("categoria", categoria);
    m.put("istruzioni", istruzioni);
    m.put("giornoConferimento", giorno);
    m.put("orarioConferimento", orario);
    m.put("colore", colore);
    m.put("codiceColore", codiceColore);
    attendi(FirebaseFirestore.getInstance().collection(RIFIUTI).document(id).set(m));
  }

  public static void seminaTassa(String id, String userId, double importo, String scadenza,
                                 boolean pagata) throws Exception {
    Map<String, Object> m = new HashMap<>();
    m.put("userID", userId);
    m.put("importo", importo);
    m.put("dataScadenza", scadenza);
    m.put("isPagato", pagata);
    attendi(FirebaseFirestore.getInstance().collection(TASSE).document(id).set(m));
  }

  public static DocumentSnapshot leggi(String collezione, String id) throws Exception {
    return attendi(FirebaseFirestore.getInstance().collection(collezione).document(id).get());
  }

  public static int contaDocumenti(String collezione) throws Exception {
    return attendi(FirebaseFirestore.getInstance().collection(collezione).get()).size();
  }

  /** Vero se le credenziali sono accettate da Firebase Auth. Chiude la sessione dopo la prova. */
  public static boolean credenzialiValide(String email, String password) throws Exception {
    FirebaseAuth auth = FirebaseAuth.getInstance();
    try {
      attendi(auth.signInWithEmailAndPassword(email, password));
      return true;
    } catch (java.util.concurrent.ExecutionException e) {
      return false;
    } finally {
      auth.signOut();
    }
  }

  private static <T> T attendi(Task<T> task) throws Exception {
    return Tasks.await(task, TIMEOUT_S, TimeUnit.SECONDS);
  }
}
