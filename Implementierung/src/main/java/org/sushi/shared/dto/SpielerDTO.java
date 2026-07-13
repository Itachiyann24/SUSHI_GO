package org.sushi.shared.dto;

import org.sushi.shared.enums.SpielerStatus;

/**
 * Data Transfer Object fuer einen Spieler.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um Spielerinformationen
 * zwischen Client und Server zu uebertragen. Es enthaelt den Benutzername,
 * den aktuellen Status und den Pfad zum Avatar-Bild des Spielers.
 * </p>
 *
 * @param id Die eindeutige ID des Spielers (fuer Abwärtskompatibilität in Tests)
 * @param benutzername Der Benutzername des Spielers
 * @param email Die E-Mail-Adresse des Spielers (fuer Abwärtskompatibilität)
 * @param punkte Die Punkte des Spielers
 * @param status Der Status des Spielers ({@link SpielerStatus})
 * @param avatarPath Der Pfad zum Avatar-Bild des Spielers
 *
 * @author SEP Gruppe 06
 * @version 3.0 - Erhöhte Kompatibilität für Controller und Tests
 */
public record SpielerDTO(
        int id,
        String benutzername,
        String email,
        int punkte,
        SpielerStatus status,
        String avatarPath
) {

    // ============================================================
    // ALTERNATIVE KONSTRUKTOREN (FÜR CONTROLLER UND TESTS)
    // ============================================================

    /**
     * Konstruktor für die Nutzung im WarteraumController-Test (4 Parameter).
     */
    public SpielerDTO(int id, String benutzername, String email, int punkte) {
        this(id, benutzername, email, punkte, SpielerStatus.ONLINE, null);
    }

    /**
     * Konstruktor fuer einen SpielerDTO ohne Avatar-Pfad (Ursprüngliche Version 2.0).
     */
    public SpielerDTO(String benutzername, SpielerStatus status) {
        this(0, benutzername, null, 0, status, null);
    }

    /**
     * Konstruktor fuer einen SpielerDTO ohne Avatar-Pfad mit E-Mail.
     */
    public SpielerDTO(String benutzername, SpielerStatus status, String avatarPath) {
        this(0, benutzername, null, 0, status, avatarPath);
    }

    // ============================================================
    // COMPATIBILITY GETTER (FALLS METHODEN REIN ALS GETTER GEBRAUCHT WERDEN)
    // ============================================================

    /**
     * Gibt den Benutzername des Spielers zurueck (Legacy Java-Bean Syntax).
     * @return Der Benutzername als String
     */
    public String getBenutzername() {
        return benutzername;
    }
}