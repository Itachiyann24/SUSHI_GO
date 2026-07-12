package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotEnoughPlayerExceptionTest {

    @Test
    void testConstructorWithMessage() {
        NotEnoughPlayerException e = new NotEnoughPlayerException((String) "Not enough players");
        assertEquals("Not enough players", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        NotEnoughPlayerException e = new NotEnoughPlayerException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testNotEnoughPlayerExceptionIsRuntimeException() {
        NotEnoughPlayerException e = new NotEnoughPlayerException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        NotEnoughPlayerException e = new NotEnoughPlayerException(cause);
        assertNotNull(e);
    }
}
