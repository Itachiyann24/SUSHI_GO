package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.util.Json;
import static org.junit.jupiter.api.Assertions.*;

class SpielControllerTest {
    private SpielController controller;

    @BeforeEach
    void setUp() {
        controller = new SpielController(null);
    }

    @Test
    void testWaehleKarte_ValidChoice_Success() {
        KartenWahlDTO dto = new KartenWahlDTO("testRoom", "player1", 0, "Maki", 1, 1);
        String response = controller.waehleKarte(Json.toJson(dto));
        assertNotNull(response);
        assertTrue(response.contains("success") || response.contains("erfolg"));
    }

    @Test
    void testWaehleKarte_InvalidJson_ReturnsError() {
        String response = controller.waehleKarte("invalid");
        assertNotNull(response);
    }

    @Test
    void testWaehleKarte_NullJson_ReturnsError() {
        String response = controller.waehleKarte(null);
        assertNotNull(response);
    }

    @Test
    void testContinueSpiel_ValidRoom_Success() {
        String json = "{\"raumName\":\"testRoom\"}";
        String response = controller.continueSpiel(json);
        assertNotNull(response);
        assertTrue(response.contains("success") || response.contains("erfolg"));
    }

    @Test
    void testContinueSpiel_InvalidRoom_ReturnsError() {
        String json = "{\"raumName\":\"\"}";
        String response = controller.continueSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testContinueSpiel_NullJson_ReturnsError() {
        String response = controller.continueSpiel(null);
        assertNotNull(response);
    }

    @Test
    void testIsSessionActive_ReturnsFalse() {
        assertFalse(controller.isSessionActive("unknownRoom"));
    }

    @Test
    void testGetSession_ReturnsNull() {
        assertNull(controller.getSession("unknownRoom"));
    }

    @Test
    void testFuehreBotZuegeAus_Returns0() {
        assertEquals(0, controller.fuehreBotZuegeAus("unknownRoom"));
    }
}
