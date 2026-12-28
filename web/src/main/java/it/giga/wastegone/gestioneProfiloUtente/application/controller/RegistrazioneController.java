package it.giga.wastegone.gestioneProfiloUtente.application.controller;

import it.giga.wastegone.gestioneProfiloUtente.application.exception.CampiException;
import it.giga.wastegone.gestioneProfiloUtente.application.exception.EmailGiaInUsoException;
import it.giga.wastegone.gestioneProfiloUtente.application.exception.RegistrazioneException;
import it.giga.wastegone.gestioneProfiloUtente.application.logic.LoginRegisterLogic;
import it.giga.wastegone.gestioneProfiloUtente.storage.entity.User;
import it.giga.wastegone.utils.EsitoCallback;
import it.giga.wastegone.utils.FormUtils;
import it.giga.wastegone.utils.SessioneUtente;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gestisce la registrazione di nuovi utenti.
 */
@Controller
public class RegistrazioneController {
  private static final String PAGINA_REGISTRAZIONE = "registrazione";
  // Prefisso che FormUtils antepone al messaggio per le password diverse
  private static final String PREFISSO_PASSWORD = "etPassword_";

  private final LoginRegisterLogic loginRegisterLogic;
  private final FormUtils formUtils = new FormUtils();

  /**
   * Costruttore della classe.
   *
   * @param loginRegisterLogic la logica di login e registrazione
   */
  public RegistrazioneController(LoginRegisterLogic loginRegisterLogic) {
    this.loginRegisterLogic = loginRegisterLogic;
  }

  /**
   * Mostra il form di registrazione. Chi è già autenticato va alla home.
   *
   * @param session la sessione HTTP
   * @return la pagina da mostrare
   */
  @GetMapping("/registrazione")
  public String mostraRegistrazione(HttpSession session) {
    if (SessioneUtente.getUid(session) != null) {
      return "redirect:/";
    }
    return PAGINA_REGISTRAZIONE;
  }

  /**
   * Registra un nuovo utente con i dati del form: crea l'account e poi salva il profilo.
   *
   * @param nome nome dell'utente
   * @param cognome cognome dell'utente
   * @param indirizzo indirizzo dell'utente
   * @param email email dell'utente
   * @param password password scelta dall'utente
   * @param confermaPassword conferma della password
   * @param model i dati per la pagina
   * @param redirect i dati per la pagina di login
   * @return il login se la registrazione riesce, altrimenti di nuovo il form
   */
  @PostMapping("/registrazione")
  public String registra(
          @RequestParam(name = "nome", defaultValue = "") String nome,
          @RequestParam(name = "cognome", defaultValue = "") String cognome,
          @RequestParam(name = "indirizzo", defaultValue = "") String indirizzo,
          @RequestParam(name = "email", defaultValue = "") String email,
          @RequestParam(name = "password", defaultValue = "") String password,
          @RequestParam(name = "confermaPassword", defaultValue = "") String confermaPassword,
          Model model, RedirectAttributes redirect) {
    User user = new User(nome, cognome, email, indirizzo);

    if (nome.isEmpty() || cognome.isEmpty() || indirizzo.isEmpty() || email.isEmpty()
            || password.isEmpty() || confermaPassword.isEmpty()) {
      return mostraErrore("Compila tutti i campi!", user, model);
    }

    try {
      formUtils.controllaRegistrazione(email, password, confermaPassword);
      formUtils.controllaAltriCampi(nome, cognome, indirizzo);
    } catch (RegistrazioneException | CampiException e) {
      return mostraErrore(togliPrefisso(e.getMessage()), user, model);
    }

    EsitoCallback<String> creazione = new EsitoCallback<>();
    loginRegisterLogic.createUser(email, password, creazione);
    if (!creazione.isRiuscito()) {
      String errore = creazione.getErrore() instanceof EmailGiaInUsoException
              ? "Indirizzo email già in uso" : "Errore durante la registrazione";
      return mostraErrore(errore, user, model);
    }

    EsitoCallback<Void> salvataggio = new EsitoCallback<>();
    loginRegisterLogic.saveUser(user, creazione.getRisultato(), salvataggio);
    if (!salvataggio.isRiuscito()) {
      return mostraErrore("Errore nel salvataggio dei dati utente", user, model);
    }

    redirect.addFlashAttribute("messaggio", "Registrazione avvenuta con successo");
    return "redirect:/login";
  }

  private static String togliPrefisso(String messaggio) {
    return messaggio.startsWith(PREFISSO_PASSWORD)
            ? messaggio.substring(PREFISSO_PASSWORD.length()) : messaggio;
  }

  // Ripropone i dati inseriti, mai le password
  private String mostraErrore(String errore, User user, Model model) {
    model.addAttribute("errore", errore);
    model.addAttribute("nome", user.getNome());
    model.addAttribute("cognome", user.getCognome());
    model.addAttribute("indirizzo", user.getIndirizzo());
    model.addAttribute("email", user.getEmail());
    return PAGINA_REGISTRAZIONE;
  }
}
