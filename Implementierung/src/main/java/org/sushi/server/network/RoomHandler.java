package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.DeleteRoomDTO;
import org.sushi.shared.dto.ErstelleRaumDTO;
import org.sushi.shared.dto.JoinRoomDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.dto.StartGameDTO;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import org.sushi.util.Json;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handler für HTTP-Anfragen bezüglich Spielräumen.
 *
 * Diese Klasse verarbeitet:
 * - POST /rooms/create - Erstellen eines neuen Spielraums
 * - POST /rooms/join   - Beitreten zu einem Spielraum
 * - GET  /rooms/list   - Auflisten aller Spielräume
 * - POST /rooms/delete - Löschen eines Spielraums (nur Host)
 * - POST /rooms/start  - Spiel starten (nur Host)
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class RoomHandler implements HttpHandler {

    /** Service für die Lobby-Logik (zentral) */
    private final LobbyService lobbyService;

    /**
     * Konstruktor für den RoomHandler.
     *
     * @param lobbyService Der LobbyService für die Geschäftslogik
     */
    public RoomHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // ========== LOG FÜR DEBUGGING ==========
        System.out.println("=== RoomHandler.handle() ===");
        System.out.println("Methode: " + method);
        System.out.println("Pfad: " + path);
        // =====================================

        // POST /rooms/create - Raum erstellen
        if ("POST".equals(method) && "/rooms/create".equals(path)) {
            handleCreateRoom(exchange);
        }
        // POST /rooms/join - Raum beitreten
        else if ("POST".equals(method) && "/rooms/join".equals(path)) {
            handleJoinRoom(exchange);
        }
        // GET /rooms/list - Räume auflisten
        else if ("GET".equals(method) && "/rooms/list".equals(path)) {
            handleListRooms(exchange);
        }
        // POST /rooms/delete - Raum löschen
        else if ("POST".equals(method) && "/rooms/delete".equals(path)) {
            handleDeleteRoom(exchange);
        }
        // POST /rooms/start - Spiel starten
        else if ("POST".equals(method) && "/rooms/start".equals(path)) {
            handleStartGame(exchange);
        }
        else {
            // Unbekannte Anfrage -> 404 Not Found
            exchange.sendResponseHeaders(404, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Erstellen eines neuen Spielraums.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleCreateRoom(HttpExchange exchange) throws IOException {
        System.out.println("=== handleCreateRoom() ===");
        try {
            // 1. Request Body lesen
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("RoomHandler - CreateRoom Request: " + body);

            // 2. JSON in DTO konvertieren
            ErstelleRaumDTO dto = Json.fromJson(body, ErstelleRaumDTO.class);

            // 3. Host als Spieler finden
            Spieler host = lobbyService.getSpielerByBenutzername(dto.host());
            if (host == null) {
                throw new IllegalArgumentException("Host nicht gefunden: " + dto.host());
            }

            // 4. Raum erstellen (Timer vom Client lesen)
            Spielraum raum = lobbyService.erstelleSpielraum(
                    dto.raumName(),
                    dto.maxSpieler(),
                    dto.passwort(),
                    host,
                    dto.timer()
            );

            // 5. SpielRaumDTO für die Antwort erstellen
            SpielerDTO hostDTO = host.toDto();

            // NEU: Spielerliste mit Host erstellen
            ArrayList<SpielerDTO> spielerList = new ArrayList<>();
            spielerList.add(hostDTO);

            SpielRaumDTO responseDTO = new SpielRaumDTO(
                    raum.getName(),
                    raum.getMaxSpieler(),
                    hostDTO,
                    spielerList,
                    raum.isPrivat(),
                    raum.getPassWort()
            );

            // 6. Response senden
            String response = Json.toJson(responseDTO);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();

            System.out.println("RoomHandler - Raum erstellt: " + raum.getName() + " (Timer: " + dto.timer() + "s)");

        } catch (IllegalArgumentException e) {
            // Fehler: Ungültige Anfrage (400 Bad Request)
            String error = String.format("{\"error\":\"%s\"}", e.getMessage());
            exchange.sendResponseHeaders(400, error.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(error.getBytes());
            os.close();
            System.err.println("RoomHandler - Fehler: " + e.getMessage());

        } catch (Exception e) {
            // Interner Serverfehler (500 Internal Server Error)
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Beitreten zu einem Spielraum.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleJoinRoom(HttpExchange exchange) throws IOException {
        System.out.println("=== handleJoinRoom() ===");
        try {
            // 1. Request Body lesen
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("RoomHandler - JoinRoom Request: " + body);

            // 2. JSON in DTO konvertieren
            JoinRoomDTO dto = Json.fromJson(body, JoinRoomDTO.class);

            // 3. Spieler finden
            Spieler spieler = lobbyService.getSpielerByBenutzername(dto.benutzername());
            if (spieler == null) {
                throw new IllegalArgumentException("Spieler nicht gefunden: " + dto.benutzername());
            }

            // 4. Raum finden
            Spielraum raum = lobbyService.getSpielraumByName(dto.raumName());
            if (raum == null) {
                throw new IllegalArgumentException("Raum nicht gefunden: " + dto.raumName());
            }

            // 5. Beitreten
            boolean success = lobbyService.beitreten(raum.getRaumId(), spieler.getId(), dto.passwort());

            if (!success) {
                throw new IllegalArgumentException("Beitreten fehlgeschlagen (Raum voll oder falsches Passwort)");
            }

            // 6. Erfolgsantwort senden
            String response = "{\"status\":\"joined\", \"raumName\":\"" + raum.getName() + "\"}";
            exchange.sendResponseHeaders(200, response.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();

            System.out.println("RoomHandler - Spieler " + dto.benutzername() + " hat Raum " + raum.getName() + " beigetreten");

        } catch (IllegalArgumentException e) {
            // Fehler: Ungültige Anfrage (400 Bad Request)
            String error = String.format("{\"error\":\"%s\"}", e.getMessage());
            exchange.sendResponseHeaders(400, error.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(error.getBytes());
            os.close();
            System.err.println("RoomHandler - Fehler: " + e.getMessage());

        } catch (Exception e) {
            // Interner Serverfehler (500 Internal Server Error)
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Auflisten aller Spielräume.
     * Jetzt mit korrekter Spielerliste in der Antwort.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleListRooms(HttpExchange exchange) throws IOException {
        System.out.println("=== handleListRooms() ===");
        try {
            // 1. Alle Räume vom Service abrufen
            List<Spielraum> raeume = lobbyService.getAllSpielraeume();
            System.out.println("Anzahl Räume vom Service: " + (raeume != null ? raeume.size() : "null"));

            if (raeume == null) {
                System.out.println("raeume ist null!");
                exchange.sendResponseHeaders(200, "[]".getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write("[]".getBytes());
                os.close();
                return;
            }

            // 2. Räume in DTOs konvertieren - MIT Spielerliste
            List<SpielRaumDTO> raumDTOs = new ArrayList<>();
            for (Spielraum raum : raeume) {
                System.out.println("--- Verarbeite Raum: " + raum.getName() + " ---");

                // Host-DTO laden
                SpielerDTO hostDTO = null;
                try {
                    Spieler host = lobbyService.getSpielerById(raum.getHostId());
                    if (host != null) {
                        hostDTO = host.toDto();
                        System.out.println("Host: " + host.getBenutzername());
                    }
                } catch (SQLException e) {
                    System.err.println("Fehler beim Laden des Hosts: " + e.getMessage());
                }

                // Spielerliste des Raums laden
                ArrayList<SpielerDTO> spielerDTOs = new ArrayList<>();
                try {
                    List<Spieler> spielerImRaum = lobbyService.getMemberOfTheRoom(raum.getRaumId());
                    System.out.println("Spieler im Raum (" + spielerImRaum.size() + "):");
                    for (Spieler spieler : spielerImRaum) {
                        spielerDTOs.add(spieler.toDto());
                        System.out.println("  - " + spieler.getBenutzername());
                    }
                } catch (SQLException e) {
                    System.err.println("Fehler beim Laden der Spieler: " + e.getMessage());
                }

                // WICHTIG: Konstruktor mit 6 Parametern (inkl. spielerList)
                SpielRaumDTO dto = new SpielRaumDTO(
                        raum.getName(),
                        raum.getMaxSpieler(),
                        hostDTO,
                        spielerDTOs,
                        raum.isPrivat(),
                        raum.getPassWort()
                );
                raumDTOs.add(dto);
            }

            // 3. Response als JSON senden
            String response = Json.toJson(raumDTOs);
            System.out.println("Response: " + response);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();

            System.out.println("RoomHandler - " + raumDTOs.size() + " Räume gesendet");

        } catch (Exception e) {
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Löschen eines Spielraums.
     * Nur der Host darf den Raum löschen.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleDeleteRoom(HttpExchange exchange) throws IOException {
        System.out.println("=== handleDeleteRoom() ===");
        try {
            // 1. Request Body lesen
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("RoomHandler - DeleteRoom Request: " + body);

            // 2. JSON in DTO konvertieren
            DeleteRoomDTO dto = Json.fromJson(body, DeleteRoomDTO.class);

            // 3. Raum löschen
            boolean success = lobbyService.loescheSpielraum(dto.raumName(), dto.host());

            if (success) {
                // 4. Erfolgsantwort senden
                String response = "{\"status\":\"deleted\", \"raumName\":\"" + dto.raumName() + "\"}";
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                System.out.println("RoomHandler - Raum gelöscht: " + dto.raumName());
            }

        } catch (IllegalArgumentException e) {
            // Fehler: Ungültige Anfrage (400 Bad Request)
            String error = String.format("{\"error\":\"%s\"}", e.getMessage());
            exchange.sendResponseHeaders(400, error.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(error.getBytes());
            os.close();
            System.err.println("RoomHandler - Fehler: " + e.getMessage());

        } catch (Exception e) {
            // Interner Serverfehler (500 Internal Server Error)
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Starten eines Spiels.
     * Nur der Host darf das Spiel starten.
     * Es müssen mindestens 2 Spieler im Raum sein.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleStartGame(HttpExchange exchange) throws IOException {
        System.out.println("=== handleStartGame() ===");
        System.out.println("Request Method: " + exchange.getRequestMethod());
        System.out.println("Request Path: " + exchange.getRequestURI().getPath());

        try {
            // 1. Request Body lesen
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("RoomHandler - StartGame Request Body: " + body);

            // 2. JSON in DTO konvertieren
            StartGameDTO dto = Json.fromJson(body, StartGameDTO.class);
            System.out.println("DTO - raumName: " + dto.raumName() + ", host: " + dto.host());

            // 3. Spiel starten
            System.out.println("Rufe lobbyService.starteSpiel auf...");
            boolean success = lobbyService.starteSpiel(dto.raumName(), dto.host());
            System.out.println("Ergebnis von starteSpiel: " + success);

            if (success) {
                // 4. Erfolgsantwort senden
                String response = "{\"status\":\"started\", \"raumName\":\"" + dto.raumName() + "\"}";
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                System.out.println("RoomHandler - Spiel gestartet in Raum: " + dto.raumName());
            } else {
                String response = "{\"error\":\"Spiel konnte nicht gestartet werden\"}";
                exchange.sendResponseHeaders(400, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                System.err.println("RoomHandler - Spiel start fehlgeschlagen für Raum: " + dto.raumName());
            }

        } catch (IllegalArgumentException e) {
            // Fehler: Ungültige Anfrage (400 Bad Request)
            String error = String.format("{\"error\":\"%s\"}", e.getMessage());
            exchange.sendResponseHeaders(400, error.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(error.getBytes());
            os.close();
            System.err.println("RoomHandler - IllegalArgumentException: " + e.getMessage());

        } catch (Exception e) {
            // Interner Serverfehler (500 Internal Server Error)
            System.err.println("RoomHandler - Exception in handleStartGame:");
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }
}