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

    /**
     * Gibt die eindeutige ID des Spielers zurück.
     *
     * @return Die ID des Spielers (UUID)
     */
    public String getId() {
        return id;
    }

    /**
     * Gibt den Benutzernamen des Spielers zurück.
     *
     * @return Der Benutzername
     */
    public String getBenutzername() {
        return benutzername;
    }

    /**
     * Gibt den Vornamen des Spielers zurück.
     *
     * @return Der Vorname
     */
    public String getVorName() {
        return vorName;
    }

    /**
     * Gibt den Nachnamen des Spielers zurück.
     *
     * @return Der Nachname
     */
    public String getNachName() {
        return nachName;
    }

    /**
     * Gibt den gehashten Passwort-Wert zurück.
     *
     * @return Der Passwort-Hash
     */
    public String getPasswortHash() {
        return passwortHash;
    }

    /**
     * Gibt die E-Mail-Adresse des Spielers zurück.
     *
     * @return Die E-Mail-Adresse
     */
    public String getEmail() {
        return email;
    }

    /**
     * Gibt den aktuellen Spielerstatus zurück.
     *
     * @return Der Spielerstatus
     */
    public SpielerStatus getStatus() {
        return status;
    }

    /**
     * Gibt die Anzahl der gewonnenen Spiele zurück.
     *
     * @return Anzahl gewonnener Spiele
     */
    public int getAnzahlGewonneneSpiel() {
        return anzahlGewonneneSpiel;
    }

    /**
     * Gibt die Anzahl der insgesamt gespielten Spiele zurück.
     *
     * @return Anzahl gespielter Spiele
     */
    public int getAnzahlGespielteSpiele() {
        return anzahlGespielteSpiele;
    }

    /**
     * Gibt den Aktivierungstoken zurück.
     *
     * @return Der Aktivierungstoken
     */
    public String getToken() {
        return token;
    }

    /**
     * Gibt den Ablaufzeitpunkt des Aktivierungstokens zurück.
     *
     * @return Der Ablaufzeitpunkt
     */
    public LocalDateTime getActivationTokenExpiresAt() {
        return activationTokenExpiresAt;
    }

    /**
     * Gibt den Pfad zum Avatar-Bild des Spielers zurück.
     *
     * @return Der Avatar-Pfad (z.B. /images/Avatars/a1.png)
     */
    public String getAvatarPath() {
        return avatarPath;
    }

    /**
     * Gibt die aktuelle Punktzahl des Spielers zurück.
     *
     * @return Die aktuelle Punktzahl
     */
    public int getPunkte() {
        return punkte;
    }

    // ============================================================
    // SETTER
    // ============================================================

    /**
     * Setzt den Avatar-Pfad des Spielers.
     *
     * @param avatarPath Der Pfad zum Avatar-Bild
     */
    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    /**
     * Setzt den Spielerstatus.
     *
     * @param status Der neue Spielerstatus
     */
    public void setStatus(SpielerStatus status) {
        this.status = status;
    }

    /**
     * Setzt den Spielerstatus auf ACTIVE (Konto aktiviert).
     */
    public void setStatusAsActive() {
        this.status = SpielerStatus.ACTIVE;
    }

    /**
     * Löscht den Aktivierungstoken (nach erfolgreicher Aktivierung).
     */
    public void setTokenAsNull() {
        this.token = null;
    }

    /**
     * Setzt die Punktzahl des Spielers.
     *
     * @param punkte Die neue Punktzahl
     */
    public void setPunkte(int punkte) {
        this.punkte = punkte;
    }

    /**
     * Erhöht die Anzahl der gewonnenen Spiele um 1.
     */
    public void erhoeheGewonneneSpiele() {
        this.anzahlGewonneneSpiel++;
    }

    /**
     * Fügt Punkte zur aktuellen Punktzahl hinzu.
     *
     * @param punkte Die hinzuzufügenden Punkte
     */
    public void addPunkte(int punkte) {
        this.punkte += punkte;
    }

    // ============================================================
    // HAND - GETTER/SETTER MIT KOPIE
    // ============================================================

    /**
     * Gibt die Hand des Spielers zurück.
     * WICHTIG: Gibt eine KOPIE der Hand zurück, um ungewollte
     * Seiteneffekte zu vermeiden.
     *
     * @return Eine Kopie der Hand des Spielers
     */
    public Hand getHand() {
        if (hand == null) {
            hand = new Hand();
        }
        return new Hand(hand.getKarten());
    }

    /**
     * Setzt die Hand des Spielers.
     * WICHTIG: Speichert eine KOPIE der Hand, um ungewollte
     * Seiteneffekte zu vermeiden.
     *
     * @param hand Die neue Hand
     */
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

    /**
     * Konvertiert den Spieler in ein SpielerDTO für die Übertragung
     * an den Client.
     * Enthält den Avatar-Pfad für die Anzeige der Avatare.
     *
     * @return Das SpielerDTO mit Benutzername, Status und Avatar-Pfad
     */
    public SpielerDTO toDto() {
        return new SpielerDTO(this.benutzername, this.status, this.avatarPath);
    }

    /**
     * Konvertiert den Spieler in ein BestSpieler-DTO für die Bestenliste.
     *
     * @return Das BestSpieler-DTO mit Benutzername und Anzahl Siege
     */
    public BestSpieler toBestSpieler() {
        return new BestSpieler(this.benutzername, this.anzahlGewonneneSpiel);
    }

    /**
     * Erstellt einen Spieler aus einem RegisterDTO.
     * Der Avatar-Pfad wird aus dem DTO übernommen.
     *
     * @param spieler Das RegisterDTO mit den Registrierungsdaten
     * @return Der neu erstellte Spieler
     */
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

    /**
     * Builder für die einfache Erstellung eines neuen Spielers.
     * Wird hauptsächlich für die Registrierung verwendet.
     */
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

    /**
     * Erstellt einen neuen Builder für die einfache Spielererstellung.
     *
     * @return Ein neuer Builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * AllDataBuilder für die Erstellung eines Spielers mit allen Feldern.
     * Wird hauptsächlich vom Repository verwendet, um Spieler aus der
     * Datenbank zu rekonstruieren.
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
        private String avatarPath;  // Pfad zum Avatar-Bild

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
         * Setzt den Avatar-Pfad des Spielers.
         *
         * @param avatarPath Der Pfad zum Avatar-Bild
         * @return Der Builder für Methodenverkettung
         */
        public AllDataBuilder avatarPath(String avatarPath) {
            this.avatarPath = avatarPath;
            return this;
        }

        /**
         * Erstellt den Spieler mit allen gesetzten Daten.
         * Wichtig: Der Avatar-Pfad wird hier gesetzt.
         *
         * @return Der vollständige Spieler
         */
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
            spieler.setAvatarPath(avatarPath);  // Avatar-Pfad setzen
            return spieler;
        }
    }

    /**
     * Erstellt einen neuen AllDataBuilder für die vollständige Spielererstellung.
     *
     * @return Ein neuer AllDataBuilder
     */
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