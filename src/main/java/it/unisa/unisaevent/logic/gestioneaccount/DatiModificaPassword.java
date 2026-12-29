package it.unisa.unisaevent.logic.gestioneaccount;

/** Valori come arrivano dal form, non ancora validati. */
public record DatiModificaPassword(String passwordAttuale, String nuovaPassword) {

    /** Non include le password. */
    @Override
    public String toString() {
        return "DatiModificaPassword[]";
    }
}
