# Schema Database (MySQL 8.0)

## Differenze deliberate rispetto al RAD
- `CATEGORIA` è normalizzata in tabella dedicata (non enum cablato).
- `ASSOCIAZIONE.Stato`: solo `IN_ATTESA`, `ATTIVO` (rifiuto = `DELETE`).
- `ISCRIZIONE.Stato`: solo `CONFERMATA`, `IN_ATTESA` (annullamento = `DELETE`).
- Specializzazione `UTENTE` totale ed esclusiva `(t, e)`.

## Tabelle
- **UTENTE**: `ID_utente` INT PK AUTO_INCREMENT, `Email` VARCHAR(100) NOT NULL UNIQUE, `Password` VARCHAR(255) NOT NULL (solo hash), `Ruolo` ENUM('STUDENTE','ASSOCIAZIONE','AMMINISTRATORE') NOT NULL.
- **STUDENTE**: `ID_utente` INT PK FK -> `UTENTE(ID_utente)` ON DELETE CASCADE, `Nome` VARCHAR(50) NOT NULL, `Cognome` VARCHAR(50) NOT NULL.
- **ASSOCIAZIONE**: `ID_utente` INT PK FK -> `UTENTE(ID_utente)` ON DELETE CASCADE, `Nome` VARCHAR(100) NOT NULL, `Descrizione` TEXT NOT NULL, `Email_referente` VARCHAR(100) NOT NULL, `Stato` ENUM('IN_ATTESA','ATTIVO') NOT NULL DEFAULT 'IN_ATTESA', `Data_richiesta` DATETIME NOT NULL.
- **AMMINISTRATORE**: `ID_utente` INT PK FK -> `UTENTE(ID_utente)` (account predefiniti seedati a DB, non registrabili da UI).
- **CATEGORIA**: `ID_categoria` INT PK AUTO_INCREMENT, `Nome` VARCHAR(50) NOT NULL UNIQUE. *(Esempi nei mock-up: Informatica, Cultura, Workshop, Sport.)*
- **EVENTO**: `ID_evento` INT PK AUTO_INCREMENT, `Titolo` VARCHAR(100) NOT NULL, `Descrizione` TEXT NULL, `Data_ora` DATETIME NOT NULL, `Luogo` VARCHAR(100) NOT NULL, `Capienza` INT NOT NULL CHECK (`Capienza > 0`), `ID_categoria` INT NOT NULL FK -> `CATEGORIA(ID_categoria)` ON DELETE RESTRICT, `ID_associazione` INT NULL FK -> `ASSOCIAZIONE(ID_utente)` ON DELETE CASCADE, `ID_amministratore` INT NULL FK -> `AMMINISTRATORE(ID_utente)`.
    - Vincolo tabella: `CHECK ((ID_associazione IS NULL) <> (ID_amministratore IS NULL))`.
- **ISCRIZIONE**: `ID_studente` INT FK -> `STUDENTE(ID_utente)` ON DELETE CASCADE, `ID_evento` INT FK -> `EVENTO(ID_evento)` ON DELETE CASCADE, PK composita `(ID_studente, ID_evento)`, `Data_ora_iscrizione` DATETIME NOT NULL, `Stato` ENUM('CONFERMATA','IN_ATTESA') NOT NULL.

## Vincoli a carico dell'Application Logic Layer
1. Capienza rispettata tramite transazione atomica (verifica + inserimento/promozione serializzati per evento, es. lock su riga `EVENTO`).
2. Iscrizione/annullamento/uscita lista d'attesa solo se `EVENTO.Data_ora > NOW()`.
3. Creazione evento e login associazione solo se `ASSOCIAZIONE.Stato = 'ATTIVO'`.
4. Coerenza tra `UTENTE.Ruolo` e la tabella figlia popolata.
5. Validazione `@studenti.unisa.it` (email studente e `Email_referente`) e password (>= 8 char alfanumerici) prima dell'hashing.
6. Posti disponibili calcolati come `Capienza - COUNT(Stato='CONFERMATA')`.