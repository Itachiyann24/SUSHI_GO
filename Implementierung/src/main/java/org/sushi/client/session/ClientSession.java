package org.sushi.client.session;

import jdk.jshell.Snippet;
import org.sushi.shared.enums.SpielerStatus;

public class ClientSession {
    String benutzername;
    String raumId;
    SpielerStatus spielerStatus;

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

    public SpielerStatus getSpielerStatus() {return  spielerStatus;}

    public void setSpielerStatus(SpielerStatus spielerStatus) {
        this.spielerStatus = spielerStatus;
    }
}
