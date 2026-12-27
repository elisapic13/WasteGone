package it.giga.wastegone.gestioneSmaltimentoRifiuti.application.activity;

import it.giga.wastegone.utils.Callback;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import it.giga.wastegone.R;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.application.logic.CalendarioLogic;
import it.giga.wastegone.start.LogicFactory;
import it.giga.wastegone.gestioneSmaltimentoRifiuti.storage.entity.Rifiuto;

/**
 * Activity per visualizzare il calendario di smaltimento dei rifiuti.
 * Questa classe recupera i dati dal database Firestore e li visualizza in un RecyclerView.
 */
public class CalendarioActivity extends AppCompatActivity {
  private RecyclerView recyclerView;
  private CalendarioAdapter adapter;
  private List<Rifiuto> rifiutiList;
  private CalendarioLogic calendarioLogic;
  private Button btnIndietro;

  /**
   * Metodo chiamato durante la creazione dell'Activity.
   * Imposta il layout, inizializza il RecyclerView e carica i dati dal database Firestore.
   *
   * @param savedInstanceState lo stato salvato dell'Activity.
   */
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.activity_calendario);

    ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main),
            (v, insets) -> {
              Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
              v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
              return insets;
            }
    );

    btnIndietro = findViewById(R.id.btnIndietro);
    recyclerView = findViewById(R.id.recyclerViewCalendario);
    rifiutiList = new ArrayList<>();
    adapter = new CalendarioAdapter(this, rifiutiList);
    recyclerView.setAdapter(adapter);

    btnIndietro.setOnClickListener(v -> finish());

    calendarioLogic = LogicFactory.calendarioLogic();

    // Carica i dati dal database
    loadCalendario();
  }

  /**
   * Carica il calendario dei rifiuti tramite la logica e aggiorna l'adapter.
   */
  private void loadCalendario() {
      calendarioLogic.getCalendarioRifiuti(new Callback<List<Rifiuto>>() {
          @Override
          public void onSuccess(List<Rifiuto> rifiuti) {
              rifiutiList.addAll(rifiuti);
              adapter.notifyDataSetChanged();
          }

          @Override
          public void onError(Throwable errore) {
              Log.e("FirestoreError", "Errore nel caricamento dei dati: ", errore);
          }
      });
  }
}
