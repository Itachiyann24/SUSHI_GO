package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.SpielerStatus;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class SpielRaumDTOTest {
    @Test
    void testConstructorWithFullParams() {
        SpielerDTO host = new SpielerDTO("host1", SpielerStatus.ONLINE, "avatar.png");
        ArrayList<SpielerDTO> list = new ArrayList<>();
        list.add(host);
        SpielRaumDTO dto = new SpielRaumDTO("room1", 4, host, list, true, "pass");
        assertNotNull(dto);
        assertEquals("room1", dto.name());
        assertEquals(4, dto.maxSpieler());
        assertEquals(host, dto.host());
        assertEquals(1, dto.spielerList().size());
        assertTrue(dto.isPrivat());
        assertEquals("pass", dto.passwort());
    }

    @Test
    void testConstructorWithoutPrivat() {
        SpielerDTO host = new SpielerDTO("host1", SpielerStatus.ONLINE);
        ArrayList<SpielerDTO> list = new ArrayList<>();
        SpielRaumDTO dto = new SpielRaumDTO("room1", 4, host, list, false);
        assertNotNull(dto);
        assertFalse(dto.isPrivat());
        assertNull(dto.passwort());
    }

    @Test
    void testSimplifiedConstructor() {
        SpielerDTO host = new SpielerDTO("host1", SpielerStatus.ONLINE);
        SpielRaumDTO dto = new SpielRaumDTO("room1", 4, host, true, "pass");
        assertNotNull(dto);
        assertTrue(dto.isPrivat());
        assertEquals("pass", dto.passwort());
    }
}
