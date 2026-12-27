package it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository;

import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Tassa;
import it.giga.wastegone.utils.Callback;
import java.util.List;

/**
 * Interfaccia per l'accesso ai dati delle tasse.
 */
public interface TassaRepository {

    /**
     * Recupera tutte le tasse di un utente.
     *
     * @param userId ID dell'utente.
     * @param callback riceve la lista delle tasse oppure l'errore.
     */
    void getTasseByUserId(String userId, Callback<List<Tassa>> callback);

    /**
     * Recupera una tassa tramite id.
     *
     * @param tassaId ID del documento della tassa.
     * @param callback riceve la tassa, null se non esiste, oppure l'errore.
     */
    void getTassaById(String tassaId, Callback<Tassa> callback);

    /**
     * Aggiorna i dati di una tassa.
     *
     * @param tassa la tassa aggiornata.
     * @param tassaId ID del documento della tassa.
     * @param callback riceve l'esito dell'operazione.
     */
    void updateTassa(Tassa tassa, String tassaId, Callback<Void> callback);
}