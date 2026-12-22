package it.giga.wastegone.flow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;

import org.junit.Test;
import org.junit.runner.RunWith;

import it.giga.wastegone.R;
import it.giga.wastegone.flow.support.Backend;
import it.giga.wastegone.flow.support.Nav;
import it.giga.wastegone.flow.support.ValidData;
import it.giga.wastegone.flow.support.Wait;
import it.giga.wastegone.gestioneProfiloUtente.application.activity.LoginActivity;
import it.giga.wastegone.gestioneProfiloUtente.application.activity.RegisterActivity;

/**
 * UC_01 Registrazione. L'esito e' la presenza (o l'assenza) di account e profilo su Firebase.
 * Tutti i campi sono validi, tranne quello indicato dal test.
 */
@RunWith(AndroidJUnit4.class)
public class RegistrazioneFlowTest extends FlowTestBase {

  private void registra(String email, String password, String conferma) {
    avviaApp();
    Nav.apriVoceMenu(Nav.VOCE_REGISTRATI);
    Nav.scrivi(R.id.etNome, ValidData.NOME);
    Nav.scrivi(R.id.etCognome, ValidData.COGNOME);
    Nav.scrivi(R.id.etEmail, email);
    Nav.scrivi(R.id.etIndirizzo, ValidData.INDIRIZZO);
    Nav.scrivi(R.id.etPassword, password);
    Nav.scrivi(R.id.etConfermaPassword, conferma);
    Nav.tocca(R.id.btnRegistrati);
  }

  private static void verificaNienteDiNuovo() {
    Wait.staysTrue("nessuna sessione, nessun nuovo profilo, form ancora aperto", () ->
            FirebaseAuth.getInstance().getCurrentUser() == null
                    && Backend.contaDocumenti(Backend.UTENTI) == 1
                    && Nav.inPrimoPiano(RegisterActivity.class));
  }

  /** RG-1: dati validi con email nuova, nascono account e profilo. */
  @Test
  public void rg1_datiValidi_accountEProfiloCreati() throws Exception {
    registra(ValidData.NUOVA_EMAIL, ValidData.PASSWORD, ValidData.PASSWORD);

    Wait.until("apertura della schermata di login", () ->
            Nav.inPrimoPiano(LoginActivity.class));
    Wait.until("profilo su Firestore con i dati inseriti", () -> {
      FirebaseUser utente = FirebaseAuth.getInstance().getCurrentUser();
      if (utente == null) {
        return false;
      }
      DocumentSnapshot profilo = Backend.leggi(Backend.UTENTI, utente.getUid());
      return profilo.exists()
              && ValidData.NOME.equals(profilo.getString("nome"))
              && ValidData.COGNOME.equals(profilo.getString("cognome"))
              && ValidData.NUOVA_EMAIL.equals(profilo.getString("email"))
              && ValidData.INDIRIZZO.equals(profilo.getString("indirizzo"));
    });
    FirebaseAuth.getInstance().signOut();
    assertTrue("il login con le nuove credenziali deve riuscire",
            Backend.credenzialiValide(ValidData.NUOVA_EMAIL, ValidData.PASSWORD));
  }

  /** RG-2: email di U1, non nasce un secondo account e il profilo di U1 non cambia. */
  @Test
  public void rg2_emailGiaRegistrata_nessunSecondoAccount() throws Exception {
    registra(ValidData.U1_EMAIL, ValidData.PASSWORD, ValidData.PASSWORD);

    verificaNienteDiNuovo();
    DocumentSnapshot profiloU1 = Backend.leggi(Backend.UTENTI, u1Uid);
    assertEquals(ValidData.U1_NOME, profiloU1.getString("nome"));
    assertEquals(ValidData.U1_COGNOME, profiloU1.getString("cognome"));
    assertEquals(ValidData.U1_INDIRIZZO, profiloU1.getString("indirizzo"));
  }

  /** RG-3: conferma password diversa, non nasce nessun account. */
  @Test
  public void rg3_confermaPasswordDiversa_nessunAccount() throws Exception {
    registra(ValidData.NUOVA_EMAIL, ValidData.PASSWORD, ValidData.CONFERMA_DIVERSA);

    verificaNienteDiNuovo();
    assertFalse("con quell'email il login non deve riuscire",
            Backend.credenzialiValide(ValidData.NUOVA_EMAIL, ValidData.PASSWORD));
  }
}
