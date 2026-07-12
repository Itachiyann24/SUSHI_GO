package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameNotStartableExceptionTest {

    @Test
    void testDefaultConstructor() {
        GameNotStartableException e = new GameNotStartableException();
        assertNotNull(e);
    }

    @Test
    void testGameNotStartableExceptionIsRuntimeException() {
        GameNotStartableException e = new GameNotStartableException();
        assertTrue(e instanceof RuntimeException);
    }
}
