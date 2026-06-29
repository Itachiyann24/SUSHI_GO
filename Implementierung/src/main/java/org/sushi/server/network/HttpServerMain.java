package org.sushi.server.network;

import com.sun.net.httpserver.HttpServer;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.controller.SpielController;
import org.sushi.server.network.authentification.ActivateAccountHandler;
import org.sushi.server.network.authentification.LoginHandler;
import org.sushi.server.network.authentification.RegisterHandler;
import org.sushi.server.network.chat.ChatLastHandler;
import org.sushi.server.network.chat.ChatSendHandler;
import org.sushi.server.network.*;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.service.LobbyService;
import org.sushi.server.service.SpielService;

import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Hauptklasse fuer den HTTP-Server der Sushi Go!-Anwendung.
 *
 * Diese Klasse initialisiert alle Repositories, Services, Controller und Handler
 * und startet den HTTP-Server auf Port 8080.
 *
 * Verfuegbare Endpunkte:
 * - Authentifizierung: /auth/login, /auth/register, /activatAccount
 * - Chat: /chat/send, /chat/last
 * - Raeume: /rooms/create, /rooms/delete, /rooms/join, /rooms/list, /rooms/start
 * - Bots: /rooms/addBot, /rooms/removeBot
 * - Spiel: /spiel/waehleKarte, /spiel/status, /spiel/continue, /spiel/ende
 * - Bestenliste: /bestspieler
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class HttpServerMain {

    /**
     * Hauptmethode zum Starten des Servers.
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     * @throws Exception Bei Fehlern beim Starten des Servers oder der Datenbankverbindung
     */
    public static void main(String[] args) throws Exception {
        // ============================================================
        // DATENBANKVERBINDUNG
        // ============================================================

        String url = "jdbc:h2:file:./database/sushi;AUTO_SERVER=TRUE;MODE=PostgreSQL;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
        String user = "group06";
        String pass = "SEP01";

        Connection connection = DriverManager.getConnection(url, user, pass);
        System.out.println("Datenbankverbindung hergestellt");

        // ============================================================
        // REPOSITORIES
        // ============================================================

        SpielerRepository spielerRepository = new SpielerRepository(connection);
        ChatRepository chatRepository = new ChatRepository();
        SpielraumRepository spielraumRepository = new SpielraumRepository(connection);
        SpielerRaumRepository spielerRaumRepository = new SpielerRaumRepository(connection);

        // ============================================================
        // SERVICES
        // ============================================================

        AuthService authService = new AuthService(spielerRepository);
        ChatService chatService = new ChatService(chatRepository);
        LobbyService lobbyService = new LobbyService(spielraumRepository, spielerRepository, spielerRaumRepository);
        SpielService spielService = lobbyService.getSpielService();

        // ============================================================
        // CONTROLLERS
        // ============================================================

        AuthController authController = new AuthController(authService);
        ChatController chatController = new ChatController(chatService);
        SpielController spielController = new SpielController(spielService);

        // ============================================================
        // HANDLER
        // ============================================================

        // Authentifizierung
        LoginHandler loginHandler = new LoginHandler(authController);
        RegisterHandler registerHandler = new RegisterHandler(authController);
        ActivateAccountHandler activateAccountHandler = new ActivateAccountHandler(authController);

        // Chat
        ChatSendHandler chatSendHandler = new ChatSendHandler(chatController);
        ChatLastHandler chatLastHandler = new ChatLastHandler(chatController);

        // Raeume und Lobby
        RoomHandler roomHandler = new RoomHandler(lobbyService);
        BestSpielerHandler bestSpielerHandler = new BestSpielerHandler(lobbyService);
        AddBotHandler addBotHandler = new AddBotHandler(lobbyService);
        RemoveBotHandler removeBotHandler = new RemoveBotHandler(lobbyService);

        // Spiel
        KartenWahlHandler kartenWahlHandler = new KartenWahlHandler(spielController);
        SpielStatusHandler spielStatusHandler = new SpielStatusHandler(lobbyService);
        SpielContinueHandler spielContinueHandler = new SpielContinueHandler(spielController);
        SpielEndeHandler spielEndeHandler = new SpielEndeHandler(spielController);  // NEU

        // ============================================================
        // HTTP-SERVER KONFIGURIEREN
        // ============================================================

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", 8080), 0);

        // ============================================================
        // CONTEXTE REGISTRIEREN
        // ============================================================

        // ---- Authentifizierung ----
        server.createContext("/auth/login", loginHandler);
        server.createContext("/auth/register", registerHandler);
        server.createContext("/activatAccount", activateAccountHandler);

        // ---- Chat ----
        server.createContext("/chat/send", chatSendHandler);
        server.createContext("/chat/last", chatLastHandler);

        // ---- Raeume und Lobby ----
        server.createContext("/rooms/create", roomHandler);
        server.createContext("/rooms/delete", roomHandler);
        server.createContext("/rooms/join", roomHandler);
        server.createContext("/rooms/list", roomHandler);
        server.createContext("/rooms/start", roomHandler);
        server.createContext("/rooms/addBot", addBotHandler);
        server.createContext("/rooms/removeBot", removeBotHandler);

        // ---- Spiel ----
        server.createContext("/spiel/waehleKarte", kartenWahlHandler);
        server.createContext("/spiel/status", spielStatusHandler);
        server.createContext("/spiel/continue", spielContinueHandler);
        server.createContext("/spiel/ende", spielEndeHandler);  // NEU

        // ---- Bestenliste ----
        server.createContext("/bestspieler", bestSpielerHandler);

        // ============================================================
        // SERVER STARTEN
        // ============================================================

        server.setExecutor(null);
        server.start();

        // ============================================================
        // SERVER-INFORMATIONEN AUSGEBEN
        // ============================================================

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
        System.out.println("  - POST /rooms/removeBot");
        System.out.println("  - POST /spiel/waehleKarte");
        System.out.println("  - GET  /spiel/status");
        System.out.println("  - POST /spiel/continue");
        System.out.println("  - POST /spiel/ende   (NEU)");
        System.out.println("  - GET  /bestspieler");
        System.out.println("========================================");
        System.out.println("Server laeuft. Druecken Sie Strg+C zum Beenden.");
    }
}