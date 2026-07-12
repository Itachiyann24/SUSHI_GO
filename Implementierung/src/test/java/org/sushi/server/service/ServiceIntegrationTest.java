package org.sushi.server.service;

import org.junit.jupiter.api.Test;
import org.sushi.shared.dto.ErstelleRaumDTO;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import static org.junit.jupiter.api.Assertions.*;

class ServiceIntegrationTest {
    @Test
    void testErstelleRaumDTO() {
        ErstelleRaumDTO dto = new ErstelleRaumDTO("room1", "pass", 4, 30, "host1");
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
    }

    @Test
    void testLoginDTO() {
        LoginDTO dto = new LoginDTO("user1", "pass1");
        assertNotNull(dto);
        assertEquals("user1", dto.benutzerName());
    }

    @Test
    void testRegisterDTO() {
        RegisterDTO dto = new RegisterDTO("Vor", "Nach", "email@test.com", "user1", "pass1", "avatar.png");
        assertNotNull(dto);
        assertEquals("user1", dto.benutzerName());
    }
}
