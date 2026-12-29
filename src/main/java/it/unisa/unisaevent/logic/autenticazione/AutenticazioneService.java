package it.unisa.unisaevent.logic.autenticazione;

import it.unisa.unisaevent.entity.Ruolo;
import it.unisa.unisaevent.entity.UtenteRegistrato;

public interface AutenticazioneService {

    /** Risponde ACCOUNT_IN_VALUTAZIONE solo se la password è corretta. */
    EsitoLogin login(String email, String password);

    /**
     * Rilegge l'utente da Persistenza e ne controlla i permessi.
     *
     * @throws it.unisa.unisaevent.logic.comune.AccessoNegatoException se l'utente non esiste, se il
     *         ruolo non è tra quelli ammessi o se è un'associazione non ATTIVO
     */
    UtenteRegistrato verificaPermesso(int idRichiedente, Ruolo... ruoliAmmessi);

    String cifraPassword(String passwordInChiaro);

    boolean verificaPassword(String passwordInChiaro, String hash);
}
