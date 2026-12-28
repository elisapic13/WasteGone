package it.giga.wastegone.start;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Mostra la pagina iniziale del client web.
 */
@Controller
public class HomeController {

  /**
   * Pagina iniziale.
   *
   * @return il nome del template
   */
  @GetMapping("/")
  public String home() {
    return "home";
  }
}
