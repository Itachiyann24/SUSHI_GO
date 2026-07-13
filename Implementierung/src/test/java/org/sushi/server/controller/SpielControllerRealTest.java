package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.model.Spielraum;
import org.sushi.util.Json;
import static org.junit.jupiter.api.Assertions.*;

class SpielControllerRealTest {

    private SpielController controller;
    private SpielService spielService;

    @BeforeEach
    void setUp() {
        spielService = new SpielService();
        controller = new SpielController(spielService);
    }

    @Test
    void testWaehleKarte_WithValidDTO() {
        // Créer une session pour le test
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);

        KartenWahlDTO dto = new KartenWahlDTO("TestRaum", "Spieler1", 0, "Maki", 1, 1);
        String response = controller.waehleKarte(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testContinueSpiel_WithValidRoom() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);

        String json = "{\"raumName\":\"TestRaum\"}";
        String response = controller.continueSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testBeendeSpiel_WithValidRoom() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);

        String json = "{\"raumName\":\"TestRaum\"}";
        String response = controller.beendeSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testIsSessionActive_WithValidRoom() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);

        assertTrue(controller.isSessionActive("TestRaum"));
    }

    @Test
    void testIsSessionActive_WithInvalidRoom() {
        assertFalse(controller.isSessionActive("InvalidRoom"));
    }

    @Test
    void testGetSession_WithValidRoom() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);

        assertNotNull(controller.getSession("TestRaum"));
    }

    @Test
    void testGetSession_WithInvalidRoom() {
        assertNull(controller.getSession("InvalidRoom"));
    }

    @Test
    void testFuehreBotZuegeAus_WithValidRoom() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);

        int result = controller.fuehreBotZuegeAus("TestRaum");
        assertEquals(0, result);
    }

    @Test
    void testFuehreBotZuegeAus_WithInvalidRoom() {
        int result = controller.fuehreBotZuegeAus("InvalidRoom");
        assertEquals(0, result);
    }
}
