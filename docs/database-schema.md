# Schema del database (MySQL)

Fonte: SDD 1.0, sez. 3.4. La versione di MySQL non è fissata nell'SDD; serve almeno la 8.0.16, perché le versioni precedenti accettano i `CHECK` ma non li applicano.

## 1. Scelte rispetto al RAD
- `CATEGORIA` è una tabella, non un enum.
- `ASSOCIAZIONE.Stato`: solo `IN_ATTESA`, `ATTIVO`. Il rifiuto elimina l'account.
- `ISCRIZIONE.Stato`: solo `CONFERMATA`, `IN_ATTESA`. L'annullamento elimina la riga.
- `UTENTE` è una generalizzazione totale ed esclusiva `(t, e)`.
- I posti disponibili non sono memorizzati.

## 2. Tabelle

### 2.1 UTENTE
| Colonna | Tipo | Vincoli |
|---|---|---|
| `ID_utente` | INT | PK, AUTO_INCREMENT |
| `Email` | VARCHAR(100) | NOT NULL, UNIQUE |
| `Password` | VARCHAR(255) | NOT NULL, solo hash |
| `Ruolo` | ENUM('STUDENTE','ASSOCIAZIONE','AMMINISTRATORE') | NOT NULL |

### 2.2 STUDENTE
| Colonna | Tipo | Vincoli |
|---|---|---|
| `ID_utente` | INT | PK, FK → `UTENTE(ID_utente)` ON DELETE CASCADE |
| `Nome` | VARCHAR(50) | NOT NULL |
| `Cognome` | VARCHAR(50) | NOT NULL |

### 2.3 ASSOCIAZIONE
| Colonna | Tipo | Vincoli |
|---|---|---|
| `ID_utente` | INT | PK, FK → `UTENTE(ID_utente)` ON DELETE CASCADE |
| `Nome` | VARCHAR(100) | NOT NULL |
| `Descrizione` | TEXT | NOT NULL |
| `Email_referente` | VARCHAR(100) | NOT NULL |
| `Stato` | ENUM('IN_ATTESA','ATTIVO') | NOT NULL, DEFAULT 'IN_ATTESA' |
| `Data_richiesta` | DATETIME | NOT NULL |

### 2.4 AMMINISTRATORE
| Colonna | Tipo | Vincoli |
|---|---|---|
| `ID_utente` | INT | PK, FK → `UTENTE(ID_utente)` |

Account predefiniti, inseriti dallo script iniziale con la password già in forma di hash. Non c'è un nome: l'applicazione mostra il testo fisso "Università di Salerno" **[proposta]**.

### 2.5 CATEGORIA
| Colonna | Tipo | Vincoli |
|---|---|---|
| `ID_categoria` | INT | PK, AUTO_INCREMENT |
| `Nome` | VARCHAR(50) | NOT NULL, UNIQUE |

Valori iniziali dai mock-up: Informatica, Cultura, Workshop, Sport.

### 2.6 EVENTO
| Colonna | Tipo | Vincoli |
|---|---|---|
| `ID_evento` | INT | PK, AUTO_INCREMENT |
| `Titolo` | VARCHAR(100) | NOT NULL |
| `Descrizione` | TEXT | NULL |
| `Data_ora` | DATETIME | NOT NULL |
| `Luogo` | VARCHAR(100) | NOT NULL |
| `Capienza` | INT | NOT NULL, CHECK (`Capienza > 0`) |
| `ID_categoria` | INT | NOT NULL, FK → `CATEGORIA(ID_categoria)` ON DELETE RESTRICT |
| `ID_associazione` | INT | NULL, FK → `ASSOCIAZIONE(ID_utente)` ON DELETE CASCADE |
| `ID_amministratore` | INT | NULL, FK → `AMMINISTRATORE(ID_utente)` |

Vincolo di tabella, un solo organizzatore: `CHECK ((ID_associazione IS NULL) <> (ID_amministratore IS NULL))`.

### 2.7 ISCRIZIONE
| Colonna | Tipo | Vincoli |
|---|---|---|
| `ID_studente` | INT | PK, FK → `STUDENTE(ID_utente)` ON DELETE CASCADE |
| `ID_evento` | INT | PK, FK → `EVENTO(ID_evento)` ON DELETE CASCADE |
| `Data_ora_iscrizione` | DATETIME | NOT NULL |
| `Stato` | ENUM('CONFERMATA','IN_ATTESA') | NOT NULL |

La chiave primaria è composta: `(ID_studente, ID_evento)`.

