package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.*;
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
 * Handler fuer HTTP-Anfragen bezueglich Spielraeumen.
 * <p>
 * Diese Klasse verarbeitet:
 * <ul>
 *   <li>POST /rooms/create   - Erstellen eines neuen Spielraums</li>
 *   <li>POST /rooms/join     - Beitreten zu einem Spielraum</li>
 *   <li>GET  /rooms/list     - Auflisten aller Spielraeume</li>
 *   <li>POST /rooms/delete   - Loeschen eines Spielraums (nur Host)</li>
 *   <li>POST /rooms/start    - Spiel starten (nur Host)</li>
 *   <li>POST /rooms/addBot   - Bot hinzufuegen (nur Host)</li>
 *   <li>POST /rooms/removeBot - Bot entfernen (nur Host)</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 3.0
 * @see LobbyService
 * @see com.sun.net.httpserver.HttpHandler
 */
public class RoomHandler implements HttpHandler {

    private final LobbyService lobbyService;

    /**
     * Konstruktor fuer den RoomHandler.
     *
     * @param lobbyService Der LobbyService fuer die Geschaeftslogik
     */
    public RoomHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen und leitet sie an die
     * entsprechenden Handler-Methoden weiter.
     *
     * @param exchange das HttpExchange-Objekt, das Request und Response kapselt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        System.out.println("=== RoomHandler.handle() ===");
        System.out.println("Methode: " + method);
        System.out.println("Pfad: " + path);

