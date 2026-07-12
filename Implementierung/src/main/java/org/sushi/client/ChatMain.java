package org.sushi.client;

import javafx.application.Application;
import javafx.stage.Stage;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.SpielRaumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;

/**
 * Hauptklasse fuer die Chat-Anwendung (Test- und Entwicklungszwecke).
 * <p>
 * Diese Klasse dient als Einstiegspunkt fuer die Chat-Funktionalitaet
 * der Sushi Go!-Anwendung. Sie initialisiert alle benoetigten
 * Komponenten und startet die Spielraum-Ansicht.
 * </p>
 * <p>
 * <b>Hinweis:</b> Diese Klasse ist primaer fuer Test- und Entwicklungszwecke
 * gedacht. In der Produktionsumgebung wird die Anwendung ueber die
 * Hauptklasse {@code SushiGoApplication} gestartet.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see javafx.application.Application
 * @see SpielRaumView
 * @see ClientVerbindung
 * @see ClientSession
 */
public class ChatMain extends Application {

    /**
     * Startet die JavaFX-Anwendung.
     * <p>
     * Initialisiert die Client-Komponenten (Verbindung, Session, EventBus,
     * Chat-Service) und erstellt die Spielraum-Ansicht mit einem
     * Test-Spieler.
     * </p>
     *
     * @param stage Die primaere Stage der Anwendung
     */
    @Override
    public void start(Stage stage) {
        ClientVerbindung verbindung = new ClientVerbindung();
        ClientSession session = new ClientSession("Michel");
        ClientEventBus eventBus = new ClientEventBus();
        ChatClientService chatClientService = new ChatClientService(verbindung, "111");
        SpielerDTO spieler = new SpielerDTO("Michel", SpielerStatus.ONLINE, "/images/Avatars/a1.png");

        // Vollstaendiger Konstruktor mit 7 Parametern
        SpielRaumView view = new SpielRaumView(
                stage,              // Stage
                verbindung,          // ClientVerbindung
                session,             // ClientSession
                spieler,             // SpielerDTO
                "111",               // raumName
                chatClientService,   // ChatClientService
                eventBus             // ClientEventBus
        );

        stage.setScene(view.createScene());
        stage.setTitle("Sushi Go – Spielraum");
        stage.show();
    }

    /**
     * Hauptmethode zum Starten der Anwendung.
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     */
    public static void main(String[] args) {
        launch(args);
    }
}