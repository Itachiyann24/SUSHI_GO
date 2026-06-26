package org.sushi.client.audio;

import javafx.scene.media.AudioClip;

import java.util.HashMap;
import java.util.Map;

public class MusicPlayer {

    private static MusicPlayer instance;
    private AudioClip currentClip;
    private String currentMusic = null;
    private double volume = 0.3;
    private boolean isMuted = true; // Désactivé par défaut
    private final Map<String, AudioClip> audioClips = new HashMap<>();

    public enum MusicType {
        LOBBY("music/lobby_music.wav"),
        WARTERAUM("music/warteraum_music.wav"),
        GAME("music/game_music.wav"),
        WIN("music/win_music.wav"),
        LOSE("music/lose_music.wav"),
        NONE(null);

        private final String path;

        MusicType(String path) {
            this.path = path;
        }

        public String getPath() {
            return path;
        }
    }

    private MusicPlayer() {
        System.out.println("MusicPlayer initialisiert (Musik deaktiviert)");
    }

    public static MusicPlayer getInstance() {
        if (instance == null) {
            instance = new MusicPlayer();
        }
        return instance;
    }

    public void play(MusicType type) {
        // Musique désactivée
    }

    public void stop() {
        // Rien à arrêter
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0, Math.min(1, volume));
    }

    public void toggleMute() {
        isMuted = !isMuted;
        System.out.println("Musik " + (isMuted ? "aus" : "an"));
    }

    public boolean isMuted() {
        return isMuted;
    }

    public String getCurrentMusic() {
        return currentMusic;
    }
}