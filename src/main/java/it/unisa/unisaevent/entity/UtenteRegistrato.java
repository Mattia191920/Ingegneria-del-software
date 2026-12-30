package it.unisa.unisaevent.entity;

public abstract class UtenteRegistrato {

    private final int id;
    private final String email;
    private String passwordHash;

    protected UtenteRegistrato(int id, String email, String passwordHash) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public abstract Ruolo getRuolo();

    /** Nome da mostrare nel menu e come organizzatore di un evento. */
    public abstract String getNomeVisualizzato();

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    /** Da non usare mai nelle JSP. */
    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Non include l'hash della password. */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", email=" + email + "]";
    }
}
