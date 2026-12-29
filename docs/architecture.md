# Architettura, sottosistemi e design pattern

Fonti: SDD 1.0 (sez. 3 e 4), ODD 1.0. Le parti marcate **[proposta]** non sono nei documenti: servono a chiudere un vuoto e il team può cambiarle. Le parti marcate **[deciso]** non sono nei documenti, ma sono state approvate il 29/12/2026: il codice le segue.

## 1. Sottosistemi

### 1.1 Interface Layer
| Sottosistema | Responsabilità | Requisiti |
|---|---|---|
| `GestioneUtenteView` | Registrazione, login, logout, profilo | `RF_GU_1`–`6` |
| `GestioneEventiView` | Catalogo e filtro, dettaglio evento con comando di eliminazione, form di creazione, "Le mie iscrizioni", iscritti e lista d'attesa | `RF_GE_1`–`6`, `RF_GA_2` |
| `AmministrazioneView` | Richieste associazioni, account, elenco eventi da moderare (rimanda al dettaglio), accesso alla creazione di eventi istituzionali | `RF_GA_1`–`3`, `RF_GE_1` |

### 1.2 Application Logic Layer
| Sottosistema | Responsabilità | Requisiti |
|---|---|---|
| `Autenticazione` | Login, logout, sessione (vedi sez. 4), ruolo e permessi a ogni richiesta, stato `ATTIVO` delle associazioni, hash delle password | `RF_GU_3`, `RF_GU_4`, `RNF_A_2`, `RNF_A_6` |
| `GestioneAccount` | Registrazione, modifica dati e password, approvazione e rifiuto, eliminazione account | `RF_GU_1`, `2`, `5`, `6`, `RF_GA_1`, `RF_GA_3` |
| `GestioneEventi` | Creazione, catalogo, dettaglio, eventi organizzati, eliminazione | `RF_GE_1`–`3`, `RF_GA_2` |
| `GestioneIscrizioni` | Iscrizione, annullamento, lista d'attesa con promozione, elenchi | `RF_GE_4`–`6`, `RNF_A_5` |

### 1.3 Storage Layer
| Sottosistema | Responsabilità | Requisiti |
|---|---|---|
| `Persistenza` | Utenti, categorie, eventi, iscrizioni su MySQL tramite JDBC, transazioni | tutti, indirettamente |

## 2. Dipendenze ammesse
Dal Component Diagram dell'SDD.

| Da | A |
|---|---|
| `GestioneUtenteView` | `Autenticazione`, `GestioneAccount` |
| `AmministrazioneView` | `GestioneAccount`, `GestioneEventi` |
| `GestioneEventiView` | `GestioneEventi`, `GestioneIscrizioni` |
| `GestioneAccount`, `GestioneEventi`, `GestioneIscrizioni` | `Autenticazione` (stesso layer, controllo accessi), `Persistenza` |
| `Autenticazione` | `Persistenza` |

Qualsiasi altra dipendenza va discussa prima, perché cambierebbe il Component Diagram.

Il package `entity` non è un sottosistema: lo usano tutti i layer (vedi sez. 8).

## 3. Servizi

### 3.1 Servizi per interfaccia (SDD, sez. 4)

#### AutenticazioneService
- login
- logout (realizzato nella servlet, vedi sez. 4)
- verifica sessione e permessi
- cifratura e verifica password

#### GestioneAccountService
- registrazione studente
- registrazione associazione
- modifica password
- modifica dati account
- visualizzazione richieste associazioni
- approva associazione
- rifiuta associazione
- visualizzazione ed eliminazione account
- lettura del proprio profilo, `getProfilo` **[deciso]**: serve a `/profilo`. **Da aggiungere nell'SDD, sez. 4.**

#### GestioneEventiService
- creazione evento
- catalogo con filtro
- dettaglio evento
- eventi organizzati
- eliminazione evento
- elenco delle categorie **[deciso]**: serve al filtro e al form di creazione, e la View non può chiederlo a Persistenza. **Da aggiungere nell'SDD, sez. 4.**

#### GestioneIscrizioniService
- iscrizione
- proprie iscrizioni
- annullamento o uscita dalla lista
- iscritti e lista d'attesa

