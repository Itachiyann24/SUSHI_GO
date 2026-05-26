package org.sushi.server.network;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.sushi.shared.messages.ClientNachricht;
import org.sushi.shared.messages.ClientNachrichtTyp;

import java.io.IOException;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den ClientHandler.
 * Diese Klasse prüft die Anforderung NF150 (TCP/IP Kommunikation).
 * 
 * Äquivalenzklassen (ÄK):
 * 1. Nachrichtenvalidierung: Format "LOGIN;user;pass" -> Gültig
 * 2. Nachrichtenvalidierung: Unbekannter Befehl oder falsches Format -> Ungültig
 * 3. Nachrichtenverarbeitung: Logout-Nachricht -> Socket wird geschlossen und Client entfernt
 * 4. Fehlerbehandlung: Netzwerkfehler (IOException) -> Fehlerbehandlung in der Serververbindung ausgelöst
 */
public class ClientHandlerTest {

    private ClientHandler clientHandler;

    @Mock
    private Socket mockSocket;
    @Mock
    private ServerVerbindung serverVerbindung;

    @Before
    public void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        clientHandler = new ClientHandler(mockSocket, serverVerbindung);
    }

    /**
     * Testet die Validierung einer korrekt formatierten eingehenden Nachricht.
     * ÄK: Gültiges Nachrichtenformat.
     */
    @Test
    public void testIncomingMessageValidation() {
        // Arrange: Eine korrekt formatierte Login-Nachricht
        String rawMessage = "LOGIN;user;pass";
        
        // Act: Validierung der Rohnachricht
        boolean isValid = clientHandler.validateRawMessage(rawMessage);

        // Assert: Die Nachricht muss als gültig erkannt werden
        assertTrue("Die Nachricht 'LOGIN;user;pass' sollte gültig sein", isValid);
    }

    /**
     * Testet die Ablehnung einer ungültig formatierten Nachricht.
     * ÄK: Ungültiges Nachrichtenformat.
     */
    @Test
    public void testInvalidMessageRejection() {
        // Arrange: Eine Nachricht mit unbekanntem Befehl
        String rawMessage = "INVALID_CMD;!!!";

        // Act: Validierung
        boolean isValid = clientHandler.validateRawMessage(rawMessage);

        // Assert: Die Nachricht muss abgelehnt werden
        assertFalse("Die Nachricht 'INVALID_CMD;!!!' sollte ungültig sein", isValid);
    }

    /**
     * Testet die Verarbeitung einer Logout-Nachricht.
     * ÄK: Logout führt zur Trennung der Verbindung.
     */
    @Test
    public void testDisconnectMessage() throws IOException {
        // Arrange: Erstellung einer gemockten Logout-Nachricht
        ClientNachricht disconnectMsg = mock(ClientNachricht.class);
        when(disconnectMsg.getTyp()).thenReturn(ClientNachrichtTyp.LOGOUT);

        // Act: Verarbeitung der Nachricht durch den ClientHandler
        clientHandler.processMessage(disconnectMsg);

        // Assert: Sicherstellen, dass der Socket geschlossen und der Client entfernt wurde
        verify(mockSocket).close();
        verify(serverVerbindung).removeClient(clientHandler);
    }

    /**
     * Testet die Behandlung von Socket-Fehlern während des Betriebs.
     * ÄK: IOException führt zum Cleanup.
     */
    @Test
    public void testSocketErrorHandling() throws IOException {
        // Arrange: Simulation eines Netzwerkfehlers beim Lesen des InputStreams
        doThrow(new IOException("Connection reset")).when(mockSocket).getInputStream();

        // Act: Start des ClientHandlers (triggert die run-Methode)
        clientHandler.run();

        // Assert: Verifizieren, dass der Fehler an die ServerVerbindung gemeldet wurde
        verify(serverVerbindung).handleConnectionError(clientHandler);
    }
}
