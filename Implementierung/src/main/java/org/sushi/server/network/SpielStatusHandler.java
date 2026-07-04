package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.model.SpielSession;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.net.URLDecoder;
import java.util.Map;

/**
 * HTTP-Handler fuer die Abfrage des Spielstatus.
 *
 * Diese Klasse verarbeitet GET-Anfragen an /spiel/status und gibt
 * den aktuellen Spielstatus fuer einen bestimmten Raum zurueck.
 *
 * Der Handler unterstuetzt folgende Query-Parameter:
 * - raumName: Der Name des Raums (Pflicht)
 * - spielerName: Der Name des Spielers (optional)
 *
 * @author SEP Gruppe 06
 * @version 7.0
 */
public class SpielStatusHandler implements HttpHandler {

    /** Service fuer Lobby-Operationen */
    private final LobbyService lobbyService;

    /**
     * Konstruktor fuer den SpielStatusHandler.
     *
     * @param lobbyService Der LobbyService fuer den Zugriff auf den SpielService
     */
    public SpielStatusHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen.
     * Nur GET-Anfragen werden akzeptiert.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen oder Schreiben
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Nur GET-Anfragen erlauben
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            // Query-Parameter auslesen
            String query = exchange.getRequestURI().getQuery();
            String raumName = extractQueryParam(query, "raumName");
            String spielerName = extractQueryParam(query, "spielerName");

