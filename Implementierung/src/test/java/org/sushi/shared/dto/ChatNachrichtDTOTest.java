package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChatNachrichtDTOTest {
    @Test
    void testConstructor() {
        ChatNachrichtDTO dto = new ChatNachrichtDTO("sender1", "Hello!", 123456789L);
        assertNotNull(dto);
        assertEquals("sender1", dto.sender());
        assertEquals("Hello!", dto.text());
        assertEquals(123456789L, dto.timestamp());
    }

    @Test
    void testWithEmptyText() {
        ChatNachrichtDTO dto = new ChatNachrichtDTO("sender1", "", 0L);
        assertEquals("", dto.text());
        assertEquals(0L, dto.timestamp());
    }
}
