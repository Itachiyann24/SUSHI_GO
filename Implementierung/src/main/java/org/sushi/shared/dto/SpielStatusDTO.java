package org.sushi.shared.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO für den Spielstatus.
 * Wird vom Server an den Client gesendet.
 *
 * @param status Der Status (WAITING, REVEAL, NEW_ROUND, GAME_END)
 * @param aktuelleRunde Die aktuelle Runde (1-3)
 * @param aktuellerZug Der aktuelle Zug
 * @param eigenePunkte Die Punkte des Spielers
 * @param alleKarten Map von Spielername zu gewählter Karte (für Enthüllung)
 * @param gewinner Der Gewinner des Spiels (am Ende)
 * @param handKarten NEU: Liste der Karten in der Hand des Spielers (für NEW_ROUND)
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public record SpielStatusDTO(
        String status,
        int aktuelleRunde,
        int aktuellerZug,
        int eigenePunkte,
        Map<String, String> alleKarten,
        String gewinner,
        List<String> handKarten  // NEU
) {
    /**
     * Konstruktor für Status ohne handKarten (für WAITING, REVEAL, GAME_END).
     */
    public SpielStatusDTO(String status, int aktuelleRunde, int aktuellerZug,
                          int eigenePunkte, Map<String, String> alleKarten, String gewinner) {
        this(status, aktuelleRunde, aktuellerZug, eigenePunkte, alleKarten, gewinner, null);
    }
}