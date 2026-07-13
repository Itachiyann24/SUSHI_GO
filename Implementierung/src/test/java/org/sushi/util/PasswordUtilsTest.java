package org.sushi.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {
    @Test void testHash() {
        String hash = PasswordUtils.hash("password");
        assertNotNull(hash);
        assertEquals(64, hash.length());
    }
    @Test void testMatches() {
        String hash = PasswordUtils.hash("password");
        assertTrue(PasswordUtils.matches("password", hash));
        assertFalse(PasswordUtils.matches("wrong", hash));
    }
}
