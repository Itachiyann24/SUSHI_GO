package org.sushi.shared.model;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class Spieler {
    private String benutzername;
    private String vorName;
    private String nachName;
    private String passwortHash;
    private String email;
    private SpielerStatus status;
    private int anzahlGewonneneSpiel;
    private int anzahlGespielteSpiele;
    private final String id;
    private String token;
    private LocalDateTime activationTokenExpiresAt;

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

    public String getId() {
        return id;
    }

    public String getToken() {return token;}

    public LocalDateTime getActivationTokenExpiresAt() {
        return activationTokenExpiresAt;
    }

    public void setStatusAsActive(){
        this.status = SpielerStatus.ACTIVE;
    }

    public void setTokenAsNull(){token = null; }

    public SpielerDTO toDto(){
        return new SpielerDTO(this.benutzername,this.status);
    }

    public static class Builder {
        String benutzername;
        String vorName;
        String nachName;
        String passwort;
        String email;

        public Builder benutzername(String benutzername){
            this.benutzername = benutzername;
            return this;
        }
        public Builder vorName(String vorName){
            this.vorName = vorName;
            return this;
        }

        public Builder nachName(String nachName){
            this.nachName = nachName;
            return this;
        }

        public Builder passwortHash(String passwort){
            this.passwort = passwort;
            return this;
        }

        public Builder email(String email){
            this.email = email;
            return this;
        }
        public Spieler build(){
            return new Spieler(benutzername, vorName, nachName, passwort, email);
        }

    }
    public static Builder builder(){return new Builder(); }
}
