package it.giga.wastegone.utils;

import jakarta.servlet.http.HttpSession;

/**
 * Legge e scrive nella sessione HTTP l'uid dell'utente autenticato.
 */
public final class SessioneUtente {
  private static final String ATTRIBUTO_UID = "uid";

  private SessioneUtente() {
  }

  /**
   * Restituisce l'uid dell'utente autenticato.
   *
   * @param session la sessione HTTP
   * @return l'uid, null se l'utente non è autenticato
   */
  public static String getUid(HttpSession session) {
    return (String) session.getAttribute(ATTRIBUTO_UID);
  }

  /**
   * Memorizza l'uid dell'utente autenticato.
   *
   * @param session la sessione HTTP
   * @param uid l'uid dell'utente
   */
  public static void setUid(HttpSession session, String uid) {
    session.setAttribute(ATTRIBUTO_UID, uid);
  }
}
