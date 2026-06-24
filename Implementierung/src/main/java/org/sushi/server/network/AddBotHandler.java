package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.AddBotDTO;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-Handler für das Hinzufügen von Bots zu einem Raum.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class AddBotHandler implements HttpHandler {

    private final LobbyService lobbyService;

    public AddBotHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Nur POST erlaubt
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            // Request-Body lesen
            String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("AddBot Request: " + requestBody);

            // DTO parsen
            AddBotDTO dto = Json.fromJson(requestBody, AddBotDTO.class);

            if (dto == null || dto.raumName() == null || dto.host() == null) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Ungültige Anfrage")), 400);
                return;
            }

            // Bot hinzufügen
            Spieler bot = lobbyService.addBot(dto.raumName(), dto.host(), dto.botType());

            // Erfolgsantwort
            SuccessResponse response = new SuccessResponse("Bot " + bot.getBenutzername() + " wurde hinzugefügt!");
            sendResponse(exchange, Json.toJson(response), 200);

        } catch (IllegalArgumentException e) {
            sendResponse(exchange, Json.toJson(new ErrorResponse(e.getMessage())), 400);
        } catch (Exception e) {
            System.err.println("Fehler beim Hinzufügen des Bots: " + e.getMessage());
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Interner Server-Fehler: " + e.getMessage())), 500);
        }
    }

    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}