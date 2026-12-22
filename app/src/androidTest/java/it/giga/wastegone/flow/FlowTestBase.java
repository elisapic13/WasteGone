package it.giga.wastegone.flow;

import androidx.test.core.app.ActivityScenario;

import com.google.firebase.auth.FirebaseAuth;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;

import it.giga.wastegone.flow.support.Backend;
import it.giga.wastegone.flow.support.Nav;
import it.giga.wastegone.flow.support.ValidData;
import it.giga.wastegone.start.MainActivity;

/**
 * Base dei test di flusso. Prima di ogni test Firebase torna allo stato vuoto con il solo
 * utente U1 registrato e nessuna sessione aperta.
 */
public abstract class FlowTestBase {

  /** Identificativo di U1 su Firebase Auth. */
  protected static String u1Uid;

  private ActivityScenario<MainActivity> scenario;

  @BeforeClass
  public static void collegaEmulator() {
    Backend.collegaEmulator();
  }

  @Before
  public void preparaDatiBase() throws Exception {
    Backend.azzera();
    u1Uid = Backend.creaUtente(ValidData.U1_EMAIL, ValidData.PASSWORD, ValidData.U1_NOME,
            ValidData.U1_COGNOME, ValidData.U1_INDIRIZZO);
  }

  @After
  public void chiudi() {
    Nav.chiudiTutto();
    if (scenario != null) {
      try {
        scenario.close();
      } catch (RuntimeException ignorata) {
        // L'activity e' gia' stata chiusa.
      }
    }
    FirebaseAuth.getInstance().signOut();
  }

  /** Avvia l'app dalla schermata iniziale, come l'utente. */
  protected void avviaApp() {
    scenario = ActivityScenario.launch(MainActivity.class);
  }

  /** Apre la sessione di U1 prima di avviare l'app (il login vero e' coperto da LG-1). */
  protected void conSessioneU1() throws Exception {
    Backend.apriSessione(ValidData.U1_EMAIL, ValidData.PASSWORD);
  }
}
