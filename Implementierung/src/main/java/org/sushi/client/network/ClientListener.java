package org.sushi.client.network;

import javafx.application.Platform;
import org.sushi.client.event.ClientEventBus;
import org.sushi.shared.messages.ClientNachricht;
import org.sushi.util.Json;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.Socket;

public class ClientListener implements Runnable {
    private final Socket socket;
    public ClientListener(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try(
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        ){
            String line;
            while ((line = in.readLine()) != null) {
                ClientNachricht nachricht = Json.parse(line, ClientNachricht.class); // Client liest nur den Json-Teil in der Http-Antwort
                //GUI-Informieren
                Platform.runLater(() -> {
                    ClientEventBus.dispatch(nachricht);
                });
            }
        }
        catch (IOException e){
            System.out.println("Verbindung zum Server verloren");
            e.printStackTrace();
        }
    }
}
