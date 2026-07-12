package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginDTOTest {
    @Test
    void testConstructor() {
        LoginDTO dto = new LoginDTO("user1", "pass1");
        assertNotNull(dto);
        assertEquals("user1", dto.benutzerName());
        assertEquals("pass1", dto.passwort());
    }
}
