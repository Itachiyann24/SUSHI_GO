package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameAlreadyRunningExceptionTest {

    @Test
    void testDefaultConstructor() {
        GameAlreadyRunningException e = new GameAlreadyRunningException();
        assertNotNull(e);
    }

    @Test
    void testGameAlreadyRunningExceptionIsRuntimeException() {
        GameAlreadyRunningException e = new GameAlreadyRunningException();
        assertTrue(e instanceof RuntimeException);
    }
}
