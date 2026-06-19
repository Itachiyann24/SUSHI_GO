package org.sushi.client.event;

public class GameStartedEvent {
    private final String raumName;
    private final String host;

    public GameStartedEvent(String raumName, String host) {
        this.raumName = raumName;
        this.host = host;
    }

    public String getRaumName() { return raumName; }
    public String getHost() { return host; }
}

