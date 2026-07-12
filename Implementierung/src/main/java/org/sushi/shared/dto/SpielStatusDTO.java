package org.sushi.shared.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO fuer den Spielstatus.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um den aktuellen
 * Spielstatus vom Server an den Client zu uebertragen. Es enthaelt
 * alle relevanten Informationen fuer die Anzeige des Spielstatus
 * in der Client-Anwendung.
 * </p>
 * <p>
 * Moegliche Statuswerte:
 * <ul>
 *   <li>WAITING - Warten auf Spieleraktionen</li>
 *   <li>REVEAL - Karten werden aufgedeckt</li>
 *   <li>NEW_ROUND - Neue Runde beginnt</li>
 *   <li>GAME_END - Spiel ist beendet</li>
 *   <li>NO_GAME - Kein aktives Spiel</li>
 * </ul>
 * </p>
 *
 * @param status Der aktuelle Spielstatus (WAITING, REVEAL, NEW_ROUND, GAME_END, NO_GAME)
 * @param aktuelleRunde Die aktuelle Runde (1, 2 oder 3)
 * @param aktuellerZug Der aktuelle Zug innerhalb der Runde
 * @param eigenePunkte Die aktuellen Punkte des Spielers
 * @param alleKarten Map mit allen ausgespielten Karten (Spielername -> Kartenname)
 * @param gewinner Der Name des Gewinners (bei GAME_END)
 * @param handKarten Die Karten in der Hand des Spielers
 * @param timerSekunden Die verbleibenden Sekunden des Timers
 *
 * @author SEP Gruppe 06
 * @version 11.0
 * @see org.sushi.server.service.SpielService#getSpielStatus(String, String)
 * @see org.sushi.shared.model.SpielSession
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
    /**
     * Konstruktor fuer den Spielstatus ohne Timer-Sekunden.
     * <p>
     * Setzt den Timer auf den Standardwert von 30 Sekunden.
     * </p>
     *
     * @param status Der aktuelle Spielstatus
     * @param aktuelleRunde Die aktuelle Runde
     * @param aktuellerZug Der aktuelle Zug
     * @param eigenePunkte Die Punkte des Spielers
     * @param alleKarten Map mit allen ausgespielten Karten
     * @param gewinner Der Name des Gewinners
     * @param handKarten Die Karten in der Hand des Spielers
     */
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

    /**
     * Gibt eine String-Repraesentation des Spielstatus-DTO zurueck.
     *
     * @return Eine formatierte String-Repraesentation
     */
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