            // Validierung: Raumname ist Pflicht
            if (raumName == null || raumName.isEmpty()) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Raumname fehlt")), 400);
                return;
            }

            // SpielService vom LobbyService holen
            SpielService spielService = lobbyService.getSpielService();

            // Pruefen ob eine aktive Session fuer den Raum existiert
            if (!spielService.isSessionActive(raumName)) {
                // Kein aktives Spiel -> NO_GAME Status zurueckgeben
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
                sendResponse(exchange, Json.toJson(statusDTO), 200);
                return;
            }

            // Session fuer den Raum abrufen
            SpielSession session = spielService.getSessionByName(raumName);
            if (session == null) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Session nicht gefunden")), 404);
                return;
            }

            // ============================================================
            // 1. FORCE LES BOTS A JOUER
            // ============================================================
            if ("WAITING".equals(session.getSpielStatus())) {
                System.out.println("=== SpielStatusHandler: Status WAITING ===");
                System.out.println("Spieler in Session: " + session.getSpielerAnzahl());

                // Afficher tous les joueurs
                for (Map.Entry<String, Spieler> entry : session.getSpieler().entrySet()) {
                    String id = entry.getKey();
                    Spieler s = entry.getValue();
                    boolean istBot = s.getBenutzername() != null && s.getBenutzername().startsWith("Bot_");
                    System.out.println("  - " + s.getBenutzername() + " (Bot? " + istBot + ", ID: " + id + ")");
                }

                // Force les bots à jouer
                int botZuege = spielService.fuehreBotZuegeAus(raumName);
                System.out.println("Bots ont joué: " + botZuege + " tours");

                // Verifier si tous les joueurs ont choisi
                int zug = session.getAktuellerZug();
                boolean alleGewaehlt = session.alleSpielerHabenGewaehlt(zug);
                System.out.println("Alle Spieler haben gewaehlt? " + alleGewaehlt);
                System.out.println("Anzahl gewaehlt: " + session.getAnzahlGewaehlt(zug) + "/" + session.getSpielerAnzahl());

                // ============================================================
                // 2. Verifier si des cartes sont en attente d'affichage
                //    UND le timer est à 0 (REVEAL en cours)
                // ============================================================
                Map<String, String> kartenFuerEnthuellung = session.getGewaehlteKartenFuerEnthuellung();
                int timerSekunden = session.getTimerSekunden();

                if (kartenFuerEnthuellung != null && !kartenFuerEnthuellung.isEmpty() && timerSekunden == 0) {
                    System.out.println(">>> Karten en attente d'affichage und Timer=0: " + kartenFuerEnthuellung);
                    System.out.println(">>> Force le passage en REVEAL <<<");
                    session.setSpielStatus("REVEAL");
                    // Timer bleibt auf 0
                }
                // ============================================================
                // 3. Si tous ont choisi et que le timer est > 0, passer en REVEAL
                // ============================================================
                else if (alleGewaehlt && timerSekunden > 0) {
                    System.out.println(">>> TOUS LES JOUEURS ONT CHOISI - FORCE REVEAL <<<");

                    // Récupérer les cartes
                    Map<String, String> karten = session.getAktuelleKartenMitNamen();
                    System.out.println("Karten: " + karten);

                    // Passer en REVEAL
                    session.setSpielStatus("REVEAL");
                    session.setGewaehlteKartenFuerEnthuellung(karten);
                    session.setTimerSekunden(0);
                }
            }

            // ============================================================
            // 4. Si le statut est REVEAL, s'assurer que les cartes sont envoyees
            // ============================================================
            if ("REVEAL".equals(session.getSpielStatus())) {
                Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();
                if (karten == null || karten.isEmpty()) {
                    // Fallback: Recuperer les cartes depuis la session
                    karten = session.getAktuelleKartenMitNamen();
                    if (karten != null && !karten.isEmpty()) {
                        session.setGewaehlteKartenFuerEnthuellung(karten);
                        System.out.println("REVEAL: Karten recuperees en fallback: " + karten);
                    }
                }
                System.out.println("REVEAL: Envoi des cartes: " + karten);
            }

            // Wenn ein Spielername uebergeben wurde, spieler-spezifischen Status abrufen
            if (spielerName != null && !spielerName.isEmpty()) {
                SpielStatusDTO statusDTO = spielService.getSpielStatus(raumName, spielerName);
                sendResponse(exchange, Json.toJson(statusDTO), 200);
                return;
            }

            // Allgemeinen Spielstatus abrufen
            String status = session.getSpielStatus();
            int runde = session.getAktuelleRunde();
            int zug = session.getAktuellerZug();

            // Karten fuer die REVEAL-Phase abrufen
            Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();

            // Wenn der Status REVEAL ist, aber keine Karten gespeichert sind,
            // die Karten von der Session holen
            if ((karten == null || karten.isEmpty()) && "REVEAL".equals(status)) {
                karten = spielService.getGewaehlteKarten(raumName);
                if (karten != null && !karten.isEmpty()) {
                    session.setGewaehlteKartenFuerEnthuellung(karten);
                }
            }

            // Pruefen ob das Spiel beendet ist (Runde 3 abgeschlossen)
            if (session.istRundeBeendet() && runde >= 3) {
                status = "GAME_END";
            }

            // Timer-Sekunden abrufen
            int timerSekunden = session.getTimerSekunden();
            if (timerSekunden < 0) {
                timerSekunden = 0;
            }

            // Karten null-sicher machen
            if (karten == null) {
                karten = Map.of();
            }

            // SpielStatusDTO erstellen - WICHTIG: karten wird immer mitgesendet
            SpielStatusDTO statusDTO = new SpielStatusDTO(
                    status,
                    runde,
                    zug,
                    0,
                    karten,  // ← Hier werden die Karten an den Client gesendet
                    null,
                    null,
                    timerSekunden
            );

            // Status als JSON zuruecksenden
            System.out.println("SpielStatusHandler: Sende Status " + status + " mit " + karten.size() + " Karten");
            System.out.println("SpielStatusHandler: Karten: " + karten);
            sendResponse(exchange, Json.toJson(statusDTO), 200);

        } catch (Exception e) {
            // Fehlerbehandlung
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage())), 500);
        }
    }

    /**
     * Extrahiert einen Query-Parameter aus der Query-String.
     *
     * @param query Die vollstaendige Query-String (z.B. "raumName=test&spielerName=spieler")
     * @param param Der Name des gesuchten Parameters
     * @return Der Wert des Parameters oder null, falls nicht gefunden
     */
    private String extractQueryParam(String query, String param) {
        if (query == null) {
            return null;
        }
        for (String part : query.split("&")) {
            String[] kv = part.split("=");
            if (kv.length == 2 && kv[0].equals(param)) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    /**
     * Sendet eine HTTP-Antwort an den Client.
     *
     * @param exchange Das HttpExchange-Objekt
     * @param response Die Antwort als JSON-String
     * @param statusCode Der HTTP-Statuscode (200, 400, 404, 500, etc.)
     * @throws IOException Bei Fehlern beim Schreiben der Antwort
     */
    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}