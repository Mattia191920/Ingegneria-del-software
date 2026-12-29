package it.unisa.unisaevent.entity;

import java.time.LocalDateTime;

public class Iscrizione {

    private final Studente studente;
    private final Evento evento;
    private final LocalDateTime dataOraIscrizione;
    private StatoIscrizione stato;

    public Iscrizione(Studente studente, Evento evento, LocalDateTime dataOraIscrizione,
                      StatoIscrizione stato) {
        this.studente = studente;
        this.evento = evento;
        this.dataOraIscrizione = dataOraIscrizione;
        this.stato = stato;
    }

    public Studente getStudente() {
        return studente;
    }

    public Evento getEvento() {
        return evento;
    }

    public LocalDateTime getDataOraIscrizione() {
        return dataOraIscrizione;
    }

    public StatoIscrizione getStato() {
        return stato;
    }

    public void setStato(StatoIscrizione stato) {
        this.stato = stato;
    }
}
