package it.unisa.unisaevent.entity;

public class Studente extends UtenteRegistrato {

    private String nome;
    private String cognome;

    /** Solo identificativo: gli altri dati si rileggono da Persistenza. */
    public Studente(int id) {
        this(id, null, null, null, null);
    }

    public Studente(int id, String email, String passwordHash, String nome, String cognome) {
        super(id, email, passwordHash);
        this.nome = nome;
        this.cognome = cognome;
    }

    @Override
    public Ruolo getRuolo() {
        return Ruolo.STUDENTE;
    }

    @Override
    public String getNomeVisualizzato() {
        return nome + " " + cognome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }
}
