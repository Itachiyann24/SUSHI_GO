package org.sushi.server.service;

import org.sushi.server.exeption.RoomException;
import org.sushi.server.repository.SpielerRaumRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LobbyService {

    private final SpielraumRepository spielraumRepository;
    private final SpielerRepository spielerRepository;
    private final SpielerRaumRepository spielerRaumRepository;

    public LobbyService(SpielraumRepository spielraumRepository, SpielerRepository spielerRepository, SpielerRaumRepository spielerRaumRepository) {
        this.spielraumRepository = spielraumRepository;
        this.spielerRepository = spielerRepository;
        this.spielerRaumRepository = spielerRaumRepository;
    }

    public List<Spieler> getMemberOftheRoom(String raumId) throws SQLException {
        return
                spielerRaumRepository.getAllMembersId(raumId).stream()
                        .map(s-> {
                            try {
                                return spielerRepository.findById(s);
                            } catch (SQLException e) {
                                throw new RoomException("Problem beim Holen der Raueme (LobbyService)");
                            }
                        }).toList();
    }
    public List<Spielraum> getAlleSpielraeume() throws SQLException {
        List<Spielraum> raeume =  spielraumRepository.getAllSpielraeume(); // wir holen alle Spielraeme aus der Spielraum-Datenbank
        for (Spielraum spielraum : raeume) { //für jeder Spielraum in der Liste suchen wir in Datenbank spielerRaum alle Mitglieder anhand des Spielraums-id
            spielraum.setSpielerListe( //wir setzen die Liste dann als SpielerListe
                    getMemberOftheRoom(spielraum.getRaumId())
            );
        }
        return raeume;
    }

    public List<BestSpieler> getBestenliste() throws SQLException {
        return spielerRepository.getBestSpieler().stream()
                .map(Spieler::toBestSpieler)
                .toList();
    }

    public Spielraum getSpielraum(String raumId) throws SQLException {
        Spielraum spielraum = spielraumRepository.findById(raumId);
        List<Spieler> spieler = getMemberOftheRoom(spielraum.getRaumId());
        spielraum.setSpielerListe(spieler);
        return spielraum;
    }

    public Spielraum erstelleSpielraum(String name, int max, String passwort, Spieler host, int timer) throws SQLException {
        Spielraum spielraum =
                new Spielraum
                        (
                                name,
                                passwort,
                                max,
                                timer,
                                host.getId()
                        );
        spielraumRepository.save(spielraum);
        spielerRaumRepository.save(host.getId(), spielraum.getRaumId());
        return spielraum;

    }

    public boolean beitreten(String raumId, String spielerId, String passwort) throws SQLException {
        Spielraum raum = getSpielraum(raumId);
        if(raum.getPassWort().equals(passwort)) {
            spielerRaumRepository.save(spielerId, raumId);
            return true;
        }
        return false;
    }


}

