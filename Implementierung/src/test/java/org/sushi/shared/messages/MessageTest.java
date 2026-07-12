package org.sushi.shared.messages;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class MessageTest {
    @Test
    void testConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Message msg = new Message("sender", "Hello", now, "room1");
        assertEquals("sender", msg.getSender());
        assertEquals("Hello", msg.getText());
        assertNotNull(msg.getTimestamp());
        assertEquals("room1", msg.getRaumName());
    }

    @Test
    void testDefaultConstructor() {
        Message msg = new Message();
        assertNull(msg.getSender());
        assertNull(msg.getText());
        assertNull(msg.getTimestamp());
        assertNull(msg.getRaumName());
    }

    @Test
    void testSetSender() {
        Message msg = new Message();
        msg.setSender("testUser");
        assertEquals("testUser", msg.getSender());
    }

    @Test
    void testSetText() {
        Message msg = new Message();
        msg.setText("test");
        assertEquals("test", msg.getText());
    }

    @Test
    void testSetTimestamp() {
        Message msg = new Message();
        msg.setTimestamp("2024-01-01T12:00:00");
        assertEquals("2024-01-01T12:00:00", msg.getTimestamp());
    }

    @Test
    void testSetRaumName() {
        Message msg = new Message();
        msg.setRaumName("room1");
        assertEquals("room1", msg.getRaumName());
    }

    @Test
    void testToString() {
        LocalDateTime now = LocalDateTime.now();
        Message msg = new Message("sender", "Hello", now, "room1");
        String str = msg.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("Hello"));
    }
}
