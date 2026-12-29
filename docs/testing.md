# Test di unità

Fonti: Test Plan 1.0, Test Case Specification 1.0. In caso di differenze valgono i documenti: aggiorna questo file.

## 1. Impostazione

### 1.1 Approccio
- **Livello:** unità, black-box, category partition. Quattro casi d'uso, 55 casi di test.
- **Unità sotto test:** il metodo della Facade.
- **Driver:** classe JUnit.
- **Stub:** `PersistenzaStub` al posto di MySQL. Autenticazione è quella reale e legge i ruoli dallo stub.

### 1.2 Fuori dal piano
Pagine e servlet, integrazione, sistema, prestazioni, iscrizioni contemporanee (`RNF_A_5`), lunghezze massime dei campi. Se servono altri test, proponili senza inserirli tra i `TC_`.

### 1.3 Riepilogo
| UC | Casi | Classe di test **[proposta]** | Responsabile |
|---|---|---|---|
| `UC_GA_1` | 9 | `AccettareAssociazioneTest` | AL |
| `UC_GE_1` | 17 | `CreazioneEventoTest` | AB |
| `UC_GE_2` | 8 | `IscrizioneEventoTest` | MS |
| `UC_GU_1` | 21 | `RegistrazioneTest` | GL |

## 2. Regole per scrivere i test

### 2.1 Struttura
1. Un metodo per caso, con l'ID nel nome: `TC_GE_2_03_postiEsauriti_listaAttesa()`.
2. Ogni test prepara da solo il proprio stato. Nessuna dipendenza e nessun ordine.
3. Si verificano due cose: l'esito restituito e ciò che lo stub contiene dopo la chiamata. Nei casi di errore, che i dati siano invariati.

### 2.2 Data e ora
`Clock` fisso (`Clock.fixed`): "adesso", "domani" e "ieri" si calcolano da lì.

### 2.3 PersistenzaStub
- Parte con le categorie Informatica (1), Cultura (2), Workshop (3), Sport (4).
- Permette di caricare lo stato iniziale e di leggere i dati salvati.
- Può far fallire a comando salvataggio, aggiornamento o eliminazione.

### 2.4 Oracoli e codici di `Esito`
Corrispondenze meno ovvie; l'elenco completo è in `docs/architecture.md`, sez. 5.5.

| Casi | Codice |
|---|---|
| `TC_GA_1_05` | `DATI_NON_VALIDI`, campo `idAssociazione` |
| `TC_GA_1_06` | `NON_TROVATO` |
| `TC_GE_2_06`, `TC_GE_2_07` | `GIA_ISCRITTO`, con due messaggi diversi |

### 2.5 Casi falliti
Un caso fallito si registra nel Test Incident Report con ID, versione del codice, risultato atteso e osservato. Dopo una correzione si rieseguono tutti i casi.

## 3. TCS_GA_1: approvazione e rifiuto di un'associazione

### 3.1 Dati
- **Amministratore:** ID 1. È il richiedente, salvo dove indicato.
- **Studente:** ID 3, `mario.rossi@studenti.unisa.it`.
- **Associazione ID 5:**
    - nome "LiberoCollettivo", email `liberocollettivo.unisa@gmail.com`;
    - descrizione "Collettivo studentesco che organizza incontri e dibattiti";
    - referente `g.bianchi4@studenti.unisa.it`;
    - `IN_ATTESA`, richiesta del 15/12/2026 10:00.
- **Altre associazioni:** ID 6 "UniFuturo" e ID 7 "CoScienze", `IN_ATTESA`.

