package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CardNotFoundExceptionTest {

    @Test
    void testDefaultConstructor() {
        CardNotFoundException e = new CardNotFoundException();
        assertNotNull(e);
    }

    @Test
    void testCardNotFoundExceptionIsRuntimeException() {
        CardNotFoundException e = new CardNotFoundException();
        assertTrue(e instanceof RuntimeException);
    }
}
