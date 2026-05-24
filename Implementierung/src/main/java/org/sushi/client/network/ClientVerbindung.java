package org.sushi.client.network;

import org.sushi.shared.messages.ServerNachricht;
import org.sushi.shared.model.Spiel;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientVerbindung {
    private Socket socket;
    private PrintWriter out;
    private ClientListener listener;

    private final String host;
    private final int port;


    public ClientVerbindung(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start(){
        try{
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(),true);
            listener = new ClientListener(socket);
            new Thread(listener).start();
        }catch(IOException e){
            e.printStackTrace();
        }

    }

    public void senden(ServerNachricht nachricht){
        String json = Json.stringify(nachricht);
        out.println(json);
    }
}
