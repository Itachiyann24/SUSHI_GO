package org.sushi.client;

import javafx.application.Application;
import javafx.stage.Stage;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.SpielRaumView;
import org.sushi.client.network.ChatPoller;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;

import static javafx.application.Application.launch;


public class ChatMain extends Application {

    @Override
    public void start(Stage stage) {
        ClientVerbindung verbindung = new ClientVerbindung();
        ChatPoller poller = new ChatPoller(verbindung);
        ClientSession session = new ClientSession("Michel");
        ClientEventBus eventBus = new ClientEventBus();
        ChatClientService chatClientService = new ChatClientService(verbindung, eventBus);

        SpielRaumView view = new SpielRaumView(session, chatClientService, eventBus);

        stage.setScene(view.createScene());
        stage.setTitle("Sushi Go – Spielraum");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}