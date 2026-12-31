-- UniSaEvent: crea il database e le tabelle (SDD, sez. 3.4).
-- ATTENZIONE: se il database esiste gia', lo cancella e lo ricrea vuoto.

DROP DATABASE IF EXISTS unisaevent;
CREATE DATABASE unisaevent CHARACTER SET utf8mb4;
USE unisaevent;

-- Dati comuni a tutti gli account
CREATE TABLE UTENTE (
                        ID_utente INT          NOT NULL AUTO_INCREMENT,
                        Email     VARCHAR(100) NOT NULL,
                        Password  VARCHAR(255) NOT NULL,  -- solo l'hash, mai la password in chiaro
                        Ruolo     ENUM('STUDENTE', 'ASSOCIAZIONE', 'AMMINISTRATORE') NOT NULL,
                        PRIMARY KEY (ID_utente),
                        UNIQUE (Email)
);

CREATE TABLE STUDENTE (
                          ID_utente INT         NOT NULL,
                          Nome      VARCHAR(50) NOT NULL,
                          Cognome   VARCHAR(50) NOT NULL,
                          PRIMARY KEY (ID_utente),
                          FOREIGN KEY (ID_utente) REFERENCES UTENTE (ID_utente) ON DELETE CASCADE
);

CREATE TABLE ASSOCIAZIONE (
                              ID_utente       INT          NOT NULL,
                              Nome            VARCHAR(100) NOT NULL,
                              Descrizione     TEXT         NOT NULL,
                              Email_referente VARCHAR(100) NOT NULL,
                              Stato           ENUM('IN_ATTESA', 'ATTIVO') NOT NULL DEFAULT 'IN_ATTESA',
                              Data_richiesta  DATETIME     NOT NULL,
                              PRIMARY KEY (ID_utente),
                              FOREIGN KEY (ID_utente) REFERENCES UTENTE (ID_utente) ON DELETE CASCADE
);

CREATE TABLE AMMINISTRATORE (
                                ID_utente INT NOT NULL,
                                PRIMARY KEY (ID_utente),
                                FOREIGN KEY (ID_utente) REFERENCES UTENTE (ID_utente)
);

CREATE TABLE CATEGORIA (
                           ID_categoria INT         NOT NULL AUTO_INCREMENT,
                           Nome         VARCHAR(50) NOT NULL,
                           PRIMARY KEY (ID_categoria),
                           UNIQUE (Nome)
);

CREATE TABLE EVENTO (
                        ID_evento         INT          NOT NULL AUTO_INCREMENT,
                        Titolo            VARCHAR(100) NOT NULL,
                        Descrizione       TEXT         NULL,
                        Data_ora          DATETIME     NOT NULL,
                        Luogo             VARCHAR(100) NOT NULL,
                        Capienza          INT          NOT NULL,
                        ID_categoria      INT          NOT NULL,
                        ID_associazione   INT          NULL,
                        ID_amministratore INT          NULL,
                        PRIMARY KEY (ID_evento),
                        FOREIGN KEY (ID_categoria) REFERENCES CATEGORIA (ID_categoria) ON DELETE RESTRICT,
                        FOREIGN KEY (ID_associazione) REFERENCES ASSOCIAZIONE (ID_utente) ON DELETE CASCADE,
                        FOREIGN KEY (ID_amministratore) REFERENCES AMMINISTRATORE (ID_utente),
                        CONSTRAINT capienza_positiva CHECK (Capienza > 0),
    -- un solo organizzatore: o un'associazione o un amministratore
                        CONSTRAINT un_solo_organizzatore
                            CHECK ((ID_associazione IS NULL) <> (ID_amministratore IS NULL))
);

CREATE TABLE ISCRIZIONE (
                            ID_studente         INT         NOT NULL,
                            ID_evento           INT         NOT NULL,
                            Data_ora_iscrizione DATETIME(6) NOT NULL,  -- microsecondi: servono all'ordine della lista d'attesa
                            Stato               ENUM('CONFERMATA', 'IN_ATTESA') NOT NULL,
                            PRIMARY KEY (ID_studente, ID_evento),
                            FOREIGN KEY (ID_studente) REFERENCES STUDENTE (ID_utente) ON DELETE CASCADE,
                            FOREIGN KEY (ID_evento) REFERENCES EVENTO (ID_evento) ON DELETE CASCADE
);