package it.giga.wastegone.flow.support;

import android.app.Activity;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.platform.app.InstrumentationRegistry;

import java.util.function.Function;

/** Letture e azioni sugli elementi di un RecyclerView della schermata in primo piano. */
public final class Rv {

  private Rv() {
  }

  /** Numero di elementi nell'elenco; 0 se la schermata o l'adapter non ci sono ancora. */
  public static int quanti(int idRecycler) {
    return Nav.suMain(() -> {
      Activity a = Nav.inPrimoPiano();
      if (a == null) {
        return 0;
      }
      RecyclerView rv = a.findViewById(idRecycler);
      return rv == null || rv.getAdapter() == null ? 0 : rv.getAdapter().getItemCount();
    });
  }

  /** Applica una funzione alla vista dell'elemento in posizione, dopo averlo portato a video. */
  public static <T> T elemento(int idRecycler, int posizione, Function<View, T> lettura) {
    for (int tentativo = 0; tentativo < 30; tentativo++) {
      Nav.suMain(() -> {
        RecyclerView rv = Nav.inPrimoPiano().findViewById(idRecycler);
        rv.scrollToPosition(posizione);
        return null;
      });
      InstrumentationRegistry.getInstrumentation().waitForIdleSync();
      T valore = Nav.suMain(() -> {
        RecyclerView rv = Nav.inPrimoPiano().findViewById(idRecycler);
        RecyclerView.ViewHolder h = rv.findViewHolderForAdapterPosition(posizione);
        return h == null ? null : lettura.apply(h.itemView);
      });
      if (valore != null) {
        return valore;
      }
      SystemClock.sleep(50);
    }
    throw new AssertionError("Elemento " + posizione + " non raggiungibile nell'elenco");
  }

  /** Testo di una TextView dentro l'elemento. */
  public static String testo(View elemento, int idVista) {
    return ((TextView) elemento.findViewById(idVista)).getText().toString();
  }

  /** Posizione del primo elemento il cui testo contiene il valore, o -1. */
  public static int posizioneCon(int idRecycler, int idVista, String valore) {
    int n = quanti(idRecycler);
    for (int i = 0; i < n; i++) {
      String t = elemento(idRecycler, i, v -> testo(v, idVista));
      if (Testo.contiene(t, valore)) {
        return i;
      }
    }
    return -1;
  }

  /** Tocca una vista figlia dell'elemento in posizione. */
  public static void tocca(int idRecycler, int posizione, int idFiglio) {
    elemento(idRecycler, posizione, v -> v.findViewById(idFiglio).performClick());
  }

  /** Vero se la vista figlia dell'elemento e' visibile. */
  public static boolean visibile(View elemento, int idFiglio) {
    return elemento.findViewById(idFiglio).getVisibility() == View.VISIBLE;
  }
}