### 3.2 Casi
| ID | Operazione | Stato iniziale | Atteso |
|---|---|---|---|
| `TC_GA_1_01` | Approva 5 | in attesa: 5 | Successo; 5 `ATTIVO`; nessuna in attesa |
| `TC_GA_1_02` | Approva 5 | in attesa: 5, 6, 7 | Successo; 5 `ATTIVO`; in attesa 6, 7 |
| `TC_GA_1_03` | Rifiuta 5 | in attesa: 5 | Successo; 5 eliminata; nessuna in attesa |
| `TC_GA_1_04` | Rifiuta 5 | in attesa: 5, 6, 7 | Successo; 5 eliminata; in attesa 6, 7 |
| `TC_GA_1_05` | Approva 0 | in attesa: 5 | Errore: identificativo non valido; nulla cambia |
| `TC_GA_1_06` | Approva 99 | in attesa: 5; 99 non esiste | Errore: richiesta inesistente; nulla cambia |
| `TC_GA_1_07` | Approva 5 | 5 già `ATTIVO`; in attesa: 6 | Errore: già attivo; 5 `ATTIVO`, 6 `IN_ATTESA` |
| `TC_GA_1_08` | Approva 5, richiedente studente 3 | in attesa: 5 | Errore: accesso negato; 5 `IN_ATTESA` |
| `TC_GA_1_09` | Approva 5 | in attesa: 5; errore simulato all'aggiornamento | Errore `6.a`: errore interno; 5 `IN_ATTESA` |

## 4. TCS_GE_1: creazione di un evento

### 4.1 Dati
- **Associazione:** ID 10 "CoScienze", `ATTIVO`.
- **Amministratore:** ID 1.
- **Studente:** ID 20 "Mario Rossi".

### 4.2 Input base
Ogni caso indica solo cosa cambia rispetto a questi valori.

| Campo | Valore |
|---|---|
| Organizzatore | 10 |
| Titolo | "Torneo di scacchi" |
| Data e ora | domani alle 18:00 |
| Descrizione | "Torneo aperto a tutti gli studenti" |
| Luogo | "Aula 12" |
| Capienza | 20 |
| Categoria | "Cultura", passata come ID (`"2"`); "non selezionata" è la stringa vuota |

### 4.3 Casi
| ID | Variazione | Atteso |
|---|---|---|
| `TC_GE_1_01` | capienza 1 | Creato, visibile tra gli eventi pubblicati, organizzatore 10 |
| `TC_GE_1_02` | nessuna | Creato, capienza 20 |
| `TC_GE_1_03` | organizzatore 1, capienza 1 | Creato, organizzatore amministratore 1 |
| `TC_GE_1_04` | organizzatore 1 | Creato, organizzatore amministratore 1, capienza 20 |
| `TC_GE_1_05` | descrizione vuota | Creato, senza descrizione |
| `TC_GE_1_06` | data e ora = adesso | Creato |
| `TC_GE_1_07` | titolo vuoto | Errore, campo titolo |
| `TC_GE_1_08` | data e ora mancanti | Errore, campo data e ora |
| `TC_GE_1_09` | ieri alle 18:00 | Errore, campo data e ora |
| `TC_GE_1_10` | luogo vuoto | Errore, campo luogo |
| `TC_GE_1_11` | capienza vuota | Errore, campo capienza |
| `TC_GE_1_12` | capienza `abc` | Errore, campo capienza |
| `TC_GE_1_13` | capienza 0 | Errore, campo capienza |
| `TC_GE_1_14` | capienza -5 | Errore, campo capienza |
| `TC_GE_1_15` | categoria non selezionata | Errore, campo categoria |
| `TC_GE_1_16` | organizzatore studente 20 | Errore: accesso negato |
| `TC_GE_1_17` | errore simulato al salvataggio | Errore interno con invito a riprovare |

Da 07 a 17 nello stub non c'è nessun evento.

## 5. TCS_GE_2: iscrizione a un evento

### 5.1 Dati
L'input è sempre studente 1, evento 10.
- **Studente:** ID 1 "Andrea Verdi", `andrea.verdi@studenti.unisa.it`.
- **Evento:** ID 10 "Workshop Java", categoria "Workshop", luogo "Aula P3", capienza 5, data e ora = adesso + 1 giorno.

### 5.2 Iscrizioni precaricate
- Hanno date anteriori al `Clock` fisso.
- Nel caso 04 lo studente 2 è in lista da 2 minuti e lo studente 3 da 1 minuto, altrimenti l'ordine atteso [2, 3, 1] non è garantito.
- Gli altri confermati hanno ID da 4 in su.

