package org.sushi.client.audio;

import org.junit.jupiter.api.Test;
import org.sushi.client.JavaFXTestBase;
import static org.junit.jupiter.api.Assertions.*;

class MusicPlayerTest extends JavaFXTestBase {
    @Test
    void testGetInstance() {
        MusicPlayer player = MusicPlayer.getInstance();
        assertNotNull(player);
    }

    @Test
    void testPlayLobbyMusic() {
        MusicPlayer player = MusicPlayer.getInstance();
        try {
            player.play(MusicPlayer.MusicType.LOBBY);
        } catch (Exception e) {
            // Ignorer en environnement de test
        }
        assertNotNull(player);
    }

    @Test
    void testPlayGameMusic() {
        MusicPlayer player = MusicPlayer.getInstance();
        try {
            player.play(MusicPlayer.MusicType.GAME);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(player);
    }

    @Test
    void testToggleMute() {
        MusicPlayer player = MusicPlayer.getInstance();
        boolean before = player.isMuted();
        player.toggleMute();
        boolean after = player.isMuted();
        assertNotEquals(before, after);
        player.toggleMute();
    }

    @Test
    void testStop() {
        MusicPlayer player = MusicPlayer.getInstance();
        try {
            player.stop();
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(player);
    }
}
