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
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controller fuer Spiel-bezogene Anfragen auf dem Server.
 *
 * @author SEP Gruppe 06
 * @version 4.2 - Mit erweiterten Debug-Logs
 */
public class SpielController {

    private final SpielService spielService;

    public SpielController(SpielService spielService) {
        this.spielService = spielService;
        System.out.println("✅ SpielController initialisiert");
    }

    // ============================================================
    // 1. KARTENWAHL - AVEC LOGS DÉTAILLÉS
    // ============================================================

    public String waehleKarte(String requestBody) {
        // 🔥 LOG CRITIQUE
        System.out.println("🔥🔥🔥 [SERVER] SpielController.waehleKarte() A ETE APPELE !!! 🔥🔥🔥");
        System.out.println("📦 [SERVER] Request Body: " + requestBody);

        try {
            KartenWahlDTO dto = Json.fromJson(requestBody, KartenWahlDTO.class);
            System.out.println("📊 [SERVER] DTO: " + (dto != null ? "OK" : "NULL"));

            if (dto == null) {
                System.err.println("❌ [SERVER] DTO ist null!");
                return Json.toJson(new ErrorResponse("DTO null"));
            }

            System.out.println("📌 [SERVER] RaumName vom Client: '" + dto.raumName() + "'");
            System.out.println("👤 [SERVER] Spieler: " + dto.spielerName());
            System.out.println("🃏 [SERVER] Karte: " + dto.kartenName());
            System.out.println("🔄 [SERVER] Runde: " + dto.runde() + ", Zug: " + dto.zug());

            // Afficher toutes les sessions disponibles
            System.out.println("📊 [SERVER] SESSIONS DISPONIBLES (" + spielService.getAktiveSessions().size() + "):");
            for (SpielSession s : spielService.getAktiveSessions()) {
                System.out.println("   - RaumName: '" + s.getRaumName() + "' (ID: " + s.getRaumId() + ")");
                System.out.println("     Runde: " + s.getAktuelleRunde() + ", Zug: " + s.getAktuellerZug());
                System.out.println("     Status: " + s.getSpielStatus());
                System.out.println("     Spieler: " + s.getSpielerAnzahl());
            }

            // 1. Session finden
            SpielSession session = spielService.getSessionByName(dto.raumName());
            if (session == null) {
                System.err.println("❌ [SERVER] SESSION NICHT GEFUNDEN fuer RaumName: '" + dto.raumName() + "'");
                return Json.toJson(new ErrorResponse("Session nicht gefunden für: " + dto.raumName()));
            }
            System.out.println("✅ [SERVER] SESSION GEFUNDEN: " + session.getRaumName());

            // 2. Spieler-ID finden
            String spielerId = null;
            for (Map.Entry<String, Spieler> entry : session.getSpieler().entrySet()) {
                if (entry.getValue().getBenutzername().equals(dto.spielerName())) {
                    spielerId = entry.getKey();
                    break;
                }
            }

            if (spielerId == null) {
                System.err.println("❌ [SERVER] SPIELER NICHT GEFUNDEN: " + dto.spielerName());
                return Json.toJson(new ErrorResponse("Spieler nicht gefunden: " + dto.spielerName()));
            }
            System.out.println("✅ [SERVER] SPIELER ID: " + spielerId);

            // ✅ AJOUTER CE LOG CRITIQUE
            System.out.println("🔥🔥🔥 [SpielController] Rufe spielService.waehleKarte() auf...");
            System.out.println("   📌 raumName: " + dto.raumName());
            System.out.println("   📌 spielerName: " + dto.spielerName());
            System.out.println("   📌 kartenName: " + dto.kartenName());
            System.out.println("   📌 runde: " + dto.runde() + ", zug: " + dto.zug());

            boolean result = spielService.waehleKarte(
                    dto.raumName(),
                    dto.spielerName(),
                    dto.kartenName(),
                    dto.runde(),
                    dto.zug()
            );

            System.out.println("🔥🔥🔥 [SpielController] spielService.waehleKarte() retourné: " + result);

            if (result) {
                System.out.println("✅ [SERVER] waehleKarte erfolgreich");
                return Json.toJson(new SuccessResponse("Karte gewaehlt"));
            } else {
                System.err.println("❌ [SERVER] waehleKarte fehlgeschlagen");
                return Json.toJson(new ErrorResponse("Fehler beim Wählen der Karte"));
            }

        } catch (Exception e) {
            System.err.println("❌ [SERVER] EXCEPTION: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    // ============================================================
    // 2. SPIELSTATUS
    // ============================================================

    public String getSpielStatus(String raumName, String spielerName) {
        try {
            System.out.println("=== 📊 [SERVER] getSpielStatus ===");
            System.out.println("📌 [SERVER] RaumName: '" + raumName + "'");
            System.out.println("👤 [SERVER] SpielerName: " + spielerName);

            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            if (spielService == null) {
                return Json.toJson(new ErrorResponse("Interner Fehler"));
            }

            if (!spielService.isSessionActive(raumName)) {
                System.out.println("⚠️ [SERVER] Keine aktive Session");
                SpielStatusDTO statusDTO = new SpielStatusDTO(
                        "NO_GAME",
                        0,
                        0,
                        0,
                        Map.of(),
                        null,
                        null,
                        0
                );
                return Json.toJson(statusDTO);
            }

            SpielSession session = spielService.getSessionByName(raumName);
            if (session == null) {
                System.err.println("❌ [SERVER] Session nicht gefunden");
                return Json.toJson(new ErrorResponse("Session nicht gefunden"));
            }

            if ("WAITING".equals(session.getSpielStatus())) {
                int zug = session.getAktuellerZug();
                int anzahlGewaehlt = session.getAnzahlGewaehlt(zug);
                int spielerAnzahl = session.getSpielerAnzahl();
                System.out.println("📊 [SERVER] gewaehlteKarten für Zug " + zug + ": " + session.getKartenFuerZug(zug));
                System.out.println("📊 [SERVER] " + anzahlGewaehlt + "/" + spielerAnzahl + " Spieler haben gewählt");

                if (anzahlGewaehlt >= spielerAnzahl) {
                    System.out.println("🎉 [SERVER] ALLE HABEN GEWÄHLT - REVEAL");
                    session.setSpielStatus("REVEAL");
                    Map<String, String> karten = session.getAktuelleKartenMitNamen();
                    session.setGewaehlteKartenFuerEnthuellung(karten);
                    session.setTimerSekunden(0);
                    spielService.continueSpiel(raumName);
                }
            }

            if (spielerName != null && !spielerName.isEmpty()) {
                return Json.toJson(spielService.getSpielStatus(raumName, spielerName));
            }

            String status = session.getSpielStatus();
            int runde = session.getAktuelleRunde();
            int zug = session.getAktuellerZug();
            Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();
            if (karten == null) karten = Map.of();
            int timerSekunden = Math.max(0, session.getTimerSekunden());

            SpielStatusDTO statusDTO = new SpielStatusDTO(
                    status, runde, zug, 0, karten, null, null, timerSekunden
            );

            return Json.toJson(statusDTO);

        } catch (Exception e) {
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    public String getSpielStatus(String raumName) {
        return getSpielStatus(raumName, null);
    }

    // ============================================================
    // 3. CONTINUE SPIEL
    // ============================================================

    public String continueSpiel(String requestBody) {
        try {
            System.out.println("=== 🔄 [SERVER] continueSpiel ===");
            Map<String, String> data = Json.fromJson(requestBody, Map.class);
            if (data == null) {
                return Json.toJson(new ErrorResponse("Ungültige Anfrage"));
            }

            String raumName = data.get("raumName");
            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            System.out.println("📌 [SERVER] continueSpiel für Raum: " + raumName);
            boolean success = spielService.continueSpiel(raumName);
            System.out.println("📊 [SERVER] continueSpiel Ergebnis: " + success);

            if (success) {
                return Json.toJson(new SuccessResponse("Spiel fortgesetzt"));
            } else {
                return Json.toJson(new ErrorResponse("Fehler beim Fortsetzen"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    // ============================================================
    // 4. SPIEL BEENDEN
    // ============================================================

    public String beendeSpiel(String requestBody) {
        try {
            System.out.println("=== 🏆 [SERVER] beendeSpiel ===");
            Map<String, String> data = Json.fromJson(requestBody, Map.class);
            if (data == null) {
                return Json.toJson(new ErrorResponse("Ungültige Anfrage"));
            }

            String raumName = data.get("raumName");
            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            String gewinner = spielService.beendeSpiel(raumName);
            Map<String, Integer> punktestaende = spielService.getPunktestaende(raumName);

            Map<String, Object> response = new HashMap<>();
            response.put("gewinner", gewinner != null ? gewinner : "Unbekannt");
            response.put("punktestaende", punktestaende != null ? punktestaende : Map.of());
            response.put("success", true);

            return Json.toJson(response);

        } catch (Exception e) {
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    // ============================================================
    // 5. HILFSMETHODEN
    // ============================================================

    public boolean isSessionActive(String raumName) {
        if (spielService == null) return false;
        return spielService.isSessionActive(raumName);
    }

    public SpielSession getSession(String raumName) {
        if (spielService == null) return null;
        return spielService.getSessionByName(raumName);
    }

    public int fuehreBotZuegeAus(String raumName) {
        if (spielService == null) return 0;
        return spielService.fuehreBotZuegeAus(raumName);
    }
}