package org.sushi.server.controller;

import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.util.Json;

import java.util.Map;

/**
 * Controller für Spiel-bezogene HTTP-Anfragen (Server).
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SpielController {

    private final SpielService spielService;

    public SpielController(SpielService spielService) {
        this.spielService = spielService;
    }

    /**
     * Verarbeitet die Kartenwahl eines Spielers.
     */
    public String waehleKarte(String requestBody) {
        try {
            System.out.println("=== waehleKarte ===");
            System.out.println("Request: " + requestBody);

            KartenWahlDTO dto = Json.fromJson(requestBody, KartenWahlDTO.class);

            if (dto == null || dto.spielerName() == null || dto.kartenName() == null) {
                return Json.toJson(new ErrorResponse("Ungültige Kartenwahl"));
            }

            boolean success = spielService.waehleKarte(
                    dto.raumName(),
                    dto.spielerName(),
                    dto.kartenName(),
                    dto.runde(),
                    dto.zug()
            );

            if (success) {
                return Json.toJson(new SuccessResponse("Karte gewählt"));
            } else {
                return Json.toJson(new ErrorResponse("Fehler bei der Kartenwahl"));
            }

        } catch (Exception e) {
            System.err.println("Fehler in waehleKarte: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    /**
     * Gibt den aktuellen Spielstatus zurück.
     */
    public String getSpielStatus(String raumName) {
        try {
            System.out.println("=== getSpielStatus ===");
            System.out.println("RaumName: " + raumName);

            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            if (!spielService.isSessionActive(raumName)) {
                return Json.toJson(new ErrorResponse("Kein aktives Spiel in diesem Raum"));
            }

            boolean alleGewaehlt = spielService.alleSpielerHabenGewaehlt(raumName);
            Map<String, String> karten = spielService.getGewaehlteKarten(raumName);

            String status = alleGewaehlt ? "REVEAL" : "WAITING";

            SpielStatusDTO dto = new SpielStatusDTO(
                    status,
                    1,
                    1,
                    0,
                    alleGewaehlt ? karten : Map.of(),
                    null
            );

            String jsonResponse = Json.toJson(dto);
            System.out.println("Antwort: " + jsonResponse);
            return jsonResponse;

        } catch (Exception e) {
            System.err.println("Fehler in getSpielStatus: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }
}