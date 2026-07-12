package org.sushi;

import org.sushi.client.network.ClientVerbindung;

/**
 * Programme de test pour vérifier que le client peut envoyer des requêtes au serveur.
 * Indépendant de JavaFX.
 */
public class TestClient {
    public static void main(String[] args) {
        System.out.println("🧪 [TEST] Démarrage du test de connexion...");

        try {
            // 1. Créer la connexion au serveur
            ClientVerbindung verbindung = new ClientVerbindung();
            System.out.println("✅ [TEST] ClientVerbindung créée");

            // 2. Préparer la requête JSON
            String json = "{\"raumName\":\"test01\",\"spielerName\":\"jenner\",\"kartenIndex\":0,\"kartenName\":\"Wasabi\",\"runde\":1,\"zug\":1}";
            System.out.println("📦 [TEST] JSON: " + json);

            // 3. Envoyer la requête POST
            System.out.println("📤 [TEST] Envoi de la requête...");
            String response = verbindung.post("/spiel/waehleKarte", json);

            // 4. Afficher la réponse
            System.out.println("📥 [TEST] Réponse du serveur: " + response);

            if (response.contains("success\":true")) {
                System.out.println("✅ [TEST] SUCCÈS ! La requête a été acceptée par le serveur.");
            } else {
                System.out.println("⚠️ [TEST] La requête a été reçue mais le serveur a répondu: " + response);
            }

        } catch (Exception e) {
            System.err.println("❌ [TEST] ERREUR !");
            System.err.println("   Message: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("🧪 [TEST] Fin du test.");
    }
}