package it.giga.wastegone.gestioneEventiSensibilizzazione.application.controller;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.EventiLogic;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Event;
import it.giga.wastegone.utils.EsitoCallback;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Gestisce la pagina degli eventi.
 */
@Controller
public class EventiController {
  private static final Logger LOG = LoggerFactory.getLogger(EventiController.class);

  private final EventiLogic eventiLogic;

  /**
   * Costruttore di EventiController.
   *
   * @param eventiLogic la logica degli eventi
   */
  public EventiController(EventiLogic eventiLogic) {
    this.eventiLogic = eventiLogic;
  }

  /**
   * Mostra l'elenco degli eventi.
   *
   * @param model i dati da passare alla pagina
   * @return il nome del template
   */
  @GetMapping("/eventi")
  public String eventi(Model model) {
    EsitoCallback<List<Event>> esito = new EsitoCallback<>();
    eventiLogic.getAllEvents(esito);
    if (esito.isRiuscito()) {
      model.addAttribute("eventi", esito.getRisultato());
    } else {
      LOG.error("Errore nel recupero degli eventi", esito.getErrore());
      model.addAttribute("errore", "Non è stato possibile caricare gli eventi. Riprova più tardi.");
    }
    return "eventi";
  }
}
