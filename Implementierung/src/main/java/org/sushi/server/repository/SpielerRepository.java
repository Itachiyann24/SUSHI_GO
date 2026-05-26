package org.sushi.server.repository;

import org.sushi.shared.model.Spieler;

import java.util.HashMap;
import java.util.Map;

public class SpielerRepository {
    private final Map<String, Spieler> spielerNachId = new HashMap<>();

    public Spieler findById(String id){
        return spielerNachId.get(id);
    }

    public void save(Spieler spieler){
        spielerNachId.put(spieler.getId(),spieler);
    }

    public void delete(Spieler spieler){
        spielerNachId.remove(spieler.getId());
    }

    public void delete(String id){
        spielerNachId.remove(id);
    }

    public Spieler findByUserName(String name){
        return spielerNachId.values().stream()
                .filter(s -> s.getBenutzername().equals(name))
                .findFirst().orElse(null);
    }

    public boolean exists(String name){
        return spielerNachId.values().stream()
                .anyMatch(s -> s.getBenutzername().equals(name));
    }

    public Spieler findByToken(String token){
        return spielerNachId.values().stream()
                .filter(x -> x.getToken().equals(token))
                .findFirst().orElse(null);
    }
}
