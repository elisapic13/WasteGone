package it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.dataAccess.FirebaseTassaDAO;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Tassa;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe che gestisce la logica delle tasse: caricamento dello storico e pagamento.
 */
public class TassaLogic {
  private final FirebaseTassaDAO tassaDao;

  /**
   * Costruttore della classe TassaLogic.
   * Utilizza il DAO di default per l'accesso ai dati.
   */
  public TassaLogic() {
    this(new FirebaseTassaDAO());
  }

  /**
   * Costruttore della classe TassaLogic con DAO iniettato.
   *
   * @param tassaDao il DAO per l'accesso ai dati delle tasse
   */
  public TassaLogic(FirebaseTassaDAO tassaDao) {
    this.tassaDao = tassaDao;
  }

  /**
   * Recupera tutte le tasse di un utente, compreso l'id del documento di ciascuna.
   * I documenti che non possono essere convertiti in {@link Tassa} vengono ignorati.
   *
   * @param userId ID dell'utente.
   * @return Task che contiene la lista delle tasse dell'utente.
   */
  public Task<List<Tassa>> getTasseByUserId(String userId) {
    return tassaDao.doRetrieveAllTasseByUserId(userId).continueWith(task -> {
      List<Tassa> tasse = new ArrayList<>();
      for (QueryDocumentSnapshot document : task.getResult()) {
        try {
          Tassa tassa = document.toObject(Tassa.class);
          tassa.setDocumentId(document.getId());
          tasse.add(tassa);
        } catch (RuntimeException e) {
          // documento non valido: viene ignorato
        }
      }
      return tasse;
    });
  }

  /**
   * Recupera una tassa tramite id.
   *
   * @param tassaId ID del documento della tassa.
   * @return Task che contiene la tassa, oppure null se non esiste.
   */
  public Task<Tassa> getTassaById(String tassaId) {
    return tassaDao.doRetrieveTassaById(tassaId)
            .continueWith(task -> task.getResult().toObject(Tassa.class));
  }

  /**
   * Segna la tassa come pagata e salva la modifica.
   *
   * @param tassa la tassa da segnare come pagata.
   * @param tassaId ID del documento della tassa.
   * @return Task che rappresenta l'operazione di salvataggio.
   */
  public Task<Void> segnaComePagata(Tassa tassa, String tassaId) {
    tassa.setIsPagato(true);
    return tassaDao.doUpdateTassa(tassa, tassaId);
  }
}
