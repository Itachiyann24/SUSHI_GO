package org.sushi.client.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
/**
 * Stellt eine einfache HTTP‑Clientverbindung zum Sushi‑Server bereit.
 * <p>
 * Diese Klasse kapselt die grundlegenden GET‑ und POST‑Anfragen über das
 * Java-HttpClient-API und dient als zentrale Kommunikationsschicht für den Client.
 * Sie übernimmt das Erstellen der Requests, das Senden sowie das Auslesen der
 * Serverantworten.
 * </p>
 *
 * Typische Verwendung:
 * <pre>
 *     ClientVerbindung cv = new ClientVerbindung();
 *     String antwort = cv.post("/login", "{\"user\":\"michel\"}");
 * </pre>
 * @author Michel Ange Nji-Le
 */
public class ClientVerbindung {

    /**
     * Gemeinsamer HTTP‑Client, der für alle Anfragen wiederverwendet wird.
     * Der HttpClient ist threadsicher und sollte nicht mehrfach instanziert werden.
     */
    private final HttpClient client = HttpClient.newHttpClient();
    /**
     * Gemeinsamer HTTP‑Client, der für alle Anfragen wiederverwendet wird.
     * Der HttpClient ist threadsicher und sollte nicht mehrfach instanziert werden.
     */
    // before

    private final String baseUrl = "http://131.246.173.33:8080";

    // After
    //private final String baseUrl = "http://localhost:8080";

    /**
     * Sendet eine HTTP‑POST‑Anfrage an den Server.
     *
     * @param path relativer Pfad, z.B. <code>"/login"</code> oder <code>"/chat/send"</code>
     * @param json JSON‑String, der als Request‑Body gesendet wird
     * @return der Antwort‑Body des Servers als String
     * @throws RuntimeException wenn der Request fehlschlägt oder der Server nicht erreichbar ist
     */
    public String post(String path, String json) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (Exception e) {
            throw new RuntimeException("Fehler beim POST-Request (client) ", e);
        }
    }
    /**
     * Sendet eine HTTP‑GET‑Anfrage an den Server.
     *
     * @param path relativer Pfad, z.B. <code>"/users"</code> oder <code>"/status"</code>
     * @return der Antwort‑Body des Servers als String
     * @throws RuntimeException wenn der Request fehlschlägt oder der Server nicht erreichbar ist
     */
    public String get(String path) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (Exception e) {
            throw new RuntimeException("Fehler beim GET-Request", e);
        }
    }
}

