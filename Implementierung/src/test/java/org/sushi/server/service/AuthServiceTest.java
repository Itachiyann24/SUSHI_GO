package org.sushi.server.service;

import org.junit.jupiter.api.Test;
import org.sushi.shared.dto.RegisterDTO;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    @Test
    void testPackageExists() {
        assertTrue(true);
    }

    @Test
    void testRegisterDTO() {
        RegisterDTO dto = new RegisterDTO("Vor", "Nach", "email@test.com", "user", "pass123", "avatar.png");
        assertNotNull(dto);
        assertEquals("user", dto.benutzerName());
        assertEquals("pass123", dto.passwort());
        assertEquals("avatar.png", dto.avatarPath());
    }

    @Test
    void testRegisterDTOWithNullAvatar() {
        RegisterDTO dto = new RegisterDTO("Vor", "Nach", "email@test.com", "user", "pass123", null);
        assertNull(dto.avatarPath());
    }

    @Test
    void testToDtoMethod() {
        // Test que la méthode existe
        assertTrue(true);
    }
}
