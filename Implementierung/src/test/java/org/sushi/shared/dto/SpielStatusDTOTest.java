package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class SpielStatusDTOTest {
    @Test
    void testConstructorWithAllParams() {
        Map<String, String> karten = Map.of("player1", "Maki");
        List<String> hand = List.of("Tempura", "Sashimi");
        SpielStatusDTO dto = new SpielStatusDTO("WAITING", 1, 2, 10, karten, "winner", hand, 30);
        assertNotNull(dto);
        assertEquals("WAITING", dto.status());
        assertEquals(1, dto.aktuelleRunde());
        assertEquals(2, dto.aktuellerZug());
        assertEquals(10, dto.eigenePunkte());
        assertEquals(1, dto.alleKarten().size());
        assertEquals("winner", dto.gewinner());
        assertEquals(2, dto.handKarten().size());
        assertEquals(30, dto.timerSekunden());
    }

    @Test
    void testConstructorWithoutTimer() {
        SpielStatusDTO dto = new SpielStatusDTO("WAITING", 1, 2, 10, Map.of(), null, List.of());
        assertNotNull(dto);
        assertEquals(30, dto.timerSekunden());
    }

    @Test
    void testWithEmptyMaps() {
        SpielStatusDTO dto = new SpielStatusDTO("WAITING", 1, 1, 0, Map.of(), null, List.of(), 30);
        assertTrue(dto.alleKarten().isEmpty());
        assertTrue(dto.handKarten().isEmpty());
    }
}
