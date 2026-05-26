package org.sushi.server.network;



import com.sun.net.httpserver.HttpServer;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;

import java.net.InetSocketAddress;

public class HttpServerMain {
    public static void main(String[] args) throws Exception {

        //Repository
        SpielerRepository spielerRepository = new SpielerRepository();
        ChatRepository chatRepository = new ChatRepository();
        //Services
        AuthService authService = new AuthService(spielerRepository);
        ChatService chatService = new ChatService(chatRepository);

        //controllers
        AuthController authController = new AuthController(authService);
        ChatController chatController = new ChatController(chatService);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/chat/send", new ChatSendHandler(chatController));
        server.createContext("/chat/last",new ChatLastHandler(chatController));
        server.createContext("/auth/login",new LoginHandler(authController));
        server.createContext("/auth/register",new RegisterHandler(authController));
        server.createContext("/activatAccount",new ActivateAccountHandler(authController));
        server.setExecutor(null); //Thread pool default
        server.start();
        System.out.println("Server started on port 8080");

    }

    /*
        //Repository
        SpielerRepository spielerRepository = new SpielerRepository();
        ChatRepository chatRepository = new  ChatRepository();
        //Services
        AuthService authService = new AuthService(spielerRepository);
        ChatService chatService = new ChatService(chatRepository);

        //controllers
        AuthController authController = new AuthController(authService);
        ChatController chatController = new ChatController(chatService);

        //router
        Router router = new Router();

        //Routes
        router.register("POST","/login",authController::login);
        router.register("POST","/register",authController::register);
        router.register("POST","/activatAccount",authController::activateAccount);
        router.register("POST", "/chat/send", chatController::send);
        router.register("GET", "/chat/last", chatController::last);
        router.register("GET", "/test", req ->
                HttpResponse.builder()
                        .status(HttpResponse.Status.OK)
                        .textBody("Server OK")
                        .build()
        );
        router.register("POST", "/echo", req ->
                HttpResponse.builder()
                        .status(HttpResponse.Status.OK)
                        .jsonBody(Map.of("received", req.getBody()))
                        .build()
        );


        //Server
        HttpServer server = new HttpServer(8080);
        server.setRouter(router);
        server.start();
        */
}
