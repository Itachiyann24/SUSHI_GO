package org.sushi.server.exeption;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionAdditionalTest {

    @Test
    void testAccountNotActivatedException_WithMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        AccountNotActivatedException e = new AccountNotActivatedException("test", cause);
        assertEquals("test", e.getMessage());
        assertEquals(cause, e.getCause());
    }

    @Test
    void testGameAlreadyRunningException_WithMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        GameAlreadyRunningException e = new GameAlreadyRunningException("test", cause);
        assertEquals("test", e.getMessage());
        assertEquals(cause, e.getCause());
    }

    @Test
    void testGameNotStartableException_WithMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        GameNotStartableException e = new GameNotStartableException("test", cause);
        assertEquals("test", e.getMessage());
        assertEquals(cause, e.getCause());
    }

    @Test
    void testRoomNotFoundException_WithMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        RoomNotFoundException e = new RoomNotFoundException("test", cause);
        assertEquals("test", e.getMessage());
        assertEquals(cause, e.getCause());
    }

    @Test
    void testTurnException_WithMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        TurnException e = new TurnException("test", cause);
        assertEquals("test", e.getMessage());
        assertEquals(cause, e.getCause());
    }

    @Test
    void testUserAlreadyExistsException_WithMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        UserAlreadyExistsException e = new UserAlreadyExistsException("test", cause);
        assertEquals("test", e.getMessage());
        assertEquals(cause, e.getCause());
    }

    @Test
    void testWrongRoomPasswordException_WithMessageAndCause() {
        Throwable cause = new RuntimeException("cause");
        WrongRoomPasswordException e = new WrongRoomPasswordException("test", cause);
        assertEquals("test", e.getMessage());
        assertEquals(cause, e.getCause());
    }
}
