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
 * <p>
 * Diese Klasse verarbeitet eingehende JSON-Anfragen fuer Spielaktionen
 * vom Client. Sie delegiert die Geschaeftslogik an den {@link SpielService}
 * und gibt standardisierte JSON-Antworten zurueck.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Verarbeitung von Kartenwahlen</li>
 *     <li>Abrufen des Spielstatus</li>
 *     <li>Fortsetzen des Spiels nach der REVEAL-Phase</li>
 *     <li>Beenden des Spiels</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 4.2 - Mit erweiterten Debug-Logs
 * @see SpielService
 * @see SpielSession
 * @see KartenWahlDTO
 */
public class SpielController {

    private final SpielService spielService;

    /**
     * Konstruktor fuer den SpielController.
     *
     * @param spielService Der SpielService fuer die Geschaeftslogik
     */
    public SpielController(SpielService spielService) {
        this.spielService = spielService;
        System.out.println("SpielController initialisiert");
    }

    // ============================================================
    // 1. KARTENWAHL
    // ============================================================

    /**
     * Verarbeitet die Kartenwahl eines Spielers.
     * <p>
     * Erwartet einen JSON-String, der in ein {@link KartenWahlDTO} konvertiert wird.
     * Validiert die Eingaben und delegiert die Kartenwahl an den SpielService.
     * </p>
     *
     * @param requestBody JSON-String mit der Kartenwahl
     * @return JSON-Antwort: Erfolgsmeldung oder Fehlernachricht
     */
    public String waehleKarte(String requestBody) {
        System.out.println("[SERVER] SpielController.waehleKarte() AUFGERUFEN!");
        System.out.println("[SERVER] Request Body: " + requestBody);

        try {
            KartenWahlDTO dto = Json.fromJson(requestBody, KartenWahlDTO.class);
            System.out.println("[SERVER] DTO: " + (dto != null ? "OK" : "NULL"));

            if (dto == null) {
                System.err.println("[SERVER] DTO ist null!");
                return Json.toJson(new ErrorResponse("DTO null"));
            }

            System.out.println("[SERVER] RaumName vom Client: '" + dto.raumName() + "'");
            System.out.println("[SERVER] Spieler: " + dto.spielerName());
            System.out.println("[SERVER] Karte: " + dto.kartenName());
            System.out.println("[SERVER] Runde: " + dto.runde() + ", Zug: " + dto.zug());

            // Alle verfuegbaren Sessions anzeigen
            System.out.println("[SERVER] SESSIONS VERFUEGBAR (" + spielService.getAktiveSessions().size() + "):");
            for (SpielSession s : spielService.getAktiveSessions()) {
                System.out.println("   - RaumName: '" + s.getRaumName() + "' (ID: " + s.getRaumId() + ")");
                System.out.println("     Runde: " + s.getAktuelleRunde() + ", Zug: " + s.getAktuellerZug());
                System.out.println("     Status: " + s.getSpielStatus());
                System.out.println("     Spieler: " + s.getSpielerAnzahl());
            }

            // 1. Session finden
            SpielSession session = spielService.getSessionByName(dto.raumName());
            if (session == null) {
                System.err.println("[SERVER] SESSION NICHT GEFUNDEN fuer RaumName: '" + dto.raumName() + "'");
                return Json.toJson(new ErrorResponse("Session nicht gefunden fuer: " + dto.raumName()));
            }
            System.out.println("[SERVER] SESSION GEFUNDEN: " + session.getRaumName());

            // 2. Spieler-ID finden
            String spielerId = null;
            for (Map.Entry<String, Spieler> entry : session.getSpieler().entrySet()) {
                if (entry.getValue().getBenutzername().equals(dto.spielerName())) {
                    spielerId = entry.getKey();
                    break;
                }
            }

            if (spielerId == null) {
                System.err.println("[SERVER] SPIELER NICHT GEFUNDEN: " + dto.spielerName());
                return Json.toJson(new ErrorResponse("Spieler nicht gefunden: " + dto.spielerName()));
            }
            System.out.println("[SERVER] SPIELER ID: " + spielerId);

            System.out.println("[SpielController] Rufe spielService.waehleKarte() auf...");
            System.out.println("   raumName: " + dto.raumName());
            System.out.println("   spielerName: " + dto.spielerName());
            System.out.println("   kartenName: " + dto.kartenName());
            System.out.println("   runde: " + dto.runde() + ", zug: " + dto.zug());

            boolean result = spielService.waehleKarte(
                    dto.raumName(),
                    dto.spielerName(),
                    dto.kartenName(),
                    dto.runde(),
                    dto.zug()
            );

            System.out.println("[SpielController] spielService.waehleKarte() retourniert: " + result);

            if (result) {
                System.out.println("[SERVER] waehleKarte erfolgreich");
                return Json.toJson(new SuccessResponse("Karte gewaehlt"));
            } else {
                System.err.println("[SERVER] waehleKarte fehlgeschlagen");
                return Json.toJson(new ErrorResponse("Fehler beim Waehlen der Karte"));
            }

        } catch (Exception e) {
            System.err.println("[SERVER] EXCEPTION: " + e.getMessage());
            e.printStackTrace();
            return Json.toJson(new ErrorResponse("Fehler: " + e.getMessage()));
        }
    }

