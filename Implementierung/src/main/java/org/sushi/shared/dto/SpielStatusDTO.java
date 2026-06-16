package org.sushi.shared.dto;

import java.util.Map;

/**
 * DTO für den Spielstatus.
 * Wird vom Server an den Client gesendet.
 *
 * @param status Der Status (WAITING, CARD_SELECTION, ROUND_END, GAME_END)
 * @param aktuelleRunde Die aktuelle Runde (1-3)
 * @param aktuellerZug Der aktuelle Zug
 * @param eigenePunkte Die Punkte des Spielers
 * @param alleKarten Map von Spielername zu gewählter Karte (für Enthüllung)
 * @param gewinner Der Gewinner des Spiels (am Ende)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record SpielStatusDTO(
        String status,
        int aktuelleRunde,
        int aktuellerZug,
        int eigenePunkte,
        Map<String, String> alleKarten,
        String gewinner
) {
}