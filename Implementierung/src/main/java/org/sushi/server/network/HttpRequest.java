package org.sushi.server.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Diese Klasse repräsentiert eine Http-Anfrage mit 4 Parameters
 */
public class HttpRequest {
    private final String method; //die Methode der Anfrage
    private final String path; // der zu der Ressource führende Pfad
    private final String body; // Body der Anfrage
    private final Map<String,String > headers ;

    /**
     *
     * @param method die Anfrage-Methode
     * @param path der zu der Ressource führende Pfad
     * @param body Body der Anfrage
     * @param headers sie ordnet jedem Headerfelder seinen Wert zu.
     */
    public HttpRequest(String method, String path, String body, Map<String, String> headers) {
        this.method = method;
        this.path = path;
        this.body = body;
        this.headers = Collections.unmodifiableMap(headers);
    }

    /**
     * Liest einen vollständigen HTTP-Request aus dem gegebenen {@link BufferedReader}
     * und wandelt ihn in ein {@code HttpRequest}-Objekt um.
     *
     * <p>Die Methode verarbeitet:
     * <ul>
     *   <li>die Request-Startzeile (HTTP-Methode und Pfad)</li>
     *   <li>alle HTTP-Header und speichert sie in einer Header-Map</li>
     *   <li>den Request-Body anhand des Content-Length-Headers</li>
     * </ul>
     *
     * <p>Die Methode blockiert, bis der gesamte Request empfangen wurde.
     *
     * @param in Eingabestream des Clients, typischerweise aus einem Socket.
     * @return Ein vollständig geparstes {@code HttpRequest}-Objekt.
     *
     * @throws IOException falls der Stream nicht gelesen werden kann oder
     *                     der Request nicht dem HTTP-Format entspricht.
     */

    public static HttpRequest parse (BufferedReader in) throws IOException {
        int contentLength = 0;
        String line = in.readLine();
        if(line == null || line.isEmpty()) {
            throw new IOException("Invalid request: empty");
        }

        /*
        wir lesen die erste Zeile der Anfrage
        sie enthält die Anfrage-Methode und den Link zur Ressource
        wir speichern sie jeweils in method und path
         */
        String[] parts = line.split(" ");
        String method = parts[0];
        String path = parts[1];

        /*
        wir lesen Schrittweise jede Zeile der Anfrage bis der leeren Zeile
        für jede Zeile speichern wir in der Vairable header das Headerfelder und seinen Wert

         */
        Map<String,String> headers = new HashMap<>();
        while((line = in.readLine()).isEmpty()){
            String[] headerParts = line.split(":",2);
            headers.put(headerParts[0].trim(),headerParts[1].trim());

            if(headerParts[0].equalsIgnoreCase("Content-Length")){
                contentLength = Integer.parseInt(headerParts[1].trim());
            }
        }
        /*
        wenn contentLenght > 0, dann ist der Body nicht leer und wir wandeln der Body in String
         */
        String body = null;
        if(contentLength > 0){
            char[] chars = new char[contentLength];
            in.read(chars,0,contentLength);
            body = new String(chars);
        }
        return new HttpRequest(method, path, body, headers);
    }

    public String getMethod() {return this.method;}
    public String getPath() {return this.path;}
    public String getBody() {return this.body;}
    public Map<String,String> getHeaders() {return Map.copyOf(headers);}
}
