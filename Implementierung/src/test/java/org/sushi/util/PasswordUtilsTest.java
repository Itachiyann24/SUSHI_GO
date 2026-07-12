package org.sushi.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {

    @Test
    void testHashReturnsNonNull() {
        String hash = PasswordUtils.hash("password");
        assertNotNull(hash);
        assertFalse(hash.isEmpty());
    }

    @Test
    void testHashReturnsDifferentForDifferentInputs() {
        String hash1 = PasswordUtils.hash("password1");
        String hash2 = PasswordUtils.hash("password2");
        assertNotEquals(hash1, hash2);
    }

    @Test
    void testMatchesReturnsTrueForCorrectPassword() {
        String password = "myPassword123";
        String hash = PasswordUtils.hash(password);
        assertTrue(PasswordUtils.matches(password, hash));
    }

    @Test
    void testMatchesReturnsFalseForWrongPassword() {
        String password = "myPassword123";
        String hash = PasswordUtils.hash(password);
        assertFalse(PasswordUtils.matches("wrongPassword", hash));
    }

    @Test
    void testHashWithEmptyString() {
        String hash = PasswordUtils.hash("");
        assertNotNull(hash);
        assertFalse(hash.isEmpty());
    }

    @Test
    void testHashLengthIs64ForSha256() {
        String hash = PasswordUtils.hash("test");
        assertEquals(64, hash.length());
    }

    @Test
    void testSameInputProducesSameHash() {
        String input = "sameInput";
        String hash1 = PasswordUtils.hash(input);
        String hash2 = PasswordUtils.hash(input);
        assertEquals(hash1, hash2);
    }
}
