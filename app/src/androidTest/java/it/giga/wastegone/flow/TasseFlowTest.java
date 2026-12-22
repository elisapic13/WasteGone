package it.giga.wastegone.flow;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import it.giga.wastegone.R;
import it.giga.wastegone.flow.support.Backend;
import it.giga.wastegone.flow.support.Nav;
import it.giga.wastegone.flow.support.Rv;
import it.giga.wastegone.flow.support.Testo;
import it.giga.wastegone.flow.support.ValidData;
import it.giga.wastegone.flow.support.Wait;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.activity.PagamentoTassaActivity;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.activity.TasseActivity;

/**
 * UC_09 Tasse e pagamento. L'esito e' lo stato delle tasse su Firestore e come l'elenco lo
 * mostra: il pulsante di pagamento c'e' solo sulle tasse non pagate.
 */
@RunWith(AndroidJUnit4.class)
public class TasseFlowTest extends FlowTestBase {

  // Importi usati per riconoscere le tasse nell'elenco.
  private static final double DA_PAGARE_1 = 111.0;
  private static final double DA_PAGARE_2 = 222.0;
  private static final double PAGATA = 333.0;
  private static final double DI_ALTRI = 444.0;

  @Before
  public void seminaTasse() throws Exception {
    Backend.seminaTassa("tassa1", u1Uid, DA_PAGARE_1, ValidData.data(30), false);
    Backend.seminaTassa("tassa2", u1Uid, DA_PAGARE_2, ValidData.data(60), false);
    Backend.seminaTassa("tassa3", u1Uid, PAGATA, ValidData.data(-30), true);
    Backend.seminaTassa("tassa4", ValidData.ALTRO_UTENTE_ID, DI_ALTRI, ValidData.data(10), false);
  }

  private void apriElencoTasse() throws Exception {
    conSessioneU1();
    avviaApp();
    Nav.apriVoceMenu(Nav.VOCE_TASSE);
    Wait.until("3 tasse in elenco", () -> Rv.quanti(R.id.recyclerViewTasse) == 3);
  }

  private static int posizioneTassa(double importo) {
    return Rv.posizioneCon(R.id.recyclerViewTasse, R.id.tvImporto, String.valueOf(importo));
  }

  /** Vero se la tassa e' in elenco con il pulsante di pagamento visibile. */
  private static boolean pagabile(double importo) {
    int posizione = posizioneTassa(importo);
    return posizione >= 0
            && Rv.elemento(R.id.recyclerViewTasse, posizione,
            v -> Rv.visibile(v, R.id.btnPaga));
  }

  private static boolean inElenco(double importo) {
    return posizioneTassa(importo) >= 0;
  }

  private void compilaPagamento(String scadenza) {
    Nav.scrivi(R.id.etNome, ValidData.CARTA_NOME);
    Nav.scrivi(R.id.etCognome, ValidData.CARTA_COGNOME);
    Nav.scrivi(R.id.etNumeroCarta, ValidData.CARTA_NUMERO);
    Nav.scrivi(R.id.etDataScadenza, scadenza);
    Nav.scrivi(R.id.etCVV, ValidData.CARTA_CVV);
    Nav.tocca(R.id.btnConfermaPagamento);
  }

  private void apriPagamentoDellaPrimaTassa() {
    Rv.tocca(R.id.recyclerViewTasse, posizioneTassa(DA_PAGARE_1), R.id.btnPaga);
    Wait.until("schermata di pagamento", () -> Nav.inPrimoPiano(PagamentoTassaActivity.class));
  }

  private static boolean pagata(String idTassa) throws Exception {
    return Boolean.TRUE.equals(Backend.leggi(Backend.TASSE, idTassa).getBoolean("isPagato"));
  }

  /** TS-1: l'elenco mostra solo le tasse di U1 e il pagamento solo su quelle non pagate. */
  @Test
  public void ts1_elencoDelleTasseDiU1() throws Exception {
    apriElencoTasse();

    assertTrue("tassa da pagare 1 senza pulsante di pagamento", pagabile(DA_PAGARE_1));
    assertTrue("tassa da pagare 2 senza pulsante di pagamento", pagabile(DA_PAGARE_2));
    assertTrue("tassa pagata non in elenco", inElenco(PAGATA));
    assertFalse("tassa pagata con pulsante di pagamento", pagabile(PAGATA));
    assertFalse("tassa di un altro utente in elenco", inElenco(DI_ALTRI));

    int posizione = posizioneTassa(DA_PAGARE_1);
    String scadenza = Rv.elemento(R.id.recyclerViewTasse, posizione,
            v -> Rv.testo(v, R.id.tvScadenza));
    assertTrue("scadenza mostrata: " + scadenza,
            Testo.contiene(scadenza, ValidData.data(30)));
  }

  /** TS-2: pagamento con dati validi, la tassa risulta pagata. */
  @Test
  public void ts2_pagamentoValido_tassaPagata() throws Exception {
    apriElencoTasse();
    apriPagamentoDellaPrimaTassa();

    compilaPagamento(ValidData.scadenzaFutura());

    Wait.until("tassa1 pagata su Firestore", () -> pagata("tassa1"));
    Wait.until("ritorno all'elenco con la tassa pagata", () ->
            Nav.inPrimoPiano(TasseActivity.class)
                    && Rv.quanti(R.id.recyclerViewTasse) == 3
                    && inElenco(DA_PAGARE_1)
                    && !pagabile(DA_PAGARE_1));
    assertTrue("la seconda tassa da pagare deve restare pagabile", pagabile(DA_PAGARE_2));
    assertFalse("la seconda tassa non deve risultare pagata", pagata("tassa2"));
  }

  /** TS-3: carta scaduta, il pagamento non va a buon fine. */
  @Test
  public void ts3_cartaScaduta_tassaNonPagata() throws Exception {
    apriElencoTasse();
    apriPagamentoDellaPrimaTassa();

    compilaPagamento(ValidData.scadenzaPassata());

    Wait.staysTrue("tassa1 non pagata e schermata di pagamento ancora aperta", () ->
            !pagata("tassa1") && Nav.inPrimoPiano(PagamentoTassaActivity.class));

    Espresso.pressBack();
    Wait.until("ritorno all'elenco", () -> Nav.inPrimoPiano(TasseActivity.class)
            && Rv.quanti(R.id.recyclerViewTasse) == 3);
    assertTrue("la tassa deve essere ancora pagabile", pagabile(DA_PAGARE_1));
  }
}
