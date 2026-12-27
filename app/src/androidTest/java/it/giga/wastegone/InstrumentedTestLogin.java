package it.giga.wastegone;

import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Captor;
import org.mockito.MockitoAnnotations;
import it.giga.wastegone.gestioneProfiloUtente.application.activity.LoginActivity;
import it.giga.wastegone.gestioneProfiloUtente.application.logic.LoginRegisterLogic;
import it.giga.wastegone.utils.Callback;

// InstrumentedTestLogin.java
@RunWith(AndroidJUnit4.class)
public class InstrumentedTestLogin {

  @Mock
  private LoginRegisterLogic mockLoginRegisterLogic; // Mock di LoginRegisterLogic

  @Captor
  private ArgumentCaptor<Callback<String>> captorCallback; // ArgumentCaptor

  @Before
  public void setUp() {
    MockitoAnnotations.openMocks(this);  // Inizializza i mock
  }

  @Test
  public void testOnLoginClicked_Success() {
    // Utilizza ActivityScenario per avviare l'Activity
    try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
      scenario.onActivity(activity -> {
        // Inietta il mock di LoginRegisterLogic nell'Activity
        activity.setLoginRegisterLogic(mockLoginRegisterLogic);

        // Chiama il metodo della activity che stai testando
        activity.onLoginClicked("wg@gmail.com", "Wastegone1!");

        // Verifica che loginUser sia stato chiamato e cattura il callback passato dall'activity
        verify(mockLoginRegisterLogic)
                .loginUser(anyString(), anyString(), captorCallback.capture());

        Callback<String> capturedCallback = captorCallback.getValue();
        assertNotNull(capturedCallback);  // Verifica che il callback sia stato catturato

        capturedCallback.onSuccess("uid");  // Simula la conclusione riuscita del login

        // Verifica che la login sia successiva e che la UI venga aggiornata (come un Toast o un Intent)
        assertTrue(activity.getResult());  // Ad esempio, verifica che il risultato del login sia true
      });
    }
  }

  @Test
  public void testOnLoginClicked_Failure() {
    // Utilizza ActivityScenario per avviare l'Activity
    try (ActivityScenario<LoginActivity> scenario = ActivityScenario.launch(LoginActivity.class)) {
      scenario.onActivity(activity -> {
        // Inietta il mock di LoginRegisterLogic nell'Activity
        activity.setLoginRegisterLogic(mockLoginRegisterLogic);

        // Chiama il metodo della activity che stai testando
        activity.onLoginClicked("wg@gmail.com", "Wastegone123!");

        // Verifica che loginUser sia stato chiamato e cattura il callback passato dall'activity
        verify(mockLoginRegisterLogic)
                .loginUser(anyString(), anyString(), captorCallback.capture());

        Callback<String> capturedCallback = captorCallback.getValue();
        assertNotNull(capturedCallback);  // Verifica che il callback sia stato catturato

        capturedCallback.onError(new Exception());  // Simula la conclusione fallita del login

        // Verifica che la login sia fallita e che la UI venga aggiornata (come un Toast o un Intent)
        assertFalse(activity.getResult());  // Ad esempio, verifica che il risultato del login sia false
      });
    }
  }
}