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
 * Gemäß Pflichtenheft:
 * - /SH10/: Spieler - Menschliche Spieler, die das Spiel spielen
 * - /LD10/: Benutzername - Eindeutiger Identifikator (3-20 Zeichen)
 * - /LD20/: Passwort - Mindestens 6 Zeichen, gehasht gespeichert
 * - /LD40/: Gewonnene Spiele - Grundlage für die Bestenliste
 * - /LD50/: Gespielte Spiele - Gesamtanzahl der abgeschlossenen Spiele
 *
 * @author SEP Gruppe 06
 * @version 2.1 - Konform mit Pflichtenheft
 */
public class Spieler {

    // ============================================================
    // FELDER (gemäß Pflichtenheft)
    // ============================================================

    /** Eindeutige ID des Spielers (UUID) */
    private final String id;

    /** Benutzername des Spielers - /LD10/: 3-20 Zeichen, eindeutig */
    private String benutzername;

    /** Vorname des Spielers */
    private String vorName;

    /** Nachname des Spielers */
    private String nachName;

    /** Gehashter Passwort-Wert - /LD20/: Mindestens 6 Zeichen, gehasht */
    private String passwortHash;

    /** E-Mail-Adresse des Spielers - /LD30/: Optional, für Kontaktmöglichkeiten */
    private String email;

    /** Aktueller Status des Spielers (ACTIVE, INACTIVE, ONLINE, IM_SPIEL) */
    private SpielerStatus status;

    /** Anzahl der gewonnenen Spiele - /LD40/: Für Bestenliste */
    private int anzahlGewonneneSpiel;

    /** Anzahl der insgesamt gespielten Spiele - /LD50/: Gesamtanzahl */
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
    // KONSTANTEN (gemäß Pflichtenheft)
    // ============================================================

    /** Minimale Benutzernamen-Länge - /LD10/ */
    public static final int MIN_BENUTZERNAME_LAENGE = 3;

    /** Maximale Benutzernamen-Länge - /LD10/ */
    public static final int MAX_BENUTZERNAME_LAENGE = 20;

    /** Minimale Passwort-Länge - /LD20/ */
    public static final int MIN_PASSWORT_LAENGE = 6;

    /** Standard-Avatar-Pfad für Bots - gemäß /LF50/ */
    public static final String BOT_AVATAR_PATH = "/images/Avatars/bot.png";

    // ============================================================
    // KONSTRUKTOREN
    // ============================================================

    /**
     * Konstruktor für die Erstellung eines neuen Spielers.
     * Generiert automatisch eine UUID, setzt den Status auf INACTIVE
     * und erstellt einen Aktivierungstoken mit 24 Stunden Gültigkeit.
     *
     * @param benutzername Der eindeutige Benutzername (3-20 Zeichen)
     * @param vorName Der Vorname des Spielers
     * @param nachName Der Nachname des Spielers
     * @param passwortHash Der gehashte Passwort-Wert (mindestens 6 Zeichen)
     * @param email Die E-Mail-Adresse (optional)
     * @throws IllegalArgumentException wenn Benutzername oder Passwort ungültig sind
     */
    public Spieler(String benutzername, String vorName, String nachName, String passwortHash, String email) {
        // ✅ Validierung gemäß Pflichtenheft /LD10/
        if (benutzername == null || benutzername.length() < MIN_BENUTZERNAME_LAENGE ||
                benutzername.length() > MAX_BENUTZERNAME_LAENGE) {
            throw new IllegalArgumentException(
                    "Benutzername muss zwischen " + MIN_BENUTZERNAME_LAENGE +
                            " und " + MAX_BENUTZERNAME_LAENGE + " Zeichen lang sein (gemäß Pflichtenheft /LD10/)"
            );
        }

        // ✅ Validierung gemäß Pflichtenheft /LD20/
        if (passwortHash == null || passwortHash.length() < MIN_PASSWORT_LAENGE) {
            throw new IllegalArgumentException(
                    "Passwort muss mindestens " + MIN_PASSWORT_LAENGE +
                            " Zeichen lang sein (gemäß Pflichtenheft /LD20/)"
            );
        }

        this.id = UUID.randomUUID().toString();
        this.benutzername = benutzername;
        this.vorName = vorName;
        this.nachName = nachName;
        this.passwortHash = passwortHash;
        this.email = email;
        this.status = SpielerStatus.INACTIVE;
        this.anzahlGewonneneSpiel = 0;  // /LD40/
        this.anzahlGespielteSpiele = 0;  // /LD50/
        this.token = UUID.randomUUID().toString();
        this.activationTokenExpiresAt = LocalDateTime.now().plusHours(24);
        this.punkte = 0;
        this.hand = new Hand();
        this.avatarPath = null;
    }

