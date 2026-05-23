package org.sushi.server.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class HttpServer {
    private final int port;
    private Router router;
    public HttpServer(int port) {
        this.port = port;
    }

    public void setRouter(Router router){
        this.router = router;
    }

    public void start() throws Exception {
        System.out.println("Server started. Listening on port " + port);

        try(ServerSocket serverSocket = new ServerSocket(port)){
            while(true){
                Socket client = serverSocket.accept();
                new Thread(new ClientHandler(client, router)).start();
            }
        }catch (IOException e){
            e.printStackTrace();
        }
    }
}
