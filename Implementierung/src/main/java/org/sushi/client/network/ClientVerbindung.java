package org.sushi.client.network;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Stellt eine einfache HTTP-Clientverbindung zum Sushi-Server bereit.
 *
 * Diese Klasse kapselt die grundlegenden GET- und POST-Anfragen ueber das
 * Java-HttpClient-API und dient als zentrale Kommunikationsschicht fuer den Client.
 * Sie uebernimmt das Erstellen der Requests, das Senden sowie das Auslesen der
 * Serverantworten.
 *
 * Typische Verwendung:
 * <pre>
 *     ClientVerbindung cv = new ClientVerbindung();
 *     String antwort = cv.post("/login", "{\"user\":\"michel\"}");
 * </pre>
 *
 * @author Michel Ange Nji-Le
 * @version 2.0
 */
public class ClientVerbindung {

    // ============================================================
    // FELDER
    // ============================================================

    /**
     * Gemeinsamer HTTP-Client, der fuer alle Anfragen wiederverwendet wird.
     * Der HttpClient ist threadsicher und sollte nicht mehrfach instanziert werden.
     */
    private final HttpClient client;

    /**
     * Basis-URL des Servers.
     * Kann je nach Umgebung angepasst werden.
     */
    private final String baseUrl;

    /**
     * Timeout fuer Anfragen in Sekunden.
     */
    private static final int TIMEOUT_SEKUNDEN = 30;

    // ============================================================
    // KONSTRUKTOREN
    // ============================================================

    /**
     * Standardkonstruktor.
     * Verwendet die Standard-URL "http://localhost:8080".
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

    // ============================================================
    // OEFFENTLICHE METHODEN
    // ============================================================

    /**
     * Sendet eine HTTP-POST-Anfrage an den Server.
     *
     * @param path Relativer Pfad, z.B. "/login" oder "/chat/send"
     * @param json JSON-String, der als Request-Body gesendet wird
     * @return Der Antwort-Body des Servers als String
     * @throws RuntimeException Wenn der Request fehlschlaegt oder der Server nicht erreichbar ist
     */
    public String post(String path, String json) {
        System.out.println("POST Anfrage an: " + baseUrl + path);
        System.out.println("Body: " + json);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(TIMEOUT_SEKUNDEN))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("POST Antwort Status: " + response.statusCode());
            System.out.println("POST Antwort Body: " + response.body());

            if (response.statusCode() >= 400) {
                System.err.println("POST Fehler: Status " + response.statusCode());
                System.err.println("Antwort: " + response.body());
            }

            return response.body();
        } catch (Exception e) {
            System.err.println("Fehler beim POST-Request an " + path + ": " + e.getMessage());
            throw new RuntimeException("Fehler beim POST-Request (client): " + e.getMessage(), e);
        }
    }

    /**
     * Sendet eine HTTP-GET-Anfrage an den Server.
     *
     * @param path Relativer Pfad, z.B. "/users" oder "/status"
     * @return Der Antwort-Body des Servers als String
     * @throws RuntimeException Wenn der Request fehlschlaegt oder der Server nicht erreichbar ist
     */
    public String get(String path) {
        System.out.println("GET Anfrage an: " + baseUrl + path);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(TIMEOUT_SEKUNDEN))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("GET Antwort Status: " + response.statusCode());
            System.out.println("GET Antwort Body: " + response.body());

            if (response.statusCode() >= 400) {
                System.err.println("GET Fehler: Status " + response.statusCode());
                System.err.println("Antwort: " + response.body());
            }

            return response.body();
        } catch (Exception e) {
            System.err.println("Fehler beim GET-Request an " + path + ": " + e.getMessage());
            throw new RuntimeException("Fehler beim GET-Request: " + e.getMessage(), e);
        }
    }

    /**
     * Prueft die Verbindung zum Server.
     *
     * @return true, wenn der Server erreichbar ist
     */
    public boolean isServerReachable() {
        try {
            String response = get("/health");
            return response != null && !response.isEmpty();
        } catch (Exception e) {
            System.err.println("Server nicht erreichbar: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // GETTER
    // ============================================================

    /**
     * Gibt die Basis-URL des Servers zurueck.
     *
     * @return Die Basis-URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }
}