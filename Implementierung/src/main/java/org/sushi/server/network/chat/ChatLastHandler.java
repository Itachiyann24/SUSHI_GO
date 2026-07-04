package org.sushi.server.network.chat;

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

        String query = exchange.getRequestURI().getQuery();
        String raumName = (parseRaumName(exchange.getRequestURI().getQuery()));
        String response = controller.getLastMessage(raumName);

        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }

    private String parseRaumName(String query) {
        if (query == null) return "";
        for (String part : query.split("&")) {
            String[] kv = part.split("=");
            if (kv.length == 2) {
                if (kv[0].equals("raumName")) return kv[1];
                if (kv[0].equals("roomId")) return kv[1];
            }
        }
        return "";
    }


}
