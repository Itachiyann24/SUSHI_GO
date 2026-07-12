package org.sushi.client.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Client-Verbindung fuer HTTP-Kommunikation mit dem Server.
 * <p>
 * Diese Klasse kapselt die HTTP-Kommunikation zwischen dem Client
 * und dem Server. Sie bietet Methoden fuer GET- und POST-Anfragen
 * und verwendet die Java HTTP-Client-API.
 * </p>
 * <p>
 * Die Verbindung verwendet JSON als Austauschformat und setzt
 * entsprechende HTTP-Header.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see java.net.http.HttpClient
 */
public class ClientVerbindung {

    private final HttpClient client;
    private final String baseUrl;
    private static final int TIMEOUT_SEKUNDEN = 30;

    /**
     * Standardkonstruktor mit lokaler Server-URL.
     * <p>
     * Verwendet die Standard-URL {@code http://localhost:8080}.
     * </p>
     */
    public ClientVerbindung() {
        this("http://localhost:8080");
    }

    /**
     * Konstruktor mit benutzerdefinierter Server-URL.
     *
     * @param baseUrl Die Basis-URL des Servers (z.B. "http://localhost:8080")
     */
    public ClientVerbindung(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(TIMEOUT_SEKUNDEN))
                .build();
        System.out.println("ClientVerbindung initialisiert mit BaseURL: " + baseUrl);
    }

    /**
     * Sendet eine POST-Anfrage an den Server.
     * <p>
     * Die Anfrage wird mit dem JSON-Body und den entsprechenden
     * HTTP-Headern (Content-Type, Accept) gesendet.
     * </p>
     *
     * @param path Der Endpunkt-Pfad (z.B. "/auth/login")
     * @param json Der JSON-Request-Body als String
     * @return Die JSON-Antwort des Servers als String
     * @throws RuntimeException bei Verbindungsfehlern oder Server-Fehlern
     */
    public String post(String path, String json) {
        System.out.println("[HTTP] ClientVerbindung.post() AUFGERUFEN!");
        System.out.println("[HTTP] Path: " + path);
        System.out.println("[HTTP] BaseURL: " + baseUrl);
        System.out.println("[HTTP] JSON: " + json);

        String fullUrl = baseUrl + path;
        System.out.println("[HTTP] POST Anfrage an: " + fullUrl);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(fullUrl))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(TIMEOUT_SEKUNDEN))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        System.out.println("[HTTP] Request erstellt, sende...");

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("[HTTP] POST Antwort Status: " + response.statusCode());
            System.out.println("[HTTP] POST Antwort Body: " + response.body());

            if (response.statusCode() >= 400) {
                System.err.println("[HTTP] POST Fehler: Status " + response.statusCode());
                System.err.println("[HTTP] Antwort: " + response.body());
            }

            return response.body();
        } catch (Exception e) {
            System.err.println("[HTTP] EXCEPTION!");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Fehler beim POST-Request: " + e.getMessage(), e);
        }
    }

    /**
     * Sendet eine GET-Anfrage an den Server.
     *
     * @param path Der Endpunkt-Pfad (z.B. "/rooms/list")
     * @return Die JSON-Antwort des Servers als String
     * @throws RuntimeException bei Verbindungsfehlern oder Server-Fehlern
     */
    public String get(String path) {
        System.out.println("[HTTP] GET Anfrage an: " + baseUrl + path);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(TIMEOUT_SEKUNDEN))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("[HTTP] GET Antwort Status: " + response.statusCode());
            System.out.println("[HTTP] GET Antwort Body: " + response.body());

            return response.body();
        } catch (Exception e) {
            System.err.println("[HTTP] GET Fehler: " + e.getMessage());
            throw new RuntimeException("Fehler beim GET-Request: " + e.getMessage(), e);
        }
    }

    /**
     * Gibt die Basis-URL des Servers zurueck.
     *
     * @return Die Basis-URL als String
     */
    public String getBaseUrl() {
        return baseUrl;
    }
}