package org.sushi.server.service;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.model.Spieler;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für die Verfügbarkeitsverwaltung.
 * Diese Klasse prüft die Anforderung LF90 (Verfügbarkeitsverwaltung).
 * 
 * Äquivalenzklassen (ÄK):
 * 1. Statusänderung: Login -> Status wird auf ONLINE gesetzt
 * 2. Statusänderung: Beitritt in einen Raum -> Status wird auf IN_ROOM gesetzt
 * 3. Aktivitätsprüfung: Bereits im Spiel (IN_GAME) -> IllegalStateException bei neuem Beitritt
 * 4. Statusänderung: Verbindungsabbruch -> Status wird auf OFFLINE gesetzt
 */
public class PlayerStatusTest {

    private AvailabilityService availabilityService;

    @Mock
    private Spieler player;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        availabilityService = new AvailabilityService();
    }

    /**
     * Testet die Statusänderung zu ONLINE nach dem Login.
     * ÄK: Statusübergang zu ONLINE.
     */
    @Test
    public void testStatusChangeToOnline() {
        // Act: Status auf ONLINE setzen
        availabilityService.setStatus(player, SpielerStatus.ONLINE);

        // Assert: Verifizieren, dass setStatus am Spieler-Objekt mit ONLINE aufgerufen wurde
        verify(player).setStatus(SpielerStatus.ONLINE);
    }

    /**
     * Testet die Statusänderung zu IN_ROOM nach dem Beitritt.
     * ÄK: Statusübergang zu IN_ROOM.
     */
    @Test
    public void testStatusChangeToInRoom() {
        // Act: Status auf IN_ROOM setzen
        availabilityService.setStatus(player, SpielerStatus.IN_ROOM);

        // Assert: Verifizieren der Statusänderung
        verify(player).setStatus(SpielerStatus.IN_ROOM);
    }

    /**
     * Testet, ob Mehrfachaktivitäten verhindert werden.
     * Ein Spieler im Spiel darf keinen neuen Raum beitreten.
     * ÄK: Verbot von parallelen Aktivitäten.
     */
    @Test(expected = IllegalStateException.class)
    public void testPreventMultipleActivities() {
        // Arrange: Spieler ist bereits in einem Spiel (IN_GAME)
        when(player.getStatus()).thenReturn(SpielerStatus.IN_GAME);

        // Act: Versuch, eine neue Aktivität (JOIN_ROOM) zu starten
        availabilityService.checkAvailabilityForActivity(player, "JOIN_ROOM");
    }

    /**
     * Testet das Setzen des OFFLINE-Status bei Verbindungsverlust.
     * ÄK: Statusübergang zu OFFLINE.
     */
    @Test
    public void testStatusOfflineOnDisconnect() {
        // Act: Disconnect-Ereignis verarbeiten
        availabilityService.handleDisconnect(player);

        // Assert: Spieler muss nun OFFLINE sein
        verify(player).setStatus(SpielerStatus.OFFLINE);
    }
}
