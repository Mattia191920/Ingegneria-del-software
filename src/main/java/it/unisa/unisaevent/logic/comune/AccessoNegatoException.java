package it.unisa.unisaevent.logic.comune;

/** Il richiedente non ha i permessi. Nelle letture la servlet la traduce in 403. */
public class AccessoNegatoException extends RuntimeException {

    public AccessoNegatoException(String messaggio) {
        super(messaggio);
    }
}
