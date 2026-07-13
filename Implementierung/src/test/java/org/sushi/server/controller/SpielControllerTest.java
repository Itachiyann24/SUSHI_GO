package org.sushi.server.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.model.SpielSession;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SpielControllerTest {

    @Mock
    private SpielService spielService;

    @Mock
    private SpielSession spielSession;

    @Mock
    private Spieler spieler;

    private SpielController spielController;

    @BeforeEach
    public void setUp() {
        spielController = new SpielController(spielService);
    }

    // ============================================================
    // 1. TESTS : KARTENWAHL (waehleKarte)
    // ============================================================

    @Test
    public void testWaehleKarte_Success() {
        // Préparation du JSON d'entrée (DTO)
        String requestBody = "{\n" +
                "  \"raumName\": \"SushiRaum\",\n" +
                "  \"spielerName\": \"Spieler1\",\n" +
                "  \"kartenName\": \"Maki\",\n" +
                "  \"runde\": 1,\n" +
                "  \"zug\": 2\n" +
                "}";

        // Mocking de la session et du joueur
        when(spielService.getAktiveSessions()).thenReturn(List.of(spielSession));
        when(spielService.getSessionByName("SushiRaum")).thenReturn(spielSession);

        // Configuration de la session mockée
        Map<String, Spieler> spielerMap = new HashMap<>();
        spielerMap.put("player-id-123", spieler);
        when(spielSession.getSpieler()).thenReturn(spielerMap);
        when(spieler.getBenutzername()).thenReturn("Spieler1");

        // Service de jeu valide le choix
        when(spielService.waehleKarte("SushiRaum", "Spieler1", "Maki", 1, 2)).thenReturn(true);

        // Exécution
        String response = spielController.waehleKarte(requestBody);

        // Assertions
        assertNotNull(response);
        assertTrue(response.contains("SuccessResponse") || response.contains("Karte gewaehlt"));
    }

    @Test
    public void testWaehleKarte_SessionNotFound() {
        String requestBody = "{\"raumName\":\"UnknownRoom\",\"spielerName\":\"Spieler1\",\"kartenName\":\"Maki\",\"runde\":1,\"zug\":1}";

        when(spielService.getSessionByName("UnknownRoom")).thenReturn(null);

        String response = spielController.waehleKarte(requestBody);

        assertTrue(response.contains("Session nicht gefunden"));
    }

    @Test
    public void testWaehleKarte_SpielerNotFound() {
        String requestBody = "{\"raumName\":\"SushiRaum\",\"spielerName\":\"GhostPlayer\",\"kartenName\":\"Maki\",\"runde\":1,\"zug\":1}";

        when(spielService.getSessionByName("SushiRaum")).thenReturn(spielSession);
        when(spielSession.getSpieler()).thenReturn(Collections.emptyMap()); // Aucun joueur enregistré

        String response = spielController.waehleKarte(requestBody);

        assertTrue(response.contains("Spieler nicht gefunden"));
    }

    @Test
    public void testWaehleKarte_ServiceFailure() {
        String requestBody = "{\"raumName\":\"SushiRaum\",\"spielerName\":\"Spieler1\",\"kartenName\":\"Maki\",\"runde\":1,\"zug\":1}";

        when(spielService.getSessionByName("SushiRaum")).thenReturn(spielSession);

        Map<String, Spieler> spielerMap = Map.of("id1", spieler);
        when(spielSession.getSpieler()).thenReturn(spielerMap);
        when(spieler.getBenutzername()).thenReturn("Spieler1");

        // Simulation d'un échec de logique métier
        when(spielService.waehleKarte("SushiRaum", "Spieler1", "Maki", 1, 1)).thenReturn(false);

        String response = spielController.waehleKarte(requestBody);

        assertTrue(response.contains("Fehler beim Waehlen der Karte"));
    }

    @Test
    public void testWaehleKarte_InvalidJson_ThrowsException() {
        // Envoi d'un JSON corrompu provoquant une exception lors du parsing
        String invalidJson = "{ corrupt json ]";

        String response = spielController.waehleKarte(invalidJson);

        assertTrue(response.contains("Fehler"));
    }

    // ============================================================
    // 2. TESTS : SPIELSTATUS (getSpielStatus)
    // ============================================================

    @Test
    public void testGetSpielStatus_RaumMissing() {
        String response = spielController.getSpielStatus("", "Spieler1");
        assertTrue(response.contains("Raumname fehlt"));
    }

    @Test
    public void testGetSpielStatus_NoActiveSession() {
        when(spielService.isSessionActive("Raum1")).thenReturn(false);

        String response = spielController.getSpielStatus("Raum1", "Spieler1");

        assertTrue(response.contains("NO_GAME"));
    }

    @Test
    public void testGetSpielStatus_SessionNotFound() {
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(null);

        String response = spielController.getSpielStatus("Raum1", "Spieler1");

        assertTrue(response.contains("Session nicht gefunden"));
    }

    @Test
    public void testGetSpielStatus_WaitingPhase_AllPlayersVoted_TriggersReveal() {
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(spielSession);

        // Simulation du statut WAITING où tout le monde a voté
        when(spielSession.getSpielStatus()).thenReturn("WAITING");
        when(spielSession.getAktuellerZug()).thenReturn(1);
        when(spielSession.getAnzahlGewaehlt(1)).thenReturn(3); // 3 votes
        when(spielSession.getSpielerAnzahl()).thenReturn(3);  // Pour 3 joueurs au total

        Map<String, String> mockCards = Map.of("Spieler1", "Sashimi");
        when(spielSession.getAktuelleKartenMitNamen()).thenReturn(mockCards);

        // Appel du controlleur (avec joueur null pour couvrir la branche générale)
        spielController.getSpielStatus("Raum1", null);

        // On s'assure que le changement d'état vers REVEAL et le "continue" ont été demandés
        verify(spielSession).setSpielStatus("REVEAL");
        verify(spielSession).setGewaehlteKartenFuerEnthuellung(mockCards);
        verify(spielService).continueSpiel("Raum1");
    }

    @Test
    public void testGetSpielStatus_WithSpecificPlayer() {
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(spielSession);
        when(spielSession.getSpielStatus()).thenReturn("INGAME");

        SpielStatusDTO mockStatus = new SpielStatusDTO("INGAME", 1, 1, 0, Map.of(), null, null, 15);
        when(spielService.getSpielStatus("Raum1", "Spieler1")).thenReturn(mockStatus);

        String response = spielController.getSpielStatus("Raum1", "Spieler1");

        assertTrue(response.contains("INGAME"));
    }

    @Test
    public void testGetSpielStatus_WithoutPlayerName() {
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(spielSession);

        when(spielSession.getSpielStatus()).thenReturn("REVEAL");
        when(spielSession.getAktuelleRunde()).thenReturn(2);
        when(spielSession.getAktuellerZug()).thenReturn(3);
        when(spielSession.getGewaehlteKartenFuerEnthuellung()).thenReturn(null); // Va tester le fallback Map.of()
        when(spielSession.getTimerSekunden()).thenReturn(10);

        String response = spielController.getSpielStatus("Raum1"); // surcharge sans joueur

        assertTrue(response.contains("REVEAL"));
    }

    // ============================================================
    // 3. TESTS : CONTINUE SPIEL (continueSpiel)
    // ============================================================

    @Test
    public void testContinueSpiel_Success() {
        String requestBody = "{\"raumName\":\"Raum1\"}";
        when(spielService.continueSpiel("Raum1")).thenReturn(true);

        String response = spielController.continueSpiel(requestBody);

        assertTrue(response.contains("Spiel fortgesetzt"));
    }

    @Test
    public void testContinueSpiel_Failure() {
        String requestBody = "{\"raumName\":\"Raum1\"}";
        when(spielService.continueSpiel("Raum1")).thenReturn(false);

        String response = spielController.continueSpiel(requestBody);

        assertTrue(response.contains("Fehler beim Fortsetzen"));
    }

    @Test
    public void testContinueSpiel_InvalidRequest() {
        // Corps de requête incomplet / invalide
        String response = spielController.continueSpiel("{}");
        assertTrue(response.contains("Raumname fehlt"));
    }

    // ============================================================
    // 4. TESTS : SPIEL BEENDEN (beendeSpiel)
    // ============================================================

    @Test
    public void testBeendeSpiel_Success() {
        String requestBody = "{\"raumName\":\"Raum1\"}";

        when(spielService.beendeSpiel("Raum1")).thenReturn("Spieler1");

        Map<String, Integer> punkte = Map.of("Spieler1", 25, "Spieler2", 18);
        when(spielService.getPunktestaende("Raum1")).thenReturn(punkte);

        String response = spielController.beendeSpiel(requestBody);

        assertTrue(response.contains("Spieler1"));
        assertTrue(response.contains("punktestaende"));
        assertTrue(response.contains("\"success\":true"));
    }

    @Test
    public void testBeendeSpiel_InvalidRequest() {
        String response = spielController.beendeSpiel("{ corrupt ]");
        assertTrue(response.contains("Fehler"));
    }

    // ============================================================
    // 5. TESTS : METHODES UTILITAIRES / DELEGATIONS
    // ============================================================

    @Test
    public void testIsSessionActive() {
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        assertTrue(spielController.isSessionActive("Raum1"));

        // Cas de résilience si le service est nul (via réflexion ou instance d'échappement)
        SpielController nullServiceController = new SpielController(null);
        assertFalse(nullServiceController.isSessionActive("Raum1"));
    }

    @Test
    public void testGetSession() {
        when(spielService.getSessionByName("Raum1")).thenReturn(spielSession);
        assertEquals(spielSession, spielController.getSession("Raum1"));

        SpielController nullServiceController = new SpielController(null);
        assertNull(nullServiceController.getSession("Raum1"));
    }

    @Test
    public void testFuehreBotZuegeAus() {
        when(spielService.fuehreBotZuegeAus("Raum1")).thenReturn(3);
        assertEquals(3, spielController.fuehreBotZuegeAus("Raum1"));

        SpielController nullServiceController = new SpielController(null);
        assertEquals(0, nullServiceController.fuehreBotZuegeAus("Raum1"));
    }
}