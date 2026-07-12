package org.sushi.client;

import org.sushi.client.network.ClientVerbindung;

/**
 * Testklasse fuer die Client-Kommunikation.
 * <p>
 * Diese Klasse dient zu Test- und Entwicklungszwecken, um die
 * HTTP-Kommunikation mit dem Server zu ueberpruefen. Sie sendet
 * eine Beispiel-Chat-Nachricht an den Server und gibt die Antwort aus.
 * </p>
 * <p>
 * <b>Hinweis:</b> Diese Klasse ist nur fuer Testzwecke gedacht und
 * wird in der Produktionsumgebung nicht verwendet.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see ClientVerbindung
 */
public class TestMain {

    /**
     * Hauptmethode zum Testen der Client-Verbindung.
     * <p>
     * Erstellt eine Client-Verbindung und sendet eine Beispiel-Chat-Nachricht
     * an den Server. Die Serverantwort wird auf der Konsole ausgegeben.
     * </p>
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     * @throws Exception Bei Verbindungsfehlern oder anderen Ausnahmen
     */
    public static void main(String[] args) throws Exception {
        ClientVerbindung client = new ClientVerbindung();

        String json = """
                {
                                  "sender": "michel",
                                  "text": "Salut tout le monde !"
                                }
                """;

        String response = client.post("/chat/send", json);
        System.out.println("Antwort des Servers: " + response);
    }
}