package org.sushi.server.network;

import com.sun.net.httpserver.HttpServer;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.network.authentification.ActivateAccountHandler;
import org.sushi.server.network.authentification.LoginHandler;
import org.sushi.server.network.authentification.RegisterHandler;
import org.sushi.server.network.chat.ChatLastHandler;
import org.sushi.server.network.chat.ChatSendHandler;
import org.sushi.server.network.AddBotHandler;
import org.sushi.server.network.RemoveBotHandler;
import org.sushi.server.network.RoomHandler;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.service.LobbyService;

import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Einstiegspunkt des Sushi-Servers.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class HttpServerMain {

    public static void main(String[] args) throws Exception {
        // Verbindung mit der Datenbank
        String url = "jdbc:h2:file:./database/sushi;AUTO_SERVER=TRUE;MODE=PostgreSQL;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
        String user = "group06";
        String pass = "SEP01";

        Connection connection = DriverManager.getConnection(url, user, pass);

        // ========== REPOSITORIES ==========
        SpielerRepository spielerRepository = new SpielerRepository(connection);
        ChatRepository chatRepository = new ChatRepository();
        SpielraumRepository spielraumRepository = new SpielraumRepository(connection);
        SpielerRaumRepository spielerRaumRepository = new SpielerRaumRepository(connection);

        // ========== SERVICES ==========
        AuthService authService = new AuthService(spielerRepository);
        ChatService chatService = new ChatService(chatRepository);

        // Zentraler LobbyService
        LobbyService lobbyService = new LobbyService(
                spielraumRepository,
                spielerRepository,
                spielerRaumRepository
        );

        // ========== CONTROLLERS ==========
        AuthController authController = new AuthController(authService);
        ChatController chatController = new ChatController(chatService);

        // ========== HANDLER ==========
        RoomHandler roomHandler = new RoomHandler(lobbyService);
        BestSpielerHandler bestSpielerHandler = new BestSpielerHandler(lobbyService);
        AddBotHandler addBotHandler = new AddBotHandler(lobbyService);
        RemoveBotHandler removeBotHandler = new RemoveBotHandler(lobbyService);  // NEU

        // NEUE HANDLER fuer das Spiel - jetzt mit LobbyService
        KartenWahlHandler kartenWahlHandler = new KartenWahlHandler(lobbyService);
        SpielStatusHandler spielStatusHandler = new SpielStatusHandler(lobbyService);

        // ========== HTTP SERVER ==========
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", 8080), 0);

        // Authentifizierung
        server.createContext("/auth/login", new LoginHandler(authController));
        server.createContext("/auth/register", new RegisterHandler(authController));
        server.createContext("/activatAccount", new ActivateAccountHandler(authController));

        // Chat
        server.createContext("/chat/send", new ChatSendHandler(chatController));
        server.createContext("/chat/last", new ChatLastHandler(chatController));

        // Raumverwaltung
        server.createContext("/rooms/create", roomHandler);
        server.createContext("/rooms/delete", roomHandler);
        server.createContext("/rooms/join", roomHandler);
        server.createContext("/rooms/list", roomHandler);
        server.createContext("/rooms/start", roomHandler);
        server.createContext("/rooms/addBot", addBotHandler);
        server.createContext("/rooms/removeBot", removeBotHandler);  // NEU

        // Spiel
        server.createContext("/spiel/waehleKarte", kartenWahlHandler);
        server.createContext("/spiel/status", spielStatusHandler);

        // Bestenliste
        server.createContext("/bestspieler", bestSpielerHandler);

        server.setExecutor(null);
        server.start();

        System.out.println("========================================");
        System.out.println("Server started on port 8080");
        System.out.println("========================================");
        System.out.println("Endpunkte:");
        System.out.println("  - POST /auth/login");
        System.out.println("  - POST /auth/register");
        System.out.println("  - POST /activatAccount");
        System.out.println("  - POST /chat/send");
        System.out.println("  - GET  /chat/last");
        System.out.println("  - POST /rooms/create");
        System.out.println("  - POST /rooms/delete");
        System.out.println("  - POST /rooms/join");
        System.out.println("  - GET  /rooms/list");
        System.out.println("  - POST /rooms/start");
        System.out.println("  - POST /rooms/addBot");
        System.out.println("  - POST /rooms/removeBot");  // NEU
        System.out.println("  - POST /spiel/waehleKarte");
        System.out.println("  - GET  /spiel/status");
        System.out.println("  - GET  /bestspieler");
        System.out.println("========================================");
    }
}
