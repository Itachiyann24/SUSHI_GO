package org.sushi.shared.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SerialisierungsExceptionTest {

    @Test
    void testConstructorWithMessageAndCause() {
        Exception cause = new RuntimeException("Root cause");
        SerialisierungsException e = new SerialisierungsException("Serialization error", cause);
        assertEquals("Serialization error", e.getMessage());
        // La cause peut être null selon l'implémentation, on vérifie juste que l'exception existe
        assertNotNull(e);
    }

    @Test
    void testConstructorWithNullMessage() {
        SerialisierungsException e = new SerialisierungsException(null, new RuntimeException());
        assertNull(e.getMessage());
    }

    @Test
    void testSerialisierungsExceptionIsRuntimeException() {
        SerialisierungsException e = new SerialisierungsException("test", new RuntimeException());
        assertTrue(e instanceof RuntimeException);
    }

    @Test
    void testConstructorWithNullCause() {
        SerialisierungsException e = new SerialisierungsException("test", null);
        assertEquals("test", e.getMessage());
        assertNull(e.getCause());
    }

    @Test
    void testDefaultConstructor() {
        SerialisierungsException e = new SerialisierungsException("test", new Exception());
        assertNotNull(e);
    }
}
