package it.giga.wastegone.gestioneProfiloUtente.application.controller;

import it.giga.wastegone.gestioneProfiloUtente.application.exception.LoginCampiException;
import it.giga.wastegone.gestioneProfiloUtente.application.logic.LoginRegisterLogic;
import it.giga.wastegone.utils.EsitoCallback;
import it.giga.wastegone.utils.FormUtils;
import it.giga.wastegone.utils.SessioneUtente;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Gestisce il login e il logout dell'utente.
 */
@Controller
public class LoginController {
  private static final String PAGINA_LOGIN = "login";
  private static final String VAI_ALLA_HOME = "redirect:/";

  private final LoginRegisterLogic loginRegisterLogic;
  private final FormUtils formUtils = new FormUtils();

  /**
   * Costruttore della classe.
   *
   * @param loginRegisterLogic la logica di login e registrazione
   */
  public LoginController(LoginRegisterLogic loginRegisterLogic) {
    this.loginRegisterLogic = loginRegisterLogic;
  }

  /**
   * Mostra il form di login. Chi è già autenticato va alla home.
   *
   * @param session la sessione HTTP
   * @return la pagina da mostrare
   */
  @GetMapping("/login")
  public String mostraLogin(HttpSession session) {
    if (SessioneUtente.getUid(session) != null) {
      return VAI_ALLA_HOME;
    }
    return PAGINA_LOGIN;
  }

  /**
   * Effettua il login con i dati del form.
   *
   * @param email l'email inserita dall'utente
   * @param password la password inserita dall'utente
   * @param request la richiesta HTTP
   * @param session la sessione HTTP
   * @param model i dati per la pagina
   * @return la home se il login riesce, altrimenti di nuovo il form
   */
  @PostMapping("/login")
  public String login(@RequestParam(name = "email", defaultValue = "") String email,
                      @RequestParam(name = "password", defaultValue = "") String password,
                      HttpServletRequest request, HttpSession session, Model model) {
    try {
      formUtils.controllaLogin(email, password);
    } catch (LoginCampiException e) {
      return mostraErrore(e.getMessage(), email, model);
    }

    EsitoCallback<String> esito = new EsitoCallback<>();
    loginRegisterLogic.loginUser(email, password, esito);
    if (!esito.isRiuscito()) {
      return mostraErrore("Errore nel login dell'utente", email, model);
    }

    // L'id di sessione cambia: chi conosceva quello precedente non risulta autenticato
    request.changeSessionId();
    SessioneUtente.setUid(session, esito.getRisultato());
    return VAI_ALLA_HOME;
  }

  /**
   * Chiude la sessione dell'utente.
   *
   * @param session la sessione HTTP
   * @return la home
   */
  @PostMapping("/logout")
  public String logout(HttpSession session) {
    session.invalidate();
    return VAI_ALLA_HOME;
  }

  // Ripropone l'email, mai la password
  private String mostraErrore(String errore, String email, Model model) {
    model.addAttribute("errore", errore);
    model.addAttribute("email", email);
    return PAGINA_LOGIN;
  }
}
