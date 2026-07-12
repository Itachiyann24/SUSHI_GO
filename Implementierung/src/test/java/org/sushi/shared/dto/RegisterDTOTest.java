package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RegisterDTOTest {
    @Test
    void testConstructor() {
        RegisterDTO dto = new RegisterDTO("Vor", "Nach", "email@test.com", "user1", "pass1", "avatar.png");
        assertNotNull(dto);
        assertEquals("Vor", dto.vorName());
        assertEquals("Nach", dto.nachName());
        assertEquals("email@test.com", dto.email());
        assertEquals("user1", dto.benutzerName());
        assertEquals("pass1", dto.passwort());
        assertEquals("avatar.png", dto.avatarPath());
    }

    @Test
    void testWithNullAvatar() {
        RegisterDTO dto = new RegisterDTO("Vor", "Nach", "email@test.com", "user1", "pass1", null);
        assertNull(dto.avatarPath());
    }
}
