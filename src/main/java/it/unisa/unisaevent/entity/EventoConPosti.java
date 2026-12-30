package it.unisa.unisaevent.entity;

/** Dato di lettura per catalogo e dettaglio: i conteggi non sono memorizzati. */
public record EventoConPosti(Evento evento, int confermati, int inAttesa) {

    public int postiDisponibili() {
        return evento.getCapienza() - confermati;
    }
}
