package org.sushi.client.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.SpielerStatus;

import static org.junit.jupiter.api.Assertions.*;

class ClientSessionTest {

    private ClientSession session;

    @BeforeEach
    void setUp() {
        session = new ClientSession("testUser");
    }

    @Test
    void testConstructor() {
        ClientSession newSession = new ClientSession("testUser");
        assertNotNull(newSession);
        assertEquals("testUser", newSession.getBenutzername());
    }

    @Test
    void testConstructorNullUsername() {
        // Le constructeur accepte null (pas de validation)
        ClientSession sessionNull = new ClientSession(null);
        assertNotNull(sessionNull);
        assertNull(sessionNull.getBenutzername());
    }

    @Test
    void testGetSetRaumId() {
        assertNull(session.getRaumId());
        
        session.setRaumId("room1");
        assertEquals("room1", session.getRaumId());
        
        session.setRaumId("room2");
        assertEquals("room2", session.getRaumId());
        
        session.setRaumId(null);
        assertNull(session.getRaumId());
    }

    @Test
    void testGetSetSpielerStatus() {
        assertNull(session.getSpielerStatus());
        
        session.setSpielerStatus(SpielerStatus.ONLINE);
        assertEquals(SpielerStatus.ONLINE, session.getSpielerStatus());
        
        session.setSpielerStatus(SpielerStatus.IM_SPIEL);
        assertEquals(SpielerStatus.IM_SPIEL, session.getSpielerStatus());
        
        session.setSpielerStatus(SpielerStatus.IM_SPIELRAUM);
        assertEquals(SpielerStatus.IM_SPIELRAUM, session.getSpielerStatus());
        
        session.setSpielerStatus(SpielerStatus.OFFLINE);
        assertEquals(SpielerStatus.OFFLINE, session.getSpielerStatus());
    }

    @Test
    void testAllStatusValues() {
        for (SpielerStatus status : SpielerStatus.values()) {
            session.setSpielerStatus(status);
            assertEquals(status, session.getSpielerStatus());
        }
    }

    @Test
    void testGetBenutzername() {
        assertEquals("testUser", session.getBenutzername());
    }

    @Test
    void testSessionWithDifferentUsers() {
        ClientSession session1 = new ClientSession("user1");
        ClientSession session2 = new ClientSession("user2");
        
        assertEquals("user1", session1.getBenutzername());
        assertEquals("user2", session2.getBenutzername());
        
        session1.setRaumId("roomA");
        session2.setRaumId("roomB");
        
        assertEquals("roomA", session1.getRaumId());
        assertEquals("roomB", session2.getRaumId());
        
        // Les sessions sont indépendantes
        session1.setSpielerStatus(SpielerStatus.IM_SPIEL);
        assertEquals(SpielerStatus.IM_SPIEL, session1.getSpielerStatus());
        assertNull(session2.getSpielerStatus());
    }
}