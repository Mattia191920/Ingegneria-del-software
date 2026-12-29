package it.unisa.unisaevent.logic.gestioneeventi;

/**
 * Valori come arrivano dal form, non ancora validati.
 * Un errore su data o ora si segnala sempre sul campo dataOra.
 */
public record DatiEvento(String titolo, String idCategoria, String capienza, String data, String ora,
                         String luogo, String descrizione) {
}
