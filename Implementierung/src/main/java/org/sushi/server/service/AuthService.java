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

public class AuthService {
    private final SpielerRepository repository;

    public AuthService(SpielerRepository repository) {
        this.repository = repository;
    }

    public Spieler login(String benutzername, String password) throws SQLException {
        Spieler spieler = repository.findByUserName(benutzername);
        if(spieler == null){
            throw new UserNotFoundException("Username not found");
        }
        if (PasswordUtils.matches(password, spieler.getPasswortHash())) {
            return spieler;
        }
        throw new AuthentificationException("Wrong password or username");
    }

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

    public void activateAccount(String token) throws SQLException {
        Spieler spieler = repository.findByToken(token);
        if(spieler == null){
            throw new UserNotFoundException("User with this token not found");
        }
        if(LocalDateTime.now().isAfter(spieler.getActivationTokenExpiresAt())){
            repository.delete(spieler);
            throw new AuthentificationException("token expired");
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
    public RegisterDTO toDto(Map<String,String> map){
        return new RegisterDTO(
                map.get("vorName"),
                map.get("nachName"),
                map.get("email"),
                map.get("benutzername"),
                map.get("passwort"),
                null  // NEU: avatarPath (wird nicht aus der Map gelesen)
        );
    }

    /**
     * Findet einen Spieler anhand seines Benutzernamens und gibt ihn als DTO zurück.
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
}