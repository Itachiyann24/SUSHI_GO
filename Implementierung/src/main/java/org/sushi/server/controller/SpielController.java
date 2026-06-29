package org.sushi.server.controller;

import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.model.SpielSession;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller fuer Spiel-bezogene Anfragen auf dem Server.
 *
 * Diese Klasse verarbeitet:
 * - Kartenwahl eines Spielers (POST /spiel/waehleKarte)
 * - Abfrage des Spielstatus (GET /spiel/status)
 * - Fortsetzung des Spiels nach REVEAL (POST /spiel/continue)
 * - Beenden des Spiels (POST /spiel/ende)
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class SpielController {

    /** Service fuer die Spiel-Logik */
    private final SpielService spielService;

    /**
     * Konstruktor fuer den SpielController.
     *
     * @param spielService Der SpielService fuer die Geschaeftslogik
     */
    public SpielController(SpielService spielService) {
        this.spielService = spielService;
    }

    // ============================================================
    // KARTENWAHL
    // ============================================================

    /**
     * Verarbeitet die Kartenwahl eines Spielers.
     *
     * @param requestBody JSON-String mit den Wahldaten
     * @return JSON-Antwort mit Erfolgs- oder Fehlermeldung
     */
    public String waehleKarte(String requestBody) {
        try {
            System.out.println("=== waehleKarte ===");
            System.out.println("Request: " + requestBody);

            KartenWahlDTO dto = Json.fromJson(requestBody, KartenWahlDTO.class);

            if (dto == null || dto.spielerName() == null || dto.kartenName() == null) {
                return Json.toJson(new ErrorResponse("Ungueltige Kartenwahl"));
            }

            boolean success = spielService.waehleKarte(
                    dto.raumName(),
                    dto.spielerName(),
                    dto.kartenName(),
                    dto.runde(),
                    dto.zug()
            );

            if (!success) {
                return Json.toJson(new ErrorResponse("Fehler bei der Kartenwahl"));
            }

            return Json.toJson(new SuccessResponse("Karte gewaehlt"));

        } catch (Exception e) {
            System.err.println("Fehler in waehleKarte: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    // ============================================================
    // SPIELSTATUS
    // ============================================================

    /**
     * Gibt den aktuellen Spielstatus fuer einen Spieler zurueck.
     *
     * @param raumName Der Name des Raums
     * @param spielerName Der Name des Spielers
     * @return JSON-Antwort mit dem Spielstatus
     */
    public String getSpielStatus(String raumName, String spielerName) {
        try {
            System.out.println("=== getSpielStatus ===");
            System.out.println("RaumName: " + raumName);
            System.out.println("SpielerName: " + spielerName);

            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            if (!spielService.isSessionActive(raumName)) {
                return Json.toJson(new ErrorResponse("Kein aktives Spiel in diesem Raum"));
            }

            spielService.fuehreBotZuegeAus(raumName);
            spielService.synchronisiereStatus(raumName);

            SpielStatusDTO dto = spielService.getSpielStatus(raumName, spielerName);
            String jsonResponse = Json.toJson(dto);
            System.out.println("Antwort: " + jsonResponse);
            return jsonResponse;

        } catch (Exception e) {
            System.err.println("Fehler in getSpielStatus: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    /**
     * Gibt den aktuellen Spielstatus zurueck (ohne Spieler-spezifische Daten).
     *
     * @param raumName Der Name des Raums
     * @return JSON-Antwort mit dem Spielstatus
     */
    public String getSpielStatus(String raumName) {
        return getSpielStatus(raumName, null);
    }

    // ============================================================
    // CONTINUE SPIEL
    // ============================================================

    /**
     * Verarbeitet die Anfrage zum Fortsetzen des Spiels nach der REVEAL-Phase.
     * Diese Methode wird vom Client aufgerufen, nachdem alle Karten aufgedeckt wurden.
     * Sie gibt die Karten weiter und startet den naechsten Zug oder die naechste Runde.
     *
     * @param requestBody JSON-String mit raumName und spielerName
     * @return JSON-Antwort mit Erfolgs- oder Fehlermeldung
     */
    public String continueSpiel(String requestBody) {
        try {
            System.out.println("=== continueSpiel (Controller) ===");
            System.out.println("Request: " + requestBody);

            // Request parsen
            Map<String, String> data = Json.fromJson(requestBody, Map.class);
            if (data == null) {
                return Json.toJson(new ErrorResponse("Ungueltige Anfrage"));
            }

            String raumName = data.get("raumName");
            String spielerName = data.get("spielerName");

            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            if (spielerName == null || spielerName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Spielername fehlt"));
            }

            // Pruefen ob die Session existiert
            SpielSession session = spielService.getSessionByName(raumName);
            if (session == null) {
                return Json.toJson(new ErrorResponse("Session nicht gefunden"));
            }

            // Pruefen ob der Spieler in der Session ist
            boolean isInSession = false;
            for (Spieler s : session.getSpieler().values()) {
                if (s.getBenutzername().equals(spielerName)) {
                    isInSession = true;
                    break;
                }
            }

            if (!isInSession) {
                return Json.toJson(new ErrorResponse("Spieler nicht in der Session"));
            }

            // Spiel fortsetzen
            boolean success = spielService.continueSpiel(raumName);

            if (success) {
                System.out.println("Spiel erfolgreich fortgesetzt fuer Raum: " + raumName);
                return Json.toJson(new SuccessResponse("Spiel fortgesetzt"));
            } else {
                return Json.toJson(new ErrorResponse("Fehler beim Fortsetzen des Spiels"));
            }

        } catch (Exception e) {
            System.err.println("Fehler in continueSpiel: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    // ============================================================
    // SPIEL BEENDEN - NEU
    // ============================================================

    /**
     * Beendet das Spiel und gibt den Gewinner zurueck.
     *
     * @param requestBody JSON mit raumName
     * @return JSON mit Gewinner und Punktestaenden
     */
    public String beendeSpiel(String requestBody) {
        try {
            System.out.println("=== beendeSpiel (Controller) ===");
            System.out.println("Request: " + requestBody);

            Map<String, String> data = Json.fromJson(requestBody, Map.class);
            if (data == null) {
                return Json.toJson(new ErrorResponse("Ungueltige Anfrage"));
            }

            String raumName = data.get("raumName");
            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            // Spiel beenden und Gewinner ermitteln
            String gewinner = spielService.beendeSpiel(raumName);
            Map<String, Integer> punktestaende = spielService.getPunktestaende(raumName);

            // Antwort zusammenbauen
            Map<String, Object> response = new HashMap<>();
            response.put("gewinner", gewinner != null ? gewinner : "Unbekannt");
            response.put("punktestaende", punktestaende != null ? punktestaende : Map.of());
            response.put("success", true);

            System.out.println("Spiel beendet. Gewinner: " + gewinner);
            return Json.toJson(response);

        } catch (Exception e) {
            System.err.println("Fehler in beendeSpiel: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }
}