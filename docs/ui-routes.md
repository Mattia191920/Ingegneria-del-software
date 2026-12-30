# Pagine, rotte e form

Fonti: RAD 1.0 (path navigazionali `PN_1`–`PN_4`, mock-up `MU_1`–`MU_5`), SDD 1.0. I mock-up sono indicativi. Le rotte marcate **(p)** non sono nei mock-up: sono proposte. Le parti marcate **[proposta]** non sono nei documenti.

## 1. Regole generali

### 1.1 Servlet e JSP
- Servlet come controller, JSP come vista. Le JSP stanno sotto `WEB-INF`, così non si aprono direttamente.
- Le servlet chiamano solo i control e, per il login, `Autenticazione`; i permessi li verifica il control.
- `/eventi/{id}` si realizza con una servlet su `/eventi/*` che legge `getPathInfo()`. Un id non numerico o inesistente dà una pagina 404.

### 1.2 Richieste e form
- GET mostra, POST modifica. Dopo un POST riuscito, redirect con messaggio di esito.
- Se i dati non sono validi il form si riapre con i valori inseriti (mai la password) e l'errore accanto a ogni campo.
- Ogni eliminazione chiede conferma (`SC_GA_2`).

### 1.3 Sessione e permessi
- L'ID dell'utente si legge solo dalla sessione (`SessioneUtente`), mai da un campo nascosto o dall'URL. Vedi `docs/architecture.md`, sez. 4.
- Utente non autenticato su una pagina riservata: redirect a `/login`.
- **[proposta]** Utente già autenticato su `/login` o `/registrazione`: redirect alla sua pagina iniziale (vedi "Dopo il login"). Lo decide la servlet.
- Ruolo o proprietà sbagliati: 403 con messaggio.

### 1.4 CSRF **[proposta]**
- Nessun token nei form, e non aggiungerne solo in alcune pagine.
- Il cookie di sessione ha `SameSite=Lax` (`<CookieProcessor sameSiteCookies="lax"/>` in `META-INF/context.xml`).
- Nessuna modifica passa da GET.

## 2. Rotte

### 2.1 GestioneUtenteView
| Rotta | Metodi | Accesso | Contenuto |
|---|---|---|---|
| `/registrazione` (`MU_2`) | GET, POST | Ospite | Scelta Studente o Associazione, con i relativi campi |
| `/login` | GET, POST | Ospite | Email e password. Associazione non validata: "richiesta ancora in valutazione" |
| `/logout` | POST | Autenticati | Invalida la sessione e torna al catalogo |
| `/profilo` (`PN_2`–`4`) | GET, POST | Autenticati | Password per tutti, chiedendo quella attuale **[proposta]**; nome e cognome per lo studente; descrizione per l'associazione |

**Dopo il login:** studente al catalogo, associazione a `/dashboard`, amministratore al pannello.

### 2.2 GestioneEventiView
| Rotta | Metodi | Accesso | Contenuto |
|---|---|---|---|
| `/eventi` (`MU_1`) | GET | Tutti | Home e catalogo. Tutti gli eventi, anche passati, prima i futuri dal più vicino, poi i passati dal più recente **[proposta]**. Filtro per categoria letto dalla tabella `CATEGORIA`, più "Tutti" |
| `/eventi/{id}` (`MU_3`) | GET | Tutti | Dettaglio. "Iscriviti" per lo studente se l'evento non è iniziato; "Elimina evento" per l'organizzatore e per l'amministratore; link "Iscritti e lista d'attesa" solo per l'organizzatore dell'evento **[proposta]** |
| `/eventi/{id}/iscrizione` **(p)** | POST | Studente | Iscrizione o lista d'attesa |
| `/eventi/{id}/annulla` **(p)** | POST | Studente | Annullamento o uscita dalla lista |
| `/eventi/{id}/elimina` **(p)** | POST | Organizzatore, Amministratore | Eliminazione, poi redirect all'elenco |
| `/eventi/{id}/iscritti` **(p)** | GET | Solo l'organizzatore dell'evento, associazione o amministratore (`RF_GE_6`) | Iscritti confermati e lista d'attesa in ordine |
| `/iscrizioni` (`PN_2`) | GET | Studente | "Le mie iscrizioni", confermate e in lista, con annullamento prima dell'inizio |
| `/dashboard` (`PN_3`) | GET | Associazione | "I miei eventi": crea, elimina, iscritti e lista d'attesa |
| `/dashboard/crea-evento` (`MU_4`) | GET, POST | Associazione, Amministratore | Form di creazione |

**Scheda del catalogo:** categoria, organizzatore, titolo, descrizione breve, data e ora, luogo, disponibilità ("18 / 50 posti" oppure "Lista d'attesa (3)"). Se l'organizzatore è l'amministratore si mostra "Università di Salerno" **[proposta]**.

### 2.3 AmministrazioneView
| Rotta | Metodi | Accesso | Contenuto |
|---|---|---|---|
| `/admin/richieste` (`MU_5`) | GET, POST | Amministratore | Richieste in attesa con dettaglio, "Approva account", "Rifiuta richiesta" |
| `/admin/account` **(p)** | GET, POST | Amministratore | Studenti e associazioni, con eliminazione |
| `/admin/eventi` **(p)** | GET | Amministratore | Eventi da moderare, con rimando al dettaglio. Usa lo stesso metodo del catalogo |

Le tre pagine sono le schede del pannello, con il pulsante "+ Crea nuovo evento" che porta a `/dashboard/crea-evento`.

## 3. Campi dei form
L'asterisco indica un campo obbligatorio.

### 3.1 Registrazione studente
- Nome*
- Cognome*
- Email istituzionale*. Aiuto: dominio `@studenti.unisa.it`
- Password*. Aiuto: minimo 8 caratteri, con almeno una lettera e una cifra

### 3.2 Registrazione associazione
- Nome*
- Email dell'associazione* (qualsiasi dominio)
- Password*, con lo stesso aiuto
- Descrizione*
- Email istituzionale del referente*. Aiuto: dominio `@studenti.unisa.it`

### 3.3 Creazione evento
- Titolo*
- Categoria* (elenco)
- Capienza max*
- Data*
- Ora*
- Luogo*
- Descrizione

### 3.4 Modifica password **[proposta]**
- Password attuale*
- Nuova password*, con lo stesso aiuto della registrazione

## 4. Differenze tra RAD e SDD
`PN_3` e `PN_4` indicano il dettaglio evento in sola lettura per associazione e amministratore. L'SDD mette invece il comando di eliminazione nel dettaglio, come `SC_GA_2`. Qui vale l'SDD.