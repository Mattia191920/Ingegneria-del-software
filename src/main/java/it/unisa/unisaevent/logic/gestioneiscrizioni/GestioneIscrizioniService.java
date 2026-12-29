package it.unisa.unisaevent.logic.gestioneiscrizioni;

import it.unisa.unisaevent.entity.Evento;
import it.unisa.unisaevent.entity.Iscrizione;
import it.unisa.unisaevent.entity.Studente;
import it.unisa.unisaevent.logic.comune.Esito;

import java.util.List;

/**
 * Studente ed Evento valgono come identificativi: gli altri dati si rileggono da Persistenza.
 * Lo studente è anche il richiedente e il suo ID deve arrivare dalla sessione.
 */
public interface GestioneIscrizioniService {

    /** Risponde ISCRIZIONE_CONFERMATA oppure IN_LISTA_ATTESA se i posti sono esauriti. */
    Esito iscriviStudente(Studente s, Evento e);

    /** Annulla l'iscrizione o fa uscire dalla lista d'attesa. */
    Esito annullaIscrizione(Studente s, Evento e);

    /** @throws it.unisa.unisaevent.logic.comune.AccessoNegatoException se non è uno studente registrato */
    List<Iscrizione> getIscrizioniStudente(Studente s);

    /**
     * Prima gli iscritti confermati, poi la lista d'attesa in ordine di iscrizione.
     *
     * @throws it.unisa.unisaevent.logic.comune.AccessoNegatoException se il richiedente non è
     *         l'organizzatore né un amministratore
     * @throws it.unisa.unisaevent.logic.comune.NonTrovatoException se l'evento non esiste
     */
    List<Iscrizione> getIscrittiEvento(int idRichiedente, Evento e);
}
