package it.unisa.unisaevent.persistenza;

/** Errore di accesso ai dati. Il control lo registra nel log e risponde ERRORE_INTERNO. */
public class PersistenzaException extends RuntimeException {

    public PersistenzaException(String messaggio) {
        super(messaggio);
    }

    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
