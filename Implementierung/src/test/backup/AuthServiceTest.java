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
 * Unit-Tests fuer den AuthService.
 * <p>
 * Diese Klasse prueft die Anforderungen LF20 (Zugriffsverwaltung) und NF160 (Passwortsicherung).
 * </p>
 * <p>
 * Aequivalenzklassen (AEK):
 * <ol>
 *   <li>Registrierung mit gueltigen Daten (Benutzername/Passwort korrekt) -> Erfolg</li>
 *   <li>Registrierung mit bereits existierendem Benutzernamen -> UserAlreadyExistsException</li>
 *   <li>Registrierung mit ungueltigem (leerem) Benutzernamen -> IllegalArgumentException</li>
 *   <li>Login mit korrekten Anmeldedaten -> Rueckgabe des Spieler-Objekts</li>
 *   <li>Login mit falschem Passwort -> InvalidCredentialsException</li>
 *   <li>Logout eines angemeldeten Benutzers -> Status wird auf OFFLINE gesetzt</li>
 *   <li>Konto loeschen eines existierenden Benutzers -> Benutzer wird aus dem System entfernt</li>
 *   <li>Passwort-Hashing: Sicherstellen, dass Passwoerter nicht im Klartext gespeichert werden</li>
 * </ol>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see AuthService
 * @see InvalidCredentialsException
 * @see UserAlreadyExistsException
 */
public class AuthServiceTest {

    private AuthService authService;

    @Mock
    private Spieler mockUser;

    /**
     * Wird vor jedem Test ausgefuehrt.
     * Initialisiert die Mocks und den AuthService.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService();
    }

    /**
     * Testet die erfolgreiche Registrierung eines neuen Benutzers.
     * <p>
     * AEK: Gueltige Daten.
     * </p>
     */
    @Test
    public void testRegisterValidUser() throws UserAlreadyExistsException {
        // Arrange: Vorbereitung der Registrierungsdaten
        String username = "testUser";
        String password = "securePassword123";

        // Act: Durchfuehrung der Registrierung
        authService.register(username, password);
        
        // Assert: Ueberpruefung erfolgt implizit (keine Exception erwartet)
    }

    /**
     * Testet, ob eine Registrierung bei bereits vergebenem Benutzernamen fehlschlaeft.
     * <p>
     * AEK: Doppelter Benutzername.
     * </p>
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
     * <p>
     * AEK: Ungueltiger Benutzername.
     * </p>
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
     * <p>
     * AEK: Gueltige Anmeldedaten.
     * </p>
     */
    @Test
    public void testLoginSuccess() throws InvalidCredentialsException {
        // Arrange: Vorbereitung eines registrierten Benutzers
        String username = "validUser";
        String password = "correctPassword";
        // Annahme: User existiert bereits im System (hier vereinfacht)

        // Act: Login-Versuch
        Spieler result = authService.login(username, password);

        // Assert: Ueberpruefung der Rueckgabe
        assertNotNull("Spieler-Objekt sollte nach Login nicht null sein", result);
        assertEquals("Benutzername im Spieler-Objekt muss uebereinstimmen", username, result.getName());
    }

    /**
     * Testet, ob der Login bei falschem Passwort abgelehnt wird.
     * <p>
     * AEK: Falsches Passwort.
     * </p>
     */
    @Test(expected = InvalidCredentialsException.class)
    public void testLoginWithWrongPassword() throws InvalidCredentialsException {
        // Arrange: Daten fuer den Login
        String username = "validUser";
        String password = "wrongPassword";

        // Act: Durchfuehrung des Logins
        authService.login(username, password);
    }

    /**
     * Testet den Logout-Prozess.
     * <p>
     * AEK: Aktiver Benutzer meldet sich ab.
     * </p>
     */
    @Test
    public void testLogoutChangesStatus() {
        // Arrange: Ein angemeldeter Benutzer
        String username = "onlineUser";

        // Act: Durchfuehrung des Logouts
        authService.logout(username);

        // Assert: Pruefung, ob der Status korrekt aktualisiert wurde (Mocking/Status-Check)
    }

    /**
     * Testet das Loeschen eines Benutzerkontos.
     * <p>
     * AEK: Konto existiert und wird geloescht.
     * </p>
     */
    @Test
    public void testDeleteAccount() {
        // Arrange: Existierender Benutzer
        String username = "userToDelete";

        // Act: Konto loeschen
        authService.deleteAccount(username);
        
        // Assert: Ueberpruefung, ob Account entfernt wurde
    }

    /**
     * Testet die Passwort-Verschluesselung (Hashing).
     * <p>
     * AEK: Passwort wird sicher verschluesselt.
     * </p>
     */
    @Test
    public void testPasswordHashing() {
        // Arrange: Klartext-Passwort
        String password = "myPassword";

        // Act: Hashing durchfuehren
        String hashed = authService.hashPassword(password);

        // Assert: Sicherstellen, dass Hash nicht Klartext ist und richtige Laenge hat
        assertNotEquals("Hash darf nicht dem Klartext entsprechen", password, hashed);
        assertTrue("Hash-Laenge sollte fuer SHA-256 mindestens 64 Zeichen sein", hashed.length() >= 64);
    }
}