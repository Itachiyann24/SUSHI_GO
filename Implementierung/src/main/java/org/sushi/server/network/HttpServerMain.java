package org.sushi.server.network;



import com.sun.net.httpserver.HttpServer;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.network.authentification.ActivateAccountHandler;
import org.sushi.server.network.authentification.LoginHandler;
import org.sushi.server.network.authentification.RegisterHandler;
import org.sushi.server.network.chat.ChatLastHandler;
import org.sushi.server.network.chat.ChatSendHandler;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;

import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Einstiegspunkt des Sushi-Servers.
 * <p>
 * Die Klasse {@code HttpServerMain} initialisiert alle zentralen Komponenten des Servers:
 * <ul>
 *     <li>Repositories (Datenhaltung im Speicher)</li>
 *     <li>Services (Geschäftslogik)</li>
 *     <li>Controller (Verarbeitung der Anfragen)</li>
 *     <li>HTTP-Handler und Routing</li>
 * </ul>
 * Anschließend wird ein HTTP-Server auf Port 8080 gestartet, der verschiedene
 * Endpunkte für Authentifizierung und Chat-Funktionen bereitstellt.
 * </p>
 *
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Initialisierung der Serverarchitektur</li>
 *     <li>Registrierung aller HTTP-Endpunkte</li>
 *     <li>Starten des Servers</li>
 * </ul>
 * @author Michel Ange Nji-Le
 */
public class HttpServerMain {
    /**
     * Startet den HTTP-Server und richtet alle benötigten Komponenten ein.
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     * @throws Exception falls der Server nicht gestartet werden kann
     */
    public static void main(String[] args) throws Exception {
        //Verbindung mit der Datenbank
        String url = "jdbc:h2:file:./database/sushi;AUTO_SERVER=TRUE;MODE=PostgreSQL;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
        String user = "group06";
        String pass = "SEP01";

        Connection connection = DriverManager.getConnection(url, user, pass);

        //Repository
        SpielerRepository spielerRepository = new SpielerRepository(connection);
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
