# UniSaEvent — Istruzioni per Claude Code

## Panoramica
Piattaforma web-based per centralizzare eventi dell'Università degli Studi di Salerno e delle associazioni studentesche e gestirne le iscrizioni (con lista d'attesa).

## Stack tecnologico (da SDD 0.4)
- Runtime/linguaggio: **Java 25**
- Application server: **Apache Tomcat 11.0**
- Database: **MySQL 8.0**
- Build tool / view engine / libreria hashing password / framework test: **DA CONFERMARE** dal team prima di aggiungere dipendenze (non inventare scelte definitive senza chiedere).
- Nota SoW (criteri di premialità, non ancora vincolati nell'SDD): build tool, CI (Travis), code review, tool testing avanzati (es. Mockito, Cobertura).

## Architettura: Three-Tier chiusa + Event-Driven
Regola ferrea: ogni layer comunica **solo** con il layer immediatamente inferiore.
- `Interface Layer` (oggetti boundary / pagine e controller HTTP) -> chiama solo `Application Logic Layer`.
- `Application Logic Layer` (oggetti control ed entity + validazioni) -> chiama solo `Storage Layer`.
- `Storage Layer` (persistenza transazionale su MySQL) -> nessuna dipendenza verso i layer superiori.

### Sottosistemi (versione `ALTERNATIVE` dell'SDD)
| Sottosistema | Layer | Responsabilità | RF coperti |
|---|---|---|---|
| `GestioneUtenteView` | Interface | Pagine registrazione, login, logout, modifica password e dati | `GU_1–6` |
| `GestioneEventiView` | Interface | Catalogo, dettaglio evento, form creazione, eliminazione evento (anche moderazione `GA_2`), iscrizioni studente, elenco iscritti e lista d'attesa per organizzatore | `GE_1–6`, `GA_2` |
| `AmministrazioneView` | Interface | Richieste associazioni, elenco eventi da moderare (rimanda al dettaglio in `GestioneEventiView`), eliminazione account | `GA_1`, `GA_3` |
| `Autenticazione` | Application Logic | Login, logout, gestione sessione, verifica permessi a ogni richiesta | `GU_3`, `GU_4` |
| `GestioneAccount` | Application Logic | Registrazione, modifica dati/password, validazione associazioni, eliminazione account | `GU_1, 2, 5, 6`, `GA_1`, `GA_3` |
| `GestioneEventi` | Application Logic | Creazione, consultazione con filtro categoria, eliminazione (anche da admin) | `GE_1–3`, `GA_2` |
| `GestioneIscrizioni` | Application Logic | Iscrizione, annullamento, lista d'attesa con promozione automatica FIFO, elenchi iscritti/iscrizioni | `GE_4–6` |
| `Persistenza` | Storage | Lettura/scrittura su MySQL 8.0 in transazione | Tutti (indirettamente) |

## File di riferimento dettagliati
Leggi solo il file necessario al task corrente:
- `docs/database-schema.md` — schema MySQL, dizionario dati e vincoli DB vs application logic.
- `docs/requirements-and-uc.md` — RF, RNF critici, matrice di accesso e i 4 UC specificati.
- `docs/ui-routes.md` — path navigazionali e rotte/campi dei mock-up.

## Regole di business NON negoziabili
- **Fuori ambito (non implementare):** pagamenti, funzioni social, notifiche email reali, recupero password, app mobile nativa, integrazione con sistemi d'Ateneo.
- **Eventi non modificabili:** un evento pubblicato non si modifica; si elimina (con le iscrizioni a cascata) e si ricrea.
- **Amministratore:** account predefiniti nel sistema, non registrabili da UI.
- **Associazioni:** dopo la registrazione restano `IN_ATTESA` e non possono fare login né creare eventi. Solo dopo approvazione (`ATTIVO`) possono operare. Il rifiuto **elimina** la riga (niente stato `RIFIUTATO`).
- **Validazione registrazione:**
    - Studente: email dominio `@studenti.unisa.it` e unica; password >= 8 caratteri alfanumerici (controllata **in chiaro** prima dell'hash).
    - Associazione: email associazione valida e unica; `email_referente` dominio `@studenti.unisa.it`; password >= 8 caratteri alfanumerici (in chiaro prima dell'hash).
- **Password:** salvare e confrontare esclusivamente hash non reversibile (`RNF_A_6`), mai in chiaro né in log/risposte.
- **Eventi:** titolo, categoria (da tabella `CATEGORIA`), `data_ora` (non nel passato), luogo, `capienza` (intero > 0), descrizione opzionale. Ogni evento ha esattamente un organizzatore (`ASSOCIAZIONE` XOR `AMMINISTRATORE`).
- **Posti e iscrizioni:**
    - **Non** memorizzare i posti disponibili: calcolarli come `capienza - COUNT(iscrizioni CONFERMATA)`.
    - Controllo capienza + inserimento `CONFERMATA`/`IN_ATTESA` **nella stessa transazione** (nessun overbooking con accessi concorrenti, `RNF_A_5` — priorità DG_5 su DG_1).
    - Iscrizione, annullamento e uscita dalla lista d'attesa consentiti solo prima dell'inizio dell'evento.
    - L'annullamento **elimina** la riga da `ISCRIZIONE` (niente stato `ANNULLATA` nel DB) e, se era `CONFERMATA`, promuove atomicamente il primo studente in `IN_ATTESA` (ordinato per `Data_ora_iscrizione` ASC).
- **Feedback e sicurezza:** ogni operazione restituisce un messaggio esplicito di successo o motivo di errore (`RNF_U_2`); controllo ruoli/proprietà lato server a ogni richiesta (`RNF_A_2`).
- **Priorità:** implementare prima i requisiti a priorità Alta (`GU_1–4`, `GA_1–3`, `GE_1–6`), poi Media (`GU_5–6`).

## Convenzioni di sviluppo e testing (SoW)
- Sviluppo **pull-based** su GitHub: lavorare sempre su feature branch, mai commit diretti su `main`.
- Scrivere metodi di business logic piccoli e disaccoppiati dalla View/Servlet per facilitare i unit test con **Category Partition** sui 4 UC specificati (`UC_GU_1`, `UC_GA_1`, `UC_GE_1`, `UC_GE_2`).
- Prevedere predisposizione pulita per l'ODD (2 design pattern da individuare/documentare).