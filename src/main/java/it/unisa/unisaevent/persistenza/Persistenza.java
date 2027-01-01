package it.unisa.unisaevent.persistenza;

import it.unisa.unisaevent.entity.Associazione;
import it.unisa.unisaevent.entity.Categoria;
import it.unisa.unisaevent.entity.Evento;
import it.unisa.unisaevent.entity.EventoConPosti;
import it.unisa.unisaevent.entity.Iscrizione;
import it.unisa.unisaevent.entity.StatoAssociazione;
import it.unisa.unisaevent.entity.StatoIscrizione;
import it.unisa.unisaevent.entity.UtenteRegistrato;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Operazioni sui dati salvati. Tutte lanciano PersistenzaException in caso di errore.
 * Contiene solo ciò che serve ai casi d'uso realizzati: si estende quando serve.
 */
public interface Persistenza {

    /** Se l'operazione lancia un'eccezione, nessuna delle sue modifiche resta salvata. */
    <T> T eseguiInTransazione(Supplier<T> operazione);

    // Utenti

    /**
     * Ignora l'ID contenuto in u.
     *
     * @return l'ID assegnato al nuovo utente
     * @throws EmailDuplicataException se l'email è già registrata
     */
    int inserisciUtente(UtenteRegistrato u);

    Optional<UtenteRegistrato> leggiUtente(int idUtente);

    Optional<UtenteRegistrato> leggiUtentePerEmail(String email);

    List<Associazione> leggiAssociazioni(StatoAssociazione stato);

    /** @return false se l'utente non esiste */
    boolean aggiornaUtente(UtenteRegistrato u);

    /**
     * Elimina anche i suoi eventi e le sue iscrizioni.
     *
     * @return false se l'utente non esiste
     */
    boolean eliminaUtente(int idUtente);

    // Categorie

    List<Categoria> leggiCategorie();

    Optional<Categoria> leggiCategoria(int idCategoria);

    // Eventi

    /**
     * Ignora l'ID contenuto in e.
     *
     * @return l'ID assegnato al nuovo evento
     */
    int inserisciEvento(Evento e);

    Optional<EventoConPosti> leggiEvento(int idEvento);

    /** Da usare in transazione: blocca l'evento finché la transazione non finisce. */
    Optional<Evento> leggiEventoPerAggiornamento(int idEvento);

    // Iscrizioni

    void inserisciIscrizione(Iscrizione i);

    Optional<Iscrizione> leggiIscrizione(int idStudente, int idEvento);

    int contaIscrizioni(int idEvento, StatoIscrizione stato);
}