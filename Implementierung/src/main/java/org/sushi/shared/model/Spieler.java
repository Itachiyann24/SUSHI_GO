package org.sushi.shared.model;

import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.util.PasswordUtils;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Modellklasse, die einen Spieler im System repräsentiert.
 * <p>
 * Ein {@code Spieler} enthält alle relevanten Informationen für Authentifizierung,
 * Account-Verwaltung und Spielstatistiken. Zusätzlich werden Aktivierungs-Token
 * und deren Ablaufzeit verwaltet.
 * </p>
 *
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Speicherung von Benutzerinformationen</li>
 *     <li>Verwaltung des Aktivierungsstatus</li>
 *     <li>Generierung eindeutiger IDs und Aktivierungstoken</li>
 *     <li>Bereitstellung eines DTOs für externe Kommunikation</li>
 * </ul>
 *
 * @author Michel Ange Nji-Le
 * @version 2.0
 */
public class Spieler {

    /** Benutzername des Spielers (eindeutig). */
    private String benutzername;

    /** Vorname des Spielers. */
    private String vorName;

    /** Nachname des Spielers. */
    private String nachName;

    /** Gehashter Passwortwert. */
    private String passwortHash;

    /** E-Mail-Adresse des Spielers. */
    private String email;

    /** Aktueller Status des Spielers (z. B. ACTIVE, INACTIVE). */
    private SpielerStatus status;

    /** Anzahl der gewonnenen Spiele. */
    private int anzahlGewonneneSpiel;

    /** Anzahl der gespielten Spiele. */
    private int anzahlGespielteSpiele;

    /** Eindeutige ID des Spielers. */
    private final String id;

    /** Aktivierungstoken für neue Accounts. */
    private String token;

    /** Ablaufzeit des Aktivierungstokens. */
    private LocalDateTime activationTokenExpiresAt;

    /** Aktuelle Punktzahl des Spielers im laufenden Spiel */
    private int punkte;

    /** Hand des Spielers (Karten auf der Hand) */
    private Hand hand;

    /**
     * Erstellt einen neuen Spieler mit automatisch generierter ID und Aktivierungstoken.
     *
     * @param benutzername   Benutzername des Spielers
     * @param vorName        Vorname
     * @param nachName       Nachname
     * @param passwortHash   gehashter Passwortwert
     * @param email          E-Mail-Adresse
     */
    public Spieler(String benutzername, String vorName, String nachName, String passwortHash, String email) {
        this.id = UUID.randomUUID().toString();
        this.benutzername = benutzername;
        this.vorName = vorName;
        this.nachName = nachName;
        this.passwortHash = passwortHash;
        this.email = email;
        this.status = SpielerStatus.INACTIVE;
        this.anzahlGewonneneSpiel = 0;
        this.anzahlGespielteSpiele = 0;
        this.token = UUID.randomUUID().toString();
        this.activationTokenExpiresAt = LocalDateTime.now().plusHours(24);
        this.punkte = 0;
        this.hand = new Hand();
    }

    /**
     * Vollständiger Konstruktor zur Wiederherstellung eines Spieler-Objekts,
     * typischerweise aus einer Datenbank oder einem externen Speicher.
     * <p>
     * Im Gegensatz zum Standardkonstruktor werden hier keine IDs oder Tokens
     * automatisch generiert. Alle Werte werden exakt so übernommen, wie sie
     * übergeben werden. Dieser Konstruktor eignet sich daher ideal für
     * Datenbank-Mapping (z. B. JDBC, ORM oder manuelles Laden).
     * </p>
     *
     * @param id                        eindeutige Spieler-ID
     * @param benutzername              Benutzername des Spielers
     * @param vorName                   Vorname des Spielers
     * @param nachName                  Nachname des Spielers
     * @param passwortHash              gehashter Passwortwert
     * @param email                     E-Mail-Adresse des Spielers
     * @param status                    aktueller Spielerstatus (ACTIVE/INACTIVE)
     * @param anzahlGewonneneSpiel      Anzahl der gewonnenen Spiele
     * @param anzahlGespielteSpiele     Anzahl der gespielten Spiele
     * @param token                     Aktivierungstoken oder {@code null}, falls bereits aktiviert
     * @param activationTokenExpiresAt  Ablaufzeit des Aktivierungstokens
     */
    public Spieler(
            String id,
            String benutzername,
            String vorName,
            String nachName,
            String passwortHash,
            String email,
            SpielerStatus status,
            int anzahlGewonneneSpiel,
            int anzahlGespielteSpiele,
            String token,
            LocalDateTime activationTokenExpiresAt
    ) {
        this.id = id;
        this.benutzername = benutzername;
        this.vorName = vorName;
        this.nachName = nachName;
        this.passwortHash = passwortHash;
        this.email = email;
        this.status = status;
        this.anzahlGewonneneSpiel = anzahlGewonneneSpiel;
        this.anzahlGespielteSpiele = anzahlGespielteSpiele;
        this.token = token;
        this.activationTokenExpiresAt = activationTokenExpiresAt;
        this.punkte = 0;
        this.hand = new Hand();
    }

