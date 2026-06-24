package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.RemoveBotDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class RemoveBotHandler implements HttpHandler {

    private final LobbyService lobbyService;

    public RemoveBotHandler(LobbyService lobbyService) {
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
            String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("RemoveBot Request: " + requestBody);

            RemoveBotDTO dto = Json.fromJson(requestBody, RemoveBotDTO.class);

            if (dto == null || dto.raumName() == null || dto.host() == null || dto.botName() == null) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Ungültige Anfrage")), 400);
                return;
            }

            boolean success = lobbyService.removeBot(dto.raumName(), dto.host(), dto.botName());

            if (success) {
                sendResponse(exchange, Json.toJson(new SuccessResponse("Bot " + dto.botName() + " wurde entfernt!")), 200);
            } else {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Bot konnte nicht entfernt werden")), 400);
            }

        } catch (IllegalArgumentException e) {
            sendResponse(exchange, Json.toJson(new ErrorResponse(e.getMessage())), 400);
        } catch (Exception e) {
            System.err.println("RemoveBot Fehler: " + e.getMessage());
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Interner Fehler: " + e.getMessage())), 500);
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