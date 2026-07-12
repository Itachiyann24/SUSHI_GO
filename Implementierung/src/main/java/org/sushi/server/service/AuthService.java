package org.sushi.server.service;

import org.sushi.server.exeption.AuthentificationException;
import org.sushi.server.exeption.UserNotFoundException;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.Spieler;
import org.sushi.util.PasswordUtils;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Service fuer Authentifizierungs- und Registrierungslogik.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Verarbeitung von Login-,
 * Registrierungs- und Kontoaktivierungsanfragen. Sie verwendet das
 * {@link SpielerRepository} fuer Datenbankoperationen und bietet
 * Methoden zur Benutzerverwaltung.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielerRepository
 * @see Spieler
 * @see RegisterDTO
 */
public class AuthService {

    private final SpielerRepository repository;

    /**
     * Konstruktor fuer den AuthService.
     *
     * @param repository Das SpielerRepository fuer Datenbankoperationen
     */
    public AuthService(SpielerRepository repository) {
        this.repository = repository;
    }

    /**
     * Fuehrt einen Login-Versuch durch.
     * <p>
     * Sucht den Spieler anhand des Benutzernamens und ueberprueft das Passwort.
     * </p>
     *
     * @param benutzername Der Benutzername des Spielers
     * @param password Das Passwort des Spielers
     * @return Der eingeloggte Spieler
     * @throws SQLException Bei Datenbankfehlern
     * @throws UserNotFoundException Wenn der Benutzername nicht existiert
     * @throws AuthentificationException Wenn das Passwort falsch ist
     */
    public Spieler login(String benutzername, String password) throws SQLException {
        Spieler spieler = repository.findByUserName(benutzername);
        if (spieler == null) {
            throw new UserNotFoundException("Benutzername nicht gefunden");
        }
        if (PasswordUtils.matches(password, spieler.getPasswortHash())) {
            return spieler;
        }
        throw new AuthentificationException("Falsches Passwort oder Benutzername");
    }

    /**
     * Registriert einen neuen Spieler.
     * <p>
     * Erstellt einen neuen Spieler aus dem RegisterDTO und speichert ihn
     * in der Datenbank.
     * </p>
     *
     * @param spieler Die Registrierungsdaten des Spielers
     * @return Der erstellte Spieler
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler register(RegisterDTO spieler) throws SQLException {
        System.out.println("=== Register ===");
        System.out.println("Benutzername: " + spieler.benutzerName());
        System.out.println("Vorname: " + spieler.vorName());
        System.out.println("Nachname: " + spieler.nachName());
        System.out.println("Email: " + spieler.email());
        System.out.println("Avatar: " + spieler.avatarPath());

        Spieler spieler1 = Spieler.fromDto(spieler);
        repository.save(spieler1);
        return spieler1;
    }

    /**
     * Aktiviert ein Benutzerkonto anhand eines Tokens.
     * <p>
     * Sucht den Spieler anhand des Tokens, ueberprueft die Gueltigkeit
     * und aktiviert das Konto.
     * </p>
     *
     * @param token Der Aktivierungstoken
     * @throws SQLException Bei Datenbankfehlern
     * @throws UserNotFoundException Wenn der Token nicht existiert
     * @throws AuthentificationException Wenn der Token abgelaufen ist
     */
    public void activateAccount(String token) throws SQLException {
        Spieler spieler = repository.findByToken(token);
        if (spieler == null) {
            throw new UserNotFoundException("Benutzer mit diesem Token nicht gefunden");
        }
        if (LocalDateTime.now().isAfter(spieler.getActivationTokenExpiresAt())) {
            repository.delete(spieler);
            throw new AuthentificationException("Token abgelaufen");
        }
        spieler.setStatusAsActive();
        spieler.setTokenAsNull();
        repository.save(spieler);
    }

    /**
     * Wandelt eine Map in ein RegisterDTO um.
     *
     * @param map Die Map mit den Registrierungsdaten
     * @return RegisterDTO mit allen Feldern (avatarPath = null)
     */
    public RegisterDTO toDto(Map<String, String> map) {
        return new RegisterDTO(
                map.get("vorName"),
                map.get("nachName"),
                map.get("email"),
                map.get("benutzername"),
                map.get("passwort"),
                null  // avatarPath (wird nicht aus der Map gelesen)
        );
    }

    /**
     * Findet einen Spieler anhand seines Benutzernamens und gibt ihn als DTO zurueck.
     *
     * @param benutzername Der Benutzername des Spielers
     * @return SpielerDTO oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public SpielerDTO findByBenutzername(String benutzername) throws SQLException {
        Spieler spieler = repository.findByUserName(benutzername);
        if (spieler == null) {
            return null;
        }
        return spieler.toDto();
    }

    /**
     * Meldet den Spieler ab.
     *
     * @param benutzername Der Benutzername des Spielers
     */
    public void logout(String benutzername) {
        System.out.println("Spieler " + benutzername + " hat sich abgemeldet.");
        // Ici, on pourrait mettre à jour le statut du joueur dans le repository
        // si nécessaire, par exemple : repository.updateStatus(benutzername, OFFLINE);
    }
}