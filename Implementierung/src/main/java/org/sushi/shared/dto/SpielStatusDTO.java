package org.sushi.shared.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO für den Spielstatus.
 *
 * @author SEP Gruppe 06
 * @version 11.0
 */
public record SpielStatusDTO(
        String status,
        int aktuelleRunde,
        int aktuellerZug,
        int eigenePunkte,
        Map<String, String> alleKarten,
        String gewinner,
        List<String> handKarten,
        int timerSekunden
) {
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

    @Override
    public String toString() {
        return "SpielStatusDTO{" +
                "status='" + status + '\'' +
                ", aktuelleRunde=" + aktuelleRunde +
                ", aktuellerZug=" + aktuellerZug +
                ", eigenePunkte=" + eigenePunkte +
                ", alleKarten=" + alleKarten +
                ", gewinner='" + gewinner + '\'' +
                ", handKarten=" + handKarten +
                ", timerSekunden=" + timerSekunden +
                '}';
    }
}