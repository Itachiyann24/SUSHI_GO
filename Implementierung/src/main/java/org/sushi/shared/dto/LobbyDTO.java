package org.sushi.shared.dto;

import java.util.List;

/**
 * DTO fuer die Lobby-Ansicht.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Liste aller
 * verfuegbaren Spielraeume vom Server an den Client zu uebertragen.
 * Es enthaelt eine Liste von {@link SpielRaumDTO}-Objekten.
 * </p>
 *
 * @param raeume Liste aller Spielraeume
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielRaumDTO
 * @see org.sushi.server.service.LobbyService#getAllSpielraeume()
 */
public record LobbyDTO(List<SpielRaumDTO> raeume) {
}