### 3.2 Firme dei metodi
L'ODD fissa solo i metodi di `GestioneIscrizioniService`:

```java
iscriviStudente(Studente s, Evento e)
annullaIscrizione(Studente s, Evento e)
getIscrizioniStudente(Studente s)   // List
getIscrittiEvento(Evento e)         // List: manca il richiedente, vedi 3.3
```

Gli altri nomi si fissano in fase di implementazione (TP, sez. 6). **[deciso]** Le firme complete sono nelle quattro interfacce `*Service` del codice: usa quei nomi ovunque. `iscriviStudente` e `annullaIscrizione` restituiscono `Esito`; da verificare che l'ODD non indichi un altro tipo.

### 3.3 Chi fa la richiesta **[deciso]**
Ogni metodo riservato deve sapere chi lo chiama, altrimenti la Facade non può controllare i permessi.
- **`iscriviStudente`, `annullaIscrizione`, `getIscrizioniStudente`:** lo `Studente s` è anche il richiedente. La servlet lo costruisce con l'ID in sessione, mai con un ID arrivato dal form o dall'URL.
- **`getIscrittiEvento`:** diventa `getIscrittiEvento(int idRichiedente, Evento e)`. Con la firma dell'ODD non si può verificare che l'evento sia del richiedente. **Da aggiornare nell'ODD.**
- **Tutti gli altri metodi riservati:** `int idRichiedente` come primo parametro.
- **Senza richiedente:** registrazione, login, catalogo, dettaglio, elenco delle categorie. La Facade non può quindi sapere se chi si registra o fa login è già autenticato: lo controlla la servlet, con un redirect.

## 4. Sessione **[proposta]**
L'SDD assegna la sessione ad Autenticazione, ma l'Application Logic Layer non conosce `HttpSession` e solo `GestioneUtenteView` dipende da Autenticazione.

### 4.1 Divisione dei compiti
| Chi | Cosa fa |
|---|---|
| `AutenticazioneService.login` | Verifica credenziali e stato `ATTIVO`; restituisce un `EsitoLogin` con l'esito e, se positivo, ID, ruolo e nome dell'utente |
| Servlet di login | Salva ID, ruolo e nome in `HttpSession` e chiama `request.changeSessionId()` |
| Servlet di logout | Chiama `session.invalidate()` |
| Tutte le altre servlet | Leggono l'ID e lo passano alla Facade. Se manca e la pagina è riservata, redirect a `/login` |
| Facade, tramite Autenticazione | Rilegge ruolo e stato da Persistenza a partire dall'ID e decide |

### 4.2 Regole
- Ruolo e nome in sessione servono solo al menu della pagina, mai a concedere un permesso.
- Gli attributi di sessione si leggono e scrivono in una sola classe, `view.comune.SessioneUtente`.
- Se l'account è stato eliminato mentre la sessione è aperta, la Facade non trova l'utente e risponde accesso negato.
- **[deciso]** Il login risponde `ACCOUNT_IN_VALUTAZIONE` solo se la password è corretta, per non rivelare quali account esistono.
- Autenticazione non conserva sessioni, quindi non ha un metodo `logout`. **Da precisare nell'SDD, sez. 4.**

## 5. Pattern Facade
Collocato tra Interface Layer e Application Logic Layer.

### 5.1 Ruoli
- Le View dipendono dall'interfaccia `XService`; `XFacade` la implementa: `AutenticazioneFacade`, `GestioneAccountFacade`, `GestioneEventiFacade`, `GestioneIscrizioniFacade`.
- La Facade delega alle classi interne del sottosistema.
- Le View non usano mai i control. Usano le entity solo come parametri e come dati da mostrare, perché compaiono nelle firme dell'ODD.

### 5.2 Classi interne
**Control**, dal RAD:

| UC | Control | Sottosistema |
|---|---|---|
| `UC_GU_1` | `RegistrazioneControl` | GestioneAccount |
| `UC_GA_1` | `ValidazioneAssociazioneControl` | GestioneAccount |
| `UC_GE_1` | `CreaNuovoEventoControl` | GestioneEventi |
| `UC_GE_2` | `IscrizioneEventoControl` (`verificaDataECapienza`, `registraOInCoda`, `promuoviListaAttesa`) | GestioneIscrizioni |

