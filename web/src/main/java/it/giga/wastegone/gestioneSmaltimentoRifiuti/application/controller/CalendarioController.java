package it.giga.wastegone.gestioneSmaltimentoRifiuti.application.controller;

import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.logic.CalendarioLogic;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.entity.Rifiuto;
import it.giga.wastegone.utils.EsitoCallback;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Mostra il calendario di smaltimento dei rifiuti.
 */
@Controller
public class CalendarioController {
    private static final Logger LOG = LoggerFactory.getLogger(CalendarioController.class);
    private static final String FORMATO_COLORE = "^#[0-9a-fA-F]{6}$";
    private static final String COLORE_PREDEFINITO = "#FFFFFF";

    private final CalendarioLogic calendarioLogic;

    /**
     * Costruttore di CalendarioController.
     *
     * @param calendarioLogic la logica del calendario
     */
    public CalendarioController(CalendarioLogic calendarioLogic) {
        this.calendarioLogic = calendarioLogic;
    }

    /**
     * Pagina del calendario. L'elenco "colori" ha lo stesso ordine di "rifiuti".
     *
     * @param model i dati da mostrare nella pagina
     * @return il nome del template
     */
    @GetMapping("/calendario")
    public String calendario(Model model) {
        EsitoCallback<List<Rifiuto>> esito = new EsitoCallback<>();
        calendarioLogic.getCalendarioRifiuti(esito);

        if (esito.isRiuscito()) {
            List<String> colori = new ArrayList<>();
            for (Rifiuto rifiuto : esito.getRisultato()) {
                colori.add(coloreValido(rifiuto.getCodiceColore()));
            }
            model.addAttribute("rifiuti", esito.getRisultato());
            model.addAttribute("colori", colori);
        } else {
            LOG.error("Errore nel caricamento del calendario", esito.getErrore());
            model.addAttribute("errore", "Impossibile caricare il calendario. Riprova più tardi.");
        }
        return "calendario";
    }

    /**
     * Il codice arriva dal database e finisce in un attributo style: si usa solo se è un colore.
     */
    private static String coloreValido(String codiceColore) {
        return codiceColore != null && codiceColore.matches(FORMATO_COLORE)
                ? codiceColore : COLORE_PREDEFINITO;
    }
}