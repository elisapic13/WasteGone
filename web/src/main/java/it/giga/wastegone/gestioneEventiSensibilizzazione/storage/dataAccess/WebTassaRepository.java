package it.giga.wastegone.gestioneEventiSensibilizzazione.storage.dataAccess;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository.TassaRepository;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Tassa;
import it.giga.wastegone.utils.AttesaFirebase;
import it.giga.wastegone.utils.Callback;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * Accesso ai dati delle tasse memorizzate in Firestore, per il client web.
 * Il pagamento non è disponibile: le tasse si possono solo leggere.
 */
@Repository
public class WebTassaRepository implements TassaRepository {
    private static final String TABLE_NAME = "Tasse";

    private final Firestore db;

    /**
     * Costruttore di WebTassaRepository.
     *
     * @param db il client di Firestore
     */
    public WebTassaRepository(Firestore db) {
        this.db = db;
    }

    /**
     * Recupera tutte le tasse di un utente, compreso l'id del documento di ciascuna.
     * I documenti che non possono essere convertiti in {@link Tassa} vengono ignorati.
     *
     * @param userId ID dell'utente.
     * @param callback riceve la lista delle tasse oppure l'errore.
     */
    @Override
    public void getTasseByUserId(String userId, Callback<List<Tassa>> callback) {
        List<Tassa> tasse;
        try {
            tasse = leggiTasse(userId);
        } catch (Exception e) {
            callback.onError(e);
            return;
        }
        callback.onSuccess(tasse);
    }

    /**
     * Recupera una tassa tramite id.
     *
     * @param tassaId ID del documento della tassa.
     * @param callback riceve la tassa, null se non esiste, oppure l'errore.
     */
    @Override
    public void getTassaById(String tassaId, Callback<Tassa> callback) {
        Tassa tassa;
        try {
            tassa = AttesaFirebase.attendi(db.collection(TABLE_NAME).document(tassaId).get())
                    .toObject(Tassa.class);
        } catch (Exception e) {
            callback.onError(e);
            return;
        }
        callback.onSuccess(tassa);
    }

    /**
     * Non disponibile nel client web: non scrive nulla e segnala sempre un errore.
     *
     * @param tassa la tassa aggiornata.
     * @param tassaId ID del documento della tassa.
     * @param callback riceve l'errore.
     */
    @Override
    public void updateTassa(Tassa tassa, String tassaId, Callback<Void> callback) {
        callback.onError(
                new UnsupportedOperationException("Funzione non disponibile nel client web"));
    }

    private List<Tassa> leggiTasse(String userId) throws Exception {
        List<Tassa> tasse = new ArrayList<>();
        for (QueryDocumentSnapshot document : AttesaFirebase.attendi(
                db.collection(TABLE_NAME).whereEqualTo("userID", userId).get()).getDocuments()) {
            try {
                Tassa tassa = document.toObject(Tassa.class);
                tassa.setDocumentId(document.getId());
                tasse.add(tassa);
            } catch (RuntimeException e) {
                // documento non valido: viene ignorato
            }
        }
        return tasse;
    }
}