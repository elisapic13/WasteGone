package it.giga.wastegone.gestioneEventiSensibilizzazione.VerificaTassa;

import static org.junit.Assert.assertTrue;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import org.junit.Test;

public class VerificaTassaTest14 {

    @Test
    public void testTassa() {
        String nome = "Giovanni";
        String cognome = "Verdi";
        String numeroCarta = "1111222233334444";
        String scadenza = YearMonth.now().plusYears(2).format(DateTimeFormatter.ofPattern("MM/yy"));
        String cvv = "123";

        VerificaTassaMethod verificaTassaMethod = new VerificaTassaMethod();

        assertTrue(verificaTassaMethod.verificaTassa(nome, cognome, numeroCarta, scadenza, cvv));
    }

}