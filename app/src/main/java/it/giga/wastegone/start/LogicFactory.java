package it.giga.wastegone.start;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.EventiLogic;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.TassaLogic;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.dataAccess.FirebaseEventDAO;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.dataAccess.FirebaseTassaDAO;
import it.giga.wastegone.gestioneProfiloUtente.application.logic.LoginRegisterLogic;
import it.giga.wastegone.gestioneProfiloUtente.storage.dataAccess.FirebaseUserDAO;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.logic.CalendarioLogic;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.dataAccess.FirebaseRifiutoDAO;

/**
 * Unico punto dell'app in cui le classi di logica vengono collegate ai DAO Firebase.
 */
public final class LogicFactory {

  private LogicFactory() {
  }

  /** Crea la logica degli eventi. */
  public static EventiLogic eventiLogic() {
    return new EventiLogic(new FirebaseEventDAO());
  }

  /** Crea la logica delle tasse. */
  public static TassaLogic tassaLogic() {
    return new TassaLogic(new FirebaseTassaDAO());
  }

  /** Crea la logica del calendario dei rifiuti. */
  public static CalendarioLogic calendarioLogic() {
    return new CalendarioLogic(new FirebaseRifiutoDAO());
  }

  /** Crea la logica di login e registrazione. */
  public static LoginRegisterLogic loginRegisterLogic() {
    return new LoginRegisterLogic(new FirebaseUserDAO());
  }
}
