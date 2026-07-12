package org.sushi.client.session;

import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.SpielerStatus;
import static org.junit.jupiter.api.Assertions.*;

class ClientSessionTest {
    @Test
    void testConstructor() {
        ClientSession session = new ClientSession("testUser");
        assertNotNull(session);
        assertEquals("testUser", session.getBenutzername());
    }

    @Test
    void testGetSetRaumId() {
        ClientSession session = new ClientSession("testUser");
        assertNull(session.getRaumId());
        session.setRaumId("room1");
        assertEquals("room1", session.getRaumId());
    }

    @Test
    void testGetSetSpielerStatus() {
        ClientSession session = new ClientSession("testUser");
        assertNull(session.getSpielerStatus());
        session.setSpielerStatus(SpielerStatus.ONLINE);
        assertEquals(SpielerStatus.ONLINE, session.getSpielerStatus());
        session.setSpielerStatus(SpielerStatus.IM_SPIEL);
        assertEquals(SpielerStatus.IM_SPIEL, session.getSpielerStatus());
    }
}
