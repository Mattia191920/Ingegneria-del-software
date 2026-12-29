package it.unisa.unisaevent.logic.autenticazione;

import it.unisa.unisaevent.entity.Ruolo;
import it.unisa.unisaevent.logic.comune.Esito;

/** ID, ruolo e nome sono valorizzati solo se l'esito è positivo, altrimenti null. */
public record EsitoLogin(Esito esito, Integer idUtente, Ruolo ruolo, String nome) {
}
