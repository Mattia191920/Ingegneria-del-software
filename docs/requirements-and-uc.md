# Requisiti, matrice di accesso e casi d'uso

Fonti: RAD 1.0, SDD 1.0 (sez. 3.5).

## 1. Requisiti funzionali

### 1.1 GU, Gestione Utente
| ID | Requisito | Priorità |
|---|---|---|
| `RF_GU_1` | Registrazione studente | Alta |
| `RF_GU_2` | Registrazione associazione | Alta |
| `RF_GU_3` | Login; per le associazioni solo dopo la validazione | Alta |
| `RF_GU_4` | Logout | Alta |
| `RF_GU_5` | Modifica password | Media |
| `RF_GU_6` | Modifica nome e cognome (studente) o descrizione (associazione) | Media |

### 1.2 GA, Gestione Amministratore
| ID | Requisito | Priorità |
|---|---|---|
| `RF_GA_1` | Consultazione, approvazione e rifiuto delle richieste delle associazioni | Alta |
| `RF_GA_2` | Eliminazione di qualsiasi evento non conforme, con le iscrizioni | Alta |
| `RF_GA_3` | Eliminazione di un account, con eventi e iscrizioni | Alta |

### 1.3 GE, Gestione Eventi
| ID | Requisito | Priorità |
|---|---|---|
| `RF_GE_1` | Creazione evento | Alta |
| `RF_GE_2` | Eliminazione di un proprio evento, con le iscrizioni | Alta |
| `RF_GE_3` | Catalogo e dettaglio, con filtro per categoria | Alta |
| `RF_GE_4` | Iscrizione o inserimento in lista d'attesa | Alta |
| `RF_GE_5` | Proprie iscrizioni, annullamento, uscita dalla lista | Alta |
| `RF_GE_6` | Iscritti e lista d'attesa dei propri eventi, promozione automatica | Alta |

## 2. Requisiti non funzionali che incidono sul codice
In caso di conflitto l'affidabilità dei dati (DG_5) viene prima del tempo di risposta (DG_1).

### 2.1 Usabilità
| ID | Requisito | Priorità |
|---|---|---|
| `RNF_U_1` | Uso senza istruzioni | Alta |
| `RNF_U_2` | Messaggio di esito per ogni operazione | Alta |
| `RNF_U_3` | Interfaccia responsive | Media |

### 2.2 Affidabilità
| ID | Requisito | Priorità |
|---|---|---|
| `RNF_A_1` | Nessun dato parziale dopo un errore | Alta |
| `RNF_A_2` | Accesso per ruolo | Alta |
| `RNF_A_3` | Dati non validi rifiutati senza interruzioni | Alta |
| `RNF_A_4` | Persistenza dopo il riavvio | Alta |
| `RNF_A_5` | Capienza rispettata in concorrenza | Alta |
| `RNF_A_6` | Password non reversibili | Alta |

### 2.3 Prestazioni
| ID | Requisito | Priorità |
|---|---|---|
| `RNF_P_1` | Risposta entro 5 secondi | Alta |
| `RNF_P_2` | Almeno 100 utenti contemporanei | Alta |
| `RNF_P_3` | Disponibilità 24 ore su 24, salvo manutenzione | Media |

### 2.4 Supportabilità, operatività e aspetti legali
| ID | Requisito | Priorità |
|---|---|---|
| `RNF_S_1` | Nuovi dati sugli eventi senza riprogettare | Media |
| `RNF_S_2` | Modifiche confinate alla parte interessata | Media |
| `RNF_OP_1` | Validazione e moderazione riservate all'Amministratore | Alta |
| `RNF_OP_2` | Account Amministratore predefiniti | Alta |
| `RNF_LE_1` | Si raccolgono solo i dati necessari, GDPR | Alta |

## 3. Matrice di accesso
| Operazione | Ospite | Studente | Associazione `ATTIVO` | Amministratore |
|---|---|---|---|---|
| Registrazione, login | sì | – | – | – |
| Logout, modifica della propria password | – | sì | sì | sì |
| Modifica dati account | – | nome, cognome | descrizione | – |
| Catalogo, filtro, dettaglio evento | sì | sì | sì | sì |
| Iscrizione, annullamento, uscita dalla lista | – | proprie, prima dell'inizio | – | – |
| Elenco delle proprie iscrizioni | – | sì | – | – |
| Creazione evento | – | – | sì | sì |
| Eliminazione evento | – | – | solo propri | qualsiasi |
| Iscritti e lista d'attesa | – | – | solo propri eventi | solo propri eventi |
| Richieste associazioni: elenco, approva, rifiuta | – | – | – | sì |
| Eliminazione account (studenti e associazioni) | – | – | – | sì |

