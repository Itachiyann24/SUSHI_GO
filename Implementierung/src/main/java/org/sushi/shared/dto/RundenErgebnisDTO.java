package org.sushi.shared.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO fuer das Ergebnis einer Spielrunde.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Ergebnisse
 * einer abgeschlossenen Runde vom Server an den Client zu uebertragen.
 * Es enthaelt Informationen ueber die gespielten Karten, die Punkte
 * und die aktuelle Rundenanzahl.
 * </p>
 * <p>
 * Typische Verwendungszwecke sind:
 * <ul>
 *   <li>Anzeige der ausgespielten Karten nach der REVEAL-Phase</li>
 *   <li>Uebertragung der Punktestaende nach einer Runde</li>
 *   <li>Information ueber die naechste Runde</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.SpielService#werteRundeAus(String)
 * @see SpielStatusDTO
 */
public class RundenErgebnisDTO {

    // TODO: Felder fuer Runden-Ergebnisse hinzufuegen:
    // - int rundenNummer
    // - Map<String, String> gespielteKarten (Spielername -> Kartenname)
    // - Map<String, Integer> punktestaende (Spielername -> Punkte)
    // - List<String> kartenInHand (Karten des aktuellen Spielers)
    // - boolean istLetzteRunde

    /**
     * Standardkonstruktor fuer das RundenErgebnisDTO.
     */
    public RundenErgebnisDTO() {
        // Standardkonstruktor
    }
}