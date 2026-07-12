package org.sushi;

/**
 * Hauptklasse der Sushi Go!-Anwendung.
 * <p>
 * Diese Klasse ist der zentrale Einstiegspunkt fuer die gesamte
 * Sushi Go!-Anwendung. Sie startet entweder den Server oder den Client,
 * abhaengig von den uebergebenen Kommandozeilenargumenten.
 * </p>
 * <p>
 * Verwendung:
 * <ul>
 *   <li><code>java -jar sushi.jar server</code> - Startet den Server</li>
 *   <li><code>java -jar sushi.jar client</code> - Startet den Client</li>
 *   <li><code>java -jar sushi.jar</code> - Startet den Client (Standard)</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.ServerMain
 * @see org.sushi.client.ClientMain
 */
public class Main {

    /**
     * Hauptmethode der Sushi Go!-Anwendung.
     * <p>
     * Analysiert die Kommandozeilenargumente und startet entweder
     * den Server oder den Client.
     * </p>
     *
     * @param args Kommandozeilenargumente:
     *             <ul>
     *               <li>"server" - Startet den Server</li>
     *               <li>"client" - Startet den Client (Standard)</li>
     *             </ul>
     */
    public static void main(String[] args) {
        // TODO: Implementierung der Start-Logik
        // if (args.length > 0 && "server".equalsIgnoreCase(args[0])) {
        //     ServerMain.main(args);
        // } else {
        //     ClientMain.main(args);
        // }
    }
}