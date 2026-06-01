package org.sushi.client.network;

public class ChatPoller {

    private final ClientVerbindung client;
    private String lastMessageJson = null;

    public ChatPoller(ClientVerbindung client) {
        this.client = client;
    }

    public void startPolling() {
        new Thread(() -> {
            while (true) {
                try {
                    String response = client.get("/chat/last");

                    if (!response.equals(lastMessageJson)) {
                        lastMessageJson = response;
                        System.out.println("Neue Nachricht: " + response);
                    }

                    Thread.sleep(2000); // alle 2 Sekunden
                } catch (Exception e) {
                    System.err.println("Fehler beim Polling: " + e.getMessage());
                }
            }
        }).start();
    }
}

