package it.giga.wastegone;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import android.widget.EditText;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import it.giga.wastegone.gestioneProfiloUtente.application.activity.RegisterActivity;
import it.giga.wastegone.gestioneProfiloUtente.application.exception.EmailGiaInUsoException;
import it.giga.wastegone.gestioneProfiloUtente.application.logic.LoginRegisterLogic;
import it.giga.wastegone.utils.Callback;

@RunWith(AndroidJUnit4.class)
public class InstrumentedTestRegistrazione {

  @Mock
  private LoginRegisterLogic mockLoginRegisterLogic;

  @Before
  public void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  public void testOnRegisterClicked_EmailAlreadyExists() throws InterruptedException {
    // Simula che la creazione dell'utente fallisca perché l'email è già in uso
    doAnswer(invocation -> {
      Callback<String> callback = invocation.getArgument(2);
      callback.onError(new EmailGiaInUsoException(null));
      return null;
    }).when(mockLoginRegisterLogic).createUser(anyString(), anyString(), any());

    CountDownLatch latch = new CountDownLatch(1); // Per sincronizzare il callback

    try (ActivityScenario<RegisterActivity> scenario = ActivityScenario.launch(RegisterActivity.class)) {
      scenario.onActivity(activity -> {
        // Inietta il mock di LoginRegisterLogic nell'Activity
        activity.setLoginRegisterLogic(mockLoginRegisterLogic);

        // Chiama il metodo onRegisterClicked
        activity.onRegisterClicked("Waste", "Gone", "Via Ciao 2", "wg@gmail.com", "Wastegone1!", "Wastegone1!");

        // Verifica che createUser sia stato chiamato
        verify(mockLoginRegisterLogic).createUser(eq("wg@gmail.com"), eq("Wastegone1!"), any());

        // Simula il completamento del task
        latch.countDown();
      });

      // Attendi il completamento del callback
      latch.await(2, TimeUnit.SECONDS);

      scenario.onActivity(activity -> {
        // Verifica che l'errore sia mostrato su etEmail
        EditText etEmail = activity.findViewById(R.id.etEmail);
        assertEquals("Indirizzo email già in uso", etEmail.getError());
      });
    }
  }
}
