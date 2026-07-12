package org.sushi.server.logic;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.*;

import java.util.*;

/**
 * Logik fuer die Entscheidungsfindung von Bots im Spiel Sushi Go!
 * <p>
 * Ein Bot trifft Entscheidungen basierend auf:
 * <ul>
 *   <li>Aktueller Handkarten</li>
 *   <li>Kartentypen und deren strategischem Wert</li>
 *   <li>Aktueller Runde (frueh, Mitte, Ende)</li>
 *   <li>Schwierigkeitsgrad (einfach oder komplex)</li>
 * </ul>
 * </p>
 * <p>
 * Aequivalenzklassen:
 * <ol>
 *   <li>Einfacher Bot: Waehlt zufaellig</li>
 *   <li>Komplexer Bot: Waehlt strategisch</li>
 *   <li>Bot bei Zeitueberschreitung: Waehlt automatisch</li>
 * </ol>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Karte
 * @see Spieler
 * @see KartenTyp
 */
public class BotEntscheidungsLogik {

    /** Zufallsgenerator fuer Entscheidungen */
    private static final Random random = new Random();

    /**
     * Trifft eine Entscheidung fuer einen Bot.
     *
     * @param bot Der Bot-Spieler
     * @param spielerAlle Alle Spieler im Spiel (fuer Kontext)
     * @param aktuelleRunde Die aktuelle Rundennummer (1, 2 oder 3)
     * @param zugDerAktuelle Der aktuelle Zug innerhalb der Runde
     * @param istKomplex Ob der Bot eine komplexe Strategie verwenden soll
     * @return Die ausgewaehlte Karte oder null, wenn keine Karte vorhanden
     */
    public Karte entscheide(Spieler bot, List<Spieler> spielerAlle,
                            int aktuelleRunde, int zugDerAktuelle, boolean istKomplex) {

        List<Karte> handKarten = bot.getHand().getKarten();

        if (handKarten.isEmpty()) {
            System.out.println("Bot " + bot.getBenutzername() + " hat keine Karten mehr!");
            return null;
        }

        if (istKomplex) {
            return entscheideStrategisch(bot, spielerAlle, handKarten, aktuelleRunde, zugDerAktuelle);
        } else {
            return entscheideZufaellig(handKarten);
        }
    }

    /**
     * Einfache Bot-Entscheidung: Zufaellige Auswahl.
     *
     * @param handKarten Die aktuellen Karten in der Hand
     * @return Eine zufaellig ausgewaehlte Karte
     */
    private Karte entscheideZufaellig(List<Karte> handKarten) {
        int index = random.nextInt(handKarten.size());
        Karte gewaehlteKarte = handKarten.get(index);
        System.out.println("  Bot waehlt zufaellig: " + gewaehlteKarte.getName());
        return gewaehlteKarte;
    }