### 5.3 Casi
| ID | Stato iniziale | Atteso |
|---|---|---|
| `TC_GE_2_01` | 2 confermati | `CONFERMATA`; 3 confermati, 2 posti disponibili |
| `TC_GE_2_02` | 4 confermati | `CONFERMATA`; 5 confermati, 0 posti disponibili |
| `TC_GE_2_03` | 5 confermati, lista vuota | `IN_ATTESA`; lista [1]; 5 confermati |
| `TC_GE_2_04` | 5 confermati, in lista 2 e 3 | `IN_ATTESA`; lista [2, 3, 1] per data d'iscrizione; 5 confermati |
| `TC_GE_2_05` | 2 confermati; evento iniziato da 1 ora | Errore `4.c`; nessuna iscrizione salvata |
| `TC_GE_2_06` | 2 confermati, tra cui lo studente 1 | Errore `4.a`: già iscritto; dati invariati |
| `TC_GE_2_07` | 5 confermati; studente 1 in lista | Errore `4.a`: già in lista; dati invariati |
| `TC_GE_2_08` | 2 confermati; errore simulato al salvataggio | Errore `5.a`; nessuna iscrizione; 2 confermati |

## 6. TCS_GU_1: registrazione

### 6.1 Input base
Ogni caso parte da una delle due colonne e indica solo cosa cambia.

| Campo | Studente | Associazione |
|---|---|---|
| Nome | "Mario" | "LiberoCollettivo" |
| Cognome | "Rossi" | – |
| Email | `mario.rossi@studenti.unisa.it` | `liberocollettivo@studenti.unisa.it` |
| Password | `abcd1234` | `abcd1234` |
| Descrizione | – | "Collettivo studentesco che organizza incontri" |
| Email del referente | – | `g.bianchi@studenti.unisa.it` |

### 6.2 Stato iniziale
Nessun account con l'email usata, salvo il caso 21.

### 6.3 Casi
| ID | Base | Variazione | Atteso |
|---|---|---|---|
| `TC_GU_1_01` | Studente | nessuna | Creato e attivo |
| `TC_GU_1_02` | Studente | password `abcdef123456` | Creato e attivo |
| `TC_GU_1_03` | Associazione | nessuna | Creato, `IN_ATTESA` |
| `TC_GU_1_04` | Associazione | password `abcdef123456` | Creato, `IN_ATTESA` |
| `TC_GU_1_05` | Associazione | email `liberocollettivo@gmail.com` | Creato, `IN_ATTESA` |
| `TC_GU_1_06` | Associazione | email `liberocollettivo@gmail.com`, password `abcdef123456` | Creato, `IN_ATTESA` |
| `TC_GU_1_07` | Studente | password `abcd123!` | Creato e attivo |
| `TC_GU_1_08` | Studente | nome vuoto | Errore `6.a`, campo nome |
| `TC_GU_1_09` | Studente | cognome vuoto | Errore `6.a`, campo cognome |
| `TC_GU_1_10` | Studente | email vuota | Errore `6.a`, campo email |
| `TC_GU_1_11` | Studente | email `mario.rossistudenti.unisa.it` | Errore `6.a`, campo email |
| `TC_GU_1_12` | Studente | email `mario.rossi@gmail.com` | Errore `6.a`, campo email |
| `TC_GU_1_13` | Studente | password vuota | Errore `6.a`, campo password |
| `TC_GU_1_14` | Studente | password `abc1234` | Errore `6.a`, campo password |
| `TC_GU_1_15` | Studente | password `12345678` | Errore `6.a`, campo password |
| `TC_GU_1_16` | Studente | password `abcdefgh` | Errore `6.a`, campo password |
| `TC_GU_1_17` | Associazione | descrizione vuota | Errore `6.a`, campo descrizione |
| `TC_GU_1_18` | Associazione | referente vuoto | Errore `6.a`, campo email del referente |
| `TC_GU_1_19` | Associazione | referente `g.bianchistudenti.unisa.it` | Errore `6.a`, campo email del referente |
| `TC_GU_1_20` | Associazione | referente `g.bianchi@gmail.com` | Errore `6.a`, campo email del referente |
| `TC_GU_1_21` | Studente | email già registrata | Errore `6.b`: email in uso, proposta di login |

Da 01 a 07 la password salvata è diversa da quella inserita. Da 08 a 21 nessun nuovo account salvato.