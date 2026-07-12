package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CardAlreadyTransferredExceptionTest {

    @Test
    void testConstructorWithMessage() {
        CardAlreadyTransferredException e = new CardAlreadyTransferredException((String) "Card already transferred");
        assertEquals("Card already transferred", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        CardAlreadyTransferredException e = new CardAlreadyTransferredException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testCardAlreadyTransferredExceptionIsRuntimeException() {
        CardAlreadyTransferredException e = new CardAlreadyTransferredException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        CardAlreadyTransferredException e = new CardAlreadyTransferredException(cause);
        assertNotNull(e);
    }
}
