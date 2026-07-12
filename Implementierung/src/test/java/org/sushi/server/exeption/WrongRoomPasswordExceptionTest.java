package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WrongRoomPasswordExceptionTest {

    @Test
    void testDefaultConstructor() {
        WrongRoomPasswordException e = new WrongRoomPasswordException();
        assertNotNull(e);
    }

    @Test
    void testWrongRoomPasswordExceptionIsRuntimeException() {
        WrongRoomPasswordException e = new WrongRoomPasswordException();
        assertTrue(e instanceof RuntimeException);
    }
}
