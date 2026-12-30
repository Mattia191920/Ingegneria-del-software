package it.unisa.unisaevent.logic.gestioneaccount;

/** Valori come arrivano dal form, non ancora validati. */
public record DatiRegistrazioneAssociazione(String nome, String email, String password,
                                            String descrizione, String emailReferente) {

    /** Non include la password. */
    @Override
    public String toString() {
        return "DatiRegistrazioneAssociazione[nome=" + nome + ", email=" + email
                + ", descrizione=" + descrizione + ", emailReferente=" + emailReferente + "]";
    }
}
