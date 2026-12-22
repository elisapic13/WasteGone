package it.giga.wastegone.flow;

import static org.junit.Assert.assertNull;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.Test;
import org.junit.runner.RunWith;

import it.giga.wastegone.R;
import it.giga.wastegone.flow.support.Nav;
import it.giga.wastegone.flow.support.ValidData;
import it.giga.wastegone.flow.support.Wait;
import it.giga.wastegone.gestioneProfiloUtente.application.activity.LoginActivity;
import it.giga.wastegone.start.MainActivity;

/**
 * UC_02 Login. L'esito e' l'autenticazione su Firebase: dipende solo dal fatto che la coppia
 * email e password esista. Email e password sono sempre ben formate.
 */
@RunWith(AndroidJUnit4.class)
public class LoginFlowTest extends FlowTestBase {

  private void accedi(String email, String password) {
    avviaApp();
    Nav.apriVoceMenu(Nav.VOCE_LOGIN);
    Nav.scrivi(R.id.textemail, email);
    Nav.scrivi(R.id.textpassword, password);
    Nav.tocca(R.id.loginbutton);
  }

  private static void verificaNessunaAutenticazione() {
    Wait.staysTrue("nessuna sessione e schermata di login ancora aperta", () ->
            FirebaseAuth.getInstance().getCurrentUser() == null
                    && Nav.inPrimoPiano(LoginActivity.class));
  }

  /** LG-1: credenziali valide, l'utente risulta autenticato. */
  @Test
  public void lg1_credenzialiValide_utenteAutenticato() {
    accedi(ValidData.U1_EMAIL, ValidData.PASSWORD);

    Wait.until("sessione Firebase di U1", () -> {
      FirebaseUser utente = FirebaseAuth.getInstance().getCurrentUser();
      return utente != null && u1Uid.equals(utente.getUid());
    });
    Wait.until("schermata di login lasciata", () -> Nav.inPrimoPiano(MainActivity.class));
  }

  /** LG-2: password diversa da quella di U1, nessuna autenticazione. */
  @Test
  public void lg2_passwordSbagliata_nessunaAutenticazione() {
    accedi(ValidData.U1_EMAIL, ValidData.ALTRA_PASSWORD);

    verificaNessunaAutenticazione();
  }

  /** LG-3: email non registrata, nessuna autenticazione. */
  @Test
  public void lg3_emailNonRegistrata_nessunaAutenticazione() {
    accedi(ValidData.EMAIL_SCONOSCIUTA, ValidData.PASSWORD);

    verificaNessunaAutenticazione();
    assertNull(FirebaseAuth.getInstance().getCurrentUser());
  }
}
