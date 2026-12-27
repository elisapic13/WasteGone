package it.giga.wastegone.gestioneEventiSensibilizzazione.application.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import it.giga.wastegone.R;
import it.giga.wastegone.gestioneEventiSensibilizzazione.application.logic.EventiLogic;
import it.giga.wastegone.start.LogicFactory;
import it.giga.wastegone.gestioneEventiSensibilizzazione.storage.entity.Event;
import it.giga.wastegone.utils.Callback;

/**
 * Activity che gestisce la sezione eventi contenente la lista degli eventi.
 */
public class SezioneEventiActivity extends AppCompatActivity {

  private Button btnIndietro;
  private TextView tvDescrizione;

  /**
   * Chiamato quando l'activity viene creata per la prima volta.
   *
   * @param savedInstanceState Se l'activity viene ri-inizializzata dopo essere stata
   *                           precedentemente chiusa, questo Bundle contiene i dati più recenti
   *                           forniti in onSaveInstanceState(Bundle).
   */
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.activity_eventi);
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });

    btnIndietro = findViewById(R.id.btnIndietro);

    RecyclerView recyclerView = findViewById(R.id.recyclerViewEventi);
    EventiLogic eventiLogic = LogicFactory.eventiLogic();
    List<Event> events = new ArrayList<>();
    EventAdapter adapter = new EventAdapter(this, events);
    recyclerView.setAdapter(adapter);
    recyclerView.setLayoutManager(new LinearLayoutManager(this));

    // Carica gli eventi dal database
    eventiLogic.getAllEvents(new Callback<List<Event>>() {
      @Override
      public void onSuccess(List<Event> eventi) {
        adapter.setEvents(eventi);
      }

      @Override
      public void onError(Throwable errore) {
        Log.e("SezioneEventiActivity", "Errore nel recupero degli eventi: ", errore);
      }
    });

    // Listener per tornare indietro quando viene premuto il bottone Indietro
    btnIndietro.setOnClickListener(v -> finish());

    // Listener per visualizzare le informazioni dell'evento quando viene premuto il testo
    //        tvDescrizione.setOnClickListener(new View.OnClickListener() {
    //            @Override
    //            public void onClick(View v) {
    //
    //
    //            }
    //        });
  }

  /**
   * Gestisce l'evento di click per il testo della descrizione dell'evento.
   *
   * @param event L'evento di cui visualizzare le informazioni.
   */
  public void ontvDescrizioneClicked(Event event) {
    Intent intent = new Intent(this, EventoActivity.class);
    intent.putExtra("title", event.getNome());
    //intent.putExtra("description", event.getInformazioni());
    intent.putExtra("date", event.getData());
    intent.putExtra("time", event.getOra());
    intent.putExtra("staff", event.getNomiAddetti());
    intent.putExtra("status", event.getStato());
    intent.putExtra("location", event.getLuogo());
    startActivity(intent);
  }
}