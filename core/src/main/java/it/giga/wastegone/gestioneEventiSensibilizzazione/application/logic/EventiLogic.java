package it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository.EventRepository;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Event;
import it.giga.wastegone.utils.Callback;
import java.util.List;

/**
 * Classe per la logica degli eventi.
 * Gestisce le operazioni di business logic sugli eventi.
 */
public class EventiLogic {
  private final EventRepository eventRepository;

  /**
   * Costruttore per EventiLogic.
   *
   * @param eventRepository il repository per l'accesso ai dati degli eventi
   */
  public EventiLogic(EventRepository eventRepository) {
    this.eventRepository = eventRepository;
  }

  /**
   * Recupera tutti gli eventi.
   *
   * @param callback riceve la lista degli eventi o l'errore
   */
  public void getAllEvents(Callback<List<Event>> callback) {
    eventRepository.getAllEvents(callback);
  }
}
