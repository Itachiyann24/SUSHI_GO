package org.sushi.server.service;

import org.junit.jupiter.api.Test;
import org.sushi.shared.messages.Message;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ChatServiceTest {
    @Test
    void testMessageConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Message msg = new Message("sender", "Hello", now, "room1");
        assertNotNull(msg);
        assertEquals("sender", msg.getSender());
        assertEquals("Hello", msg.getText());
        assertEquals("room1", msg.getRaumName());
    }

    @Test
    void testMessageDefaultConstructor() {
        Message msg = new Message();
        assertNull(msg.getSender());
        assertNull(msg.getText());
        assertNull(msg.getRaumName());
    }

    @Test
    void testMessageSetters() {
        Message msg = new Message();
        msg.setSender("testUser");
        msg.setText("test");
        msg.setRaumName("testRoom");
        assertEquals("testUser", msg.getSender());
        assertEquals("test", msg.getText());
        assertEquals("testRoom", msg.getRaumName());
    }

    @Test
    void testMessageToString() {
        LocalDateTime now = LocalDateTime.now();
        Message msg = new Message("sender", "Hello", now, "room1");
        String str = msg.toString();
        assertNotNull(str);
    }
}
