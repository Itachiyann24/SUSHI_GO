package org.sushi.server.network;

import com.sun.net.httpserver.HttpServer;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.controller.SpielController;  // NEU
import org.sushi.server.network.BestSpielerHandler;
import org.sushi.server.network.RoomHandler;
import org.sushi.server.network.SpielHandler;  // NEU
import org.sushi.server.network.authentification.ActivateAccountHandler;
import org.sushi.server.network.authentification.LoginHandler;
import org.sushi.server.network.authentification.RegisterHandler;
import org.sushi.server.network.chat.ChatLastHandler;
import org.sushi.server.network.chat.ChatSendHandler;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.service.LobbyService;
import org.sushi.server.service.SpielService;  // NEU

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
 * Endpunkte für Authentifizierung, Chat, Raumverwaltung und Bestenliste bereitstellt.
 * </p>
 *
 * @author Michel Ange Nji-Le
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
        SpielService spielService = new SpielService();  // NEU

        // Zentraler LobbyService (ersetzt RaumService und BestSpielerService)
        LobbyService lobbyService = new LobbyService(
                spielraumRepository,
                spielerRepository,
                spielerRaumRepository
        );

        // ========== CONTROLLERS ==========
        AuthController authController = new AuthController(authService);
        ChatController chatController = new ChatController(chatService);
        SpielController spielController = new SpielController(spielService);  // NEU

        // ========== HANDLER ==========
        // RoomHandler und BestSpielerHandler verwenden jetzt LobbyService
        RoomHandler roomHandler = new RoomHandler(lobbyService);
        BestSpielerHandler bestSpielerHandler = new BestSpielerHandler(lobbyService);
        SpielHandler spielHandler = new SpielHandler(spielController);  // NEU

        // ========== HTTP SERVER ==========
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", 8080), 0);

        // Shutdown Hook für sauberes Beenden
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Server wird heruntergefahren...");
            server.stop(0);
        }));

        // Authentifizierung
        server.createContext("/chat/send", new ChatSendHandler(chatController));
        server.createContext("/chat/last", new ChatLastHandler(chatController));
        server.createContext("/auth/login", new LoginHandler(authController));
        server.createContext("/auth/register", new RegisterHandler(authController));
        server.createContext("/activatAccount", new ActivateAccountHandler(authController));

        // Raumverwaltung mit einem einzigen RoomHandler
        server.createContext("/rooms/create", roomHandler);
        server.createContext("/rooms/delete", roomHandler);
        server.createContext("/rooms/join", roomHandler);
        server.createContext("/rooms/list", roomHandler);
        server.createContext("/rooms/start", roomHandler);

        // NEU: Spiel-Endpunkte
        server.createContext("/spiel/waehleKarte", spielHandler);
        server.createContext("/spiel/status", spielHandler);

        // Bestenliste (Top 10)
        server.createContext("/bestspieler", bestSpielerHandler);

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on port 8080");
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
        System.out.println("  - POST /spiel/waehleKarte");  // NEU
        System.out.println("  - GET  /spiel/status");      // NEU
        System.out.println("  - GET  /bestspieler");
    }
}