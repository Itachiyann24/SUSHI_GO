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
 * Testklasse für die Lobby-Ansicht.
 * Startet die Lobby ohne Server-Verbindung (mit Testdaten).
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class LobbyTest extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Simuliere einen eingeloggten Spieler
        SpielerDTO testSpieler = new SpielerDTO("Michel", SpielerStatus.ONLINE);

        ClientVerbindung verbindung = new ClientVerbindung();

        ClientEventBus eventBus  =  new ClientEventBus();

        // NEU: LobbyService und Session für den Test erstellen
        LobbyService lobbyService = null;  // Im Test reicht null, da kein Server benötigt wird
        ClientSession session = new ClientSession(testSpieler.benutzername());

        // GEÄNDERT: Konstruktor mit 4 Parametern
        LobbyController controller = new LobbyController(verbindung, testSpieler, lobbyService, session,  eventBus);
        LobbyView lobbyView = new LobbyView(primaryStage, testSpieler, controller);
    }
}