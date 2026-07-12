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
 * <p>
 * Der {@code SpielStatusHandler} akzeptiert ausschliesslich GET-Anfragen.
 * Er fragt den aktuellen Spielstatus fuer einen Raum ab und gibt diesen
 * als JSON-Antwort an den Client zurueck.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode (nur GET erlaubt)</li>
 *     <li>Auslesen der Query-Parameter (raumName, spielerName)</li>
 *     <li>Abfrage des Spielstatus vom SpielService</li>
 *     <li>Rueckgabe einer JSON-Antwort an den Client</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see LobbyService
 * @see SpielService
 * @see SpielStatusDTO
 * @see com.sun.net.httpserver.HttpHandler
 */
public class SpielStatusHandler implements HttpHandler {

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
     * Verarbeitet eingehende HTTP-Anfragen zur Abfrage des Spielstatus.
     * <p>
     * Nur GET-Anfragen sind erlaubt. Die Query-Parameter "raumName" und
     * "spielerName" werden ausgelesen und an den SpielService weitergegeben.
     * </p>
     * <p>
     * Moegliche Antworten:
     * <ul>
     *   <li>200 OK: Spielstatus erfolgreich abgerufen</li>
     *   <li>400 Bad Request: Raumname fehlt</li>
     *   <li>404 Not Found: Session nicht gefunden</li>
     *   <li>405 Method Not Allowed: Nur GET erlaubt</li>
     *   <li>500 Internal Server Error: Interner Server-Fehler</li>
     * </ul>
     * </p>
     *
     * @param exchange das HttpExchange-Objekt, das Request und Response kapselt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            String query = exchange.getRequestURI().getQuery();
            String raumName = extractQueryParam(query, "raumName");
            String spielerName = extractQueryParam(query, "spielerName");

            System.out.println("=== SpielStatusHandler ===");
            System.out.println("Raum: " + raumName);
            System.out.println("Spieler: " + spielerName);

            if (raumName == null || raumName.isEmpty()) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Raumname fehlt")), 400);
                return;
            }

            SpielService spielService = lobbyService.getSpielService();

            if (!spielService.isSessionActive(raumName)) {
                System.out.println("Keine aktive Session fuer Raum: " + raumName);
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

            SpielSession session = spielService.getSessionByName(raumName);
            if (session == null) {
                System.err.println("Session nicht gefunden fuer Raum: " + raumName);
                sendResponse(exchange, Json.toJson(new ErrorResponse("Session nicht gefunden")), 404);
                return;
            }

            System.out.println("=== SpielStatusHandler: Status " + session.getSpielStatus() + " ===");
            System.out.println("Spieler in Session: " + session.getSpielerAnzahl());
            System.out.println("Aktueller Zug: " + session.getAktuellerZug());

            for (Map.Entry<String, Spieler> entry : session.getSpieler().entrySet()) {
                Spieler s = entry.getValue();
                System.out.println("  - " + s.getBenutzername() + " (Bot? " + s.getBenutzername().startsWith("Bot_") + ")");
            }

            if ("WAITING".equals(session.getSpielStatus())) {
                // Prueft ob alle Spieler gewaehlt haben (als Fallback)
                int zug = session.getAktuellerZug();
                int anzahlGewaehlt = session.getAnzahlGewaehlt(zug);
                int spielerAnzahl = session.getSpielerAnzahl();

                System.out.println(anzahlGewaehlt + "/" + spielerAnzahl + " Spieler haben gewaehlt");

                if (anzahlGewaehlt >= spielerAnzahl && anzahlGewaehlt > 0) {
                    System.out.println("Fallback: ALLE SPIELER HABEN GEWAEHLT - setze REVEAL");
                    Map<String, String> karten = session.getAktuelleKartenMitNamen();
                    session.setGewaehlteKartenFuerEnthuellung(karten);
                    session.setSpielStatus("REVEAL");
                    session.setTimerSekunden(0);
                    // Nur Status setzen, continueSpiel() wird NICHT aufgerufen (wird von waehleKarte() aufgerufen)
                } else {
                    System.out.println("Warte auf Spieler: " + anzahlGewaehlt + "/" + spielerAnzahl);
                }
            }

            if ("REVEAL".equals(session.getSpielStatus())) {
                Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();
                if (karten == null || karten.isEmpty()) {
                    karten = session.getAktuelleKartenMitNamen();
                    if (karten != null && !karten.isEmpty()) {
                        session.setGewaehlteKartenFuerEnthuellung(karten);
                        System.out.println("REVEAL: Karten abgerufen: " + karten);
                    }
                }
                System.out.println("REVEAL: Sende Karten: " + karten);
            }

            if (spielerName != null && !spielerName.isEmpty()) {
                SpielStatusDTO statusDTO = spielService.getSpielStatus(raumName, spielerName);
                sendResponse(exchange, Json.toJson(statusDTO), 200);
                return;
            }

            String status = session.getSpielStatus();
            int runde = session.getAktuelleRunde();
            int zug = session.getAktuellerZug();
            Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();

            // Wenn die temporaeren Karten geloescht wurden, verwende die persistenten Karten
            if (karten == null || karten.isEmpty()) {
                karten = session.getLetzteAngezeigteKarten();
                if (karten != null && !karten.isEmpty()) {
                    System.out.println("[SpielStatusHandler] Verwende persistente Karten (Polling-Recovery): " + karten.size() + " Karten");
                }
            }

            if (karten == null) karten = Map.of();
            int timerSekunden = Math.max(0, session.getTimerSekunden());

            SpielStatusDTO statusDTO = new SpielStatusDTO(
                    status,
                    runde,
                    zug,
                    0,
                    karten,
                    null,
                    null,
                    timerSekunden
            );

            System.out.println("Sende Status " + status + " mit " + karten.size() + " Karten");
            sendResponse(exchange, Json.toJson(statusDTO), 200);

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage())), 500);
        }
    }

    /**
     * Extrahiert einen Query-Parameter aus der Query-String.
     *
     * @param query Der vollstaendige Query-String
     * @param param Der Name des gesuchten Parameters
     * @return Der Wert des Parameters oder null
     */
    private String extractQueryParam(String query, String param) {
        if (query == null) return null;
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
     * @param response Der JSON-Antwort-String
     * @param statusCode Der HTTP-Statuscode
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}