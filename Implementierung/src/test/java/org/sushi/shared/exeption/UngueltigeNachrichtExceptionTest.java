package org.sushi.shared.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UngueltigeNachrichtExceptionTest {

    @Test
    void testConstructorWithMessage() {
        UngueltigeNachrichtException e = new UngueltigeNachrichtException((String) "Invalid message");
        assertNotNull(e);
        assertEquals("Invalid message", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        UngueltigeNachrichtException e = new UngueltigeNachrichtException((String) null);
        assertNotNull(e);
        assertNull(e.getMessage());
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        UngueltigeNachrichtException e = new UngueltigeNachrichtException(cause);
        assertNotNull(e);
        assertNotNull(e.getCause());
    }

    @Test
    void testExceptionIsRuntimeException() {
        UngueltigeNachrichtException e = new UngueltigeNachrichtException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }
}
