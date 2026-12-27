package it.giga.wastegone.gestioneSmaltimentoRifiuti.application.logic;

import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.repository.CalendarioRepository;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.entity.Rifiuto;
import it.giga.wastegone.utils.Callback;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Classe che gestisce la logica del calendario di smaltimento dei rifiuti.
 */
public class CalendarioLogic {
  private final CalendarioRepository calendarioRepository;

  /**
   * Costruttore della classe CalendarioLogic.
   *
   * @param calendarioRepository il repository per l'accesso ai dati dei rifiuti
   */
  public CalendarioLogic(CalendarioRepository calendarioRepository) {
    this.calendarioRepository = calendarioRepository;
  }

  /**
   * Recupera il calendario di smaltimento: tutti i rifiuti, ordinati per giorno di conferimento.
   *
   * @param callback riceve la lista ordinata dei rifiuti oppure l'errore.
   */
  public void getCalendarioRifiuti(Callback<List<Rifiuto>> callback) {
    calendarioRepository.getAllRifiuti(new Callback<List<Rifiuto>>() {
      @Override
      public void onSuccess(List<Rifiuto> risultato) {
        List<Rifiuto> rifiuti = new ArrayList<>(risultato);
        rifiuti.sort(Comparator.comparing(Rifiuto::getGiornoConferimento));
        callback.onSuccess(rifiuti);
      }

      @Override
      public void onError(Throwable errore) {
        callback.onError(errore);
      }
    });
  }
}