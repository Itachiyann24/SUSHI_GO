package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerAlreadyInRommExceptionTest {

    @Test
    void testConstructorWithMessage() {
        PlayerAlreadyInRommException e = new PlayerAlreadyInRommException((String) "Player already in room");
        assertEquals("Player already in room", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        PlayerAlreadyInRommException e = new PlayerAlreadyInRommException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testPlayerAlreadyInRommExceptionIsRuntimeException() {
        PlayerAlreadyInRommException e = new PlayerAlreadyInRommException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        PlayerAlreadyInRommException e = new PlayerAlreadyInRommException(cause);
        assertNotNull(e);
    }
}
