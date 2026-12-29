package it.unisa.unisaevent.logic.gestioneaccount;

import it.unisa.unisaevent.entity.Associazione;
import it.unisa.unisaevent.entity.UtenteRegistrato;
import it.unisa.unisaevent.logic.comune.Esito;

import java.util.List;

/**
 * Le letture lanciano AccessoNegatoException se il richiedente non ha i permessi;
 * le modifiche rispondono con il codice ACCESSO_NEGATO.
 */
public interface GestioneAccountService {

    Esito registraStudente(DatiRegistrazioneStudente dati);

    Esito registraAssociazione(DatiRegistrazioneAssociazione dati);

    UtenteRegistrato getProfilo(int idRichiedente);

    Esito modificaPassword(int idRichiedente, DatiModificaPassword dati);

    Esito modificaDatiStudente(int idRichiedente, DatiModificaStudente dati);

    Esito modificaDescrizioneAssociazione(int idRichiedente, String descrizione);

    /** Associazioni IN_ATTESA. */
    List<Associazione> getRichiesteAssociazioni(int idRichiedente);

    Esito approvaAssociazione(int idRichiedente, int idAssociazione);

    /** Elimina l'account. Se l'associazione è già attiva risponde GIA_ATTIVO. */
    Esito rifiutaAssociazione(int idRichiedente, int idAssociazione);

    /** Studenti e associazioni, senza gli amministratori. */
    List<UtenteRegistrato> getElencoAccount(int idRichiedente);

    /** Elimina uno studente o un'associazione. Per un amministratore risponde ACCESSO_NEGATO. */
    Esito eliminaAccount(int idRichiedente, int idUtente);
}
