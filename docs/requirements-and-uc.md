# Requisiti, Matrice Accessi e Use Case principali

## Requisiti Funzionali
- **GU (Gestione Utente):** `RF_GU_1` reg. studente (Alta), `RF_GU_2` reg. associazione (Alta), `RF_GU_3` login (Alta), `RF_GU_4` logout (Alta), `RF_GU_5` modifica password (Media), `RF_GU_6` modifica nome/cognome ST o descrizione AS (Media).
- **GA (Gestione Amministratore):** `RF_GA_1` validazione associazioni approva/rifiuta (Alta), `RF_GA_2` eliminazione evento non conforme + iscrizioni (Alta), `RF_GA_3` eliminazione account + eventi/iscrizioni associati (Alta).
- **GE (Gestione Eventi):** `RF_GE_1` creazione evento (Alta), `RF_GE_2` eliminazione proprio evento + iscrizioni (Alta), `RF_GE_3` visualizzazione catalogo e dettaglio con filtro categoria (Alta), `RF_GE_4` iscrizione evento/lista d'attesa (Alta), `RF_GE_5` consultazione proprie iscrizioni e annullamento/uscita lista (Alta), `RF_GE_6` consultazione iscritti/lista d'attesa e promozione automatica FIFO (Alta).

## RNF critici per il codice
- `RNF_U_2` feedback esplicito esito/errore (Alta); `RNF_U_3` responsive (Media).
- `RNF_A_1` atomicità/rollback (Alta); `RNF_A_2` controllo accessi per ruolo (Alta); `RNF_A_3` validazione input senza crash (Alta); `RNF_A_4` persistenza (Alta); `RNF_A_5` rispetto capienza in concorrenza (Alta); `RNF_A_6` password cifrate/hashate (Alta).
- `RNF_P_1` risposta <= 5s (Alta); `RNF_P_2` >= 100 utenti contemporanei (Alta).
- `RNF_OP_1/2` supervisione admin e account admin predefiniti (Alta); `RNF_LE_1` minimizzazione dati GDPR (Alta).

## Matrice di accesso (riassunto)
- **Ospite:** reg. ST/AS, login, catalogo/filtro/dettaglio eventi (sola lettura).
- **Studente:** logout, modifica password/nome/cognome, catalogo/filtro/dettaglio, iscrizione, annullamento/uscita lista, proprie iscrizioni.
- **Associazione (`ATTIVO`):** logout, modifica password/descrizione, catalogo/filtro/dettaglio, crea evento, elimina **propri** eventi, vede iscritti e lista d'attesa dei **propri** eventi.
- **Amministratore:** logout, modifica password, catalogo/filtro/dettaglio, crea evento istituzionale, elimina qualsiasi evento, vede iscritti/lista d'attesa, vede/approva/rifiuta richieste AS, elimina account.

## 4 Use Case specificati (target unit test Category Partition)
1. **UC_GU_1 (Registrazione — GL):** scelta tipo ST/AS -> validazione campi, dominio `@studenti.unisa.it` (email ST o `email_referente` AS), unicità email, password >= 8 char lettere+numeri -> hash -> ST creato attivo / AS creato `IN_ATTESA`. Errori: dati non validi, email già registrata.
2. **UC_GA_1 (Accettare account associazione — AL):** admin apre lista `IN_ATTESA` -> seleziona dettagli -> Approva (`Stato = ATTIVO`) oppure Rifiuta (elimina riga, nessuna mail inviata). Errore: errore interno di aggiornamento.
3. **UC_GE_1 (Creazione evento — AB):** AS attiva o AM compila titolo, categoria, data/ora (>= adesso), luogo, capienza (> 0), descrizione (opzionale) -> valida -> salva visibile in catalogo. Errori: campi mancanti/non validi, errore interno salvataggio.
4. **UC_GE_2 (Iscrizione evento — MS):** ST loggato apre dettaglio evento non iniziato -> clicca Iscriviti -> verifica non già iscritto/in attesa -> transazione: se posti liberi `CONFERMATA`, altrimenti `IN_ATTESA`. Errori: già iscritto/in lista, errore salvataggio. Special: `RNF_A_5`, `RNF_P_1`.