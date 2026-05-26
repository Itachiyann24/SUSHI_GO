package org.sushi.server.service;

import org.sushi.server.exeption.AuthentificationException;
import org.sushi.server.exeption.UserNotFoundException;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.Spieler;
import org.sushi.util.PasswordUtils;

import java.time.LocalDateTime;
import java.util.Map;

public class AuthService {
    private final SpielerRepository repository;

    public AuthService(SpielerRepository repository) {
        this.repository = repository;
    }

    public Spieler login(String benutzername, String password){
        Spieler spieler = repository.findByUserName(benutzername);
        if(spieler == null){
            throw new UserNotFoundException("Username not found");
        }
        if (PasswordUtils.matches(password,spieler.getPasswortHash())) {
            return spieler;
        }
        throw new AuthentificationException("Wrong password or username");
    }

    public Spieler register(RegisterDTO spieler){
        Spieler spieler1 = Spieler.builder().email(spieler.email())
                .nachName(spieler.nachName())
                .vorName(spieler.vorName())
                .passwortHash(PasswordUtils.hash(spieler.passwort()))
                .benutzername(spieler.benutzerName())
                .build();
        repository.save(spieler1);
        return spieler1;
    }

    public void activateAccount(String token){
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
    }

    public RegisterDTO toDto(Map<String,String> map){
        return new RegisterDTO(map.get("vorName"),map.get("nachName"),map.get("email"),map.get("benutzername"),map.get("passwort"));
    }
}
