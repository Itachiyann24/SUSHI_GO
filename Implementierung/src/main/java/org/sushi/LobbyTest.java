package org.sushi;

import javafx.application.Application;
import javafx.stage.Stage;
import org.sushi.client.controller.LobbyController;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;

/**
 * Testklasse fuer die Lobby-Ansicht.
 * <p>
 * Diese Klasse startet die Lobby ohne Server-Verbindung und verwendet
 * Testdaten. Sie dient der visuellen Ueberpruefung der Lobby-Oberflaeche
 * unabhaengig vom Server.
 * </p>
 * <p>
 * <b>Hinweis:</b> Diese Klasse ist nur fuer Test- und Entwicklungszwecke
 * gedacht und wird in der Produktionsumgebung nicht verwendet.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see LobbyView
 * @see LobbyController
 * @see SpielerDTO
 */
public class LobbyTest extends Application {

    /**
     * Hauptmethode zum Starten des Lobby-Tests.
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Startet die JavaFX-Anwendung fuer den Lobby-Test.
     * <p>
     * Erstellt einen Test-Spieler, eine Client-Verbindung und initialisiert
     * die Lobby-Ansicht mit Testdaten.
     * </p>
     *
     * @param primaryStage Die primaere Stage der Anwendung
     */
    @Override
    public void start(Stage primaryStage) {
        // Simuliere einen eingeloggten Spieler
        SpielerDTO testSpieler = new SpielerDTO("Michel", SpielerStatus.ONLINE);

        ClientVerbindung verbindung = new ClientVerbindung();

        // LobbyService und Session fuer den Test erstellen
        LobbyService lobbyService = null;  // Im Test reicht null, da kein Server benoetigt wird
        ClientSession session = new ClientSession(testSpieler.benutzername());

        // Konstruktor mit 4 Parametern
        LobbyController controller = new LobbyController(verbindung, testSpieler, lobbyService, session);
        LobbyView lobbyView = new LobbyView(primaryStage, testSpieler, controller);
    }
}