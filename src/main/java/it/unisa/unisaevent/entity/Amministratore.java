package it.unisa.unisaevent.entity;

public class Amministratore extends UtenteRegistrato {

    /** Nel database l'amministratore non ha un nome: se ne mostra uno fisso. */
    private static final String NOME_VISUALIZZATO = "Università di Salerno";

    public Amministratore(int id, String email, String passwordHash) {
        super(id, email, passwordHash);
    }

    @Override
    public Ruolo getRuolo() {
        return Ruolo.AMMINISTRATORE;
    }

    @Override
    public String getNomeVisualizzato() {
        return NOME_VISUALIZZATO;
    }
}
