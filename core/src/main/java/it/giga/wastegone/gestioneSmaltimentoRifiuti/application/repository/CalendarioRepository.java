package it.giga.wastegone.gestioneSmaltimentoRifiuti.application.repository;

import java.util.List;

import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.entity.Rifiuto;
import it.giga.wastegone.utils.Callback;

/**
 * Interfaccia per l'accesso ai dati del calendario dei rifiuti.
 */
public interface CalendarioRepository {

    /**
     * Recupera tutti i rifiuti.
     *
     * @param callback riceve la lista dei rifiuti oppure l'errore.
     */
    void getAllRifiuti(Callback<List<Rifiuto>> callback);
}