I nomi dei control per login, profilo, eliminazioni e annullamento si scelgono quando si implementano.

**Entity:** `UtenteRegistrato` (astratta) con `Studente`, `Associazione`, `Amministratore`; `Evento`; `Iscrizione`; `Categoria`.

**Regole sulle entity [deciso]:**
- **Setter:** solo per i campi modificabili, cioè `passwordHash`, nome e cognome dello studente, descrizione e stato dell'associazione, stato dell'iscrizione.
- **Solo ID:** `Studente` ed `Evento` hanno un costruttore con il solo ID, per quando valgono come identificativi (sez. 5.3).
- **Organizzatore:** `Evento` ha un solo riferimento `organizzatore`, che non può essere uno studente. Così associazione XOR amministratore è garantito.
- **Nome dell'amministratore:** non è nel database. Nel menu e nel catalogo si mostra il testo fisso "Università di Salerno".
- **`EventoConPosti`:** evento con numero di confermati e in attesa. È un dato di lettura per catalogo e dettaglio, non un'entity.
- **`passwordHash`:** escluso da `toString()` e mai usato nelle JSP.

### 5.3 Ordine dei controlli in ogni metodo
1. Permessi, tramite Autenticazione, prima di aprire la transazione. Il ruolo si rilegge da Persistenza, non ci si fida del ruolo dentro l'oggetto ricevuto.
2. Validazione degli input.
3. Regole di dominio e scrittura, in transazione.
4. Esito.

Gli oggetti `Studente` ed `Evento` ricevuti valgono come identificativi: data, capienza e stato si rileggono dal database, dentro la transazione.

### 5.4 Input grezzi **[deciso]**
I casi di test passano alla Facade valori come capienza `abc` o vuota, data mancante, categoria non selezionata. I metodi di creazione e registrazione ricevono quindi un oggetto dati con i valori così come arrivano dal form. La conversione avviene nella validazione, non nella servlet. Sono record: `DatiRegistrazioneStudente`, `DatiRegistrazioneAssociazione`, `DatiModificaPassword`, `DatiModificaStudente`, `DatiEvento`. Quelli con una password la escludono da `toString()`.
- **Capienza:** `String`.
- **Categoria:** sempre l'**ID** (`String`, il `value` della tendina), mai il nome. Vuota, non numerica o inesistente: `DATI_NON_VALIDI` sul campo categoria.
- **Data e ora:** due `String` separate, come nel form, ma l'errore è sempre sul campo `dataOra`. L'ora del form arriva al minuto, quindi per la creazione "adesso" si tronca al minuto (`truncatedTo(ChronoUnit.MINUTES)`). Altrimenti chi sceglie il minuto corrente viene rifiutato per pochi secondi.

### 5.5 Esito **[deciso]**
Gli oracoli della TCS richiedono di distinguere i tipi di errore e di sapere quali campi sono sbagliati.

#### Operazioni di modifica
```java
public record Esito(Codice codice, String messaggio, List<String> campiNonValidi) { }
```

Codici:
- **Successo:** `SUCCESSO`, `ISCRIZIONE_CONFERMATA`, `IN_LISTA_ATTESA`.
- **Dati:** `DATI_NON_VALIDI`, `EMAIL_GIA_REGISTRATA`, `NON_TROVATO`.
- **Accesso:** `ACCESSO_NEGATO`, `CREDENZIALI_NON_VALIDE`, `ACCOUNT_IN_VALUTAZIONE`.
- **Stato:** `GIA_ATTIVO`, `GIA_ISCRITTO`, `EVENTO_INIZIATO`.
- **Sistema:** `ERRORE_INTERNO`.

Un errore di persistenza (`PersistenzaException`) diventa `ERRORE_INTERNO` nella Facade; l'eccezione va nel log e non arriva alla pagina. Fa eccezione la sottoclasse `EmailDuplicataException`, che diventa `EMAIL_GIA_REGISTRATA`.

