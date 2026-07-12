package org.sushi.server;

import com.sun.net.httpserver.HttpServer;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.controller.SpielController;
import org.sushi.server.network.authentification.ActivateAccountHandler;
import org.sushi.server.network.authentification.LoginHandler;
import org.sushi.server.network.authentification.RegisterHandler;
import org.sushi.server.network.chat.ChatAllHandler;
import org.sushi.server.network.chat.ChatLastHandler;
import org.sushi.server.network.chat.ChatSendHandler;
import org.sushi.server.network.AddBotHandler;
import org.sushi.server.network.RoomHandler;
import org.sushi.server.network.SpielHandler;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.service.LobbyService;
import org.sushi.server.service.SpielService;
import org.sushi.util.Database;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Hauptklasse fuer den Sushi Go!-Server.
 * <p>
 * Diese Klasse initialisiert alle Komponenten des Servers, einschliesslich:
 * <ul>
 *   <li>Datenbankverbindung und Repositories</li>
 *   <li>Services (Auth, Lobby, Chat, Spiel)</li>
 *   <li>Controller und HTTP-Handler</li>
 *   <li>HTTP-Server auf Port 8080</li>
 * </ul>
 * </p>
 * <p>
 * Der Server bietet REST-API-Endpunkte fuer Authentifizierung, Chat,
 * Spielraeume und das Spiel selbst.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see HttpServer
 * @see Database
 */
public class ServerMain {

    private static final int PORT = 8080;
    private static HttpServer server;
    private static Connection connection;

    /**
     * Hauptmethode zum Starten des Servers.
     * <p>
     * Initialisiert die Datenbankverbindung, Repositories, Services,
     * Controller und Handler. Startet den HTTP-Server und registriert
     * einen Shutdown-Hook fuer die Aufraeumarbeiten.
     * </p>
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     */
    public static void main(String[] args) {
        try {
            connection = Database.getConnection();
            System.out.println("Datenbankverbindung hergestellt");

            SpielerRepository spielerRepository = new SpielerRepository(connection);
            SpielraumRepository spielraumRepository = new SpielraumRepository(connection);
            SpielerRaumRepository spielerRaumRepository = new SpielerRaumRepository(connection);
            ChatRepository chatRepository = new ChatRepository();

            AuthService authService = new AuthService(spielerRepository);
            LobbyService lobbyService = new LobbyService(spielraumRepository, spielerRepository, spielerRaumRepository);
            ChatService chatService = new ChatService(chatRepository);
            SpielService spielService = new SpielService();

            AuthController authController = new AuthController(authService);
            ChatController chatController = new ChatController(chatService);
            SpielController spielController = new SpielController(spielService);

            server = HttpServer.create(new InetSocketAddress(PORT), 0);
            System.out.println("Server gestartet auf Port " + PORT);

            // Authentifikation
            server.createContext("/auth/login", new LoginHandler(authController));
            server.createContext("/auth/register", new RegisterHandler(authController));
            server.createContext("/auth/activate", new ActivateAccountHandler(authController));

            // Chat
            server.createContext("/chat/send", new ChatSendHandler(chatController));
            server.createContext("/chat/last", new ChatLastHandler(chatController));
            server.createContext("/chat/all", new ChatAllHandler(chatController));

            // Spiel
            server.createContext("/spiel/status", new SpielHandler(spielController));
            server.createContext("/spiel/waehleKarte", new SpielHandler(spielController));

            // Raum (Lobby)
            server.createContext("/rooms/list", new RoomHandler(lobbyService));
            server.createContext("/rooms/create", new RoomHandler(lobbyService));
            server.createContext("/rooms/join", new RoomHandler(lobbyService));
            server.createContext("/rooms/delete", new RoomHandler(lobbyService));
            server.createContext("/rooms/start", new RoomHandler(lobbyService));
            server.createContext("/rooms/addBot", new AddBotHandler(lobbyService));

            // Bestenliste
            server.createContext("/bestspieler", new RoomHandler(lobbyService));

            server.setExecutor(null);
            server.start();

            System.out.println("Sushi Go! Server laeuft auf http://localhost:" + PORT);
            System.out.println("Endpunkte:");
            System.out.println("  POST /auth/login");
            System.out.println("  POST /auth/register");
            System.out.println("  GET  /rooms/list");
            System.out.println("  POST /rooms/create");
            System.out.println("  POST /rooms/join");
            System.out.println("  POST /rooms/delete");
            System.out.println("  POST /rooms/start");
            System.out.println("  POST /rooms/addBot");
            System.out.println("  GET  /bestspieler");
            System.out.println("  POST /chat/send");
            System.out.println("  GET  /chat/last");
            System.out.println("  GET  /chat/all");
            System.out.println("  GET  /spiel/status");
            System.out.println("  POST /spiel/waehleKarte");

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Server wird heruntergefahren...");
                if (server != null) {
                    server.stop(0);
                }
                try {
                    if (connection != null && !connection.isClosed()) {
                        connection.close();
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }));

        } catch (IOException e) {
            System.err.println("Fehler beim Starten des Servers: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Fehler bei der Datenbankverbindung: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Stoppt den Server.
     * <p>
     * Diese Methode kann verwendet werden, um den Server programmatisch
     * zu beenden.
     * </p>
     */
    public static void stopServer() {
        if (server != null) {
            server.stop(0);
            System.out.println("Server gestoppt");
        }
    }
}