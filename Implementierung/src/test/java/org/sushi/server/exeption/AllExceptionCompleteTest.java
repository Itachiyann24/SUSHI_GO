package org.sushi.server.exeption;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AllExceptionCompleteTest {

    // ============================================================
    // AccountNotActivatedException
    // ============================================================
    @Test
    void testAccountNotActivatedException_Default() {
        AccountNotActivatedException e = new AccountNotActivatedException();
        assertNotNull(e);
    }
    @Test
    void testAccountNotActivatedException_WithMessage() {
        AccountNotActivatedException e = new AccountNotActivatedException("test");
        assertEquals("test", e.getMessage());
    }
    @Test
    void testAccountNotActivatedException_WithCause() {
        Throwable cause = new RuntimeException("cause");
        AccountNotActivatedException e = new AccountNotActivatedException(cause);
        assertEquals(cause, e.getCause());
    }

    // ============================================================
    // GameAlreadyRunningException
    // ============================================================
    @Test
    void testGameAlreadyRunningException_Default() {
        GameAlreadyRunningException e = new GameAlreadyRunningException();
        assertNotNull(e);
    }
    @Test
    void testGameAlreadyRunningException_WithMessage() {
        GameAlreadyRunningException e = new GameAlreadyRunningException("test");
        assertEquals("test", e.getMessage());
    }
    @Test
    void testGameAlreadyRunningException_WithCause() {
        Throwable cause = new RuntimeException("cause");
        GameAlreadyRunningException e = new GameAlreadyRunningException(cause);
        assertEquals(cause, e.getCause());
    }

    // ============================================================
    // GameNotStartableException
    // ============================================================
    @Test
    void testGameNotStartableException_Default() {
        GameNotStartableException e = new GameNotStartableException();
        assertNotNull(e);
    }
    @Test
    void testGameNotStartableException_WithMessage() {
        GameNotStartableException e = new GameNotStartableException("test");
        assertEquals("test", e.getMessage());
    }
    @Test
    void testGameNotStartableException_WithCause() {
        Throwable cause = new RuntimeException("cause");
        GameNotStartableException e = new GameNotStartableException(cause);
        assertEquals(cause, e.getCause());
    }

    // ============================================================
    // RoomNotFoundException
    // ============================================================
    @Test
    void testRoomNotFoundException_Default() {
        RoomNotFoundException e = new RoomNotFoundException();
        assertNotNull(e);
    }
    @Test
    void testRoomNotFoundException_WithMessage() {
        RoomNotFoundException e = new RoomNotFoundException("test");
        assertEquals("test", e.getMessage());
    }
    @Test
    void testRoomNotFoundException_WithCause() {
        Throwable cause = new RuntimeException("cause");
        RoomNotFoundException e = new RoomNotFoundException(cause);
        assertEquals(cause, e.getCause());
    }

    // ============================================================
    // TurnException
    // ============================================================
    @Test
    void testTurnException_Default() {
        TurnException e = new TurnException();
        assertNotNull(e);
    }
    @Test
    void testTurnException_WithMessage() {
        TurnException e = new TurnException("test");
        assertEquals("test", e.getMessage());
    }
    @Test
    void testTurnException_WithCause() {
        Throwable cause = new RuntimeException("cause");
        TurnException e = new TurnException(cause);
        assertEquals(cause, e.getCause());
    }

    // ============================================================
    // UserAlreadyExistsException
    // ============================================================
    @Test
    void testUserAlreadyExistsException_Default() {
        UserAlreadyExistsException e = new UserAlreadyExistsException();
        assertNotNull(e);
    }
    @Test
    void testUserAlreadyExistsException_WithMessage() {
        UserAlreadyExistsException e = new UserAlreadyExistsException("test");
        assertEquals("test", e.getMessage());
    }
    @Test
    void testUserAlreadyExistsException_WithCause() {
        Throwable cause = new RuntimeException("cause");
        UserAlreadyExistsException e = new UserAlreadyExistsException(cause);
        assertEquals(cause, e.getCause());
    }

    // ============================================================
    // WrongRoomPasswordException
    // ============================================================
    @Test
    void testWrongRoomPasswordException_Default() {
        WrongRoomPasswordException e = new WrongRoomPasswordException();
        assertNotNull(e);
    }
    @Test
    void testWrongRoomPasswordException_WithMessage() {
        WrongRoomPasswordException e = new WrongRoomPasswordException("test");
        assertEquals("test", e.getMessage());
    }
    @Test
    void testWrongRoomPasswordException_WithCause() {
        Throwable cause = new RuntimeException("cause");
        WrongRoomPasswordException e = new WrongRoomPasswordException(cause);
        assertEquals(cause, e.getCause());
    }
}
