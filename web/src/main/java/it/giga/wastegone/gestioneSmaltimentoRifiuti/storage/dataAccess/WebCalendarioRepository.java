package it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.dataAccess;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.repository.CalendarioRepository;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.entity.Rifiuto;
import it.giga.wastegone.utils.AttesaFirebase;
import it.giga.wastegone.utils.Callback;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * Accesso ai dati dei rifiuti memorizzati in Firestore, per il client web.
 */
@Repository
public class WebCalendarioRepository implements CalendarioRepository {
    private static final String TABLE_NAME = "Rifiuti";

    private final Firestore db;

    /**
     * Costruttore di WebCalendarioRepository.
     *
     * @param db il client di Firestore
     */
    public WebCalendarioRepository(Firestore db) {
        this.db = db;
    }

    /**
     * Recupera tutti i rifiuti, convertendo i documenti in {@link Rifiuto}.
     * I documenti che non possono essere convertiti vengono ignorati.
     *
     * @param callback riceve la lista dei rifiuti oppure l'errore.
     */
    @Override
    public void getAllRifiuti(Callback<List<Rifiuto>> callback) {
        List<Rifiuto> rifiuti;
        try {
            rifiuti = leggiRifiuti();
        } catch (Exception e) {
            callback.onError(e);
            return;
        }
        callback.onSuccess(rifiuti);
    }

    private List<Rifiuto> leggiRifiuti() throws Exception {
        List<Rifiuto> rifiuti = new ArrayList<>();
        for (QueryDocumentSnapshot document
                : AttesaFirebase.attendi(db.collection(TABLE_NAME).get()).getDocuments()) {
            try {
                Rifiuto.Categoria categoria = Rifiuto.Categoria.valueOf(document.getString("categoria"));
                DayOfWeek giornoConferimento =
                        DayOfWeek.valueOf(document.getString("giornoConferimento"));

                rifiuti.add(new Rifiuto(categoria, document.getString("istruzioni"),
                        giornoConferimento, document.getString("orarioConferimento"),
                        document.getString("colore"), document.getString("codiceColore")));
            } catch (RuntimeException e) {
                // documento non valido: viene ignorato
            }
        }
        return rifiuti;
    }
}