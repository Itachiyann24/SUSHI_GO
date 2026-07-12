package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoomExceptionTest {

    @Test
    void testConstructorWithMessage() {
        RoomException e = new RoomException((String) "Room not found");
        assertEquals("Room not found", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        RoomException e = new RoomException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testRoomExceptionIsRuntimeException() {
        RoomException e = new RoomException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        RoomException e = new RoomException(cause);
        assertNotNull(e);
    }
}
