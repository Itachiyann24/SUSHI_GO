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

public class SpielStatusHandler implements HttpHandler {

    private final LobbyService lobbyService;

    public SpielStatusHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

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

            System.out.println("=== 📊 SpielStatusHandler ===");
            System.out.println("📌 Raum: " + raumName);
            System.out.println("👤 Spieler: " + spielerName);

            if (raumName == null || raumName.isEmpty()) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Raumname fehlt")), 400);
                return;
            }

            SpielService spielService = lobbyService.getSpielService();

            if (!spielService.isSessionActive(raumName)) {
                System.out.println("⚠️ Keine aktive Session fuer Raum: " + raumName);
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
                System.err.println("❌ Session nicht gefunden fuer Raum: " + raumName);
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
                // ✅ Vérifie si tous les joueurs ont choisi (comme fallback)
                int zug = session.getAktuellerZug();
                int anzahlGewaehlt = session.getAnzahlGewaehlt(zug);
                int spielerAnzahl = session.getSpielerAnzahl();

                System.out.println("📊 " + anzahlGewaehlt + "/" + spielerAnzahl + " Spieler haben gewaehlt");

                if (anzahlGewaehlt >= spielerAnzahl && anzahlGewaehlt > 0) {
                    System.out.println("🎉 Fallback: TOUS LES JOUEURS ONT CHOISI - setze REVEAL");
                    Map<String, String> karten = session.getAktuelleKartenMitNamen();
                    session.setGewaehlteKartenFuerEnthuellung(karten);
                    session.setSpielStatus("REVEAL");
                    session.setTimerSekunden(0);
                    // ✅ Nur setze Status, rufe continueSpiel() NICHT auf (wird von waehleKarte() aufgerufen)
                } else {
                    System.out.println("⏳ Warte auf Spieler: " + anzahlGewaehlt + "/" + spielerAnzahl);
                }
            }

            if ("REVEAL".equals(session.getSpielStatus())) {
                Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();
                if (karten == null || karten.isEmpty()) {
                    karten = session.getAktuelleKartenMitNamen();
                    if (karten != null && !karten.isEmpty()) {
                        session.setGewaehlteKartenFuerEnthuellung(karten);
                        System.out.println("REVEAL: Karten recuperees: " + karten);
                    }
                }
                System.out.println("REVEAL: Envoi des cartes: " + karten);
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
             
            // ✅ Wenn die temporären Karten gelöscht wurden, verwende die persistenten Karten
            if (karten == null || karten.isEmpty()) {
                karten = session.getLetzteAngezeigteKarten();
                if (karten != null && !karten.isEmpty()) {
                    System.out.println("📤 [SpielStatusHandler] Verwende persistente Karten (Polling-Recovery): " + karten.size() + " Karten");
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

            System.out.println("📤 Sende Status " + status + " mit " + karten.size() + " Karten");
            sendResponse(exchange, Json.toJson(statusDTO), 200);

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage())), 500);
        }
    }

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

    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}