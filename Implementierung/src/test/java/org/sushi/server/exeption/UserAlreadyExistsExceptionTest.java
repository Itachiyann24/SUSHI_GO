package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserAlreadyExistsExceptionTest {

    @Test
    void testDefaultConstructor() {
        UserAlreadyExistsException e = new UserAlreadyExistsException();
        assertNotNull(e);
    }

    @Test
    void testUserAlreadyExistsExceptionIsRuntimeException() {
        UserAlreadyExistsException e = new UserAlreadyExistsException();
        assertTrue(e instanceof RuntimeException);
    }
}
