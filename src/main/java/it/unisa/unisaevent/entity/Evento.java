package it.unisa.unisaevent.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/** Un evento pubblicato non si modifica, quindi non ha setter. */
public class Evento {

    private final int id;
    private final String titolo;
    private final String descrizione;
    private final LocalDateTime dataOra;
    private final String luogo;
    private final int capienza;
    private final Categoria categoria;
    private final UtenteRegistrato organizzatore;

    /** Solo identificativo: gli altri dati si rileggono da Persistenza. */
    public Evento(int id) {
        this.id = id;
        this.titolo = null;
        this.descrizione = null;
        this.dataOra = null;
        this.luogo = null;
        this.capienza = 0;
        this.categoria = null;
        this.organizzatore = null;
    }

    /**
     * @param descrizione   può essere null
     * @param organizzatore un'associazione o un amministratore
     * @throws IllegalArgumentException se l'organizzatore è uno studente
     */
    public Evento(int id, String titolo, String descrizione, LocalDateTime dataOra, String luogo,
                  int capienza, Categoria categoria, UtenteRegistrato organizzatore) {
        Objects.requireNonNull(organizzatore, "organizzatore");
        if (organizzatore.getRuolo() == Ruolo.STUDENTE) {
            throw new IllegalArgumentException("Uno studente non può organizzare un evento");
        }
        this.id = id;
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.dataOra = dataOra;
        this.luogo = luogo;
        this.capienza = capienza;
        this.categoria = categoria;
        this.organizzatore = organizzatore;
    }

    public int getId() {
        return id;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public LocalDateTime getDataOra() {
        return dataOra;
    }

    public String getLuogo() {
        return luogo;
    }

    public int getCapienza() {
        return capienza;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public UtenteRegistrato getOrganizzatore() {
        return organizzatore;
    }
}
