package org.sushi.server.controller;

import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.util.Json;

public class SpielController {

    private final SpielService spielService;

    public SpielController(SpielService spielService) {
        this.spielService = spielService;
    }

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

            if (!success) {
                return Json.toJson(new ErrorResponse("Fehler bei der Kartenwahl"));
            }

            if (spielService.alleSpielerHabenGewaehlt(dto.raumName())) {
                System.out.println("Alle Spieler haben gewählt! Führe Kartenweitergabe durch...");
                spielService.gebeKartenWeiter(dto.raumName());
                spielService.synchronisiereStatus(dto.raumName());
            }

            return Json.toJson(new SuccessResponse("Karte gewählt"));

        } catch (Exception e) {
            System.err.println("Fehler in waehleKarte: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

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

    public String getSpielStatus(String raumName) {
        return getSpielStatus(raumName, null);
    }
}
