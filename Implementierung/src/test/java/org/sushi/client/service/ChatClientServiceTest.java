package org.sushi.client.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sushi.client.event.ChatListener;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.messages.Message;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ChatClientService class.
 * Tests sending and receiving chat messages.
 */
class ChatClientServiceTest {

    private ChatClientService chatService;
    private TestClientVerbindung mockVerbindung;
    private TestChatListener testListener;

    @BeforeEach
    void setUp() {
        mockVerbindung = new TestClientVerbindung();
        chatService = new ChatClientService(mockVerbindung, "testRoom");
        testListener = new TestChatListener();
        chatService.setListener(testListener);
    }

    // ============================================================
    // CONSTRUCTOR TESTS
    // ============================================================

    @Test
    void testConstructor() {
        assertNotNull(chatService);
    }

    @Test
    void testSetListener() {
        ChatClientService service = new ChatClientService(mockVerbindung, "room");
        ChatListener listener = new TestChatListener();
        service.setListener(listener);
        assertNotNull(service);
    }

    // ============================================================
    // SEND MESSAGE TESTS
    // ============================================================

    @Test
    void testSendMessage() {
        Message msg = new Message("sender", "Hello", LocalDateTime.now(), "testRoom");
        chatService.sendMessage(msg);

        assertNotNull(mockVerbindung.getLastSentJson());
        assertTrue(mockVerbindung.getLastSentJson().contains("sender"));
        assertTrue(mockVerbindung.getLastSentJson().contains("Hello"));
    }

    @Test
    void testSendMultipleMessages() {
        Message msg1 = new Message("sender1", "First", LocalDateTime.now(), "testRoom");
        Message msg2 = new Message("sender2", "Second", LocalDateTime.now(), "testRoom");

        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);

        String lastJson = mockVerbindung.getLastSentJson();
        assertNotNull(lastJson);
        assertTrue(lastJson.contains("Second") || lastJson.contains("sender2"));
    }

    @Test
    void testSendMessageWithNullFields() {
        Message msg = new Message(null, null, null, "testRoom");
        chatService.sendMessage(msg);

        String json = mockVerbindung.getLastSentJson();
        assertNotNull(json);
        assertTrue(json.contains("testRoom"));
    }

    // ============================================================
    // FETCH LAST MESSAGE TESTS
    // ============================================================

    @Test
    void testFetchLastMessageNewMessage() {
        // Arrange
        Message expected = new Message("user", "New message", LocalDateTime.now(), "testRoom");
        mockVerbindung.setSimulatedResponse(JsonTestHelper.toJson(expected));

        // Act
        chatService.fetchLastMessage();

        // Assert
        assertNotNull(testListener.getReceivedMessage());
        assertEquals("user", testListener.getReceivedMessage().getSender());
        assertEquals("New message", testListener.getReceivedMessage().getText());
    }

    @Test
    void testFetchLastMessageDuplicate() {
        // Arrange
        Message msg = new Message("user", "Hello", LocalDateTime.now(), "testRoom");
        mockVerbindung.setSimulatedResponse(JsonTestHelper.toJson(msg));

        // Act - First call
        chatService.fetchLastMessage();
        Message first = testListener.getReceivedMessage();

        // Act - Second call (should be ignored as duplicate)
        testListener.reset();
        chatService.fetchLastMessage();

        // Assert
        assertNotNull(first);
        assertNull(testListener.getReceivedMessage());
    }

    @Test
    void testFetchLastMessageWithNullResponse() {
        mockVerbindung.setSimulatedResponse(null);
        chatService.fetchLastMessage();
        assertNull(testListener.getReceivedMessage());
    }

    @Test
    void testFetchLastMessageWithEmptyResponse() {
        mockVerbindung.setSimulatedResponse("");
        chatService.fetchLastMessage();
        assertNull(testListener.getReceivedMessage());
    }

    @Test
    void testFetchLastMessageWithInvalidJson() {
        mockVerbindung.setSimulatedResponse("{invalid json}");
        chatService.fetchLastMessage();
        assertNull(testListener.getReceivedMessage());
    }

    // ============================================================
    // ROOM SEPARATION TESTS
    // ============================================================

    @Test
    void testRoomNameUsedInRequest() {
        ChatClientService service = new ChatClientService(mockVerbindung, "room123");
        Message msg = new Message("sender", "text", LocalDateTime.now(), "room123");
        service.sendMessage(msg);

        // Vérifier que le JSON contient le nom de la salle
        String json = mockVerbindung.getLastSentJson();
        assertNotNull(json);
        assertTrue(json.contains("room123"));
    }

    // ============================================================
    // HELPER CLASSES
    // ============================================================

    /**
     * Test implementation of ClientVerbindung for mocking HTTP calls.
     */
    private static class TestClientVerbindung extends ClientVerbindung {
        private String lastSentJson;
        private String simulatedResponse;

        public TestClientVerbindung() {
            super("http://test.local");
        }

        @Override
        public String post(String path, String json) {
            this.lastSentJson = json;
            return "{\"status\":\"ok\"}";
        }

        @Override
        public String get(String path) {
            return simulatedResponse != null ? simulatedResponse : "{}";
        }

        public String getLastSentJson() {
            return lastSentJson;
        }

        public void setSimulatedResponse(String response) {
            this.simulatedResponse = response;
        }
    }

    /**
     * Test implementation of ChatListener for verifying callbacks.
     */
    private static class TestChatListener implements ChatListener {
        private Message receivedMessage;

        @Override
        public void onChatMessageReceived(Message msg) {
            this.receivedMessage = msg;
        }

        public Message getReceivedMessage() {
            return receivedMessage;
        }

        public void reset() {
            this.receivedMessage = null;
        }
    }

    /**
     * Simple JSON helper for test data.
     */
    private static class JsonTestHelper {
        public static String toJson(Message msg) {
            return String.format(
                "{\"sender\":\"%s\",\"text\":\"%s\",\"timestamp\":\"%s\",\"raumName\":\"%s\",\"id\":\"%s\"}",
                msg.getSender() != null ? msg.getSender() : "",
                msg.getText() != null ? msg.getText() : "",
                msg.getTimestamp() != null ? msg.getTimestamp() : "",
                msg.getRaumName() != null ? msg.getRaumName() : "",
                msg.getId() != null ? msg.getId().toString() : "00000000-0000-0000-0000-000000000000"
            );
        }
    }
}