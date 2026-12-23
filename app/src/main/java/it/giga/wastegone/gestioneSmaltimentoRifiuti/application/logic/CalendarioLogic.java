package it.giga.wastegone.gestioneSmaltimentoRifiuti.application.logic;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.dataAccess.FirebaseRifiutoDAO;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.entity.Rifiuto;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Classe che gestisce la logica del calendario di smaltimento dei rifiuti.
 */
public class CalendarioLogic {
  private final FirebaseRifiutoDAO rifiutoDao;

  /**
   * Costruttore della classe CalendarioLogic.
   * Utilizza il DAO di default per l'accesso ai dati.
   */
  public CalendarioLogic() {
    this(new FirebaseRifiutoDAO());
  }

  /**
   * Costruttore della classe CalendarioLogic con DAO iniettato.
   *
   * @param rifiutoDao il DAO per l'accesso ai dati dei rifiuti
   */
  public CalendarioLogic(FirebaseRifiutoDAO rifiutoDao) {
    this.rifiutoDao = rifiutoDao;
  }

  /**
   * Recupera il calendario di smaltimento: tutti i rifiuti, ordinati per giorno di conferimento.
   * I documenti che non possono essere convertiti in {@link Rifiuto} vengono ignorati.
   *
   * @return Task che contiene la lista dei rifiuti ordinata per giorno di conferimento.
   */
  public Task<List<Rifiuto>> getCalendarioRifiuti() {
    return rifiutoDao.doRetrieveAllRifiuti().continueWith(task -> {
      List<Rifiuto> rifiuti = new ArrayList<>();
      for (QueryDocumentSnapshot document : task.getResult()) {
        try {
          Rifiuto.Categoria categoria = Rifiuto.Categoria.valueOf(document.getString("categoria"));
          DayOfWeek giornoConferimento =
                  DayOfWeek.valueOf(document.getString("giornoConferimento"));

          rifiuti.add(new Rifiuto(categoria, document.getString("istruzioni"),
                  giornoConferimento, document.getString("orarioConferimento"),
                  document.getString("colore"), document.getString("codiceColore")));
        } catch (RuntimeException e) {
          // documento non valido: viene ignorato
        }
      }
      rifiuti.sort(Comparator.comparing(Rifiuto::getGiornoConferimento));
      return rifiuti;
    });
  }
}
