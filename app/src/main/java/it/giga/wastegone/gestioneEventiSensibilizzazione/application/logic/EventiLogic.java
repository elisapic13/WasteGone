package it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.dataAccess.FirebaseEventDAO;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Event;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe per la logica degli eventi.
 * Gestisce le operazioni di business logic sugli eventi.
 */
public class EventiLogic {
  private final FirebaseEventDAO eventDao;

  /**
   * Costruttore per EventiLogic.
   * Utilizza il DAO di default per l'accesso ai dati.
   */
  public EventiLogic() {
    this(new FirebaseEventDAO());
  }

  /**
   * Costruttore per EventiLogic con DAO iniettato.
   *
   * @param eventDao il DAO per l'accesso ai dati degli eventi
   */
  public EventiLogic(FirebaseEventDAO eventDao) {
    this.eventDao = eventDao;
  }

  /**
   * Recupera tutti gli eventi.
   * I documenti che non possono essere convertiti in {@link Event} vengono ignorati.
   *
   * @return Task che contiene la lista degli eventi recuperati.
   */
  public Task<List<Event>> getAllEvents() {
    return eventDao.doRetrieveAllEvent().continueWith(task -> {
      List<Event> events = new ArrayList<>();
      for (QueryDocumentSnapshot document : task.getResult()) {
        try {
          events.add(document.toObject(Event.class));
        } catch (RuntimeException e) {
          // documento non valido: viene ignorato
        }
      }
      return events;
    });
  }
}
