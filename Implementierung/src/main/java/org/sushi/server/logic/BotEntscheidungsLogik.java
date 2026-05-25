package org.sushi.server.logic;




import org.sushi.shared.enums.BotTyp;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Hand;
import org.sushi.shared.model.Karte;



public class BotEntscheidungsLogik {
    /**
     * Waehlt eine Karte aus der Hand basierend auf dem Bot-Typ.
     * 
     * @param hand Die aktuelle Hand des Bots.
     * @param botTyp Der Typ des Bots (EINFACH oder KOMPLEX).
     * @return Die ausgewaehlte Karte.
     * @throws IllegalArgumentException wenn die Hand leer ist.
     */
    public static Karte waehleKarte(Hand hand, BotTyp botTyp) {
        if (hand == null || hand.getAnzahlKarten() == 0) {
            throw new IllegalArgumentException("Die Hand darf nicht leer sein.");
        }

        if (botTyp == BotTyp.KOMPLEX) {
            // Regel 1: Wenn Staebchen in der Hand, waehle Staebchen
            for (Karte karte : hand.getKarten()) {
                if (karte.getTyp() == KartenTyp.STAEBCHEN) {
                    return karte;
                }
            }
            // (Hier wuerden spaeter die anderen Regeln fuer Wasabi, Sashimi etc. hinkommen)
        }

        // Standard-Verhalten (und Verhalten für EINFACH): 
        // Nimm einfach die erste Karte (spaeter koennte das zufaellig sein)
        return hand.getKarten().get(0);
    }
}
