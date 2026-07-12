package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TurnExceptionTest {

    @Test
    void testDefaultConstructor() {
        TurnException e = new TurnException();
        assertNotNull(e);
    }

    @Test
    void testTurnExceptionIsRuntimeException() {
        TurnException e = new TurnException();
        assertTrue(e instanceof RuntimeException);
    }
}
