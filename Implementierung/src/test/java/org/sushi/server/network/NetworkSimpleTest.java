package org.sushi.server.network;

import org.junit.jupiter.api.*;
import org.sushi.server.service.LobbyService;
import org.sushi.server.controller.*;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.network.authentification.LoginHandler;
import org.sushi.server.network.authentification.RegisterHandler;
import org.sushi.server.network.authentification.ActivateAccountHandler;
import org.sushi.server.network.chat.ChatSendHandler;
import org.sushi.server.network.chat.ChatLastHandler;
import static org.junit.jupiter.api.Assertions.*;

class NetworkSimpleTest {

    @Test
    @DisplayName("Devrait créer un AddBotHandler")
    void testAddBotHandler() {
        AddBotHandler handler = new AddBotHandler(new LobbyService(null, null, null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un BestSpielerHandler")
    void testBestSpielerHandler() {
        BestSpielerHandler handler = new BestSpielerHandler(new LobbyService(null, null, null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un RoomHandler")
    void testRoomHandler() {
        RoomHandler handler = new RoomHandler(new LobbyService(null, null, null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un KartenWahlHandler")
    void testKartenWahlHandler() {
        KartenWahlHandler handler = new KartenWahlHandler(new SpielController(null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un LoginHandler")
    void testLoginHandler() {
        LoginHandler handler = new LoginHandler(new AuthController(new AuthService(null)));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un RegisterHandler")
    void testRegisterHandler() {
        RegisterHandler handler = new RegisterHandler(new AuthController(new AuthService(null)));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un ChatSendHandler")
    void testChatSendHandler() {
        ChatSendHandler handler = new ChatSendHandler(new ChatController(new ChatService(new ChatRepository())));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un ChatLastHandler")
    void testChatLastHandler() {
        ChatLastHandler handler = new ChatLastHandler(new ChatController(new ChatService(new ChatRepository())));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un RemoveBotHandler")
    void testRemoveBotHandler() {
        RemoveBotHandler handler = new RemoveBotHandler(new LobbyService(null, null, null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un SpielContinueHandler")
    void testSpielContinueHandler() {
        SpielContinueHandler handler = new SpielContinueHandler(new SpielController(null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un SpielEndeHandler")
    void testSpielEndeHandler() {
        SpielEndeHandler handler = new SpielEndeHandler(new SpielController(null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un SpielStatusHandler")
    void testSpielStatusHandler() {
        SpielStatusHandler handler = new SpielStatusHandler(new LobbyService(null, null, null));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un ActivateAccountHandler")
    void testActivateAccountHandler() {
        ActivateAccountHandler handler = new ActivateAccountHandler(new AuthController(new AuthService(null)));
        assertNotNull(handler);
    }

    @Test
    @DisplayName("Devrait créer un SpielHandler")
    void testSpielHandler() {
        SpielHandler handler = new SpielHandler(new SpielController(null));
        assertNotNull(handler);
    }
}
