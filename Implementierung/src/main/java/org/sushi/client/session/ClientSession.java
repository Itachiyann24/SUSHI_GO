package org.sushi.client.session;

public class ClientSession {
    String benutzername;
    String raumId;

    public ClientSession(String benutzername) {
        this.benutzername = benutzername;
    }

    public String getBenutzername() {
        return benutzername;
    }

    public String getRaumId() {
        return this.raumId;
    }

    public void setRaumId(String raumId) {
        this.raumId = raumId;
    }
}
