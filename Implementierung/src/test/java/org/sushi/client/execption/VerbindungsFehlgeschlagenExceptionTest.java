package org.sushi.client.execption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VerbindungsFehlgeschlagenExceptionTest {
    @Test
    void testDefaultConstructor() {
        VerbindungsFehlgeschlagenException e = new VerbindungsFehlgeschlagenException();
        assertNotNull(e);
    }

    @Test
    void testExceptionIsRuntimeException() {
        VerbindungsFehlgeschlagenException e = new VerbindungsFehlgeschlagenException();
        assertTrue(e instanceof RuntimeException);
    }
}
