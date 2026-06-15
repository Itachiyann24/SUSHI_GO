package org.sushi.client.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SpielRaumController {

    private ClientEventBus eventBus;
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
    private String roomId;

    public void init(ClientSession session,
                     ChatClientService chatClientService,
                     ClientEventBus eventBus,
                     String roomId) {

        this.session = session;
        this.chatClientService = chatClientService;
        this.eventBus = eventBus;
        this.roomId = roomId;

        // neue Chat-Nachrichten aus dem EventBus in die UI schreiben
        eventBus.subscribe(ChatMessageReceivedEvent.class, event -> {
            Platform.runLater(() -> {
                addMessageLeft("[ "+ LocalDateTime.parse(event.getTimestamp()).format(DateTimeFormatter.ofPattern("HH:mm:ss")) + " ]"+ "\n" + event.getSender()
                        + ": \n" + event.getText());
            });
        });

        startChatPolling();
        startTimer(20);
    }

    public void handleClickQuit(ActionEvent actionEvent) {
        System.out.println("Spieler verlässt Spielraum " + roomId);
    }

    public void handleClickSend(ActionEvent actionEvent) {
        String text = messageField.getText().trim();
        if (text.isEmpty()) return;

        // eigene Nachricht direkt rechts anzeigen
        addMessageRight(text);

        Message msg = new Message(
                this.session.getBenutzername(),
                text,
                LocalDateTime.now(),
                roomId
        );
        chatClientService.sendMessage(msg);

        messageField.clear();
    }

    private void startChatPolling() {
        Thread pollingThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Platform.runLater(() -> chatClientService.fetchLastMessage());
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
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
        System.out.println("Le timer est terminé dans la room " + roomId + " !");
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
        scrollPane.layout();
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }
}
