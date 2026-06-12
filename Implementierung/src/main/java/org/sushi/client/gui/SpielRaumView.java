package org.sushi.client.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import org.sushi.client.controller.SpielRaumController;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;

import java.io.IOException;

public class SpielRaumView {

    private final ClientSession session;
    private final ChatClientService chatClientService;
    private final ClientEventBus eventBus;
    private final String roomId;

    public SpielRaumView(ClientSession session, ChatClientService chatClientService, ClientEventBus eventBus, String roomId) {
        this.session = session;
        this.chatClientService = chatClientService;
        this.eventBus = eventBus;
        this.roomId = roomId;
    }

    public Scene createScene() {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/sushi/gui/spielraum.fxml"));
            Parent root = loader.load();
            SpielRaumController controller = loader.getController();
            controller.init(session, chatClientService, eventBus, roomId );
            return new Scene(root);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors du chargement de SpielRaumView");
        }
    }
}
