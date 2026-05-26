package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.ChatController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ChatLastHandler implements HttpHandler {

    private final ChatController controller;

    public ChatLastHandler(ChatController controller) {
        this.controller = controller;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String response = controller.getLastMessage();
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);

        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}