    /**
     * Konstruktor für die Erstellung eines Spielers mit allen Daten.
     * Wird hauptsächlich vom AllDataBuilder verwendet.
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
    // GETTER (gemäß Pflichtenheft)
    // ============================================================

    public String getId() {
        return id;
    }

    /** /LD10/: Benutzername - Eindeutiger Identifikator */
    public String getBenutzername() {
        return benutzername;
    }

    public String getVorName() {
        return vorName;
    }

    public String getNachName() {
        return nachName;
    }

    /** /LD20/: Passwort - Gehasht gespeichert */
    public String getPasswortHash() {
        return passwortHash;
    }

    /** /LD30/: E-Mail-Adresse - Optional */
    public String getEmail() {
        return email;
    }

    public SpielerStatus getStatus() {
        return status;
    }

    /** /LD40/: Gewonnene Spiele - Grundlage für Bestenliste */
    public int getAnzahlGewonneneSpiel() {
        return anzahlGewonneneSpiel;
    }

    /** /LD50/: Gespielte Spiele - Gesamtanzahl */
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
     * Gemäß Pflichtenheft /LD40/: Wird für die Bestenliste verwendet.
     */
    public void erhoeheGewonneneSpiele() {
        this.anzahlGewonneneSpiel++;
        System.out.println("Spieler " + benutzername + " hat jetzt " + anzahlGewonneneSpiel + " Siege (gemäß /LD40/)");
    }

    /**
     * Erhoeht die Anzahl der gespielten Spiele um 1.
     * Gemäß Pflichtenheft /LD50/: Wird nach jedem abgeschlossenen Spiel aufgerufen.
     */
    public void erhoeheGespielteSpiele() {
        this.anzahlGespielteSpiele++;
        System.out.println("Spieler " + benutzername + " hat jetzt " + anzahlGespielteSpiele + " Spiele gespielt (gemäß /LD50/)");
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
    // VALIDIERUNGSMETHODEN (gemäß Pflichtenheft)
    // ============================================================

    /**
     * Prüft, ob der Benutzername gültig ist.
     * Gemäß Pflichtenheft /LD10/: 3-20 Zeichen.
     *
     * @param benutzername Der zu prüfende Benutzername
     * @return true, wenn gültig
     */
    public static boolean isValidBenutzername(String benutzername) {
        return benutzername != null &&
                benutzername.length() >= MIN_BENUTZERNAME_LAENGE &&
                benutzername.length() <= MAX_BENUTZERNAME_LAENGE;
    }

    /**
     * Prüft, ob das Passwort gültig ist.
     * Gemäß Pflichtenheft /LD20/: Mindestens 6 Zeichen.
     *
     * @param passwort Das zu prüfende Passwort
     * @return true, wenn gültig
     */
    public static boolean isValidPasswort(String passwort) {
        return passwort != null && passwort.length() >= MIN_PASSWORT_LAENGE;
    }

    /**
     * Prüft, ob der Spieler ein Bot ist.
     * Gemäß Pflichtenheft /LF50/: Bots haben Namen die mit "Bot_" beginnen.
     *
     * @return true, wenn der Spieler ein Bot ist
     */
    public boolean istBot() {
        return benutzername != null && benutzername.startsWith("Bot_");
    }

    /**
     * Prüft, ob der Spieler ein komplexer Bot ist.
     * Gemäß Pflichtenheft /LD120/: Bot-Typ "Komplex".
     *
     * @return true, wenn der Spieler ein komplexer Bot ist
     */
    public boolean istKomplexerBot() {
        return istBot() && "Komplex".equals(nachName);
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
            // ✅ Validierung beim Bauen
            if (!isValidBenutzername(benutzername)) {
                throw new IllegalArgumentException(
                        "Benutzername muss zwischen " + MIN_BENUTZERNAME_LAENGE +
                                " und " + MAX_BENUTZERNAME_LAENGE + " Zeichen lang sein (gemäß /LD10/)"
                );
            }
            if (!isValidPasswort(passwort)) {
                throw new IllegalArgumentException(
                        "Passwort muss mindestens " + MIN_PASSWORT_LAENGE +
                                " Zeichen lang sein (gemäß /LD20/)"
                );
            }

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
                ", anzahlGewonneneSpiel=" + anzahlGewonneneSpiel + " (/LD40/)" +
                ", anzahlGespielteSpiele=" + anzahlGespielteSpiele + " (/LD50/)" +
                ", avatarPath='" + avatarPath + '\'' +
                ", istBot=" + istBot() +
                '}';
    }
}