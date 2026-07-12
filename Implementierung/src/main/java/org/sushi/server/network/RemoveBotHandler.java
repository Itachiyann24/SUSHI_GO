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

/**
 * HTTP-Handler fuer das Entfernen von Bots aus einem Raum.
 * <p>
 * Der {@code RemoveBotHandler} akzeptiert ausschliesslich POST-Anfragen.
 * Er liest den Request-Body aus, uebergibt ihn an den {@link LobbyService},
 * der einen Bot aus dem Raum entfernt, und sendet die resultierende JSON-Antwort
 * an den Client zurueck.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode (nur POST erlaubt)</li>
 *     <li>Auslesen des Request-Bodys</li>
 *     <li>Parsen des RemoveBotDTO</li>
 *     <li>Weiterleitung der Anfrage an den LobbyService</li>
 *     <li>Rueckgabe einer JSON-Antwort an den Client</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see LobbyService
 * @see RemoveBotDTO
 * @see com.sun.net.httpserver.HttpHandler
 */
public class RemoveBotHandler implements HttpHandler {

    private final LobbyService lobbyService;

    /**
     * Konstruktor fuer den RemoveBotHandler.
     *
     * @param lobbyService Der LobbyService fuer die Geschaeftslogik
     */
    public RemoveBotHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen zum Entfernen eines Bots.
     * <p>
     * Nur POST-Anfragen sind erlaubt. Der Request-Body wird als UTF-8-String
     * eingelesen, in ein {@link RemoveBotDTO} konvertiert und an den
     * {@link LobbyService#removeBot(String, String, String)} uebergeben.
     * </p>
     * <p>
     * Moegliche Antworten:
     * <ul>
     *   <li>200 OK: Bot erfolgreich entfernt</li>
     *   <li>400 Bad Request: Ungueltige Anfrage oder Parameter</li>
     *   <li>405 Method Not Allowed: Nur POST erlaubt</li>
     *   <li>500 Internal Server Error: Interner Server-Fehler</li>
     * </ul>
     * </p>
     *
     * @param exchange das HttpExchange-Objekt, das Request und Response kapselt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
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
                sendResponse(exchange, Json.toJson(new ErrorResponse("Ungueltige Anfrage")), 400);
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

    /**
     * Sendet eine HTTP-Antwort an den Client.
     *
     * @param exchange Das HttpExchange-Objekt
     * @param response Der JSON-Antwort-String
     * @param statusCode Der HTTP-Statuscode
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}