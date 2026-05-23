package org.sushi.server;

import org.sushi.server.network.HttpServer;
import org.sushi.server.network.Router;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        HttpServer server = new HttpServer(8090);
        Router router = new Router();

        server.setRouter(router);
        server.start();
    }
}
