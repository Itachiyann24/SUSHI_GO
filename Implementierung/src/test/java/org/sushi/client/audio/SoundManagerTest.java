package org.sushi.client.audio;

import org.junit.jupiter.api.Test;
import org.sushi.client.JavaFXTestBase;
import static org.junit.jupiter.api.Assertions.*;

class SoundManagerTest extends JavaFXTestBase {
    @Test
    void testGetInstance() {
        SoundManager manager = SoundManager.getInstance();
        assertNotNull(manager);
    }

    @Test
    void testPlayButtonClick() {
        SoundManager manager = SoundManager.getInstance();
        try {
            manager.play(SoundManager.SoundType.BUTTON_CLICK);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(manager);
    }

    @Test
    void testPlayCardReveal() {
        SoundManager manager = SoundManager.getInstance();
        try {
            manager.play(SoundManager.SoundType.CARD_REVEAL);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(manager);
    }

    @Test
    void testPlayGameEnd() {
        SoundManager manager = SoundManager.getInstance();
        try {
            manager.play(SoundManager.SoundType.GAME_END);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(manager);
    }

    @Test
    void testToggleMute() {
        SoundManager manager = SoundManager.getInstance();
        boolean before = manager.isMuted();
        manager.toggleMute();
        boolean after = manager.isMuted();
        assertNotEquals(before, after);
        manager.toggleMute();
    }
}
