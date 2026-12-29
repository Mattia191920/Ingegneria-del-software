package it.unisa.unisaevent.logic.gestioneeventi;

import it.unisa.unisaevent.entity.Categoria;
import it.unisa.unisaevent.entity.EventoConPosti;
import it.unisa.unisaevent.logic.comune.Esito;

import java.util.List;

/**
 * Le letture riservate lanciano AccessoNegatoException se il richiedente non ha i permessi;
 * le modifiche rispondono con il codice ACCESSO_NEGATO.
 */
public interface GestioneEventiService {

    Esito creaEvento(int idRichiedente, DatiEvento dati);

    /**
     * Tutti gli eventi, anche passati, prima i futuri dal più vicino, poi i passati dal più recente.
     *
     * @param idCategoria null per tutte le categorie
     */
    List<EventoConPosti> getCatalogo(Integer idCategoria);

    /** @throws it.unisa.unisaevent.logic.comune.NonTrovatoException se l'evento non esiste */
    EventoConPosti getDettaglioEvento(int idEvento);

    List<EventoConPosti> getEventiOrganizzati(int idRichiedente);

    Esito eliminaEvento(int idRichiedente, int idEvento);

    List<Categoria> getCategorie();
}
