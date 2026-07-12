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

public class ChatMain extends Application {

    @Override
    public void start(Stage stage) {
        ClientVerbindung verbindung = new ClientVerbindung();
        ClientSession session = new ClientSession("Michel");
        ClientEventBus eventBus = new ClientEventBus();
        ChatClientService chatClientService = new ChatClientService(verbindung, "111");
        SpielerDTO spieler = new SpielerDTO("Michel", SpielerStatus.ONLINE, "/images/Avatars/a1.png");

        // ✅ Constructeur complet avec 7 paramètres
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

    public static void main(String[] args) {
        launch(args);
    }
}