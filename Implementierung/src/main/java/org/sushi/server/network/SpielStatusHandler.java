package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.model.Spielraum;

import java.io.IOException;
import java.sql.SQLException;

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

        String query = exchange.getRequestURI().getQuery();
        String raumName = null;

        if (query != null && query.contains("raumName=")) {
            raumName = query.split("raumName=")[1];
        }

        if (raumName == null) {
            String error = "{\"aktiv\":false, \"error\":\"raumName fehlt\"}";
            exchange.sendResponseHeaders(400, error.length());
            exchange.getResponseBody().write(error.getBytes());
            exchange.close();
            return;
        }

        Spielraum raum = null;
        try {
            raum = lobbyService.getSpielraumByName(raumName);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        boolean aktiv = false;

        if (raum != null) {
            aktiv = raum.getStatus() == StatusRaum.LAUFEND;
        }

        String json = "{\"aktiv\":" + aktiv + "}";

        exchange.sendResponseHeaders(200, json.length());
        exchange.getResponseBody().write(json.getBytes());
        exchange.close();
    }


}
