package it.unisa.unisaevent.logic.comune;

import java.util.List;

/**
 * Risultato di un'operazione di modifica.
 *
 * @param campiNonValidi nomi dei campi da correggere, vuota se non ce ne sono;
 *                       i nomi ammessi sono in docs/architecture.md, sez. 5.5
 */
public record Esito(Codice codice, String messaggio, List<String> campiNonValidi) {

    public Esito {
        campiNonValidi = List.copyOf(campiNonValidi);
    }

    public boolean isSuccesso() {
        return switch (codice) {
            case SUCCESSO, ISCRIZIONE_CONFERMATA, IN_LISTA_ATTESA -> true;
            default -> false;
        };
    }
}
