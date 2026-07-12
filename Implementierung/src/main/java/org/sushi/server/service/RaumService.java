package org.sushi.server.service;

import org.sushi.server.repository.SpielraumRepository;
import org.sushi.shared.dto.ErstelleRaumDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.model.Spielraum;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Service fuer die Verwaltung von Spielraeumen.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Erstellung und Verwaltung
 * von Spielraeumen. Sie verwendet das {@link SpielraumRepository} fuer
 * Datenbankoperationen und den {@link AuthService} fuer die
 * Spielerauthentifizierung.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielraumRepository
 * @see AuthService
 * @see ErstelleRaumDTO
 * @see SpielRaumDTO
 */
public class RaumService {

    private final SpielraumRepository repository;
    private final AuthService authService;

    /**
     * Konstruktor fuer den RaumService.
     *
     * @param repository Das SpielraumRepository fuer Datenbankoperationen
     * @param authService Der AuthService fuer die Spielerauthentifizierung
     */
    public RaumService(SpielraumRepository repository, AuthService authService) {
        this.repository = repository;
        this.authService = authService;
    }

    /**
     * Erstellt einen neuen Spielraum.
     * <p>
     * Prueft, ob der Raumname bereits existiert, holt den Host als SpielerDTO
     * und erstellt einen neuen Spielraum in der Datenbank.
     * </p>
     *
     * @param dto Die Raumdaten (Name, Passwort, maxSpieler, Host)
     * @return Der erstellte Raum als DTO
     * @throws SQLException Bei Datenbankfehlern
     * @throws IllegalArgumentException Wenn der Raumname bereits vergeben ist
     *         oder der Host nicht gefunden wurde
     */
    public SpielRaumDTO createRoom(ErstelleRaumDTO dto) throws SQLException {
        // Pruefen ob Raumname bereits existiert
        Spielraum existingRoom = repository.findByName(dto.raumName());
        if (existingRoom != null) {
            throw new IllegalArgumentException("Raumname bereits vergeben: " + dto.raumName());
        }

        // Host als SpielerDTO holen
        SpielerDTO host = authService.findByBenutzername(dto.host());
        if (host == null) {
            throw new IllegalArgumentException("Host nicht gefunden: " + dto.host());
        }

        // Neuen Raum erstellen
        String raumId = UUID.randomUUID().toString();
        boolean isPrivat = dto.passwort() != null && !dto.passwort().isEmpty();

        Spielraum raum = new Spielraum(
                raumId,
                dto.raumName(),
                isPrivat ? dto.passwort() : null,
                dto.maxSpieler(),
                isPrivat,
                StatusRaum.WARTEND,
                30,  // Timer Standard 30 Sekunden
                host.benutzername()
        );

        repository.save(raum);

        // SpielRaumDTO zurueckgeben
        ArrayList<SpielerDTO> spielerList = new ArrayList<>();
        spielerList.add(host);

        return new SpielRaumDTO(
                raum.getName(),
                raum.getMaxSpieler(),
                host,
                spielerList,
                isPrivat,
                raum.getPassWort()
        );
    }
}