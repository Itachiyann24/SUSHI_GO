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
 * <p>
 * Diese Klasse initialisiert alle Repositories, Services, Controller und Handler
 * und startet den HTTP-Server auf Port 8080.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *   <li>Initialisierung der Datenbankverbindung</li>
 *   <li>Initialisierung der Repositories</li>
 *   <li>Initialisierung der Services</li>
 *   <li>Initialisierung der Controller</li>
 *   <li>Initialisierung der HTTP-Handler</li>
 *   <li>Registrierung der Contexts</li>
 *   <li>Start des HTTP-Servers</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 3.1 - Mit erweiterten Logs fuer die Fehlersuche
 * @see com.sun.net.httpserver.HttpServer
 */
public class HttpServerMain {

    /**
     * Hauptmethode zum Starten des Servers.
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     * @throws Exception Bei Fehlern beim Starten des Servers oder der Datenbankverbindung
     */
    public static void main(String[] args) throws Exception {
        System.out.println("========================================");
        System.out.println("STARTE SUSHI GO! SERVER");
        System.out.println("========================================");

        // ============================================================
        // DATENBANKVERBINDUNG
        // ============================================================

        String url = "jdbc:h2:file:./database/sushi;AUTO_SERVER=TRUE;MODE=PostgreSQL;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
        String user = "group06";
        String pass = "SEP01";

        System.out.println("Verbinde zur Datenbank: " + url);
        Connection connection = DriverManager.getConnection(url, user, pass);
        System.out.println("Datenbankverbindung hergestellt");

        // ============================================================
        // REPOSITORIES
        // ============================================================

        System.out.println("Initialisiere Repositories...");
        SpielerRepository spielerRepository = new SpielerRepository(connection);
        ChatRepository chatRepository = new ChatRepository();
        SpielraumRepository spielraumRepository = new SpielraumRepository(connection);
        SpielerRaumRepository spielerRaumRepository = new SpielerRaumRepository(connection);
        System.out.println("Repositories initialisiert");

        // ============================================================
        // SERVICES
        // ============================================================

        System.out.println("Initialisiere Services...");
        AuthService authService = new AuthService(spielerRepository);
        ChatService chatService = new ChatService(chatRepository);
        LobbyService lobbyService = new LobbyService(spielraumRepository, spielerRepository, spielerRaumRepository);

        // WICHTIG: SpielService vom LobbyService holen
        SpielService spielService = lobbyService.getSpielService();
        System.out.println("SpielService: " + (spielService != null ? "OK (nicht null)" : "NULL !!!"));

        if (spielService != null) {
            System.out.println("   - aktiveSessions: " + (spielService.getAktiveSessions() != null ? "OK" : "NULL"));
            System.out.println("   - aktiveSpiele: " + (spielService.getAktiveSpiele() != null ? "OK" : "NULL"));
        }
        System.out.println("Services initialisiert");

        // ============================================================
        // CONTROLLERS
        // ============================================================

        System.out.println("Initialisiere Controller...");
        AuthController authController = new AuthController(authService);
        ChatController chatController = new ChatController(chatService);
        SpielController spielController = new SpielController(spielService);
        System.out.println("SpielController initialisiert mit SpielService: " + (spielService != null ? "OK" : "NULL"));
        System.out.println("Controller initialisiert");

        // ============================================================
        // HANDLER
        // ============================================================

        System.out.println("Initialisiere Handler...");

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

        // Spiel - WICHTIG: Mit dem korrekten SpielController
        KartenWahlHandler kartenWahlHandler = new KartenWahlHandler(spielController);
        System.out.println("KartenWahlHandler initialisiert");

        SpielStatusHandler spielStatusHandler = new SpielStatusHandler(lobbyService);
        SpielContinueHandler spielContinueHandler = new SpielContinueHandler(spielController);
        SpielEndeHandler spielEndeHandler = new SpielEndeHandler(spielController);
        System.out.println("Handler initialisiert");

        // ============================================================
        // HTTP-SERVER KONFIGURIEREN
        // ============================================================

        System.out.println("Konfiguriere HTTP-Server...");
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", 8080), 0);
        System.out.println("HTTP-Server erstellt auf Port 8080");

        // ============================================================
        // CONTEXTE REGISTRIEREN
        // ============================================================

        System.out.println("Registriere Contexts...");

        // ---- Authentifizierung ----
        server.createContext("/auth/login", loginHandler);
        server.createContext("/auth/register", registerHandler);
        server.createContext("/activatAccount", activateAccountHandler);
        System.out.println("   /auth/login, /auth/register, /activatAccount");

        // ---- Chat ----
        server.createContext("/chat/send", chatSendHandler);
        server.createContext("/chat/last", chatLastHandler);
        System.out.println("   /chat/send, /chat/last");

        // ---- Raeume und Lobby ----
        server.createContext("/rooms/create", roomHandler);
        server.createContext("/rooms/delete", roomHandler);
        server.createContext("/rooms/join", roomHandler);
        server.createContext("/rooms/list", roomHandler);
        server.createContext("/rooms/start", roomHandler);
        server.createContext("/rooms/addBot", addBotHandler);
        server.createContext("/rooms/removeBot", removeBotHandler);
        System.out.println("   /rooms/*");

        // ---- Spiel ----
        server.createContext("/spiel/waehleKarte", kartenWahlHandler);
        server.createContext("/spiel/status", spielStatusHandler);
        server.createContext("/spiel/continue", spielContinueHandler);
        server.createContext("/spiel/ende", spielEndeHandler);
        System.out.println("   /spiel/waehleKarte, /spiel/status, /spiel/continue, /spiel/ende");

        // ---- Bestenliste ----
        server.createContext("/bestspieler", bestSpielerHandler);
        System.out.println("   /bestspieler");

        // ============================================================
        // SERVER STARTEN
        // ============================================================

        server.setExecutor(null);
        server.start();

        System.out.println("========================================");
        System.out.println("SERVER STARTED ON PORT 8080");
        System.out.println("========================================");
        System.out.println("Verfuegbare Endpunkte:");
        System.out.println("  POST /auth/login");
        System.out.println("  POST /auth/register");
        System.out.println("  POST /activatAccount");
        System.out.println("  POST /chat/send");
        System.out.println("  GET  /chat/last");
        System.out.println("  POST /rooms/create");
        System.out.println("  POST /rooms/delete");
        System.out.println("  POST /rooms/join");
        System.out.println("  GET  /rooms/list");
        System.out.println("  POST /rooms/start");
        System.out.println("  POST /rooms/addBot");
        System.out.println("  POST /rooms/removeBot");
        System.out.println("  POST /spiel/waehleKarte");
        System.out.println("  GET  /spiel/status");
        System.out.println("  POST /spiel/continue");
        System.out.println("  POST /spiel/ende");
        System.out.println("  GET  /bestspieler");
        System.out.println("========================================");
        System.out.println("Server laeuft. Druecken Sie Strg+C zum Beenden.");
        System.out.println("========================================");
    }
}