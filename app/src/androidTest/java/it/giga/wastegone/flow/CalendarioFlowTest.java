package it.giga.wastegone.flow;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;

import androidx.cardview.widget.CardView;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import it.giga.wastegone.R;
import it.giga.wastegone.flow.support.Backend;
import it.giga.wastegone.flow.support.Nav;
import it.giga.wastegone.flow.support.Rv;
import it.giga.wastegone.flow.support.Testo;
import it.giga.wastegone.flow.support.Wait;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.activity.CalendarioActivity;

/**
 * UC_07 Calendario dei rifiuti. L'esito dipende dai rifiuti presenti in Firestore.
 */
@RunWith(AndroidJUnit4.class)
public class CalendarioFlowTest extends FlowTestBase {

  /** Un rifiuto da seminare, nell'ordine in cui deve comparire (da luned&igrave; a sabato). */
  private static final class Rifiuto {
    final String id;
    final String giorno;
    final String categoria;
    final String colore;
    final String codiceColore;
    final String orario;
    final String istruzioni;

    Rifiuto(String id, String giorno, String categoria, String colore, String codiceColore,
            String istruzioni) {
      this.id = id;
      this.giorno = giorno;
      this.categoria = categoria;
      this.colore = colore;
      this.codiceColore = codiceColore;
      this.orario = "21:00 - 06:00";
      this.istruzioni = istruzioni;
    }

    void semina() throws Exception {
      Backend.seminaRifiuto(id, categoria, istruzioni, giorno, orario, colore, codiceColore);
    }
  }

  // Associazioni giorno, categoria e colore secondo i vincoli VV1 e VV2 del RAD.
  private final Rifiuto[] settimana = {
      new Rifiuto("r1", "MONDAY", "PLASTICA", "Rosso", "#FF0000", "Sciacquare i contenitori"),
      new Rifiuto("r2", "TUESDAY", "CARTA", "Giallo", "#FFFF00", "Piegare i cartoni"),
      new Rifiuto("r3", "WEDNESDAY", "INDIFFERENZIATA", "Blu", "#0000FF", "Usare sacchi chiusi"),
      new Rifiuto("r4", "THURSDAY", "UMIDO", "Verde", "#00FF00", "Usare sacchetti compostabili"),
      new Rifiuto("r5", "FRIDAY", "ALLUMINIO", "Viola", "#800080", "Schiacciare le lattine"),
      new Rifiuto("r6", "SATURDAY", "VETRO", "Arancione", "#FFA500", "Svuotare le bottiglie")
  };

  /** Quello che una scheda mostra all'utente. */
  private static final class Scheda {
    final String giorno;
    final String categoria;
    final String orario;
    final String istruzioni;
    final int sfondo;

    Scheda(String giorno, String categoria, String orario, String istruzioni, int sfondo) {
      this.giorno = giorno;
      this.categoria = categoria;
      this.orario = orario;
      this.istruzioni = istruzioni;
      this.sfondo = sfondo;
    }
  }

  private Scheda leggiScheda(int posizione) {
    return Rv.elemento(R.id.recyclerViewCalendario, posizione, v -> new Scheda(
            Rv.testo(v, R.id.tvGiornoConferimento),
            Rv.testo(v, R.id.tvCategoria),
            Rv.testo(v, R.id.tvOrarioConferimento),
            Rv.testo(v, R.id.tvIstruzioni),
            ((CardView) v.findViewById(R.id.item_calendario))
                    .getCardBackgroundColor().getDefaultColor()));
  }

  /** CA-1: 6 rifiuti, 6 schede in ordine da luned&igrave; a sabato con i dati del documento. */
  @Test
  public void ca1_seiRifiutiDellaSettimana_schedeInOrdine() throws Exception {
    for (Rifiuto r : settimana) {
      r.semina();
    }
    conSessioneU1();

    avviaApp();
    Nav.apriVoceMenu(Nav.VOCE_CALENDARIO);

    Wait.until("6 schede in elenco", () -> Rv.quanti(R.id.recyclerViewCalendario) == 6);
    for (int i = 0; i < settimana.length; i++) {
      Rifiuto atteso = settimana[i];
      Scheda scheda = leggiScheda(i);
      String dove = "scheda " + i + " (" + atteso.giorno + ")";
      assertTrue(dove + ": giorno " + scheda.giorno, Testo.contiene(scheda.giorno, atteso.giorno));
      assertTrue(dove + ": categoria " + scheda.categoria,
              Testo.contiene(scheda.categoria, atteso.categoria));
      assertTrue(dove + ": orario " + scheda.orario,
              Testo.contiene(scheda.orario, atteso.orario));
      assertTrue(dove + ": istruzioni " + scheda.istruzioni,
              Testo.contiene(scheda.istruzioni, atteso.istruzioni));
      assertEquals(dove + ": colore di sfondo", Color.parseColor(atteso.codiceColore),
              scheda.sfondo);
    }
  }

  /** CA-2: nessun dato, l'elenco e' vuoto e l'app non si ferma. */
  @Test
  public void ca2_nessunRifiuto_elencoVuoto() throws Exception {
    conSessioneU1();

    avviaApp();
    Nav.apriVoceMenu(Nav.VOCE_CALENDARIO);

    Wait.staysTrue("elenco vuoto sul calendario", () ->
            Nav.inPrimoPiano(CalendarioActivity.class)
                    && Rv.quanti(R.id.recyclerViewCalendario) == 0);
  }
}
