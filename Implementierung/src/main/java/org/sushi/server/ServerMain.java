package org.sushi.server;

import org.sushi.server.controller.AuthController;
import org.sushi.server.network.HttpServer;
import org.sushi.server.network.Router;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.service.AuthService;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        //Repository
        SpielerRepository spielerRepository = new SpielerRepository();

        //Services
        AuthService authService = new AuthService(spielerRepository);




        //controllers
        AuthController authController = new AuthController(authService);




        //router
        Router router = new Router();

        //Routes
        router.register("POST /login",authController::login);
        router.register("POST /register",authController::register);
        router.register("POST /activatAccount",authController::activateAccount);

        //Server
        HttpServer server = new HttpServer(8090);
        server.setRouter(router);
        server.start();
    }
}
