package org.sushi.server.logic;

/**
 * Verwaltung der Spielrunden im Sushi Go!-Spiel.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Verwaltung und Steuerung
 * der Spielrunden. Sie koordiniert den Ablauf einer Runde, einschliesslich:
 * <ul>
 *   <li>Initialisierung einer neuen Runde</li>
 *   <li>Ueberwachung des Rundenfortschritts</li>
 *   <li>Wechsel zwischen den Zuegen</li>
 *   <li>Beendigung einer Runde</li>
 *   <li>Uebergang zur naechsten Runde</li>
 * </ul>
 * </p>
 * <p>
 * Eine Runde besteht aus mehreren Zuegen, in denen die Spieler
 * jeweils eine Karte aus ihrer Hand auswaehlen.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.model.Runde
 * @see org.sushi.shared.model.Spieler
 * @see Kartenweitergabe
 * @see PunkteBerechnung
 */
public class RundenVerwaltung {

    /**
     * Standardkonstruktor fuer die RundenVerwaltung.
     * <p>
     * Erstellt eine neue Instanz fuer die Verwaltung von Spielrunden.
     * </p>
     */
    public RundenVerwaltung() {
        // Standardkonstruktor
    }

    // TODO: Methoden fuer die Rundenverwaltung hinzufuegen:
    // - starteNeueRunde(int rundenNummer, List<Spieler> spieler)
    // - fuehreZugAus(Spieler spieler, Karte karte)
    // - istRundeBeendet()
    // - schliesseRundeAb()
    // - starteNaechsteRunde()
    // - getAktuelleRunde()
    // - getRundenNummer()
}