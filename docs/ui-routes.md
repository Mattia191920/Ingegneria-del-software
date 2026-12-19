# UI, Path Navigazionali e Rotte di Riferimento

Rotte indicative derivate dai mock-up (adattabili in fase di implementazione servlet):
- `/eventi` (`MU_1`, pubblico + loggati) — Catalogo Eventi, filtro categoria (`Tutti`, `Informatica`, `Cultura`, `Workshop`, `Sport`), badge posti disponibili / lista d'attesa.
- `/eventi/{id}` (`MU_3`) — Dettaglio evento: sola lettura per Ospite; pulsante `Iscriviti` per Studente; pulsante `Elimina evento` per organizzatore o Amministratore (SC_GA_2 / SDD `ALTERNATIVE`).
- `/registrazione` (`MU_2`, Ospite) — Switch Studente / Associazione con relativi campi.
- `/login` / `/logout` — Autenticazione e chiusura sessione (`AS` non validata vede messaggio di richiesta ancora in valutazione).
- `/iscrizioni` (`PN_2`, Studente) — Elenco proprie iscrizioni confermate / in lista d'attesa con annullamento/uscita.
- `/profilo` (`PN_2/3/4`) — Modifica password; per ST anche nome/cognome; per AS anche descrizione.
- `/dashboard` (`PN_3`, AS attiva) — I miei eventi (con link a iscritti/lista d'attesa, elimina evento, crea nuovo evento).
- `/dashboard/crea-evento` (`MU_4`, AS attiva / AM) — Campi: titolo*, categoria*, capienza max*, data*, ora*, luogo*, descrizione (opzionale).
- `/admin/richieste` (`MU_5`, AM) — Tab `Richieste Associazioni` (dettaglio + Approva/Rifiuta), `Gestione Account` (Elimina), `Moderazione e Gestione Eventi` (lista che rimanda al dettaglio evento + `+ Crea nuovo evento`).