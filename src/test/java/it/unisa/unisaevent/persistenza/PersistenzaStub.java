package it.unisa.unisaevent.persistenza;

import it.unisa.unisaevent.entity.Amministratore;
import it.unisa.unisaevent.entity.Associazione;
import it.unisa.unisaevent.entity.Categoria;
import it.unisa.unisaevent.entity.Evento;
import it.unisa.unisaevent.entity.EventoConPosti;
import it.unisa.unisaevent.entity.Iscrizione;
import it.unisa.unisaevent.entity.StatoAssociazione;
import it.unisa.unisaevent.entity.StatoIscrizione;
import it.unisa.unisaevent.entity.Studente;
import it.unisa.unisaevent.entity.UtenteRegistrato;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Supplier;

/** Finto database in memoria, usato solo nei test. */
public class PersistenzaStub implements Persistenza {

    private Map<Integer, UtenteRegistrato> utenti = new TreeMap<>();
    private Map<Integer, Categoria> categorie = new TreeMap<>();
    private Map<Integer, Evento> eventi = new TreeMap<>();
    private List<Iscrizione> iscrizioni = new ArrayList<>();
    private boolean erroreInScrittura = false;

    // Preparazione del test: i dati si caricano con l'ID scelto

    public void carica(UtenteRegistrato u) {
        utenti.put(u.getId(), copia(u, u.getId()));
    }

    public void carica(Categoria c) {
        categorie.put(c.getId(), c);
    }

    public void carica(Evento e) {
        eventi.put(e.getId(), e);
    }

    public void carica(Iscrizione i) {
        iscrizioni.add(copia(i));
    }

    /** Da questo momento ogni scrittura fallisce. */
    public void simulaErroreInScrittura() {
        erroreInScrittura = true;
    }

    // Transazioni

    @Override
    public <T> T eseguiInTransazione(Supplier<T> operazione) {
        Map<Integer, UtenteRegistrato> utentiPrima = new TreeMap<>(utenti);
        Map<Integer, Evento> eventiPrima = new TreeMap<>(eventi);
        List<Iscrizione> iscrizioniPrima = new ArrayList<>(iscrizioni);
        try {
            return operazione.get();
        } catch (RuntimeException e) {
            utenti = utentiPrima;
            eventi = eventiPrima;
            iscrizioni = iscrizioniPrima;
            throw e;
        }
    }

    // Utenti

    @Override
    public int inserisciUtente(UtenteRegistrato u) {
        controllaScrittura();
        if (leggiUtentePerEmail(u.getEmail()).isPresent()) {
            throw new EmailDuplicataException("Email già registrata");
        }
        int id = prossimoId(utenti);
        utenti.put(id, copia(u, id));
        return id;
    }

    @Override
    public Optional<UtenteRegistrato> leggiUtente(int idUtente) {
        return Optional.ofNullable(utenti.get(idUtente)).map(u -> copia(u, u.getId()));
    }

    @Override
    public Optional<UtenteRegistrato> leggiUtentePerEmail(String email) {
        return utenti.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .map(u -> copia(u, u.getId()));
    }

    @Override
    public List<Associazione> leggiAssociazioni(StatoAssociazione stato) {
        List<Associazione> trovate = new ArrayList<>();
        for (UtenteRegistrato u : utenti.values()) {
            if (u instanceof Associazione a && a.getStato() == stato) {
                trovate.add((Associazione) copia(a, a.getId()));
            }
        }
        return trovate;
    }

    @Override
    public boolean aggiornaUtente(UtenteRegistrato u) {
        controllaScrittura();
        return utenti.replace(u.getId(), copia(u, u.getId())) != null;
    }

    @Override
    public boolean eliminaUtente(int idUtente) {
        controllaScrittura();
        if (utenti.remove(idUtente) == null) {
            return false;
        }
        eventi.values().removeIf(e -> e.getOrganizzatore().getId() == idUtente);
        iscrizioni.removeIf(i -> i.getStudente().getId() == idUtente
                || !eventi.containsKey(i.getEvento().getId()));
        return true;
    }

    // Categorie

    @Override
    public List<Categoria> leggiCategorie() {
        return new ArrayList<>(categorie.values());
    }

    @Override
    public Optional<Categoria> leggiCategoria(int idCategoria) {
        return Optional.ofNullable(categorie.get(idCategoria));
    }

    // Eventi

    @Override
    public int inserisciEvento(Evento e) {
        controllaScrittura();
        int id = prossimoId(eventi);
        eventi.put(id, new Evento(id, e.getTitolo(), e.getDescrizione(), e.getDataOra(), e.getLuogo(),
                e.getCapienza(), e.getCategoria(), e.getOrganizzatore()));
        return id;
    }

    @Override
    public Optional<EventoConPosti> leggiEvento(int idEvento) {
        return Optional.ofNullable(eventi.get(idEvento))
                .map(e -> new EventoConPosti(e,
                        contaIscrizioni(idEvento, StatoIscrizione.CONFERMATA),
                        contaIscrizioni(idEvento, StatoIscrizione.IN_ATTESA)));
    }

    @Override
    public Optional<Evento> leggiEventoPerAggiornamento(int idEvento) {
        return Optional.ofNullable(eventi.get(idEvento));
    }

    // Iscrizioni

    @Override
    public void inserisciIscrizione(Iscrizione i) {
        controllaScrittura();
        if (leggiIscrizione(i.getStudente().getId(), i.getEvento().getId()).isPresent()) {
            throw new PersistenzaException("Iscrizione già presente");
        }
        iscrizioni.add(copia(i));
    }

    @Override
    public Optional<Iscrizione> leggiIscrizione(int idStudente, int idEvento) {
        return iscrizioni.stream()
                .filter(i -> i.getStudente().getId() == idStudente && i.getEvento().getId() == idEvento)
                .findFirst()
                .map(this::copia);
    }

    @Override
    public int contaIscrizioni(int idEvento, StatoIscrizione stato) {
        return (int) iscrizioni.stream()
                .filter(i -> i.getEvento().getId() == idEvento && i.getStato() == stato)
                .count();
    }

    // Supporto

    private void controllaScrittura() {
        if (erroreInScrittura) {
            throw new PersistenzaException("Errore simulato dal test");
        }
    }

    private int prossimoId(Map<Integer, ?> dati) {
        return dati.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    /** Si salvano e si restituiscono copie, come fa un database vero. */
    private UtenteRegistrato copia(UtenteRegistrato u, int id) {
        if (u instanceof Studente s) {
            return new Studente(id, s.getEmail(), s.getPasswordHash(), s.getNome(), s.getCognome());
        }
        if (u instanceof Associazione a) {
            return new Associazione(id, a.getEmail(), a.getPasswordHash(), a.getNome(), a.getDescrizione(),
                    a.getEmailReferente(), a.getStato(), a.getDataRichiesta());
        }
        return new Amministratore(id, u.getEmail(), u.getPasswordHash());
    }

    private Iscrizione copia(Iscrizione i) {
        return new Iscrizione(i.getStudente(), i.getEvento(), i.getDataOraIscrizione(), i.getStato());
    }
}