**Nomi ammessi in `campiNonValidi`:** `nome`, `cognome`, `email`, `password`, `descrizione`, `emailReferente`, `titolo`, `dataOra`, `luogo`, `capienza`, `categoria`, `idAssociazione`, `passwordAttuale`, `nuovaPassword`.

**Casi particolari:**

| Caso | Codice |
|---|---|
| Identificativo di associazione non valido (per esempio 0) | `DATI_NON_VALIDI` su `idAssociazione` |
| Testo più lungo della colonna | `DATI_NON_VALIDI` sul campo |
| Password attuale errata nella modifica password | `DATI_NON_VALIDI` su `passwordAttuale` |
| Approvazione o rifiuto dell'ID di uno studente | `NON_TROVATO` |
| Rifiuto di un'associazione già attiva | `GIA_ATTIVO`, nessuna modifica |
| Studente già iscritto o già in lista | `GIA_ISCRITTO`, con due messaggi diversi |
| Annullamento di un'iscrizione inesistente | `NON_TROVATO` |
| Eliminazione di un account amministratore | `ACCESSO_NEGATO` |

#### Operazioni di lettura
Restituiscono i dati richiesti, non un `Esito`. Se il richiedente non ha i permessi lanciano `AccessoNegatoException`, se l'elemento non esiste `NonTrovatoException`: la servlet le traduce in 403 e 404. Sono eccezioni unchecked; se si verificano in un'operazione di modifica, la Facade le converte in `ACCESSO_NEGATO` e `NON_TROVATO`.

## 6. Pattern Bridge
Collocato in Persistenza.

### 6.1 Ruoli
| Ruolo | Classe |
|---|---|
| Abstraction | `AbstractPersistenza`, con `protected PersistenzaImplementor imp` |
| RefinedAbstraction | `PersistenzaAccount`, `PersistenzaEventi`, `PersistenzaIscrizioni` |
| Implementor | `PersistenzaImplementor`: salvataggio, lettura, aggiornamento ed eliminazione di utenti, eventi, categorie, iscrizioni |
| ConcreteImplementor | `PersistenzaMySQL` (JDBC), `PersistenzaStub` (in memoria) |

- I sottosistemi applicativi usano le RefinedAbstraction e non sanno quale implementazione è attiva.
- `PersistenzaStub` serve per i test e per sviluppare senza database. Deve poter simulare un errore di scrittura su richiesta.

### 6.2 Firme di PersistenzaImplementor **[deciso]**
```java
// Infrastruttura
<T> T eseguiInTransazione(Supplier<T> operazione);
void verificaDisponibilita();                             // UC_BC_1

// Utenti
int inserisciUtente(UtenteRegistrato u);                  // ID generato; EmailDuplicataException
Optional<UtenteRegistrato> leggiUtente(int idUtente);
Optional<UtenteRegistrato> leggiUtentePerAggiornamento(int idUtente);          // FOR UPDATE
Optional<UtenteRegistrato> leggiUtentePerEmail(String email);
List<UtenteRegistrato> leggiStudentiEAssociazioni();
List<Associazione> leggiAssociazioni(StatoAssociazione stato);
boolean aggiornaUtente(UtenteRegistrato u);
boolean eliminaUtente(int idUtente);                      // DELETE su UTENTE

// Categorie
List<Categoria> leggiCategorie();
Optional<Categoria> leggiCategoria(int idCategoria);

// Eventi
int inserisciEvento(Evento e);
Optional<Evento> leggiEventoPerAggiornamento(int idEvento);                    // FOR UPDATE
Optional<EventoConPosti> leggiEvento(int idEvento);
List<EventoConPosti> leggiEventi(Integer idCategoria);    // null = tutte
List<EventoConPosti> leggiEventiOrganizzati(int idOrganizzatore);
List<Evento> leggiEventiConfermatiPerAggiornamento(int idStudente, LocalDateTime adesso);
boolean eliminaEvento(int idEvento);

// Iscrizioni
void inserisciIscrizione(Iscrizione i);
Optional<Iscrizione> leggiIscrizione(int idStudente, int idEvento);
int contaIscrizioni(int idEvento, StatoIscrizione stato);
Optional<Iscrizione> leggiPrimaInAttesa(int idEvento);
List<Iscrizione> leggiIscrizioniStudente(int idStudente);
List<Iscrizione> leggiIscrizioniEvento(int idEvento);
boolean aggiornaStatoIscrizione(int idStudente, int idEvento, StatoIscrizione stato);
boolean eliminaIscrizione(int idStudente, int idEvento);
```

