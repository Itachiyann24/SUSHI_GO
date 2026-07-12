package org.sushi.shared.model;

import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.util.PasswordUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Modellklasse, die einen Spieler im System repräsentiert.
 *
 * @author SEP Gruppe 06
 * @version 11.0
 */
public class Spieler {

    private final String id;
    private String benutzername;
    private String vorName;
    private String nachName;
    private String passwortHash;
    private String email;
    private SpielerStatus status;
    private int anzahlGewonneneSpiel;
    private int anzahlGespielteSpiele;
    private String token;
    private LocalDateTime activationTokenExpiresAt;
    private int punkte;
    private Hand hand;
    private Karte auswahlTemporaire;
    private final List<Karte> auslage = new ArrayList<>();
    private String avatarPath;

    public static final int MIN_BENUTZERNAME_LAENGE = 3;
    public static final int MAX_BENUTZERNAME_LAENGE = 20;
    public static final int MIN_PASSWORT_LAENGE = 6;
    public static final String BOT_AVATAR_PATH = "/images/Avatars/bot.png";

    public Spieler(String benutzername, String vorName, String nachName, String passwortHash, String email) {
        if (benutzername == null || benutzername.length() < MIN_BENUTZERNAME_LAENGE ||
                benutzername.length() > MAX_BENUTZERNAME_LAENGE) {
            throw new IllegalArgumentException(
                    "Benutzername muss zwischen " + MIN_BENUTZERNAME_LAENGE +
                            " und " + MAX_BENUTZERNAME_LAENGE + " Zeichen lang sein");
        }

        if (passwortHash == null || passwortHash.length() < MIN_PASSWORT_LAENGE) {
            throw new IllegalArgumentException(
                    "Passwort muss mindestens " + MIN_PASSWORT_LAENGE + " Zeichen lang sein");
        }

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
        this.auswahlTemporaire = null;
        this.avatarPath = null;
    }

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
        this.auswahlTemporaire = null;
        this.avatarPath = null;
    }

    public String getId() { return id; }
    public String getBenutzername() { return benutzername; }
    public String getVorName() { return vorName; }
    public String getNachName() { return nachName; }
    public String getPasswortHash() { return passwortHash; }
    public String getEmail() { return email; }
    public SpielerStatus getStatus() { return status; }
    public int getAnzahlGewonneneSpiel() { return anzahlGewonneneSpiel; }
    public int getAnzahlGespielteSpiele() { return anzahlGespielteSpiele; }
    public String getToken() { return token; }
    public LocalDateTime getActivationTokenExpiresAt() { return activationTokenExpiresAt; }
    public String getAvatarPath() { return avatarPath; }
    public int getPunkte() { return punkte; }

    public Hand getHand() {
        if (hand == null) {
            hand = new Hand();
        }
        return hand;
    }

    public Karte getAuswahlTemporaire() { return auswahlTemporaire; }
    public List<Karte> getAuslage() { return auslage; }

    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }
    public void setStatus(SpielerStatus status) { this.status = status; }
    public void setStatusAsActive() { this.status = SpielerStatus.ACTIVE; }
    public void setTokenAsNull() { this.token = null; }
    public void setPunkte(int punkte) { this.punkte = punkte; }
    public void setAuswahlTemporaire(Karte auswahlTemporaire) { this.auswahlTemporaire = auswahlTemporaire; }

    public void setHand(Hand hand) {
        if (hand == null) {
            this.hand = new Hand();
        } else {
            this.hand = hand;
        }
    }

    public void erhoeheGewonneneSpiele() { this.anzahlGewonneneSpiel++; }
    public void erhoeheGespielteSpiele() { this.anzahlGespielteSpiele++; }
    public void addPunkte(int punkte) { this.punkte += punkte; }

    public boolean istBot() {
        return benutzername != null && benutzername.startsWith("Bot_");
    }

    public boolean istKomplexerBot() {
        return istBot() && "Komplex".equals(nachName);
    }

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

    public static class Builder {
        private String benutzername;
        private String vorName;
        private String nachName;
        private String passwort;
        private String email;
        private String avatarPath;

        public Builder benutzername(String benutzername) { this.benutzername = benutzername; return this; }
        public Builder vorName(String vorName) { this.vorName = vorName; return this; }
        public Builder nachName(String nachName) { this.nachName = nachName; return this; }
        public Builder passwortHash(String passwort) { this.passwort = passwort; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder avatarPath(String avatarPath) { this.avatarPath = avatarPath; return this; }

        public Spieler build() {
            Spieler spieler = new Spieler(benutzername, vorName, nachName, passwort, email);
            spieler.setAvatarPath(avatarPath);
            return spieler;
        }
    }

    public static Builder builder() { return new Builder(); }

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

        public AllDataBuilder id(String id) { this.id = id; return this; }
        public AllDataBuilder token(String token) { this.token = token; return this; }
        public AllDataBuilder activationTokenExpiresAt(LocalDateTime date) { this.activationTokenExpiresAt = date; return this; }
        public AllDataBuilder benutzername(String benutzername) { this.benutzername = benutzername; return this; }
        public AllDataBuilder vorName(String vorName) { this.vorName = vorName; return this; }
        public AllDataBuilder nachName(String nachName) { this.nachName = nachName; return this; }
        public AllDataBuilder passwortHash(String passwortHash) { this.passwortHash = passwortHash; return this; }
        public AllDataBuilder email(String email) { this.email = email; return this; }
        public AllDataBuilder status(SpielerStatus status) { this.status = status; return this; }
        public AllDataBuilder anzahlGewonneneSpiel(int anzahl) { this.anzahlGewonneneSpiel = anzahl; return this; }
        public AllDataBuilder anzahlGespielteSpiele(int anzahl) { this.anzahlGespielteSpiele = anzahl; return this; }
        public AllDataBuilder avatarPath(String avatarPath) { this.avatarPath = avatarPath; return this; }

        public Spieler build() {
            Spieler spieler = new Spieler(
                    id, benutzername, vorName, nachName, passwortHash, email,
                    status, anzahlGewonneneSpiel, anzahlGespielteSpiele, token, activationTokenExpiresAt);
            spieler.setAvatarPath(avatarPath);
            return spieler;
        }
    }

    public static AllDataBuilder allDataBuilder() { return new AllDataBuilder(); }

    @Override
    public String toString() {
        return "Spieler{" +
                "id='" + id + '\'' +
                ", benutzername='" + benutzername + '\'' +
                ", status=" + status +
                ", anzahlGewonneneSpiel=" + anzahlGewonneneSpiel +
                ", anzahlGespielteSpiele=" + anzahlGespielteSpiele +
                ", avatarPath='" + avatarPath + '\'' +
                ", istBot=" + istBot() +
                '}';
    }
}