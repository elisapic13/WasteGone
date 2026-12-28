package it.giga.wastegone.start;

import it.giga.wastegone.utils.SessioneUtente;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Riserva le pagine a cui è applicato agli utenti autenticati.
 */
public class AutenticazioneInterceptor implements HandlerInterceptor {

  /**
   * Reindirizza al login se l'utente non è autenticato.
   *
   * @param request la richiesta HTTP
   * @param response la risposta HTTP
   * @param handler il gestore della richiesta
   * @return true se la richiesta può proseguire, false se è stata reindirizzata
   * @throws IOException se il reindirizzamento non riesce
   */
  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler) throws IOException {
    // Dopo il logout il tasto Indietro non deve mostrare la pagina salvata dal browser
    response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    if (SessioneUtente.getUid(request.getSession()) == null) {
      response.sendRedirect(request.getContextPath() + "/login");
      return false;
    }
    return true;
  }
}
