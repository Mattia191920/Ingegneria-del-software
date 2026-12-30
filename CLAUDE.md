# UniSaEvent: istruzioni per Claude Code

## 1. Panoramica
Applicazione web che centralizza gli eventi dell'Università di Salerno e delle associazioni studentesche e ne gestisce le iscrizioni, con lista d'attesa. Progetto di Ingegneria del Software, team di 4 persone.

Documenti di riferimento: RAD 1.0, SDD 1.0, ODD 1.0, Test Plan (TP) 1.0, Test Case Specification (TCS) 1.0. Se il codice richiesto contraddice un documento, segnalalo prima di scriverlo. Differenza già decisa dal team: Facade e Bridge restano solo nell'ODD, non nel codice.

## 2. File da leggere in base al task
Leggi solo quello che serve.

| File | Contenuto | Quando |
|---|---|---|
| `docs/architecture.md` | Sottosistemi, servizi, dipendenze, sessione, control, Persistenza, cartelle, avvio e guasti | **Prima di creare una classe** |
| `docs/database-schema.md` | Tabelle, vincoli, transazioni | Persistenza e SQL |
| `docs/requirements-and-uc.md` | RF, RNF, matrice di accesso, flussi dei 4 UC | Logica applicativa |
| `docs/ui-routes.md` | Pagine, rotte, campi dei form | Servlet e JSP |
| `docs/testing.md` | I 55 casi di test con input e oracoli | **Prima di toccare uno dei 4 UC** |

## 3. Stack tecnologico
- Java 25 (JDK 25), Servlet 6.1 (`jakarta.servlet-api` 6.1.0) e JSP, HTML, CSS, JavaScript.
- Apache Tomcat 11.0: i package sono `jakarta.*`, mai `javax.servlet.*`.
- MySQL tramite JDBC. Niente ORM.
- JUnit 6 (`junit-jupiter` 6.1.3) per i test di unità.
- Build con Maven, packaging `war`.
- Non aggiungere dipendenze senza chiedere.

## 4. Decisioni ancora aperte

### 4.1 Da confermare prima di procedere
Versioni, librerie e strumenti: chiedi conferma prima di aggiungerli.

| # | Tema | Proposta |
|---|---|---|
| 1 | Versione di MySQL | 8.4 LTS (la 8.0 è fuori supporto da aprile 2026) |
| 3 | Libreria per l'hash delle password | Una libreria BCrypt; in alternativa PBKDF2 del JDK, senza dipendenze |
| 4 | Connection pool | `DataSource` configurato da `db.properties`, con il pool incluso in Tomcat; in alternativa HikariCP. Mai `DriverManager.getConnection` a ogni richiesta |
| 5 | Strumenti per la premialità dello SoW | JaCoCo (almeno 0.8.14, per Java 25) e continuous integration. Lo SoW nomina Travis: chiedere al docente se va bene GitHub Actions |

### 4.2 Da applicare come proposto
Usa la proposta e dillo nel riepilogo del lavoro.

| # | Tema | Proposta |
|---|---|---|
| 6 | Precisione di `Data_ora_iscrizione` | `DATETIME(6)`; l'SDD dice `DATETIME` (vedi `docs/database-schema.md`) |
| 7 | Posto liberato dall'eliminazione di un account studente | Promuovere il primo in lista, come per l'annullamento |
| 8 | Iscritti visibili all'Amministratore | Solo quelli dei propri eventi (`RF_GE_6`); la matrice di accesso dell'SDD dice tutti |
| 9 | `PersistenzaService` (SDD) e `AbstractPersistenza` (ODD) | Un solo punto di accesso: l'interfaccia `Persistenza` |

## 5. Regole di architettura
Three-tier chiusa, pattern MVC, controllo event-driven. Il giro è Servlet → Control → Persistenza → MySQL.

### 5.1 Layer
- **Interface Layer** (servlet e JSP): chiama solo i control e `Autenticazione`. Mai `Persistenza`.
- **Application Logic Layer** (control e `Autenticazione`): chiama solo l'interfaccia `Persistenza`. Mai JDBC, `HttpServletRequest` o `HttpSession`.
- **Storage Layer:** non dipende dai layer superiori. SQL e JDBC stanno solo in `PersistenzaMySQL`.

### 5.2 Unica eccezione nello stesso layer
GestioneAccount, GestioneEventi e GestioneIscrizioni usano Autenticazione per controllo accessi e hash.

### 5.3 Sessione
`HttpSession` vive solo nelle servlet: ne leggono l'ID dell'utente e lo passano al control come richiedente. Autenticazione non la vede mai.

### 5.4 Control e Persistenza
- **Control:** classi normali, senza interfacce. I metodi ricevono ID, non `Studente` o `Evento`: `iscrivi(int idRichiedente, int idEvento)`.
- **Autenticazione:** classe normale.
- **Persistenza:** un'interfaccia, realizzata da `PersistenzaMySQL` e, solo per i test, da `PersistenzaStub` in `src/test/java`. `promuoviPrimo` è un metodo `default`, così la logica è scritta una volta sola.
- **Cartelle:** `docs/architecture.md`, sez. 8. Non creare cartelle vuote.

## 6. Regole di business non negoziabili

