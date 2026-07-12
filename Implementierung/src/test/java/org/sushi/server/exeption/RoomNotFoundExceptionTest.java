package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoomNotFoundExceptionTest {

    @Test
    void testDefaultConstructor() {
        RoomNotFoundException e = new RoomNotFoundException();
        assertNotNull(e);
    }

    @Test
    void testRoomNotFoundExceptionIsRuntimeException() {
        RoomNotFoundException e = new RoomNotFoundException();
        assertTrue(e instanceof RuntimeException);
    }
}