    /**
     * Komplexe Bot-Entscheidung: Strategische Auswahl.
     * <p>
     * Prioritaeten:
     * <ol>
     *   <li>Wasabi spielen, wenn Nigiri auf der Hand</li>
     *   <li>Sashimi sammeln (3er Sets)</li>
     *   <li>Tempura paaren</li>
     *   <li>Pudding fuer Endbonus (besonders in Runde 3)</li>
     *   <li>Maki fuer Mehrheit (besonders in Runde 2)</li>
     *   <li>Teigtasche fuer progressiven Wert</li>
     *   <li>Hochwertige Nigiri (Thunfisch > Lachs > Ei)</li>
     *   <li>Staebchen (falls vorhanden und noch nicht verwendet)</li>
     *   <li>Fallback: Zufaellig</li>
     * </ol>
     * </p>
     *
     * @param bot Der Bot-Spieler
     * @param spielerAlle Alle Spieler (fuer Kontext)
     * @param handKarten Die aktuellen Karten in der Hand
     * @param aktuelleRunde Die aktuelle Rundennummer
     * @param zugDerAktuelle Der aktuelle Zug
     * @return Die strategisch ausgewaehlte Karte
     */
    private Karte entscheideStrategisch(Spieler bot, List<Spieler> spielerAlle,
                                        List<Karte> handKarten, int aktuelleRunde, int zugDerAktuelle) {

        System.out.println("  Bot " + bot.getBenutzername() + " denkt strategisch...");

        // ============================================================
        // 1. Wasabi + Nigiri Kombination
        // ============================================================
        Karte wasabi = findeKarte(handKarten, KartenTyp.WASABI);
        Karte nigiri = findeKarte(handKarten, KartenTyp.NIGIRI);

        if (wasabi != null && nigiri != null) {
            System.out.println("  Bot spielt Wasabi (Nigiri auf der Hand)");
            return wasabi;
        }

        // ============================================================
        // 2. Sashimi sammeln (wenn bereits 2 Sashimi gespielt)
        // ============================================================
        int sashimiCount = zaehleAusgespielteKarten(bot, KartenTyp.SASHIMI);
        if (sashimiCount >= 2) {
            Karte sashimi = findeKarte(handKarten, KartenTyp.SASHIMI);
            if (sashimi != null) {
                System.out.println("  Bot spielt Sashimi fuer 3er-Set");
                return sashimi;
            }
        }

        // ============================================================
        // 3. Tempura paaren (wenn bereits 1 Tempura gespielt)
        // ============================================================
        int tempuraCount = zaehleAusgespielteKarten(bot, KartenTyp.TEMPURA);
        if (tempuraCount >= 1 && tempuraCount % 2 == 1) {
            Karte tempura = findeKarte(handKarten, KartenTyp.TEMPURA);
            if (tempura != null) {
                System.out.println("  Bot spielt Tempura fuer Paar");
                return tempura;
            }
        }

        // ============================================================
        // 4. Pudding fuer Endbonus (wichtigste Karte in Runde 3)
        // ============================================================
        if (aktuelleRunde == 3) {
            Karte pudding = findeKarte(handKarten, KartenTyp.PUDDING);
            if (pudding != null) {
                System.out.println("  Bot spielt Pudding fuer Endbonus (Runde 3)");
                return pudding;
            }
        }

        // ============================================================
        // 5. Maki fuer Mehrheit (besonders in Runde 2)
        // ============================================================
        if (aktuelleRunde == 2) {
            Karte maki = findeKarte(handKarten, KartenTyp.MAKI);
            if (maki != null) {
                System.out.println("  Bot spielt Maki fuer Mehrheit (Runde 2)");
                return maki;
            }
        }

        // ============================================================
        // 6. Teigtasche fuer progressiven Wert
        // ============================================================
        Karte teigtasche = findeKarte(handKarten, KartenTyp.TEIGTASCHE);
        if (teigtasche != null) {
            int teigtascheCount = zaehleAusgespielteKarten(bot, KartenTyp.TEIGTASCHE);
            if (teigtascheCount < 5) {
                System.out.println("  Bot spielt Teigtasche (" + (teigtascheCount + 1) + ". Teigtasche)");
                return teigtasche;
            }
        }

        // ============================================================
        // 7. Hochwertige Nigiri (Thunfisch > Lachs > Ei)
        // ============================================================
        Karte nigiriHigh = findeNigiriMitHoechstemWert(handKarten);
        if (nigiriHigh != null) {
            System.out.println("  Bot spielt hochwertiges Nigiri");
            return nigiriHigh;
        }

        // ============================================================
        // 8. Staebchen (falls vorhanden und noch nicht verwendet)
        // ============================================================
        Karte staebchen = findeKarte(handKarten, KartenTyp.STAEBCHE);
        if (staebchen != null && zugDerAktuelle < 3) {
            System.out.println("  Bot spielt Staebchen");
            return staebchen;
        }

        // ============================================================
        // 9. Fallback: Zufaellige Auswahl
        // ============================================================
        System.out.println("  Bot waehlt zufaellig (Fallback)");
        return entscheideZufaellig(handKarten);
    }

