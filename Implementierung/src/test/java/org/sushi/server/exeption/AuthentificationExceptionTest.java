package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthentificationExceptionTest {

    @Test
    void testConstructorWithMessage() {
        AuthentificationException e = new AuthentificationException((String) "Auth failed");
        assertEquals("Auth failed", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        AuthentificationException e = new AuthentificationException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testAuthentificationExceptionIsRuntimeException() {
        AuthentificationException e = new AuthentificationException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        AuthentificationException e = new AuthentificationException(cause);
        assertNotNull(e);
    }
}
