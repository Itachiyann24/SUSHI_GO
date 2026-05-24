package org.sushi.server.network;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;

/**
 * Verarbeitet eine einzelne Client-Verbindung:
 * - Request lesen
 * - Router aufrufen
 * - Response zurücksenden
 */
public class ClientHandler implements Runnable  {

    private final Socket client;
    private final Router router;

    public ClientHandler(Socket client, Router router) {
        this.client = client;
        this.router = router;
    }

    /**
     * überschreibt die Methode run der Interface Runnable
     * in enthält den Inhalt der Anfrage
     * out enthält den Inhalt der Antwort
     */
    @Override
    public void run() {
        try(
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                OutputStream out = client.getOutputStream();
                ){
            HttpRequest request = HttpRequest.parse(in); //wir erstellen aus dem Inhalt des Buffers einer Anfrage
            HttpResponse response = router.route(request); // der Router verarbeitet die Anfrage
            out.write(response.toBytes()); //Antwort wird in byte umgewandelt
            out.flush(); //Antwort wird gesendet

        }catch(Exception e) {
            e.printStackTrace();
        } finally {
            try{
                client.close();
            } catch (IOException ignored){}
        }
    }
}
