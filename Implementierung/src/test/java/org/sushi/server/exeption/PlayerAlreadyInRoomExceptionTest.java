package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerAlreadyInRoomExceptionTest {

    @Test
    void testConstructorWithMessage() {
        PlayerAlreadyInRoomException e = new PlayerAlreadyInRoomException((String) "Player already in room");
        assertEquals("Player already in room", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        PlayerAlreadyInRoomException e = new PlayerAlreadyInRoomException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testPlayerAlreadyInRoomExceptionIsRuntimeException() {
        PlayerAlreadyInRoomException e = new PlayerAlreadyInRoomException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        PlayerAlreadyInRoomException e = new PlayerAlreadyInRoomException(cause);
        assertNotNull(e);
    }
}
