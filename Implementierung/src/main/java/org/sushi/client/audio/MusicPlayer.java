package org.sushi.client.audio;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class MusicPlayer {

    private static MusicPlayer instance;
    private AudioClip currentClip;
    private String currentMusic = null;
    private double volume = 0.3;
    private boolean isMuted = false;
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
        for (MusicType type : MusicType.values()) {
            if (type != MusicType.NONE) {
                preloadMusic(type);
            }
        }
        // Si aucune musique n'est trouvée, créer des sons par défaut
        if (audioClips.isEmpty()) {
            createDefaultMusic();
        }
    }

    public static MusicPlayer getInstance() {
        if (instance == null) {
            instance = new MusicPlayer();
        }
        return instance;
    }

    private void createDefaultMusic() {
        System.out.println("Erstelle Standard-Musik...");
        // Hier könnten Sie einfache Standard-Sounds generieren
        // aber praktisch ist es besser, Dateien zu haben
    }

    private void preloadMusic(MusicType type) {
        try {
            String path = type.getPath();
            if (path == null) return;
            
            URL resource = getClass().getClassLoader().getResource(path);
            if (resource != null) {
                AudioClip clip = new AudioClip(resource.toString());
                clip.setVolume(volume);
                clip.setCycleCount(AudioClip.INDEFINITE);
                audioClips.put(type.name(), clip);
                System.out.println("Musik vorgeladen: " + type.name());
            } else {
                System.out.println("Musik nicht gefunden: " + path);
            }
        } catch (Exception e) {
            System.out.println("Fehler beim Vorladen: " + e.getMessage());
        }
    }

    public void play(MusicType type) {
        if (type == MusicType.NONE) {
            stop();
            return;
        }

        if (currentMusic != null && currentMusic.equals(type.name())) {
            return;
        }

        stop();

        AudioClip clip = audioClips.get(type.name());
        if (clip != null) {
            currentClip = clip;
            currentMusic = type.name();
            clip.setVolume(isMuted ? 0 : volume);
            clip.play();
            System.out.println("Musik gestartet: " + type.name());
        }
    }

    public void stop() {
        if (currentClip != null) {
            currentClip.stop();
            currentClip = null;
            currentMusic = null;
        }
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0, Math.min(1, volume));
        if (currentClip != null) {
            currentClip.setVolume(isMuted ? 0 : this.volume);
        }
        for (AudioClip clip : audioClips.values()) {
            clip.setVolume(isMuted ? 0 : this.volume);
        }
    }

    public void toggleMute() {
        isMuted = !isMuted;
        setVolume(volume);
    }

    public boolean isMuted() {
        return isMuted;
    }

    public String getCurrentMusic() {
        return currentMusic;
    }
}
