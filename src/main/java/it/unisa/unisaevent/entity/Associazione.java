package it.unisa.unisaevent.entity;

import java.time.LocalDateTime;

public class Associazione extends UtenteRegistrato {

    private final String nome;
    private String descrizione;
    private final String emailReferente;
    private StatoAssociazione stato;
    private final LocalDateTime dataRichiesta;

    public Associazione(int id, String email, String passwordHash, String nome, String descrizione,
                        String emailReferente, StatoAssociazione stato, LocalDateTime dataRichiesta) {
        super(id, email, passwordHash);
        this.nome = nome;
        this.descrizione = descrizione;
        this.emailReferente = emailReferente;
        this.stato = stato;
        this.dataRichiesta = dataRichiesta;
    }

    @Override
    public Ruolo getRuolo() {
        return Ruolo.ASSOCIAZIONE;
    }

    @Override
    public String getNomeVisualizzato() {
        return nome;
    }

    public String getNome() {
        return nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getEmailReferente() {
        return emailReferente;
    }

    public StatoAssociazione getStato() {
        return stato;
    }

    public void setStato(StatoAssociazione stato) {
        this.stato = stato;
    }

    public LocalDateTime getDataRichiesta() {
        return dataRichiesta;
    }
}