        // POST /rooms/create - Raum erstellen
        if ("POST".equals(method) && "/rooms/create".equals(path)) {
            handleCreateRoom(exchange);
        }
        // POST /rooms/join - Raum beitreten
        else if ("POST".equals(method) && "/rooms/join".equals(path)) {
            handleJoinRoom(exchange);
        }
        // GET /rooms/list - Raeume auflisten
        else if ("GET".equals(method) && "/rooms/list".equals(path)) {
            handleListRooms(exchange);
        }
        // POST /rooms/delete - Raum loeschen
        else if ("POST".equals(method) && "/rooms/delete".equals(path)) {
            handleDeleteRoom(exchange);
        }
        // POST /rooms/start - Spiel starten
        else if ("POST".equals(method) && "/rooms/start".equals(path)) {
            handleStartGame(exchange);
        }
        // POST /rooms/addBot - Bot hinzufuegen
        else if ("POST".equals(method) && "/rooms/addBot".equals(path)) {
            handleAddBot(exchange);
        }
        // POST /rooms/removeBot - Bot entfernen
        else if ("POST".equals(method) && "/rooms/removeBot".equals(path)) {
            handleRemoveBot(exchange);
        }
        else {
            exchange.sendResponseHeaders(404, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Erstellen eines Raums.
     *
     * @param exchange Das HttpExchange-Objekt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void handleCreateRoom(HttpExchange exchange) throws IOException {
        System.out.println("=== handleCreateRoom() ===");
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("CreateRoom Request: " + body);

            ErstelleRaumDTO dto = Json.fromJson(body, ErstelleRaumDTO.class);

            Spieler host = lobbyService.getSpielerByBenutzername(dto.host());
            if (host == null) {
                throw new IllegalArgumentException("Host nicht gefunden: " + dto.host());
            }

            Spielraum raum = lobbyService.erstelleSpielraum(
                    dto.raumName(),
                    dto.maxSpieler(),
                    dto.passwort(),
                    host,
                    dto.timer()
            );

            SpielerDTO hostDTO = host.toDto();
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

            String response = Json.toJson(responseDTO);
            sendResponse(exchange, response, 200);

        } catch (IllegalArgumentException e) {
            sendError(exchange, e.getMessage(), 400);
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, "Interner Serverfehler", 500);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Beitreten zu einem Raum.
     *
     * @param exchange Das HttpExchange-Objekt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void handleJoinRoom(HttpExchange exchange) throws IOException {
        System.out.println("=== handleJoinRoom() ===");
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("JoinRoom Request: " + body);

            JoinRoomDTO dto = Json.fromJson(body, JoinRoomDTO.class);

            Spieler spieler = lobbyService.getSpielerByBenutzername(dto.benutzername());
            if (spieler == null) {
                throw new IllegalArgumentException("Spieler nicht gefunden: " + dto.benutzername());
            }

            Spielraum raum = lobbyService.getSpielraumByName(dto.raumName());
            if (raum == null) {
                throw new IllegalArgumentException("Raum nicht gefunden: " + dto.raumName());
            }

            boolean success = lobbyService.beitreten(raum.getRaumId(), spieler.getId(), dto.passwort());

            if (!success) {
                throw new IllegalArgumentException("Beitreten fehlgeschlagen");
            }

            String response = "{\"status\":\"joined\", \"raumName\":\"" + raum.getName() + "\"}";
            sendResponse(exchange, response, 200);

        } catch (IllegalArgumentException e) {
            sendError(exchange, e.getMessage(), 400);
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, "Interner Serverfehler", 500);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Auflisten aller Raeume.
     *
     * @param exchange Das HttpExchange-Objekt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void handleListRooms(HttpExchange exchange) throws IOException {
        System.out.println("=== handleListRooms() ===");
        try {
            List<Spielraum> raeume = lobbyService.getAllSpielraeume();
            System.out.println("Anzahl Raeume: " + (raeume != null ? raeume.size() : "null"));

            if (raeume == null) {
                sendResponse(exchange, "[]", 200);
                return;
            }

            List<SpielRaumDTO> raumDTOs = new ArrayList<>();
            for (Spielraum raum : raeume) {
                SpielerDTO hostDTO = null;
                try {
                    Spieler host = lobbyService.getSpielerById(raum.getHostId());
                    if (host != null) {
                        hostDTO = host.toDto();
                    }
                } catch (SQLException e) {
                    System.err.println("Fehler beim Laden des Hosts: " + e.getMessage());
                }

                ArrayList<SpielerDTO> spielerDTOs = new ArrayList<>();
                try {
                    List<Spieler> spielerImRaum = lobbyService.getMemberOfTheRoom(raum.getRaumId());
                    for (Spieler spieler : spielerImRaum) {
                        spielerDTOs.add(spieler.toDto());
                    }
                } catch (SQLException e) {
                    System.err.println("Fehler beim Laden der Spieler: " + e.getMessage());
                }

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

            String response = Json.toJson(raumDTOs);
            System.out.println("Response: " + response);
            sendResponse(exchange, response, 200);

        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, "Interner Serverfehler", 500);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Loeschen eines Raums.
     *
     * @param exchange Das HttpExchange-Objekt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void handleDeleteRoom(HttpExchange exchange) throws IOException {
        System.out.println("=== handleDeleteRoom() ===");
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("DeleteRoom Request: " + body);

            DeleteRoomDTO dto = Json.fromJson(body, DeleteRoomDTO.class);

            boolean success = lobbyService.loescheSpielraum(dto.raumName(), dto.host());

            if (success) {
                String response = "{\"status\":\"deleted\", \"raumName\":\"" + dto.raumName() + "\"}";
                sendResponse(exchange, response, 200);
            }

        } catch (IllegalArgumentException e) {
            sendError(exchange, e.getMessage(), 400);
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, "Interner Serverfehler", 500);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Starten eines Spiels.
     *
     * @param exchange Das HttpExchange-Objekt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void handleStartGame(HttpExchange exchange) throws IOException {
        System.out.println("=== handleStartGame() ===");
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("StartGame Request: " + body);

            StartGameDTO dto = Json.fromJson(body, StartGameDTO.class);

            boolean success = lobbyService.starteSpiel(dto.raumName(), dto.host());

            if (success) {
                String response = "{\"status\":\"started\", \"raumName\":\"" + dto.raumName() + "\"}";
                sendResponse(exchange, response, 200);
            } else {
                sendError(exchange, "Spiel konnte nicht gestartet werden", 400);
            }

        } catch (IllegalArgumentException e) {
            sendError(exchange, e.getMessage(), 400);
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, "Interner Serverfehler", 500);
        }
    }

    // ============================================================
    // NEUE METHODEN FUER BOTS
    // ============================================================

    /**
     * Verarbeitet die Anfrage zum Hinzufuegen eines Bots.
     * <p>
     * Nur der Host darf Bots hinzufuegen.
     * </p>
     *
     * @param exchange Das HttpExchange-Objekt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void handleAddBot(HttpExchange exchange) throws IOException {
        System.out.println("=== handleAddBot() ===");
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("AddBot Request: " + body);

            AddBotDTO dto = Json.fromJson(body, AddBotDTO.class);

            if (dto == null || dto.raumName() == null || dto.host() == null) {
                sendError(exchange, "Ungueltige Anfrage", 400);
                return;
            }

            Spieler bot = lobbyService.addBot(dto.raumName(), dto.host(), dto.botType());

            String response = "{\"status\":\"bot_added\", \"botName\":\"" + bot.getBenutzername() + "\"}";
            sendResponse(exchange, response, 200);

            System.out.println("Bot " + bot.getBenutzername() + " hinzugefuegt zu Raum: " + dto.raumName());

        } catch (IllegalArgumentException e) {
            sendError(exchange, e.getMessage(), 400);
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, "Interner Serverfehler: " + e.getMessage(), 500);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Entfernen eines Bots.
     * <p>
     * Nur der Host darf Bots entfernen.
     * </p>
     *
     * @param exchange Das HttpExchange-Objekt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void handleRemoveBot(HttpExchange exchange) throws IOException {
        System.out.println("=== handleRemoveBot() ===");
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("RemoveBot Request: " + body);

            RemoveBotDTO dto = Json.fromJson(body, RemoveBotDTO.class);

            if (dto == null || dto.raumName() == null || dto.host() == null || dto.botName() == null) {
                sendError(exchange, "Ungueltige Anfrage", 400);
                return;
            }

            boolean success = lobbyService.removeBot(dto.raumName(), dto.host(), dto.botName());

            if (success) {
                String response = "{\"status\":\"bot_removed\", \"botName\":\"" + dto.botName() + "\"}";
                sendResponse(exchange, response, 200);
                System.out.println("Bot " + dto.botName() + " entfernt aus Raum: " + dto.raumName());
            } else {
                sendError(exchange, "Bot konnte nicht entfernt werden", 400);
            }

        } catch (IllegalArgumentException e) {
            sendError(exchange, e.getMessage(), 400);
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, "Interner Serverfehler: " + e.getMessage(), 500);
        }
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

    /**
     * Sendet eine erfolgreiche HTTP-Antwort an den Client.
     *
     * @param exchange Das HttpExchange-Objekt
     * @param response Der Antwort-String
     * @param statusCode Der HTTP-Statuscode
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    /**
     * Sendet eine Fehlerantwort an den Client.
     *
     * @param exchange Das HttpExchange-Objekt
     * @param message Die Fehlermeldung
     * @param statusCode Der HTTP-Statuscode
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void sendError(HttpExchange exchange, String message, int statusCode) throws IOException {
        String error = String.format("{\"error\":\"%s\"}", message);
        sendResponse(exchange, error, statusCode);
    }
}