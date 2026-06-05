package org.sushi.client.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.sushi.client.event.ChatMessageReceivedEvent;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

public class SpielRaumController {
    ClientEventBus eventBus;
    private Timeline timer;
    private int remainingSeconds;
    @FXML
    private Button sendButton;
    @FXML
    private TextField messageField;
    @FXML
    private Button quit;
    @FXML
    private VBox messagesBox;
    @FXML
    private ScrollPane scrollPane;
    @FXML
    private Label timerLabel;

    private ClientSession session;

    private ChatClientService chatClientService;

    public void init(ClientSession session,  ChatClientService chatClientService, ClientEventBus eventBus) {
        this.session = session;
        this.chatClientService = chatClientService;
        this.eventBus = eventBus;

        eventBus.subscribe(ChatMessageReceivedEvent.class, event ->{
            addMessageLeft(event.getTimestamp() + "\n" + event.getSender()
            + " " + event.getText());
        });
        startTimer(20);
    }


    public void handleClickQuit(ActionEvent actionEvent) {
        System.out.println("Spieler verlässt Spielraum");
    }


    public void handleClickSend(ActionEvent actionEvent) {
        String text = messageField.getText().trim();
        if (text.isEmpty()) return;

        addMessageRight(text);

        chatClientService.sendMessage(new Message(this.session.getBenutzername(), text));

        messageField.clear();
    }


    private void startTimer(int seconds) {

        remainingSeconds = seconds;
        timerLabel.setText(remainingSeconds + "s");

        timer = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> {

                    remainingSeconds--;

                    timerLabel.setText(remainingSeconds + "s");

                    if (remainingSeconds <= 0) {
                        timer.stop();
                        onTimerFinished();
                    }
                })
        );
        timer.setCycleCount(Timeline.INDEFINITE);

        timer.play();
    }

    private void onTimerFinished() {
        System.out.println("Le timer est terminé !");
    }

    public void addMessageLeft(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("message-left");

        HBox box = new HBox(label);
        box.setAlignment(Pos.CENTER_LEFT);

        messagesBox.getChildren().add(box);

        scrollToBottom();
    }


    public void addMessageRight(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("message-right");

        HBox box = new HBox(label);
        box.setAlignment(Pos.CENTER_RIGHT);

        messagesBox.getChildren().add(box);

        scrollToBottom();
    }
    private void scrollToBottom() {
        scrollPane.layout(); // force JavaFX à recalculer la hauteur
        scrollPane.setVvalue(1.0); // descend tout en bas
    }



}
