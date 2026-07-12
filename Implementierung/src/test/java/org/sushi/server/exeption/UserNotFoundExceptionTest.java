package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserNotFoundExceptionTest {

    @Test
    void testConstructorWithMessage() {
        UserNotFoundException e = new UserNotFoundException((String) "User not found");
        assertEquals("User not found", e.getMessage());
    }

    @Test
    void testConstructorWithNullMessage() {
        UserNotFoundException e = new UserNotFoundException((String) null);
        assertNull(e.getMessage());
    }

    @Test
    void testUserNotFoundExceptionIsRuntimeException() {
        UserNotFoundException e = new UserNotFoundException((String) "test");
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithCause() {
        Throwable cause = new RuntimeException("Cause");
        UserNotFoundException e = new UserNotFoundException(cause);
        assertNotNull(e);
    }
}
