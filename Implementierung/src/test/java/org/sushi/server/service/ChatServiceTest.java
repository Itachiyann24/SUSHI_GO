package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.messages.Message;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ChatServiceTest {

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        chatService = new ChatService(new ChatRepository());
    }

    @Test
    void testSendMessage_Valid_Success() {
        Message msg = new Message("Sender", "Hello World!", LocalDateTime.now(), "room1");
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello World!", last.getText());
        assertEquals("Sender", last.getSender());
    }

    @Test
    void testSendMessage_WithSpecialCharacters_Success() {
        Message msg = new Message("Sender", "Hello! @#$%^&*()", LocalDateTime.now(), "room1");
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello! @#$%^&*()", last.getText());
    }

    @Test
    void testSendMessage_WithUnicode_Success() {
        Message msg = new Message("Sender", "Hello 世界 🌍", LocalDateTime.now(), "room1");
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello 世界 🌍", last.getText());
    }

    @Test
    void testGetLastMessage_EmptyRoom_ReturnsNull() {
        var result = chatService.getLastMessage("emptyRoom");
        assertNull(result);
    }

    @Test
    void testGetLastMessage_NullRoom_ReturnsNull() {
        var result = chatService.getLastMessage(null);
        assertNull(result);
    }

    @Test
    void testGetAllMessages_EmptyRoom_ReturnsEmptyList() {
        var result = chatService.getAllMessages("emptyRoom");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllMessages_NullRoom_ReturnsEmptyList() {
        var result = chatService.getAllMessages(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSendMultipleMessages_ReturnsAll() {
        Message msg1 = new Message("Sender1", "First", LocalDateTime.now(), "room1");
        Message msg2 = new Message("Sender2", "Second", LocalDateTime.now(), "room1");
        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);
        var all = chatService.getAllMessages("room1");
        assertEquals(2, all.size());
        assertEquals("First", all.get(0).getText());
        assertEquals("Second", all.get(1).getText());
    }

    @Test
    void testSendMultipleMessages_DifferentRooms() {
        Message msg1 = new Message("Sender1", "Hello", LocalDateTime.now(), "room1");
        Message msg2 = new Message("Sender2", "World", LocalDateTime.now(), "room2");
        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);
        assertEquals(1, chatService.getAllMessages("room1").size());
        assertEquals(1, chatService.getAllMessages("room2").size());
    }

    @Test
    void testSendMessage_WithLongText() {
        String longText = "A".repeat(1000);
        Message msg = new Message("Sender", longText, LocalDateTime.now(), "room1");
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals(longText, last.getText());
    }
}
