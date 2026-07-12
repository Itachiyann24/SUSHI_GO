package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InvalidCredentialsExceptionTest {

    @Test
    void testConstructorWithMessage() {
        InvalidCredentialsException e = new InvalidCredentialsException((String) "Invalid credentials");
        assertEquals("Invalid credentials", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        InvalidCredentialsException e = new InvalidCredentialsException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testInvalidCredentialsExceptionIsRuntimeException() {
        InvalidCredentialsException e = new InvalidCredentialsException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        InvalidCredentialsException e = new InvalidCredentialsException(cause);
        assertNotNull(e);
    }
}
