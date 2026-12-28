package it.giga.wastegone.start;

import org.springframework.context.annotation.Configuration;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.EventiLogic;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.repository.EventRepository;
import org.springframework.context.annotation.Bean;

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
}
