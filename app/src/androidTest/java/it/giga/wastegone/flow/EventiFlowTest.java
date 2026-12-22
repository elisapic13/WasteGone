package it.giga.wastegone.flow;

import static org.junit.Assert.assertTrue;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import it.giga.wastegone.R;
import it.giga.wastegone.flow.support.Backend;
import it.giga.wastegone.flow.support.Nav;
import it.giga.wastegone.flow.support.Rv;
import it.giga.wastegone.flow.support.Testo;
import it.giga.wastegone.flow.support.ValidData;
import it.giga.wastegone.flow.support.Wait;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.activity.EventoActivity;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.activity.SezioneEventiActivity;

/**
 * UC_05 Sezione eventi. L'utente non inserisce nulla: l'esito dipende dagli eventi presenti
 * in Firestore.
 */
@RunWith(AndroidJUnit4.class)
public class EventiFlowTest extends FlowTestBase {

  /** Un evento da seminare e da ritrovare nei dettagli. */
  private static final class Evento {
    final String id;
    final String nome;
    final String luogo;
    final String data;
    final String ora;
    final String stato;
    final String programmazione;
    final String addetti;

    Evento(String id, String nome, String luogo, String data, String ora, String stato,
           String programmazione, String addetti) {
      this.id = id;
      this.nome = nome;
      this.luogo = luogo;
      this.data = data;
      this.ora = ora;
      this.stato = stato;
      this.programmazione = programmazione;
      this.addetti = addetti;
    }

    void semina() throws Exception {
      Backend.seminaEvento(id, nome, luogo, data, ora, stato, programmazione, addetti);
    }
  }

  // Un evento per stato. Le date sono calcolate da oggi (vincolo VV8 del RAD).
  private final Evento inCorso = new Evento("ev1", "Evento in corso", "Piazza Grande",
          ValidData.data(0), "10:00", "IN_CORSO", "Banchetti informativi", "Anna Verdi");
  private final Evento sospeso = new Evento("ev2", "Evento sospeso", "Parco Nord",
          ValidData.data(3), "11:00", "SOSPESO", "Rinviato a data da definire", "Luca Neri");
  private final Evento terminato = new Evento("ev3", "Evento terminato", "Sala Comunale",
          ValidData.data(-7), "09:30", "TERMINATO", "Laboratorio sul riciclo", "Sara Gialli");
  private final Evento inProgramma = new Evento("ev4", "Evento in programma", "Lungomare",
          ValidData.data(7), "16:00", "IN_PROGRAMMA", "Raccolta sulla spiaggia", "Pio Blu");

  private void apriDettaglio(Evento e) {
    int posizione = Rv.posizioneCon(R.id.recyclerViewEventi, R.id.tvTitolo, e.nome);
    assertTrue("evento non in elenco: " + e.nome, posizione >= 0);
    Rv.tocca(R.id.recyclerViewEventi, posizione, R.id.tvDescrizione);
    Wait.until("schermata di dettaglio", () -> Nav.inPrimoPiano(EventoActivity.class));
  }

  private void verificaDettaglio(Evento e) {
    verificaCampo("nome", R.id.tvNome, e.nome);
    verificaCampo("luogo", R.id.tvLuogo, e.luogo);
    verificaCampo("data", R.id.tvData, e.data);
    verificaCampo("ora", R.id.tvOra, e.ora);
    verificaCampo("stato", R.id.tvStato, e.stato);
    verificaCampo("programmazione", R.id.tvDescrizione, e.programmazione);
    verificaCampo("addetti", R.id.tvAddetti, e.addetti);
  }

  private void verificaCampo(String campo, int idVista, String atteso) {
    String mostrato = Nav.testoDi(idVista);
    assertTrue(campo + ": atteso '" + atteso + "', mostrato '" + mostrato + "'",
            Testo.contiene(mostrato, atteso));
  }

  /** EV-1: l'elenco contiene i 4 eventi e il dettaglio mostra i dati dell'evento aperto. */
  @Test
  public void ev1_eventiConTuttiGliStati_elencoEDettagli() throws Exception {
    for (Evento e : new Evento[] {inCorso, sospeso, terminato, inProgramma}) {
      e.semina();
    }
    conSessioneU1();

    avviaApp();
    Nav.apriVoceMenu(Nav.VOCE_EVENTI);

    Wait.until("4 eventi in elenco", () -> Rv.quanti(R.id.recyclerViewEventi) == 4);
    for (Evento e : new Evento[] {inCorso, sospeso, terminato, inProgramma}) {
      assertTrue("manca in elenco: " + e.nome,
              Rv.posizioneCon(R.id.recyclerViewEventi, R.id.tvTitolo, e.nome) >= 0);
    }

    apriDettaglio(inCorso);
    verificaDettaglio(inCorso);

    Espresso.pressBack();
    Wait.until("ritorno all'elenco", () -> Nav.inPrimoPiano(SezioneEventiActivity.class));
    apriDettaglio(terminato);
    verificaDettaglio(terminato);
  }

  /** EV-2: nessun evento, l'elenco e' vuoto e l'app non si ferma. */
  @Test
  public void ev2_nessunEvento_elencoVuoto() throws Exception {
    conSessioneU1();

    avviaApp();
    Nav.apriVoceMenu(Nav.VOCE_EVENTI);

    Wait.staysTrue("elenco vuoto sulla sezione eventi", () ->
            Nav.inPrimoPiano(SezioneEventiActivity.class)
                    && Rv.quanti(R.id.recyclerViewEventi) == 0);
  }
}
