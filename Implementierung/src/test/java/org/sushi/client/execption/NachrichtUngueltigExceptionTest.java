package org.sushi.client.execption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NachrichtUngueltigExceptionTest {
    @Test
    void testConstructorWithMessage() {
        NachrichtUngueltigException e = new NachrichtUngueltigException("Invalid message");
        assertNotNull(e);
        assertEquals("Invalid message", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        NachrichtUngueltigException e = new NachrichtUngueltigException(null);
        assertNull(e.getMessage());
    }

    @Test
    void testExceptionIsRuntimeException() {
        NachrichtUngueltigException e = new NachrichtUngueltigException("test");
        assertTrue(e instanceof RuntimeException);
    }
}