**[proposta]** Usare `DATETIME(6)` per `Data_ora_iscrizione`. `DATETIME` si ferma al secondo: due studenti che entrano in lista nello stesso secondo hanno la stessa data e l'ordine FIFO diventa casuale. Se si adotta, va aggiornato il dizionario dei dati dell'SDD.

## 3. Vincoli a carico dell'Application Logic Layer

### 3.1 Account
1. Login dell'associazione e creazione di eventi solo se `ASSOCIAZIONE.Stato = 'ATTIVO'`.
2. `UTENTE.Ruolo` coerente con la tabella figlia; le due righe si inseriscono nella stessa transazione.
3. Validazione di email e password prima dell'hash. Password: almeno 8 caratteri, almeno una lettera e una cifra, simboli ammessi.
4. Email normalizzata (senza spazi ai lati, minuscola) prima di confrontarla e salvarla. Se due registrazioni arrivano insieme, la violazione di `UNIQUE` va tradotta in "email già registrata" (flusso `6.b`), non in errore interno.
5. **[proposta]** Lunghezze massime delle colonne `VARCHAR`, anche per eventi: un testo più lungo dà `DATI_NON_VALIDI` sul campo, non un errore interno.

### 3.2 Eventi e iscrizioni
"Adesso" arriva da Java come parametro, non da `NOW()`.
1. Creazione: `Data_ora >= adesso`, con "adesso" troncato al minuto.
2. Iscrizione, annullamento e uscita dalla lista: solo se `Data_ora > adesso` (strettamente).
3. Posti disponibili = `Capienza - COUNT(Stato = 'CONFERMATA')`.
4. Capienza rispettata anche con iscrizioni contemporanee (vedi sez. 5).

## 4. Eliminazione di un account
- Rifiutare un'associazione (`RF_GA_1`) ed eliminare un account (`RF_GA_3`) sono sempre `DELETE FROM UTENTE`; la cascata fa il resto.
- Un `DELETE` sulla sola tabella `ASSOCIAZIONE` o `STUDENTE` lascia la riga in `UTENTE`: l'email resta occupata e l'associazione rifiutata non può ripresentare la richiesta, come invece prevede `UC_GA_1`.
- Gli account Amministratore non si eliminano da interfaccia.

## 5. Transazioni che toccano i posti

### 5.1 Regola del lock
Il lock serializza le operazioni sullo stesso evento. **Il `SELECT ... FOR UPDATE` deve essere la prima query della transazione.**

Con l'isolamento predefinito di MySQL (`REPEATABLE READ`) una lettura normale fatta prima, per esempio il controllo del ruolo, fissa una fotografia dei dati e il conteggio successivo non vede le iscrizioni appena confermate dagli altri: la capienza viene superata nonostante il lock. Quindi controlla i permessi prima di aprire la transazione, oppure usa `READ COMMITTED`.

### 5.2 Iscrizione
1. `SELECT ... FROM EVENTO WHERE ID_evento = ? FOR UPDATE`. Nessuna riga: evento inesistente.
2. `Data_ora <= adesso`, evento già iniziato: errore `4.c`.
3. Esiste già una riga per studente ed evento: errore `4.a`.
4. Conta le `CONFERMATA`. Se sono meno di `Capienza` inserisci `CONFERMATA`, altrimenti `IN_ATTESA`. La data d'iscrizione si prende qui, dopo il lock.
5. Commit. Qualsiasi errore: rollback ed errore `5.a`.

### 5.3 Annullamento o uscita dalla lista
1. Lock sull'evento, come sopra.
2. Verifica che l'evento non sia iniziato e che l'iscrizione esista.
3. Elimina la riga.
4. Se era `CONFERMATA`, porta a `CONFERMATA` la prima `IN_ATTESA` per `Data_ora_iscrizione` crescente.
5. Commit.

### 5.4 Eliminazione di un account studente **[proposta]**
La cascata cancella le iscrizioni ma non promuove nessuno, mentre `RF_GE_6` chiede la promozione ogni volta che si libera un posto.
1. `SELECT ... FOR UPDATE` sulla riga di `STUDENTE`, così non può iscriversi nel frattempo.
2. Sempre con `FOR UPDATE`, gli eventi non ancora iniziati in cui è `CONFERMATA`, in ordine di `ID_evento`.
3. `DELETE FROM UTENTE`.
4. Per ciascuno di quegli eventi, promuovi il primo in lista.
5. Commit. In caso di deadlock MySQL annulla una delle transazioni: l'operazione si ripete da capo, al massimo 3 tentativi, dentro `PersistenzaMySQL.eseguiInTransazione`.

La promozione è il metodo `default` `promuoviPrimo` di `Persistenza`, così GestioneAccount e GestioneIscrizioni la usano senza dipendere l'uno dall'altro.