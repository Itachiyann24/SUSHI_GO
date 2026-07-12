package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LobbyDTOTest {
    @Test
    void testConstructor() {
        LobbyDTO dto = new LobbyDTO(List.of());
        assertNotNull(dto);
        assertNotNull(dto.raeume());
        assertTrue(dto.raeume().isEmpty());
    }

    @Test
    void testWithRooms() {
        SpielerDTO host = new SpielerDTO("host1", org.sushi.shared.enums.SpielerStatus.ONLINE);
        SpielRaumDTO room = new SpielRaumDTO("room1", 4, host, false, null);
        LobbyDTO dto = new LobbyDTO(List.of(room));
        assertEquals(1, dto.raeume().size());
        assertEquals("room1", dto.raeume().get(0).name());
    }
}
