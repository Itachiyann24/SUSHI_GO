package org.sushi.server.service;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.sushi.server.exeption.*;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den RaumService.
 * Diese Klasse prüft die Anforderungen LF30 (Spielräume), LF110 (Raum-Admin) und LF130 (Passwortschutz).
 * 
 * Äquivalenzklassen (ÄK):
 * 1. Raum erstellen ohne Passwort -> Öffentlicher Raum
 * 2. Raum erstellen mit Passwort -> Passwortgeschützter Raum
 * 3. Beitritt in einen freien Raum -> Spieler wird erfolgreich hinzugefügt
 * 4. Beitritt mit falschem Passwort -> WrongRoomPasswordException
 * 5. Beitritt in einen vollen Raum (5/5 Spieler) -> RoomException
 * 6. Verlassen eines Raums -> Spieler wird aus der Liste entfernt
 * 7. Host-Transfer an einen anderen Spieler -> Neue Host-Zuweisung
 * 8. Kick eines Spielers durch den Host -> Spieler wird entfernt
 * 9. Schließen eines Raums durch den Host -> Raum wird aus dem System gelöscht
 */
public class RaumServiceTest {

    private RaumService raumService;

    @Mock
    private Spieler host;
    @Mock
    private Spieler player2;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        raumService = new RaumService();
        when(host.getName()).thenReturn("HostPlayer");
        when(player2.getName()).thenReturn("Player2");
    }

    /**
     * Testet die Erstellung eines öffentlichen Raums (ohne Passwort).
     * ÄK: Öffentlicher Raum.
     */
    @Test
    public void testCreatePublicRoom() {
        // Arrange: Raumname und Host festlegen
        String roomName = "Public Room";

        // Act: Raum über Service erstellen
        Spielraum room = raumService.createRoom(roomName, host, null);

        // Assert: Raumdaten überprüfen
        assertNotNull("Raum sollte erstellt werden", room);
        assertEquals("Name sollte übereinstimmen", roomName, room.getName());
        assertFalse("Raum sollte nicht geschützt sein", room.isProtected());
        assertEquals("Host sollte korrekt gesetzt sein", host, room.getHost());
    }

    /**
     * Testet die Erstellung eines privaten Raums (mit Passwort).
     * ÄK: Passwortgeschützter Raum.
     */
    @Test
    public void testCreateProtectedRoom() {
        // Arrange: Raumname und Passwort festlegen
        String roomName = "Secret Room";
        String password = "secretPassword";

        // Act: Raum erstellen
        Spielraum room = raumService.createRoom(roomName, host, password);

        // Assert: Passwortschutz prüfen
        assertNotNull(room);
        assertTrue("Raum sollte passwortgeschützt sein", room.isProtected());
    }

    /**
     * Testet den erfolgreichen Beitritt eines Spielers in einen Raum.
     * ÄK: Erfolgreicher Beitritt.
     */
    @Test
    public void testJoinRoom() throws RoomNotFoundException, PlayerAlreadyInRoomException, WrongRoomPasswordException {
        // Arrange: Raum erstellen und im Service registrieren
        Spielraum room = new Spielraum("TestRoom", host, null);
        raumService.addRoom(room);

        // Act: Zweiter Spieler tritt bei
        raumService.joinRoom(room.getId(), player2, null);

        // Assert: Spielerliste prüfen
        assertTrue("Spielerliste sollte player2 enthalten", room.getPlayers().contains(player2));
    }

    /**
     * Testet die Ablehnung des Beitritts bei falschem Passwort.
     * ÄK: Falsches Passwort beim Beitritt.
     */
    @Test(expected = WrongRoomPasswordException.class)
    public void testJoinRoomWithWrongPassword() throws RoomNotFoundException, PlayerAlreadyInRoomException, WrongRoomPasswordException {
        // Arrange: Passwortgeschützter Raum
        Spielraum room = new Spielraum("SecretRoom", host, "correctPass");
        raumService.addRoom(room);

        // Act: Beitrittsversuch mit falschem Passwort
        raumService.joinRoom(room.getId(), player2, "wrongPass");
    }

    /**
     * Testet die Ablehnung des Beitritts, wenn der Raum voll ist.
     * ÄK: Raumkapazität erreicht.
     */
    @Test(expected = RoomException.class)
    public void testJoinFullRoom() throws RoomException, RoomNotFoundException, PlayerAlreadyInRoomException, WrongRoomPasswordException {
        // Arrange: Raum mit maximaler Spieleranzahl füllen
        Spielraum room = new Spielraum("FullRoom", host, null);
        for(int i = 0; i < 4; i++) {
            room.addPlayer(mock(Spieler.class));
        }
        raumService.addRoom(room);

        // Act: Beitrittsversuch des 6. Spielers (inkl. Host)
        raumService.joinRoom(room.getId(), player2, null);
    }

    /**
     * Testet das Verlassen eines Raums.
     * ÄK: Spieler verlässt Raum.
     */
    @Test
    public void testLeaveRoom() {
        // Arrange: Raum mit Spieler vorbereiten
        Spielraum room = new Spielraum("TestRoom", host, null);
        room.addPlayer(player2);
        raumService.addRoom(room);

        // Act: Spieler verlässt den Raum
        raumService.leaveRoom(room.getId(), player2);

        // Assert: Spieler darf nicht mehr in der Liste sein
        assertFalse("Spieler sollte nicht mehr im Raum sein", room.getPlayers().contains(player2));
    }

    /**
     * Testet die Übertragung der Host-Rechte.
     * ÄK: Neuer Host-Zuweisung.
     */
    @Test
    public void testTransferHost() {
        // Arrange: Raum mit Host und einem weiteren Spieler
        Spielraum room = new Spielraum("TestRoom", host, null);
        room.addPlayer(player2);

        // Act: Host-Transfer an player2
        raumService.transferHost(room, player2);

        // Assert: Prüfung des neuen Hosts
        assertEquals("player2 sollte jetzt der Host sein", player2, room.getHost());
    }

    /**
     * Testet das Kicken eines Spielers durch den Host.
     * ÄK: Spieler wird durch Host entfernt.
     */
    @Test
    public void testKickPlayerByHost() {
        // Arrange: Raum mit Host und Zielspieler
        Spielraum room = new Spielraum("TestRoom", host, null);
        room.addPlayer(player2);

        // Act: Host kickt player2
        raumService.kickPlayer(room, host, player2);

        // Assert: Spielerliste prüfen
        assertFalse("Gekickter Spieler sollte nicht mehr im Raum sein", room.getPlayers().contains(player2));
    }

    /**
     * Testet das Schließen eines Raums durch den Host.
     * ÄK: Raum wird gelöscht.
     */
    @Test(expected = RoomNotFoundException.class)
    public void testCloseRoom() throws RoomNotFoundException {
        // Arrange: Raum erstellen
        Spielraum room = new Spielraum("TestRoom", host, null);
        raumService.addRoom(room);

        // Act: Host schließt den Raum
        raumService.closeRoom(room.getId(), host);

        // Assert: Abruf des Raums muss Exception werfen
        raumService.getRoomById(room.getId());
    }
}
