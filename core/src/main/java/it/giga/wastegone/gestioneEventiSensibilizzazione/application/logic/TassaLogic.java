package it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository.TassaRepository;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Tassa;
import it.giga.wastegone.utils.Callback;
import java.util.List;

/**
 * Classe che gestisce la logica delle tasse: caricamento dello storico e pagamento.
 */
public class TassaLogic {
  private final TassaRepository tassaRepository;

  /**
   * Costruttore della classe TassaLogic.
   *
   * @param tassaRepository il repository per l'accesso ai dati delle tasse
   */
  public TassaLogic(TassaRepository tassaRepository) {
    this.tassaRepository = tassaRepository;
  }

  /**
   * Recupera tutte le tasse di un utente, compreso l'id del documento di ciascuna.
   *
   * @param userId ID dell'utente.
   * @param callback riceve la lista delle tasse oppure l'errore.
   */
  public void getTasseByUserId(String userId, Callback<List<Tassa>> callback) {
    tassaRepository.getTasseByUserId(userId, callback);
  }

  /**
   * Recupera una tassa tramite id.
   *
   * @param tassaId ID del documento della tassa.
   * @param callback riceve la tassa, null se non esiste, oppure l'errore.
   */
  public void getTassaById(String tassaId, Callback<Tassa> callback) {
    tassaRepository.getTassaById(tassaId, callback);
  }

  /**
   * Segna la tassa come pagata e salva la modifica.
   *
   * @param tassa la tassa da segnare come pagata.
   * @param tassaId ID del documento della tassa.
   * @param callback riceve l'esito del salvataggio.
   */
  public void segnaComePagata(Tassa tassa, String tassaId, Callback<Void> callback) {
    tassa.setIsPagato(true);
    tassaRepository.updateTassa(tassa, tassaId, callback);
  }
}