- I `boolean` indicano se la riga esisteva.
- Gli errori sono `PersistenzaException`, unchecked.
- Mancano la scrittura delle categorie e l'aggiornamento degli eventi, perché nessun requisito li usa.
- `promuoviPrimoInLista(int idEvento)` sta in `PersistenzaIscrizioni`, non nell'implementor.
- Solo `PersistenzaStub` ha in più il caricamento dello stato iniziale con ID scelti e la simulazione degli errori.

### 6.3 Transazioni **[proposta]**
L'SDD le assegna a Persistenza, ma l'ODD non le elenca.
- `PersistenzaImplementor` offre un'operazione del tipo `eseguiInTransazione(...)`: commit alla fine, rollback su qualsiasi eccezione.
- Lo stub la realizza ripristinando lo stato precedente.
- Una transazione aperta dentro un'altra si unisce a quella esistente.
- **[deciso]** In caso di deadlock è `PersistenzaMySQL.eseguiInTransazione` a ripetere l'operazione da capo, al massimo 3 tentativi. L'operazione non deve quindi avere effetti fuori dal database.

### 6.4 Una sola connessione per transazione **[proposta]**
- `PersistenzaAccount`, `PersistenzaEventi` e `PersistenzaIscrizioni` ricevono la **stessa istanza** di `PersistenzaImplementor`.
- `PersistenzaMySQL` tiene la connessione della transazione in un `ThreadLocal<Connection>` e tutte le sue operazioni usano quella; nel `finally` la restituisce al pool e chiama `remove()`.
- Una seconda connessione non vedrebbe le modifiche non ancora confermate e resterebbe bloccata dal lock della prima.
- Fuori da una transazione ogni operazione prende una connessione dal pool e la chiude (`try-with-resources`).

### 6.5 Connection pool **[proposta]**
- `PersistenzaMySQL` riceve un `DataSource` nel costruttore.
- Con JNDI il driver MySQL va in `$CATALINA_HOME/lib` e la risorsa con le credenziali in `conf/context.xml` di Tomcat, fuori dal repository.
- `maxTotal` e `maxWaitMillis` si impostano esplicitamente, con un'attesa sotto i 5 secondi (`RNF_P_1`).

## 7. Avvio, spegnimento, guasti

### 7.1 Condizioni limite (SDD, sez. 3.7)
- **`UC_BC_1`, avvio:** verificare che il database sia raggiungibile e integro; in caso contrario l'applicazione non parte e l'errore è nel log.
- **`UC_BC_2`, spegnimento:** completare richieste e transazioni in corso, poi chiudere le connessioni.
- **`UC_BC_3`, fallimento:** le operazioni non completate vengono annullate (rollback) e l'errore registrato.
- **`UC_BC_4`, dati non accessibili:** ogni richiesta riceve una pagina di errore comprensibile, mai uno stack trace.

### 7.2 Creazione degli oggetti **[proposta]**
Un `ServletContextListener` crea implementor, astrazioni e Facade e le mette nel `ServletContext`. È l'unico punto dell'Interface Layer che può nominare classi concrete degli altri layer.

## 8. Package **[deciso]**
`entity` sta fuori da `logic`: altrimenti `persistenza` dipenderebbe da un layer superiore.

```
it.unisa.unisaevent
├── entity        entity, enum, EventoConPosti
├── view          gestioneutente, gestioneeventi, amministrazione, comune (SessioneUtente)
├── logic         autenticazione, gestioneaccount, gestioneeventi, gestioneiscrizioni,
│                 comune (Esito, Codice, AccessoNegatoException, NonTrovatoException)
├── persistenza   Bridge, eccezioni, mysql, stub
└── config        listener di avvio
```