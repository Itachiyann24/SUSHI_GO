package org.sushi.server.service;

import org.sushi.server.repository.SpielerRepository;
import org.sushi.shared.dto.BestSpieler;

import java.sql.SQLException;
import java.util.List;

/**
 * Service fuer die Bestenliste (Top 10 Spieler).
 * <p>
 * Diese Klasse ist verantwortlich fuer die Geschaeftslogik der Bestenliste.
 * Sie ruft die Daten aus dem Repository ab und bereitet sie fuer die
 * Uebergabe an den Handler vor.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielerRepository
 * @see BestSpieler
 */
public class BestSpielerService {

    /** Repository fuer Spieler-Datenbankzugriffe */
    private final SpielerRepository repository;

    /**
     * Konstruktor fuer den BestSpielerService.
     *
     * @param repository Das SpielerRepository fuer Datenbankzugriffe
     */
    public BestSpielerService(SpielerRepository repository) {
        this.repository = repository;
    }

    /**
     * Gibt die Top 10 Spieler (nach Anzahl der gewonnenen Spiele) zurueck.
     *
     * @return Liste der besten Spieler (max. 10)
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<BestSpieler> getTop10Spieler() throws SQLException {
        return repository.getTop10Spieler();
    }
}