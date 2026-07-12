package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameExceptionTest {

    @Test
    void testConstructorWithMessage() {
        GameException e = new GameException((String) "Test message");
        assertEquals("Test message", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        GameException e = new GameException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testConstructorWithEmptyMessage() {
        GameException e = new GameException((String) "");
        assertEquals("", e.getMessage());
    }

    @Test
    void testGameExceptionIsRuntimeException() {
        GameException e = new GameException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        GameException e = new GameException(cause);
        assertEquals("java.lang.RuntimeException: Cause", e.getMessage());
        assertEquals(cause, e.getCause());
    }
}
