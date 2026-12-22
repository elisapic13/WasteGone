# Test di flusso (livello di sistema)

14 test Espresso che usano l'app come l'utente e controllano l'esito su Firebase.
La specifica dei test e' nel documento condiviso "Test di flusso WasteGone".

| Classe | Test |
| --- | --- |
| `LoginFlowTest` | LG-1, LG-2, LG-3 |
| `RegistrazioneFlowTest` | RG-1, RG-2, RG-3 |
| `EventiFlowTest` | EV-1, EV-2 |
| `CalendarioFlowTest` | CA-1, CA-2 |
| `TasseFlowTest` | TS-1, TS-2, TS-3 |

## Come eseguirli

I test non toccano mai il progetto Firebase vero: si collegano agli emulator sul computer
(`10.0.2.2` e' il computer visto dall'emulatore Android). Senza emulator acceso falliscono.

1. Dalla radice del repository, con la Firebase CLI installata:

   ```
   firebase emulators:start --only auth,firestore --project demo-wastegone
   ```

2. Avvia un emulatore Android (o collega un dispositivo sulla stessa rete: in quel caso
   cambia `HOST` in `support/Backend.java`).

3. Esegui solo questo package:

   ```
   ./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.package=it.giga.wastegone.flow
   ```

I vecchi test strumentati (`InstrumentedTest*`) usano Firebase senza emulator: vanno eseguiti
in un'esecuzione separata, non insieme a questi.

## Dove cambiare i dati

- `support/ValidData.java`: dati validi dei form (password, carta, campi di registrazione).
- `support/Nav.java`: nomi delle voci del menu della barra di navigazione.
- Gli id delle viste sono quelli di `res/layout`.

## Cosa fanno le attese

`support/Wait.java` attende a polling con timeout (15 s) gli esiti positivi. Gli esiti che non
devono succedere (nessuna autenticazione, nessun account) si osservano per 4 secondi: l'app
non cambia schermata ne' stato, quindi non c'e' un evento da attendere.
