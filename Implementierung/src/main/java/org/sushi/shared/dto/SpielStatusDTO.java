package org.sushi.shared.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO für den Spielstatus.
 * Enthält jetzt auch den Timer-Wert für die Synchronisation.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public record SpielStatusDTO(
        String status,
        int aktuelleRunde,
        int aktuellerZug,
        int eigenePunkte,
        Map<String, String> alleKarten,
        String gewinner,
        List<String> handKarten,
        int timerSekunden  // Timer-Wert für alle Spieler
) {
    // Konstruktor für Abwärtskompatibilität
    public SpielStatusDTO(
            String status,
            int aktuelleRunde,
            int aktuellerZug,
            int eigenePunkte,
            Map<String, String> alleKarten,
            String gewinner,
            List<String> handKarten
    ) {
        this(status, aktuelleRunde, aktuellerZug, eigenePunkte, alleKarten, gewinner, handKarten, 30);
    }

    // Konstruktor mit Timer
    public SpielStatusDTO(
            String status,
            int aktuelleRunde,
            int aktuellerZug,
            int eigenePunkte,
            Map<String, String> alleKarten,
            String gewinner,
            List<String> handKarten,
            int timerSekunden
    ) {
        this.status = status;
        this.aktuelleRunde = aktuelleRunde;
        this.aktuellerZug = aktuellerZug;
        this.eigenePunkte = eigenePunkte;
        this.alleKarten = alleKarten;
        this.gewinner = gewinner;
        this.handKarten = handKarten;
        this.timerSekunden = timerSekunden;
    }
}