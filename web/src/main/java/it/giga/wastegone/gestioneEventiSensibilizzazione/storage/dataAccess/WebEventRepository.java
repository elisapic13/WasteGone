package it.giga.wastegone.gestioneEventiSensibilizzazione.storage.dataAccess;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository.EventRepository;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Event;
import it.giga.wastegone.utils.AttesaFirebase;
import it.giga.wastegone.utils.Callback;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * Accesso agli eventi dal client web, tramite il Firebase Admin SDK.
 */
@Repository
public class WebEventRepository implements EventRepository {
  private static final String TABLE_NAME = "Eventi";

  private final Firestore db;

  /**
   * Costruttore di WebEventRepository.
   *
   * @param db il client di Firestore
   */
  public WebEventRepository(Firestore db) {
    this.db = db;
  }

  @Override
  public void getAllEvents(Callback<List<Event>> callback) {
    List<Event> eventi;
    try {
      eventi = leggiEventi();
    } catch (Exception e) {
      callback.onError(e);
      return;
    }
    callback.onSuccess(eventi);
  }

  private List<Event> leggiEventi() throws Exception {
    List<Event> eventi = new ArrayList<>();
    for (QueryDocumentSnapshot documento
            : AttesaFirebase.attendi(db.collection(TABLE_NAME).get()).getDocuments()) {
      try {
        eventi.add(documento.toObject(Event.class));
      } catch (RuntimeException e) {
        // documento non valido: viene ignorato
      }
    }
    return eventi;
  }
}