### 6.1 Fuori ambito
Pagamenti, funzioni social, notifiche email, recupero password, app mobile nativa, integrazione con i sistemi d'Ateneo.

### 6.2 Account
- **Amministratore:** account predefiniti nel database, non registrabili da interfaccia.
- **Associazione:** nasce `IN_ATTESA` e non può fare login finché non è `ATTIVO`. Il rifiuto elimina l'account: non esiste lo stato `RIFIUTATO`.
- **Email:** formato valido e unica. Per lo studente e per il referente dominio `@studenti.unisa.it`. L'email dell'associazione può avere qualsiasi dominio.

### 6.3 Password
- Almeno 8 caratteri, con almeno una lettera e almeno una cifra. **I simboli sono ammessi** (`abcd123!` è valida).
- Si controlla in chiaro prima dell'hash.
- Solo hash non reversibile, calcolato da Autenticazione. Mai password in chiaro in database, log, risposte o repository.

### 6.4 Eventi
- **Campi obbligatori:** titolo, categoria, data e ora, luogo, capienza. La descrizione è opzionale.
- **Data e ora:** non nel passato, cioè `!dataOra.isBefore(adesso)`. **Uguale ad adesso è valido.**
- **Capienza:** intera, maggiore di 0.
- **Organizzatore:** uno solo, associazione XOR amministratore.
- **Modifica:** un evento pubblicato non si modifica. Si elimina, con le iscrizioni a cascata, e si ricrea.

### 6.5 Iscrizioni e lista d'attesa
- **Posti disponibili:** mai memorizzati, sempre `Capienza - iscrizioni CONFERMATA`.
- **Quando:** solo prima dell'inizio, cioè `dataOra.isAfter(adesso)`. All'ora esatta di inizio è già tardi. Vale per iscrizione, annullamento e uscita dalla lista.
- **Iscrizione:** lo studente non deve essere già iscritto o in lista. Posti liberi: `CONFERMATA`; esauriti: `IN_ATTESA`. Controllo e inserimento nella stessa transazione, con lock sull'evento.
- **Annullamento e uscita dalla lista:** la riga viene eliminata, non esiste lo stato `ANNULLATA`. Se era `CONFERMATA`, il primo in lista viene promosso nella stessa transazione.

### 6.6 Permessi ed esiti
- **Permessi:** ruolo e proprietà si verificano lato server a ogni richiesta, dentro il control tramite Autenticazione. Nascondere un pulsante non basta.
- **Iscritti e lista d'attesa:** li vede solo l'organizzatore dell'evento, anche se è un amministratore (`RF_GE_6`).
- **Esito:** ogni operazione restituisce successo o motivo dell'errore, e per i dati non validi l'elenco dei campi da correggere.

## 7. Convenzioni di codice

### 7.1 Validazione
Sta nell'Application Logic Layer. Quella in HTML o JavaScript è solo un aiuto per l'utente.

### 7.2 Data e ora
- L'ora corrente si legge da un `java.time.Clock` iniettato, mai da `LocalDateTime.now()` senza argomenti: senza, `TC_GE_1_06` non è riproducibile.
- In esercizio il fuso è `Europe/Rome`.
- Nelle query l'ora si passa come parametro, niente `NOW()`.

### 7.3 SQL e JSP
- SQL solo con `PreparedStatement`.
- Nelle JSP l'output passa da `<c:out>` o `fn:escapeXml`; niente scriptlet.
- Dopo ogni POST riuscito, redirect (Post/Redirect/Get).

### 7.4 Nomi e configurazione
- Nomi del dominio in italiano, come nei documenti (`Iscrizione`, `iscriviStudente`).
- Credenziali del database in `src/main/resources/db.properties`, escluso da Git. Il modello senza password è `db.properties.example`.

## 8. Testing
- Test di unità JUnit sui 4 UC specificati, con category partition. Ogni metodo di test riporta l'ID del caso (`TC_GE_2_03`).
- I test chiamano il control e usano `PersistenzaStub`, non MySQL e non Mockito.
- Se un test fallisce, correggi il codice. Non cambiare input o oracolo: se sembrano sbagliati, segnalalo.

## 9. Git
- Sviluppo pull-based: un feature branch per ogni attività, mai commit diretti su `main`, pull request con revisione di un altro membro.
- Commit piccoli, con l'ID del requisito o del caso di test quando c'è (`RF_GE_4: iscrizione con lista d'attesa`).

## 10. Ordine di implementazione
1. Schema, entity, `Persistenza` con `PersistenzaStub`, Autenticazione.
2. I 4 UC specificati con i loro test: `UC_GU_1`, `UC_GA_1`, `UC_GE_1`, `UC_GE_2`.
3. `PersistenzaMySQL`, poi servlet e JSP.
4. Gli altri requisiti a priorità Alta, poi quelli a priorità Media (`RF_GU_5`, `RF_GU_6`).

## 11. Comandi e modo di lavorare

### 11.1 Comandi
- `mvn test`: compila ed esegue i test.
- `mvn package`: esegue i test e crea `target/unisaevent.war`.

### 11.2 Modo di lavorare
1. Un caso d'uso alla volta.
2. Prima di scrivere codice, mostra un piano breve.
3. Alla fine esegui i test, riporta il risultato e spiega in modo semplice cosa hai fatto.