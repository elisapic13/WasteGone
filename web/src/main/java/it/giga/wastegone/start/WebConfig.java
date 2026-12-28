package it.giga.wastegone.start;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configura l'accesso alle pagine del client web.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

  /**
   * Riserva calendario e tasse agli utenti autenticati.
   *
   * @param registry il registro degli interceptor
   */
  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new AutenticazioneInterceptor())
            .addPathPatterns("/calendario/**", "/tasse/**");
  }
}
