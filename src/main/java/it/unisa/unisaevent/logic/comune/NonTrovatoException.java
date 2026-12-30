package it.unisa.unisaevent.logic.comune;

/** L'elemento richiesto non esiste. Nelle letture la servlet la traduce in 404. */
public class NonTrovatoException extends RuntimeException {

    public NonTrovatoException(String messaggio) {
        super(messaggio);
    }
}
