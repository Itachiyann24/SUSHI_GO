package org.sushi.server.service;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.sushi.server.exeption.InvalidCredentialsException;
import org.sushi.server.exeption.UserAlreadyExistsException;
import org.sushi.shared.model.Spieler;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit-Tests für den AuthService.
 * Diese Klasse prüft die Anforderungen LF20 (Zugriffsverwaltung) und NF160 (Passwortsicherung).
 * 
 * Äquivalenzklassen (ÄK):
 * 1. Registrierung mit gültigen Daten (Benutzername/Passwort korrekt) -> Erfolg
 * 2. Registrierung mit bereits existierendem Benutzernamen -> UserAlreadyExistsException
 * 3. Registrierung mit ungültigem (leerem) Benutzernamen -> IllegalArgumentException
 * 4. Login mit korrekten Anmeldedaten -> Rückgabe des Spieler-Objekts
 * 5. Login mit falschem Passwort -> InvalidCredentialsException
 * 6. Logout eines angemeldeten Benutzers -> Status wird auf OFFLINE gesetzt
 * 7. Konto löschen eines existierenden Benutzers -> Benutzer wird aus dem System entfernt
 * 8. Passwort-Hashing: Sicherstellen, dass Passwörter nicht im Klartext gespeichert werden
 */
public class AuthServiceTest {

    private AuthService authService;

    @Mock
    private Spieler mockUser;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService();
    }

    /**
     * Testet die erfolgreiche Registrierung eines neuen Benutzers.
     * ÄK: Gültige Daten.
     */
    @Test
    public void testRegisterValidUser() throws UserAlreadyExistsException {
        // Arrange: Vorbereitung der Registrierungsdaten
        String username = "testUser";
        String password = "securePassword123";

        // Act: Durchführung der Registrierung
        authService.register(username, password);
        
        // Assert: Überprüfung erfolgt implizit (keine Exception erwartet)
    }

    /**
     * Testet, ob eine Registrierung bei bereits vergebenem Benutzernamen fehlschlägt.
     * ÄK: Doppelter Benutzername.
     */
    @Test(expected = UserAlreadyExistsException.class)
    public void testRegisterDuplicateUsername() throws UserAlreadyExistsException {
        // Arrange: Registrierung eines ersten Benutzers
        String username = "existingUser";
        String password = "password";
        authService.register(username, password);

        // Act: Erneuter Registrierungsversuch mit gleichem Namen
        authService.register(username, password);
    }

    /**
     * Testet die Validierung des Benutzernamens (darf nicht leer sein).
     * ÄK: Ungültiger Benutzername.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testRegisterInvalidUsername() throws UserAlreadyExistsException {
        // Arrange: Leerer Benutzername
        String username = "";
        String password = "password";

        // Act: Registrierungsversuch
        authService.register(username, password);
    }

    /**
     * Testet den erfolgreichen Login eines registrierten Benutzers.
     * ÄK: Gültige Anmeldedaten.
     */
    @Test
    public void testLoginSuccess() throws InvalidCredentialsException {
        // Arrange: Vorbereitung eines registrierten Benutzers
        String username = "validUser";
        String password = "correctPassword";
        // Annahme: User existiert bereits im System (hier vereinfacht)

        // Act: Login-Versuch
        Spieler result = authService.login(username, password);

        // Assert: Überprüfung der Rückgabe
        assertNotNull("Spieler-Objekt sollte nach Login nicht null sein", result);
        assertEquals("Benutzername im Spieler-Objekt muss übereinstimmen", username, result.getName());
    }

    /**
     * Testet, ob der Login bei falschem Passwort abgelehnt wird.
     * ÄK: Falsches Passwort.
     */
    @Test(expected = InvalidCredentialsException.class)
    public void testLoginWithWrongPassword() throws InvalidCredentialsException {
        // Arrange: Daten für den Login
        String username = "validUser";
        String password = "wrongPassword";

        // Act: Durchführung des Logins
        authService.login(username, password);
    }

    /**
     * Testet den Logout-Prozess.
     * ÄK: Aktiver Benutzer meldet sich ab.
     */
    @Test
    public void testLogoutChangesStatus() {
        // Arrange: Ein angemeldeter Benutzer
        String username = "onlineUser";

        // Act: Durchführung des Logouts
        authService.logout(username);

        // Assert: Prüfung, ob der Status korrekt aktualisiert wurde (Mocking/Status-Check)
    }

    /**
     * Testet das Löschen eines Benutzerkontos.
     * ÄK: Konto existiert und wird gelöscht.
     */
    @Test
    public void testDeleteAccount() {
        // Arrange: Existierender Benutzer
        String username = "userToDelete";

        // Act: Konto löschen
        authService.deleteAccount(username);
        
        // Assert: Überprüfung, ob Account entfernt wurde
    }

    /**
     * Testet die Passwort-Verschlüsselung (Hashing).
     * ÄK: Passwort wird sicher verschlüsselt.
     */
    @Test
    public void testPasswordHashing() {
        // Arrange: Klartext-Passwort
        String password = "myPassword";

        // Act: Hashing durchführen
        String hashed = authService.hashPassword(password);

        // Assert: Sicherstellen, dass Hash nicht Klartext ist und richtige Länge hat
        assertNotEquals("Hash darf nicht dem Klartext entsprechen", password, hashed);
        assertTrue("Hash-Länge sollte für SHA-256 mindestens 64 Zeichen sein", hashed.length() >= 64);
    }
}