**Iscritti e lista d'attesa:** la matrice dell'SDD li mostra all'amministratore per tutti gli eventi; qui vale `RF_GE_6`, che parla dei propri eventi. **Da aggiornare nell'SDD, sez. 3.5.**

Precisazioni non presenti nei documenti **[proposta]**:
- La modifica della password richiede quella attuale.
- Il catalogo mostra tutti gli eventi, anche passati, prima i futuri dal più vicino, poi i passati dal più recente.
- L'amministratore può eliminare anche un'associazione `IN_ATTESA`: equivale al rifiuto.
- Un account amministratore non si elimina: accesso negato.

## 4. Casi d'uso specificati
I codici dei flussi (`4.a`, `6.b`) sono quelli del RAD e compaiono negli oracoli di `docs/testing.md`.

### 4.1 UC_GU_1 Registrazione
Autore: GL. Sottosistema: GestioneAccount.

#### Flusso principale
1. L'ospite sceglie Studente o Associazione.
2. Compila i campi, tutti obbligatori:
    - studente: nome, cognome, email istituzionale, password;
    - associazione: nome, email, password, descrizione, email istituzionale del referente.
3. Il sistema verifica:
    - tutti i campi compilati;
    - formato valido di ogni email;
    - dominio `@studenti.unisa.it` per l'email dello studente e per quella del referente;
    - email dell'account non già registrata;
    - password di almeno 8 caratteri, con almeno una lettera e una cifra.
4. Crea l'account: studente subito attivo, associazione `IN_ATTESA`.
5. Mostra il messaggio:
    - allo studente, l'invito al login;
    - all'associazione, che l'accesso sarà negato finché la richiesta è in valutazione, che se approvata potrà accedere e che se rifiutata i dati saranno eliminati e potrà ripresentarla (`3.a6`).

#### Flussi di errore
- `6.a` dati non validi: segnala i campi da correggere, nessun account creato.
- `6.b` email già registrata: lo comunica e propone il login.

### 4.2 UC_GA_1 Accettare account associazione
Autore: AL. Sottosistema: GestioneAccount.

#### Flusso principale
1. L'amministratore apre l'elenco delle richieste `IN_ATTESA`.
2. Seleziona un'associazione e vede nome, descrizione, email, email del referente.
3. Approva: stato `ATTIVO`, conferma, elenco aggiornato (passo 7).

#### Flusso alternativo
- `5.a` rifiuta: account eliminato, conferma, elenco aggiornato (`5.a2`).

#### Flussi di errore
- `6.a` errore interno: messaggio con invito a riprovare, stato invariato.
- Dai casi di test: identificativo non valido, richiesta inesistente, account già attivo e utente non amministratore sono errori distinti, senza modifiche.

#### Note
L'associazione non riceve comunicazioni. Al login vede se la richiesta è ancora in valutazione.

### 4.3 UC_GE_1 Creazione di un evento
Autore: AB. Sottosistema: GestioneEventi.

#### Flusso principale
1. Associazione attiva o amministratore compila titolo, data e ora, descrizione, luogo, capienza, categoria.
2. Il sistema verifica:
    - titolo, categoria, data e ora, luogo e capienza compilati;
    - data e ora non nel passato;
    - capienza intera maggiore di zero.
3. Salva l'evento associato all'organizzatore, subito visibile nel catalogo, e conferma.

#### Flussi alternativi e di errore
- `4.a` dati non validi: segnala i campi, il modulo resta compilato.
- `5.a` errore nel salvataggio: invito a riprovare, nessun evento creato.
- Ruolo non previsto: accesso negato, nessun evento creato.

### 4.4 UC_GE_2 Iscrizione a un evento
Autore: MS. Sottosistema: GestioneIscrizioni. Requisiti speciali: `RNF_A_5`, `RNF_P_1`.

#### Flusso principale
1. Lo studente apre il dettaglio e chiede l'iscrizione.
2. Il sistema verifica che l'evento non sia iniziato, che lo studente non sia già iscritto o in lista, e i posti.
3. Posti liberi: iscrizione `CONFERMATA`, conferma (passo 7).

#### Flusso alternativo
- `4.b` posti esauriti: iscrizione `IN_ATTESA` e messaggio (`4.b3`). È un esito positivo, non un errore.

#### Flussi di errore
- `4.a` già iscritto o già in lista: lo comunica, nessuna modifica.
- `4.c` evento già iniziato: lo comunica, nessuna iscrizione.
- `5.a` errore nel salvataggio: lo comunica, nessuna iscrizione.