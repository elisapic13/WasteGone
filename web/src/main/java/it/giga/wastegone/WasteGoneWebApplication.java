package it.giga.wastegone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto di avvio del client web. Si trova nel package base perché Spring cerca i componenti
 * a partire da qui.
 */
@SpringBootApplication
public class WasteGoneWebApplication {

  /**
   * Avvia il server web.
   *
   * @param args argomenti da riga di comando
   */
  public static void main(String[] args) {
    SpringApplication.run(WasteGoneWebApplication.class, args);
  }
}
