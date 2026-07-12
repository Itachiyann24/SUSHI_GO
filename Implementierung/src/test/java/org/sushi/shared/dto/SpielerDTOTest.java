package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.SpielerStatus;
import static org.junit.jupiter.api.Assertions.*;

class SpielerDTOTest {
    @Test
    void testConstructorWithAvatar() {
        SpielerDTO dto = new SpielerDTO("player", SpielerStatus.ONLINE, "avatar.png");
        assertNotNull(dto);
        assertEquals("player", dto.benutzername());
        assertEquals(SpielerStatus.ONLINE, dto.status());
        assertEquals("avatar.png", dto.avatarPath());
    }

    @Test
    void testConstructorWithoutAvatar() {
        SpielerDTO dto = new SpielerDTO("player", SpielerStatus.ONLINE);
        assertNotNull(dto);
        assertEquals("player", dto.benutzername());
        assertEquals(SpielerStatus.ONLINE, dto.status());
        assertNull(dto.avatarPath());
    }

    @Test
    void testGetBenutzername() {
        SpielerDTO dto = new SpielerDTO("player", SpielerStatus.ONLINE);
        assertEquals("player", dto.getBenutzername());
    }

    @Test
    void testWithDifferentStatus() {
        SpielerDTO dto = new SpielerDTO("player", SpielerStatus.OFFLINE);
        assertEquals(SpielerStatus.OFFLINE, dto.status());
    }
}
