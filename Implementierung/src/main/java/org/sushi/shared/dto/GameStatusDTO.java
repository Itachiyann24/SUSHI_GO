package org.sushi.shared.dto;

/**
 * DTO fuer den Spielstatus.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um den aktuellen
 * Spielstatus vom Server an den Client zu uebertragen. Es enthaelt
 * eine einfache Information, ob das Spiel aktiv ist.
 * </p>
 *
 * @param aktiv true, wenn das Spiel aktiv ist, sonst false
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielStatusDTO
 * @see org.sushi.server.service.SpielService
 */
public record GameStatusDTO(boolean aktiv) {
}