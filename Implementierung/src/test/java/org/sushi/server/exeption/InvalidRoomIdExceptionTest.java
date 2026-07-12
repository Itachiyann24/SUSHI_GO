package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InvalidRoomIdExceptionTest {

    @Test
    void testConstructorWithMessage() {
        InvalidRoomIdException e = new InvalidRoomIdException((String) "Invalid room ID");
        assertEquals("Invalid room ID", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        InvalidRoomIdException e = new InvalidRoomIdException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testInvalidRoomIdExceptionIsRuntimeException() {
        InvalidRoomIdException e = new InvalidRoomIdException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        InvalidRoomIdException e = new InvalidRoomIdException(cause);
        assertNotNull(e);
    }
}
