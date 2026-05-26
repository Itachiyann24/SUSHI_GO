package org.sushi.server.service;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.sushi.shared.dto.LobbyDTO;
import org.sushi.shared.model.Lobby;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für die Lobby-Verwaltung.
 * Diese Klasse prüft die Anforderung LF80 (Lobby-Verwaltung).
 * 
 * Äquivalenzklassen (ÄK):
 * 1. Snapshot: Lobby mit mindestens einem aktiven Raum -> DTO enthält den Raum
 * 2. Synchronisation: Ein Spieler ist online -> DTO enthält den Spieler in der Online-Liste
 * 3. Aktualisierung: Refresh-Aufruf -> Stellt sicher, dass die Daten von der Lobby neu geladen werden
 */
public class LobbyServiceTest {

    private LobbyService lobbyService;

    @Mock
    private Lobby mockLobby;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        lobbyService = new LobbyService(mockLobby);
    }

    /**
     * Testet, ob die Raumliste im Lobby-Snapshot korrekt übertragen wird.
     * ÄK: Raumliste enthält Daten.
     */
    @Test
    public void testRoomListUpdate() {
        // Arrange: Vorbereitung eines Raums in der gemockten Lobby
        Spielraum room1 = new Spielraum("Room 1", mock(Spieler.class), null);
        when(mockLobby.getRooms()).thenReturn(List.of(room1));

        // Act: Abruf des Lobby-Snapshots (DTO)
        LobbyDTO lobbyDTO = lobbyService.getLobbySnapshot();

        // Assert: Überprüfung der Anzahl und des Namens der Räume
        assertEquals("Die Raumliste sollte genau einen Raum enthalten", 1, lobbyDTO.getRooms().size());
        assertEquals("Der Raumname sollte übereinstimmen", "Room 1", lobbyDTO.getRooms().get(0).getName());
    }

    /**
     * Testet die Synchronisation der Online-Spielerliste.
     * ÄK: Spielerliste im Snapshot vorhanden.
     */
    @Test
    public void testPlayerListSynchronization() {
        // Arrange: Ein Spieler wird in der Lobby als online markiert
        Spieler player1 = mock(Spieler.class);
        when(player1.getName()).thenReturn("Alice");
        when(mockLobby.getOnlinePlayers()).thenReturn(List.of(player1));

        // Act: Snapshot erstellen
        LobbyDTO lobbyDTO = lobbyService.getLobbySnapshot();

        // Assert: Überprüfung, ob Alice in der Liste erscheint
        assertTrue("Alice sollte in der Online-Spielerliste des DTOs sein", 
                lobbyDTO.getOnlinePlayers().stream().anyMatch(p -> p.getName().equals("Alice")));
    }

    /**
     * Testet den Refresh-Mechanismus der Lobby.
     * ÄK: Refresh löst Datenabfrage aus.
     */
    @Test
    public void testLobbyRefresh() {
        // Arrange: Lobby-Verhalten definieren
        when(mockLobby.getRooms()).thenReturn(List.of());
        
        // Act: Refresh-Methode aufrufen
        lobbyService.refreshLobby();

        // Assert: Verifizieren, dass die Räume von der Lobby-Klasse angefragt wurden
        verify(mockLobby, times(1)).getRooms();
    }
}