    // ========== GETTER ==========

    public String getBenutzername() {
        return benutzername;
    }

    public String getVorName() {
        return vorName;
    }

    public String getNachName() {
        return nachName;
    }

    public String getPasswortHash() {
        return passwortHash;
    }

    public String getEmail() {
        return email;
    }

    public SpielerStatus getStatus() {
        return status;
    }

    public int getAnzahlGewonneneSpiel() {
        return anzahlGewonneneSpiel;
    }

    /**
     * Erhöht die Anzahl der gewonnenen Spiele um 1.
     * Wird aufgerufen, wenn der Spieler ein Spiel gewinnt.
     */
    public void erhoeheGewonneneSpiele() {
        this.anzahlGewonneneSpiel++;
    }

    public int getAnzahlGespielteSpiele() {
        return anzahlGespielteSpiele;
    }

    public String getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public LocalDateTime getActivationTokenExpiresAt() {
        return activationTokenExpiresAt;
    }

    // ========== NEUE GETTER/SETTER FÜR SPIELLOGIK ==========

    /**
     * Gibt die aktuellen Punkte des Spielers zurück
     *
     * @return Die Punktzahl
     */
    public int getPunkte() {
        return punkte;
    }

    /**
     * Fügt Punkte hinzu
     *
     * @param punkte Die hinzuzufügenden Punkte
     */
    public void addPunkte(int punkte) {
        this.punkte += punkte;
    }

    /**
     * Setzt die Punkte auf einen bestimmten Wert
     *
     * @param punkte Der neue Punktestand
     */
    public void setPunkte(int punkte) {
        this.punkte = punkte;
    }

    /**
     * Gibt die Hand des Spielers zurück
     *
     * @return Die Hand des Spielers
     */
    public Hand getHand() {
        if (hand == null) {
            hand = new Hand();
        }
        return hand;
    }

    /**
     * Setzt die Hand des Spielers
     *
     * @param hand Die neue Hand
     */
    public void setHand(Hand hand) {
        this.hand = hand;
    }

    // ========== STATUS-METHODEN ==========

    /**
     * Setzt den Spielerstatus auf ACTIVE.
     */
    public void setStatusAsActive() {
        this.status = SpielerStatus.ACTIVE;
    }

    /**
     * Setzt den Status des Spielers.
     *
     * @param status Neuer Status des Spielers (ONLINE, OFFLINE, IM_SPIEL, INACTIVE, ACTIVE)
     */
    public void setStatus(SpielerStatus status) {
        this.status = status;
    }

    /**
     * Entfernt das Aktivierungstoken nach erfolgreicher Aktivierung.
     */
    public void setTokenAsNull() {
        token = null;
    }

    // ========== DTO-KONVERTIERUNG ==========

    /**
     * Wandelt das Spielerobjekt in ein {@link SpielerDTO} um.
     *
     * @return ein DTO mit öffentlichen Spielerinformationen
     */
    public SpielerDTO toDto() {
        return new SpielerDTO(this.benutzername, this.status);
    }

