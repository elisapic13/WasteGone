package it.giga.wastegone;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import org.junit.Before;

import java.util.concurrent.TimeUnit;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.widget.TextView;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import it.giga.wastegone.gestioneEventiSensibilizzazione.application.activity.RecuperoEventoActivity;

@RunWith(AndroidJUnit4.class)
public class InstrumentedTestEvento {

    @Rule
    public ActivityScenarioRule<RecuperoEventoActivity> activityScenarioRule =
            new ActivityScenarioRule<>(RecuperoEventoActivity.class);

    TextView tvValue;

    private String attendiRisultatoDaFirestore() {
        final String[] valore = {"Value"};
        long fine = System.currentTimeMillis() + 5000;
        while ("Value".equals(valore[0]) && System.currentTimeMillis() < fine) {
            activityScenarioRule.getScenario().onActivity(activity -> {
                tvValue = activity.findViewById(R.id.tvValue);
                valore[0] = tvValue.getText().toString();
            });
            if ("Value".equals(valore[0])) {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return valore[0];
    }

    @Before
    public void preparaEventiSuFirestore() throws Exception {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String oggi = LocalDate.now().format(f);
        String ieri = LocalDate.now().minusDays(1).format(f);
        String domani = LocalDate.now().plusDays(1).format(f);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        aggiornaOCreaEvento(db, "IN_CORSO", oggi, "test_evento_in_corso");
        aggiornaOCreaEvento(db, "TERMINATO", ieri, "test_evento_terminato");
        aggiornaOCreaEvento(db, "IN_PROGRAMMA", domani, "test_evento_in_programma");
    }

    private void aggiornaOCreaEvento(FirebaseFirestore db, String stato, String data, String idFallback) throws Exception {
        QuerySnapshot snapshot = Tasks.await(
                db.collection("Eventi")
                        .whereEqualTo("stato", stato)
                        .get(),
                5, TimeUnit.SECONDS
        );

        if (snapshot.isEmpty()) {
            java.util.Map<String, Object> evento = new java.util.HashMap<>();
            evento.put("stato", stato);
            evento.put("data", data);
            Tasks.await(
                    db.collection("Eventi").document(idFallback).set(evento),
                    5, TimeUnit.SECONDS
            );
        } else {
            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                Tasks.await(
                        doc.getReference().update("data", data),
                        5, TimeUnit.SECONDS
                );
            }
        }
    }
    // Stato Non Valido
    @Test
    public void checkStatoNonValido() {
        String value1 = "NESSUN EVENTO";

        onView(withId(R.id.btStatoNonValido)).perform(click());

        String value2 = attendiRisultatoDaFirestore();

        // i due valori devono coincidere
        assertEquals(value1, value2);
    }

    // Stato In Corso
    @Test
    public void checkStato1() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate oggi = LocalDate.now();

        onView(withId(R.id.btStatoEvento1)).perform(click());

        String data2 = attendiRisultatoDaFirestore();
        LocalDate ldt2 = LocalDate.parse(data2, f);

        // la data deve coincidere con la data odierna
        assertEquals(oggi, ldt2);
    }

    // Stato Terminato
    @Test
    public void checkStato2() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate oggi = LocalDate.now();

        onView(withId(R.id.btStatoEvento2)).perform(click());

        String data2 = attendiRisultatoDaFirestore();
        LocalDate ldt2 = LocalDate.parse(data2, f);

        // la data deve essere nel passato
        assertTrue(ldt2.isBefore(oggi));
    }

    // Stato In Programma
    @Test
    public void checkStato3() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate oggi = LocalDate.now();

        onView(withId(R.id.btStatoEvento3)).perform(click());

        String data2 = attendiRisultatoDaFirestore();
        LocalDate ldt2 = LocalDate.parse(data2, f);

        // la data deve essere nel futuro o uguale alla data odierna
        assertTrue(ldt2.isEqual(oggi) || ldt2.isAfter(oggi));
    }
}