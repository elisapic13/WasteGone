package it.giga.wastegone.gestioneEventiSensibilizzazione.application.controller;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.TassaLogic;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Tassa;
import it.giga.wastegone.utils.EsitoCallback;
import it.giga.wastegone.utils.SessioneUtente;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Mostra lo storico delle tasse dell'utente autenticato.
 */
@Controller
public class TasseController {
    private static final Logger LOG = LoggerFactory.getLogger(TasseController.class);

    private final TassaLogic tassaLogic;

    /**
     * Costruttore di TasseController.
     *
     * @param tassaLogic la logica delle tasse
     */
    public TasseController(TassaLogic tassaLogic) {
        this.tassaLogic = tassaLogic;
    }

    /**
     * Pagina delle tasse. L'uid si prende solo dalla sessione, mai dalla richiesta: altrimenti
     * un utente potrebbe leggere le tasse degli altri.
     *
     * @param session la sessione HTTP
     * @param model i dati da mostrare nella pagina
     * @return il nome del template, oppure il login se l'utente non è autenticato
     */
    @GetMapping("/tasse")
    public String tasse(HttpSession session, Model model) {
        String uid = SessioneUtente.getUid(session);
        if (uid == null) {
            return "redirect:/login";
        }

        EsitoCallback<List<Tassa>> esito = new EsitoCallback<>();
        tassaLogic.getTasseByUserId(uid, esito);

        if (esito.isRiuscito()) {
            model.addAttribute("tasse", esito.getRisultato());
        } else {
            LOG.error("Errore nel caricamento delle tasse", esito.getErrore());
            model.addAttribute("errore", "Impossibile caricare le tasse. Riprova più tardi.");
        }
        return "tasse";
    }
}