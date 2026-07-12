package org.sushi.client;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import java.util.concurrent.CountDownLatch;

/**
 * Classe de base pour les tests qui nécessitent JavaFX.
 * Initialise le toolkit JavaFX avant les tests.
 */
public abstract class JavaFXTestBase {
    
    private static boolean initialized = false;
    
    @BeforeAll
    public static void initJavaFX() throws InterruptedException {
        if (!initialized) {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(() -> {
                latch.countDown();
            });
            latch.await();
            initialized = true;
            System.out.println("✅ JavaFX Toolkit initialisé pour les tests");
        }
    }
    
    @AfterAll
    public static void shutdownJavaFX() {
        // Ne pas fermer Platform, car il peut être réutilisé
    }
}
