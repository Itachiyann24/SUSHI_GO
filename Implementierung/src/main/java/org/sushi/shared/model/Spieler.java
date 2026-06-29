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
 *
 * Ein Spieler besitzt persönliche Daten, einen Status, Spielstatistiken
 * und eine Hand mit Karten während des Spiels.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class Spieler {

    // ============================================================
    // FELDER
    // ============================================================

    /** Eindeutige ID des Spielers (UUID) */
    private final String id;

    /** Benutzername des Spielers (muss eindeutig sein) */
    private String benutzername;

    /** Vorname des Spielers */
    private String vorName;

    /** Nachname des Spielers */
    private String nachName;

    /** Gehashter Passwort-Wert (BCrypt) */
    private String passwortHash;

    /** E-Mail-Adresse des Spielers (optional) */
    private String email;

    /** Aktueller Status des Spielers (ACTIVE, INACTIVE, ONLINE, IM_SPIEL) */
    private SpielerStatus status;

    /** Anzahl der gewonnenen Spiele (für Bestenliste) */
    private int anzahlGewonneneSpiel;

    /** Anzahl der insgesamt gespielten Spiele */
    private int anzahlGespielteSpiele;

    /** Token für die Kontoaktivierung (wird nach Aktivierung gelöscht) */
    private String token;

    /** Ablaufzeitpunkt des Aktivierungstokens (24 Stunden nach Erstellung) */
    private LocalDateTime activationTokenExpiresAt;

    /** Aktuelle Punktzahl des Spielers im laufenden Spiel */
    private int punkte;

    /** Die Hand des Spielers (Karten, die er aktuell hält) */
    private Hand hand;

    /** Pfad zum Avatar-Bild des Spielers (z.B. /images/Avatars/a1.png) */
    private String avatarPath;

    // ============================================================
    // KONSTRUKTOREN
    // ============================================================

    /**
     * Konstruktor für die Erstellung eines neuen Spielers.
     * Generiert automatisch eine UUID, setzt den Status auf INACTIVE
     * und erstellt einen Aktivierungstoken mit 24 Stunden Gültigkeit.
     *
     * @param benutzername Der eindeutige Benutzername
     * @param vorName Der Vorname des Spielers
     * @param nachName Der Nachname des Spielers
     * @param passwortHash Der gehashte Passwort-Wert
     * @param email Die E-Mail-Adresse (optional)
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
        this.avatarPath = null;
    }

    /**
     * Konstruktor für die Erstellung eines Spielers mit allen Daten.
     * Wird hauptsächlich vom AllDataBuilder verwendet.
     *
     * @param id Die eindeutige ID des Spielers
     * @param benutzername Der Benutzername
     * @param vorName Der Vorname
     * @param nachName Der Nachname
     * @param passwortHash Der gehashte Passwort-Wert
     * @param email Die E-Mail-Adresse
     * @param status Der Spielerstatus
     * @param anzahlGewonneneSpiel Anzahl gewonnener Spiele
     * @param anzahlGespielteSpiele Anzahl gespielter Spiele
     * @param token Der Aktivierungstoken
     * @param activationTokenExpiresAt Ablaufzeitpunkt des Tokens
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
        this.avatarPath = null;
    }

    // ============================================================
    // GETTER
    // ============================================================

    public String getId() {
        return id;
    }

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

    public int getAnzahlGespielteSpiele() {
        return anzahlGespielteSpiele;
    }

    public String getToken() {
        return token;
    }

    public LocalDateTime getActivationTokenExpiresAt() {
        return activationTokenExpiresAt;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public int getPunkte() {
        return punkte;
    }

    // ============================================================
    // SETTER
    // ============================================================

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    public void setStatus(SpielerStatus status) {
        this.status = status;
    }

    public void setStatusAsActive() {
        this.status = SpielerStatus.ACTIVE;
    }

    public void setTokenAsNull() {
        this.token = null;
    }

    public void setPunkte(int punkte) {
        this.punkte = punkte;
    }

    /**
     * Erhoeht die Anzahl der gewonnenen Spiele um 1.
     */
    public void erhoeheGewonneneSpiele() {
        this.anzahlGewonneneSpiel++;
    }

    /**
     * Erhoeht die Anzahl der gespielten Spiele um 1.
     * Wird nach jedem abgeschlossenen Spiel aufgerufen.
     */
    public void erhoeheGespielteSpiele() {
        this.anzahlGespielteSpiele++;
    }

    /**
     * Fuegt Punkte zur aktuellen Punktzahl hinzu.
     *
     * @param punkte Die hinzuzufuegenden Punkte
     */
    public void addPunkte(int punkte) {
        this.punkte += punkte;
    }

    // ============================================================
    // HAND - GETTER/SETTER MIT KOPIE
    // ============================================================

    public Hand getHand() {
        if (hand == null) {
            hand = new Hand();
        }
        return new Hand(hand.getKarten());
    }

    public void setHand(Hand hand) {
        if (hand == null) {
            this.hand = new Hand();
        } else {
            this.hand = new Hand(hand.getKarten());
        }
    }

    // ============================================================
    // DTO-KONVERTIERUNG
    // ============================================================

    public SpielerDTO toDto() {
        return new SpielerDTO(this.benutzername, this.status, this.avatarPath);
    }

    public BestSpieler toBestSpieler() {
        return new BestSpieler(this.benutzername, this.anzahlGewonneneSpiel);
    }

    public static Spieler fromDto(RegisterDTO spieler) {
        return Spieler.builder()
                .email(spieler.email())
                .nachName(spieler.nachName())
                .vorName(spieler.vorName())
                .passwortHash(PasswordUtils.hash(spieler.passwort()))
                .benutzername(spieler.benutzerName())
                .avatarPath(spieler.avatarPath())
                .build();
    }

    // ============================================================
    // BUILDER
    // ============================================================

    public static class Builder {
        private String benutzername;
        private String vorName;
        private String nachName;
        private String passwort;
        private String email;
        private String avatarPath;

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

        public Builder avatarPath(String avatarPath) {
            this.avatarPath = avatarPath;
            return this;
        }

        public Spieler build() {
            Spieler spieler = new Spieler(benutzername, vorName, nachName, passwort, email);
            spieler.setAvatarPath(avatarPath);
            return spieler;
        }
    }

    public static Builder builder() {
        return new Builder();
    }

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
        private String avatarPath;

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

        public AllDataBuilder avatarPath(String avatarPath) {
            this.avatarPath = avatarPath;
            return this;
        }

        public Spieler build() {
            Spieler spieler = new Spieler(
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
            spieler.setAvatarPath(avatarPath);
            return spieler;
        }
    }

    public static AllDataBuilder allDataBuilder() {
        return new AllDataBuilder();
    }

    // ============================================================
    // TO_STRING
    // ============================================================

    @Override
    public String toString() {
        return "Spieler{" +
                "id='" + id + '\'' +
                ", benutzername='" + benutzername + '\'' +
                ", status=" + status +
                ", anzahlGewonneneSpiel=" + anzahlGewonneneSpiel +
                ", anzahlGespielteSpiele=" + anzahlGespielteSpiele +
                ", avatarPath='" + avatarPath + '\'' +
                '}';
    }
}