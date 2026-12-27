package it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository;

import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Event;
import it.giga.wastegone.utils.Callback;
import java.util.List;

/**
 * Accesso ai dati degli eventi, indipendente dalla piattaforma.
 */
public interface EventRepository {

  /**
   * Recupera tutti gli eventi. I dati non validi vengono ignorati.
   *
   * @param callback riceve la lista degli eventi o l'errore
   */
  void getAllEvents(Callback<List<Event>> callback);
}
