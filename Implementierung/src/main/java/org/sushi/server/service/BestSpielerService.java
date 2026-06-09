package org.sushi.server.service;

import org.sushi.server.repository.SpielerRepository;
import org.sushi.shared.dto.BestSpieler;

import java.sql.SQLException;
import java.util.List;

/**
 * Service für die Bestenliste (Top 10 Spieler).
 *
 * Diese Klasse ist verantwortlich für die Geschäftslogik der Bestenliste.
 * Sie ruft die Daten aus dem Repository ab und bereitet sie für die
 * Übergabe an den Handler vor.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class BestSpielerService {

    /** Repository für Spieler-Datenbankzugriffe */
    private final SpielerRepository repository;

    /**
     * Konstruktor für den BestSpielerService.
     *
     * @param repository Das SpielerRepository für Datenbankzugriffe
     */
    public BestSpielerService(SpielerRepository repository) {
        this.repository = repository;
    }

    /**
     * Gibt die Top 10 Spieler (nach Anzahl der gewonnenen Spiele) zurück.
     *
     * @return Liste der besten Spieler (max. 10)
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<BestSpieler> getTop10Spieler() throws SQLException {
        return repository.getTop10Spieler();
    }
}