    /**
     * Findet eine Karte eines bestimmten Typs in der Hand.
     *
     * @param handKarten Die aktuellen Karten in der Hand
     * @param typ Der gesuchte Kartentyp
     * @return Die erste gefundene Karte oder null
     */
    private Karte findeKarte(List<Karte> handKarten, KartenTyp typ) {
        for (Karte karte : handKarten) {
            if (karte.getTyp() == typ) {
                return karte;
            }
        }
        return null;
    }

    /**
     * Findet alle Karten eines bestimmten Typs in der Hand.
     *
     * @param handKarten Die aktuellen Karten in der Hand
     * @param typ Der gesuchte Kartentyp
     * @return Liste aller gefundenen Karten
     */
    private List<Karte> findeAlleKarten(List<Karte> handKarten, KartenTyp typ) {
        List<Karte> result = new ArrayList<>();
        for (Karte karte : handKarten) {
            if (karte.getTyp() == typ) {
                result.add(karte);
            }
        }
        return result;
    }

    /**
     * Findet das Nigiri mit dem hoechsten Wert.
     *
     * @param handKarten Die aktuellen Karten in der Hand
     * @return Das Nigiri mit dem hoechsten Wert oder null
     */
    private Karte findeNigiriMitHoechstemWert(List<Karte> handKarten) {
        Karte bestesNigiri = null;
        int hoechsterWert = -1;

        for (Karte karte : handKarten) {
            if (karte.getTyp() == KartenTyp.NIGIRI) {
                int wert = ((Nigiri) karte).getWert();
                if (wert > hoechsterWert) {
                    hoechsterWert = wert;
                    bestesNigiri = karte;
                }
            }
        }
        return bestesNigiri;
    }

    /**
     * Zaehlt die ausgespielten Karten eines bestimmten Typs.
     * <p>
     * <b>Hinweis:</b> Diese Methode ist derzeit nicht vollstaendig implementiert.
     * In einer vollstaendigen Implementierung wuerde hier die aktuelle Runde
     * durchlaufen und die Karten gezaehlt werden.
     * </p>
     *
     * @param spieler Der Spieler
     * @param typ Der Kartentyp
     * @return Anzahl der ausgespielten Karten (aktuell immer 0)
     */
    private int zaehleAusgespielteKarten(Spieler spieler, KartenTyp typ) {
        // TODO: Zugriff auf die ausgespielten Karten in der Runde
        // Fuer die aktuelle Implementierung: 0 zurueckgeben
        // In einer vollstaendigen Implementierung wuerde hier die
        // aktuelle Runde durchlaufen und die Karten gezaehlt werden
        return 0;
    }

    /**
     * Trifft eine automatische Entscheidung bei Zeitueberschreitung.
     * <p>
     * Waehlt die erste Karte der Hand.
     * </p>
     *
     * @param spieler Der Spieler (Bot oder Mensch)
     * @return Die erste Karte der Hand oder null
     */
    public Karte automatischeWahl(Spieler spieler) {
        List<Karte> handKarten = spieler.getHand().getKarten();
        if (handKarten.isEmpty()) {
            return null;
        }
        Karte gewaehlteKarte = handKarten.get(0);
        System.out.println("  Automatische Wahl (Zeitueberschreitung): " + gewaehlteKarte.getName());
        return gewaehlteKarte;
    }

    /**
     * Trifft eine Entscheidung basierend auf der aktuellen Spielsituation.
     * <p>
     * Diese Methode ist fuer die Integration in den SpielService gedacht.
     * </p>
     *
     * @param bot Der Bot-Spieler
     * @param spielerAlle Alle Spieler im Spiel
     * @param aktuelleRunde Die aktuelle Rundennummer
     * @param zugDerAktuelle Der aktuelle Zug
     * @param schwierigkeitsgrad "EINFACH" oder "KOMPLEX"
     * @return Die ausgewaehlte Karte
     */
    public Karte entscheideFuerBot(Spieler bot, List<Spieler> spielerAlle,
                                   int aktuelleRunde, int zugDerAktuelle,
                                   String schwierigkeitsgrad) {

        boolean istKomplex = "KOMPLEX".equalsIgnoreCase(schwierigkeitsgrad);
        return entscheide(bot, spielerAlle, aktuelleRunde, zugDerAktuelle, istKomplex);
    }
}