    // ============================================================
    // 2. SPIELSTATUS
    // ============================================================

    /**
     * Ruft den aktuellen Spielstatus fuer einen Raum und Spieler ab.
     *
     * @param raumName Der Name des Raums
     * @param spielerName Der Name des Spielers
     * @return JSON-Antwort: Spielstatus oder Fehlernachricht
     */
    public String getSpielStatus(String raumName, String spielerName) {
        try {
            System.out.println("=== [SERVER] getSpielStatus ===");
            System.out.println("[SERVER] RaumName: '" + raumName + "'");
            System.out.println("[SERVER] SpielerName: " + spielerName);

            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            if (spielService == null) {
                return Json.toJson(new ErrorResponse("Interner Fehler"));
            }

            if (!spielService.isSessionActive(raumName)) {
                System.out.println("[SERVER] Keine aktive Session");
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
                System.err.println("[SERVER] Session nicht gefunden");
                return Json.toJson(new ErrorResponse("Session nicht gefunden"));
            }

            if ("WAITING".equals(session.getSpielStatus())) {
                int zug = session.getAktuellerZug();
                int anzahlGewaehlt = session.getAnzahlGewaehlt(zug);
                int spielerAnzahl = session.getSpielerAnzahl();
                System.out.println("[SERVER] gewaehlteKarten fuer Zug " + zug + ": " + session.getKartenFuerZug(zug));
                System.out.println("[SERVER] " + anzahlGewaehlt + "/" + spielerAnzahl + " Spieler haben gewaehlt");

                if (anzahlGewaehlt >= spielerAnzahl) {
                    System.out.println("[SERVER] ALLE HABEN GEWAEHLT - REVEAL");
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

    /**
     * Ruft den aktuellen Spielstatus fuer einen Raum ab.
     *
     * @param raumName Der Name des Raums
     * @return JSON-Antwort: Spielstatus oder Fehlernachricht
     */
    public String getSpielStatus(String raumName) {
        return getSpielStatus(raumName, null);
    }

    // ============================================================
    // 3. CONTINUE SPIEL
    // ============================================================

    /**
     * Setzt das Spiel nach der REVEAL-Phase fort.
     * <p>
     * Erwartet einen JSON-String mit dem Raumnamen und leitet den
     * naechsten Spielzug ein.
     * </p>
     *
     * @param requestBody JSON-String mit dem Raumnamen
     * @return JSON-Antwort: Erfolgsmeldung oder Fehlernachricht
     */
    public String continueSpiel(String requestBody) {
        try {
            System.out.println("=== [SERVER] continueSpiel ===");
            Map<String, String> data = Json.fromJson(requestBody, Map.class);
            if (data == null) {
                return Json.toJson(new ErrorResponse("Ungueltige Anfrage"));
            }

            String raumName = data.get("raumName");
            if (raumName == null || raumName.isEmpty()) {
                return Json.toJson(new ErrorResponse("Raumname fehlt"));
            }

            System.out.println("[SERVER] continueSpiel fuer Raum: " + raumName);
            boolean success = spielService.continueSpiel(raumName);
            System.out.println("[SERVER] continueSpiel Ergebnis: " + success);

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

    /**
     * Beendet das Spiel und ermittelt den Gewinner.
     *
     * @param requestBody JSON-String mit dem Raumnamen
     * @return JSON-Antwort: Gewinner und Punktestaende oder Fehlernachricht
     */
    public String beendeSpiel(String requestBody) {
        try {
            System.out.println("=== [SERVER] beendeSpiel ===");
            Map<String, String> data = Json.fromJson(requestBody, Map.class);
            if (data == null) {
                return Json.toJson(new ErrorResponse("Ungueltige Anfrage"));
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

    /**
     * Prueft, ob eine Spielsession aktiv ist.
     *
     * @param raumName Der Name des Raums
     * @return true, wenn eine aktive Session existiert
     */
    public boolean isSessionActive(String raumName) {
        if (spielService == null) return false;
        return spielService.isSessionActive(raumName);
    }

    /**
     * Gibt die Spielsession fuer einen Raum zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Die Spielsession oder null
     */
    public SpielSession getSession(String raumName) {
        if (spielService == null) return null;
        return spielService.getSessionByName(raumName);
    }

    /**
     * Fuehrt die Bot-Zuege fuer einen Raum aus.
     *
     * @param raumName Der Name des Raums
     * @return Die Anzahl der ausgeführten Bot-Zuege
     */
    public int fuehreBotZuegeAus(String raumName) {
        if (spielService == null) return 0;
        return spielService.fuehreBotZuegeAus(raumName);
    }
}