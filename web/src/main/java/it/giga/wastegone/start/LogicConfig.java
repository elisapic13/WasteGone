package it.giga.wastegone.start;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.EventiLogic;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository.EventRepository;
import it.giga.wastegone.gestioneProfiloUtente.application.logic.LoginRegisterLogic;
import it.giga.wastegone.gestioneProfiloUtente.application.repository.AuthRepository;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.logic.CalendarioLogic;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.repository.CalendarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.TassaLogic;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository.TassaRepository;

/**
 * Collega le logiche di core ai repository del web, come fa LogicFactory nell'app.
 */
@Configuration
public class LogicConfig {

    /**
     * Logica degli eventi.
     *
     * @param eventRepository il repository degli eventi
     * @return la logica collegata al repository
     */
    @Bean
    public EventiLogic eventiLogic(EventRepository eventRepository) {
        return new EventiLogic(eventRepository);
    }

    /**
     * Crea la logica di login e registrazione.
     *
     * @param repository il repository degli utenti
     * @return la logica di login e registrazione
     */
    @Bean
    public LoginRegisterLogic loginRegisterLogic(AuthRepository repository) {
        return new LoginRegisterLogic(repository);
    }

    /**
     * Logica del calendario dei rifiuti.
     *
     * @param repository il repository dei rifiuti
     * @return la logica collegata al repository
     */
    @Bean
    public CalendarioLogic calendarioLogic(CalendarioRepository repository) {
        return new CalendarioLogic(repository);
    }

    /**
     * Logica delle tasse.
     *
     * @param repository il repository delle tasse
     * @return la logica collegata al repository
     */
    @Bean
    public TassaLogic tassaLogic(TassaRepository repository) {
        return new TassaLogic(repository);
    }
}