    /**
     * Wandelt ein {@link RegisterDTO} in ein SpielerObjekt um.
     *
     * @param spieler der DTO mit den Informationen
     * @return ein Spieler
     */
    public static Spieler fromDto(RegisterDTO spieler) {
        return Spieler.builder()
                .email(spieler.email())
                .nachName(spieler.nachName())
                .vorName(spieler.vorName())
                .passwortHash(PasswordUtils.hash(spieler.passwort()))
                .benutzername(spieler.benutzerName())
                .build();
    }

    /**
     * Wandelt den Spieler in ein BestSpieler-DTO um für die Bestenliste
     *
     * @return BestSpieler DTO
     */
    public BestSpieler toBestSpieler() {
        return new BestSpieler(this.benutzername, this.anzahlGewonneneSpiel);
    }

    // ========== BUILDER ==========

    /**
     * Builder-Klasse zur komfortablen Erstellung eines {@link Spieler}-Objekts.
     */
    public static class Builder {
        private String benutzername;
        private String vorName;
        private String nachName;
        private String passwort;
        private String email;

        public Builder benutzername(String benutzername) {
            this.benutzername = benutzername;
            return this;
        }

        public Builder vorName(String vorName) {
            this.vorName = vorName;
            return this;
        }

        public Builder nachName(String nachName) {
            this.nachName = nachName;
            return this;
        }

        public Builder passwortHash(String passwort) {
            this.passwort = passwort;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        /**
         * Baut ein neues {@link Spieler}-Objekt mit den gesetzten Werten.
         *
         * @return ein vollständig initialisierter Spieler
         */
        public Spieler build() {
            return new Spieler(benutzername, vorName, nachName, passwort, email);
        }
    }

    /**
     * Erstellt einen neuen {@link Builder} für die Spielerklasse.
     *
     * @return Builder-Instanz
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder-Klasse zur komfortablen Erstellung eines {@link Spieler}-Objekts mit allen Daten.
     */
    public static class AllDataBuilder {
        private String benutzername;
        private String vorName;
        private String nachName;
        private String passwortHash;
        private String email;
        private SpielerStatus status;
        private int anzahlGewonneneSpiel;
        private int anzahlGespielteSpiele;
        private String id;
        private String token;
        private LocalDateTime activationTokenExpiresAt;

        public AllDataBuilder id(String id) {
            this.id = id;
            return this;
        }

        public AllDataBuilder token(String token) {
            this.token = token;
            return this;
        }

        public AllDataBuilder activationTokenExpiresAt(LocalDateTime activationTokenExpiresAt) {
            this.activationTokenExpiresAt = activationTokenExpiresAt;
            return this;
        }

        public AllDataBuilder benutzername(String benutzername) {
            this.benutzername = benutzername;
            return this;
        }

        public AllDataBuilder vorName(String vorName) {
            this.vorName = vorName;
            return this;
        }

        public AllDataBuilder nachName(String nachName) {
            this.nachName = nachName;
            return this;
        }

        public AllDataBuilder passwortHash(String passwortHash) {
            this.passwortHash = passwortHash;
            return this;
        }

        public AllDataBuilder email(String email) {
            this.email = email;
            return this;
        }

        public AllDataBuilder status(SpielerStatus status) {
            this.status = status;
            return this;
        }

        public AllDataBuilder anzahlGewonneneSpiel(int anzahl) {
            this.anzahlGewonneneSpiel = anzahl;
            return this;
        }

        public AllDataBuilder anzahlGespielteSpiele(int anzahl) {
            this.anzahlGespielteSpiele = anzahl;
            return this;
        }

        /**
         * Baut ein neues {@link Spieler}-Objekt mit den gesetzten Werten.
         *
         * @return ein vollständig initialisierter Spieler
         */
        public Spieler build() {
            return new Spieler(
                    id,
                    benutzername,
                    vorName,
                    nachName,
                    passwortHash,
                    email,
                    status,
                    anzahlGewonneneSpiel,
                    anzahlGespielteSpiele,
                    token,
                    activationTokenExpiresAt);
        }
    }

    /**
     * Erstellt einen neuen {@link AllDataBuilder} für die Spielerklasse.
     *
     * @return Builder-Instanz
     */
    public static AllDataBuilder allDataBuilder() {
        return new AllDataBuilder();
    }
}