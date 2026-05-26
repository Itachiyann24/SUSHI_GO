package org.sushi.client;

import org.sushi.client.network.ClientVerbindung;

public class TestMain {
    public static void main(String[] args) throws Exception {
        ClientVerbindung client = new ClientVerbindung();

        String json = """
                {
                                  "sender": "michel",
                                  "text": "Salut tout le monde !"
                                }
                
                
""";

        String response = client.post("/chat/send", json);
        System.out.println("Réponse du serveur : " + response);




    }
}
