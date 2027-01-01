package it.unisa.unisaevent.logic.autenticazione;

import it.unisa.unisaevent.entity.Associazione;
import it.unisa.unisaevent.entity.Ruolo;
import it.unisa.unisaevent.entity.StatoAssociazione;
import it.unisa.unisaevent.entity.UtenteRegistrato;
import it.unisa.unisaevent.logic.comune.AccessoNegatoException;
import it.unisa.unisaevent.persistenza.Persistenza;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

/** Controlla i permessi e gestisce l'hash delle password. */
public class Autenticazione {

    private final Persistenza persistenza;

    public Autenticazione(Persistenza persistenza) {
        this.persistenza = persistenza;
    }

    /**
     * Rilegge l'utente dai dati salvati e controlla che possa eseguire l'operazione.
     *
     * @return l'utente richiedente
     * @throws AccessoNegatoException se l'utente non esiste, se il suo ruolo non è ammesso
     *                                o se è un'associazione non ancora approvata
     */
    public UtenteRegistrato verificaPermesso(int idRichiedente, Ruolo... ruoliAmmessi) {
        UtenteRegistrato utente = persistenza.leggiUtente(idRichiedente)
                .orElseThrow(() -> new AccessoNegatoException("Utente non trovato"));

        if (!List.of(ruoliAmmessi).contains(utente.getRuolo())) {
            throw new AccessoNegatoException("Operazione non consentita per il tuo account");
        }
        if (utente instanceof Associazione associazione
                && associazione.getStato() != StatoAssociazione.ATTIVO) {
            throw new AccessoNegatoException("Account non ancora approvato");
        }
        return utente;
    }

    /** Restituisce l'hash da salvare. Due chiamate con la stessa password danno hash diversi. */
    public String cifraPassword(String passwordInChiaro) {
        return BCrypt.hashpw(passwordInChiaro, BCrypt.gensalt());
    }

    public boolean verificaPassword(String passwordInChiaro, String hash) {
        return BCrypt.checkpw(passwordInChiaro, hash);
    }
}