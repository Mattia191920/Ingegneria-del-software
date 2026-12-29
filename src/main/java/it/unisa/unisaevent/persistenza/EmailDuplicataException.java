package it.unisa.unisaevent.persistenza;

/** Violazione dell'unicità dell'email. La Facade risponde EMAIL_GIA_REGISTRATA. */
public class EmailDuplicataException extends PersistenzaException {

    public EmailDuplicataException(String messaggio) {
        super(messaggio);
    }

    public EmailDuplicataException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
