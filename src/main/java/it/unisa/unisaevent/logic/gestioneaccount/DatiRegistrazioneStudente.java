package it.unisa.unisaevent.logic.gestioneaccount;

/** Valori come arrivano dal form, non ancora validati. */
public record DatiRegistrazioneStudente(String nome, String cognome, String email, String password) {

    /** Non include la password. */
    @Override
    public String toString() {
        return "DatiRegistrazioneStudente[nome=" + nome + ", cognome=" + cognome
                + ", email=" + email + "]";
    }
}
