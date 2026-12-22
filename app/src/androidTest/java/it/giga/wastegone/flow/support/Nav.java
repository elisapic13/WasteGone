package it.giga.wastegone.flow.support;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.app.Activity;

import android.os.Looper;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;

import it.giga.wastegone.R;

/** Navigazione e azioni sull'interfaccia, come le farebbe l'utente. */
public final class Nav {

  // Voci del menu a tendina della barra di navigazione (res/menu/dropdown_menu.xml).
  public static final String VOCE_LOGIN = "Login";
  public static final String VOCE_REGISTRATI = "Registrati";
  public static final String VOCE_EVENTI = "Sezione Eventi";
  public static final String VOCE_CALENDARIO = "Calendario Rifiuti";
  public static final String VOCE_TASSE = "Gestione Tasse";

  private Nav() {
  }

  /** Apre il menu a tendina e sceglie una voce. */
  public static void apriVoceMenu(String voce) {
    onView(withId(R.id.menu_dropdown)).perform(click());
    onView(withText(voce)).perform(click());
  }

  /** Scrive il testo in un campo. */
  public static void scrivi(int idCampo, String testo) {
    onView(withId(idCampo)).perform(replaceText(testo));
  }

  public static void tocca(int idVista) {
    onView(withId(idVista)).perform(click());
  }

  /** L'activity attualmente in primo piano, oppure null. */
  public static Activity inPrimoPiano() {
    return suMain(() -> {
      List<Activity> trovate = new ArrayList<>(
              ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED));
      return trovate.isEmpty() ? null : trovate.get(0);
    });
  }

  public static boolean inPrimoPiano(Class<? extends Activity> classe) {
    Activity a = inPrimoPiano();
    return a != null && classe.isInstance(a);
  }

  /** Chiude tutte le activity rimaste aperte da un test. */
  public static void chiudiTutto() {
    suMain(() -> {
      for (Stage stage : Stage.values()) {
        for (Activity a : ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(stage)) {
          if (!a.isFinishing()) {
            a.finish();
          }
        }
      }
      return null;
    });
  }

  /** Testo di una TextView della schermata in primo piano. */
  public static String testoDi(int idVista) {
    return suMain(() -> ((android.widget.TextView) inPrimoPiano().findViewById(idVista))
            .getText().toString());
  }

  /** Esegue il codice sul thread principale e ne restituisce il risultato. */
  public static <T> T suMain(Callable<T> codice) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
      try {
        return codice.call();
      } catch (Throwable t) {
        throw new AssertionError("Errore sul thread principale", t);
      }
    }
    AtomicReference<T> risultato = new AtomicReference<>();
    AtomicReference<Throwable> errore = new AtomicReference<>();
    InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
      try {
        risultato.set(codice.call());
      } catch (Throwable t) {
        errore.set(t);
      }
    });
    if (errore.get() != null) {
      throw new AssertionError("Errore sul thread principale", errore.get());    }
    return risultato.get();
  }
}
